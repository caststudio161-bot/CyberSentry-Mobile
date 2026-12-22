package com.example.data.firebase

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    // Recover any pending Microsoft / Apple OAuth sign-in result if Activity was recreated
    val pending = Firebase.auth.pendingAuthResult
    if (pending != null) {
        pending.addOnSuccessListener {
            onAuthSuccess()
        }.addOnFailureListener {
            onUnauthenticated()
        }
        return
    }
    val activity = context.findActivity()
    if (activity == null) {
        onUnauthenticated()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                AnalyticsHelper.logLogin("google_auto")
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: NoCredentialException) {
            onUnauthenticated()
        } catch (_: GetCredentialCancellationException) {
            onUnauthenticated()
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Missing Google Sign-In configuration (default_web_client_id)")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()
    scope.launch {
        try {
            val activity = context.findActivity()
                ?: throw IllegalStateException("Activity context required for Google Sign-In")
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                AnalyticsHelper.logLogin("google")
                onAuthSuccess()
            } else {
                AnalyticsHelper.logAuthError("google", "unexpected_credential")
                onAuthError("Unexpected Google credential type")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In cancelled: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: NoCredentialException) {
            Log.w("Auth", "No Google credentials found on device: ${e.message}", e)
            AnalyticsHelper.logAuthError("google", "no_credential")
            onAuthError("No Google account found on this device. Please add a Google account in Settings.")
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            AnalyticsHelper.logAuthError("google", e.javaClass.simpleName)
            onAuthError(e.localizedMessage ?: "Google Sign-In failed")
        }
    }
}

/**
 * Real Firebase Auth OAuthProvider sign-in & registration for Microsoft ("microsoft.com") and Apple ("apple.com" / iOS).
 * Grants all required OAuth identity scopes (openid, profile, email, User.Read / name) and supports both Sign-In and Registration.
 */
fun onOAuthProviderSignInClicked(
    context: Context,
    providerId: String,
    isPl: Boolean,
    isRegistration: Boolean = false,
    loginHintEmail: String = "",
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity()
    if (activity == null) {
        onAuthError(
            if (isPl) "Wymagany aktywny ekran aplikacji do autoryzacji."
            else "Activity context required to launch OAuth authorization."
        )
        return
    }

    val providerBuilder = OAuthProvider.newBuilder(providerId)
    when (providerId) {
        "microsoft.com" -> {
            providerBuilder.scopes = listOf("openid", "profile", "email", "User.Read")
            providerBuilder.addCustomParameter("tenant", "common")
            providerBuilder.addCustomParameter("prompt", if (isRegistration) "consent" else "select_account")
            if (loginHintEmail.isNotBlank()) {
                providerBuilder.addCustomParameter("login_hint", loginHintEmail.trim())
            }
        }
        "apple.com" -> {
            providerBuilder.scopes = listOf("email", "name")
            providerBuilder.addCustomParameter("locale", if (isPl) "pl" else "en")
        }
    }

    val auth = Firebase.auth
    val pending = auth.pendingAuthResult
    val task = pending ?: auth.startActivityForSignInWithProvider(activity, providerBuilder.build())
    task.addOnSuccessListener {
        val method = providerId.substringBefore(".")
        if (isRegistration) AnalyticsHelper.logSignUp(method) else AnalyticsHelper.logLogin(method)
        onAuthSuccess()
    }.addOnFailureListener { e ->
        val rawMsg = e.localizedMessage.orEmpty()
        val isCancelled = rawMsg.contains("cancel", ignoreCase = true) ||
            rawMsg.contains("closed", ignoreCase = true)
        if (isCancelled) {
            Log.w("Auth", "$providerId sign-in cancelled: $rawMsg")
            onAuthCancelled()
            return@addOnFailureListener
        }
        Log.e("Auth", "$providerId OAuth sign-in failed", e)
        AnalyticsHelper.logAuthError(providerId.substringBefore("."), (e as? FirebaseAuthException)?.errorCode ?: e.javaClass.simpleName)
        val providerLabel = if (providerId == "microsoft.com") "Microsoft" else "Apple (iOS)"
        val isUnconfigured = (e is FirebaseAuthException &&
            (e.errorCode == "ERROR_OPERATION_NOT_ALLOWED" || e.errorCode == "ERROR_INVALID_CREDENTIAL")) ||
            rawMsg.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) ||
            rawMsg.contains("not enabled", ignoreCase = true) ||
            rawMsg.contains("provider is disabled", ignoreCase = true)
        val friendly = if (isUnconfigured) {
            if (isPl) {
                "Autoryzacja przez $providerLabel wymaga włączenia dostawcy $providerLabel w konsoli Firebase Authentication (Authentication → Sign-in method → dodaj Client ID / Service ID). Konto Google działa natychmiast."
            } else {
                "$providerLabel authorization requires enabling the $providerLabel provider in Firebase Console (Authentication → Sign-in method → configure Client ID / Service ID). Google Sign-In is ready immediately."
            }
        } else {
            rawMsg.ifBlank {
                if (isPl) "Nie udało się połączyć z kontem $providerLabel."
                else "Unable to authorize with $providerLabel account."
            }
        }
        onAuthError(friendly)
    }
}

fun onEmailPasswordSignInClicked(
    email: String,
    password: String,
    isPl: Boolean,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope
) {
    val cleanEmail = email.trim()
    if (!android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
        onAuthError(if (isPl) "Podaj poprawny adres e-mail." else "Please enter a valid email address.")
        return
    }
    if (password.length < 6) {
        onAuthError(if (isPl) "Hasło musi mieć co najmniej 6 znaków." else "Password must be at least 6 characters.")
        return
    }
    scope.launch {
        try {
            Firebase.auth.signInWithEmailAndPassword(cleanEmail, password).await()
            AnalyticsHelper.logLogin("email")
            onAuthSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("Auth", "Email sign-in failed", e)
            AnalyticsHelper.logAuthError("email", (e as? FirebaseAuthException)?.errorCode ?: e.javaClass.simpleName)
            onAuthError(mapFirebaseEmailAuthError(e, isPl, isRegister = false))
        }
    }
}

fun onEmailPasswordRegisterClicked(
    email: String,
    password: String,
    displayName: String,
    isPl: Boolean,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope
) {
    val cleanEmail = email.trim()
    if (!android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
        onAuthError(if (isPl) "Podaj poprawny adres e-mail." else "Please enter a valid email address.")
        return
    }
    if (password.length < 8) {
        onAuthError(if (isPl) "Hasło musi mieć co najmniej 8 znaków." else "Password must be at least 8 characters.")
        return
    }
    scope.launch {
        try {
            val result = Firebase.auth.createUserWithEmailAndPassword(cleanEmail, password).await()
            val cleanName = displayName.trim()
            if (cleanName.isNotBlank()) {
                val req = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                    .setDisplayName(cleanName)
                    .build()
                runCatching { result.user?.updateProfile(req)?.await() }
            }
            AnalyticsHelper.logSignUp("email")
            onAuthSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("Auth", "Email registration failed", e)
            AnalyticsHelper.logAuthError("email_signup", (e as? FirebaseAuthException)?.errorCode ?: e.javaClass.simpleName)
            onAuthError(mapFirebaseEmailAuthError(e, isPl, isRegister = true))
        }
    }
}

fun onPasswordResetEmailClicked(
    email: String,
    isPl: Boolean,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit,
    scope: CoroutineScope
) {
    val cleanEmail = email.trim()
    if (!android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
        onError(
            if (isPl) "Wpisz swój adres e-mail powyżej, aby wysłać link resetu hasła."
            else "Enter your email address above to receive a password reset link."
        )
        return
    }
    scope.launch {
        try {
            Firebase.auth.sendPasswordResetEmail(cleanEmail).await()
            AnalyticsHelper.logPasswordResetRequested()
            onSuccess(
                if (isPl) "Link do zresetowania hasła został wysłany na $cleanEmail."
                else "Password reset link sent to $cleanEmail."
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("Auth", "Password reset failed", e)
            onError(mapFirebaseEmailAuthError(e, isPl, isRegister = false))
        }
    }
}

private fun mapFirebaseEmailAuthError(e: Exception, isPl: Boolean, isRegister: Boolean): String {
    val code = (e as? FirebaseAuthException)?.errorCode.orEmpty()
    val raw = e.localizedMessage.orEmpty()
    return when {
        code == "ERROR_OPERATION_NOT_ALLOWED" || raw.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) ->
            if (isPl) "Logowanie e-mail/hasło wymaga włączenia metody 'Email/Password' w konsoli Firebase Authentication. Możesz też zalogować się kontem Google."
            else "Email/password sign-in requires enabling the 'Email/Password' provider in Firebase Authentication Console. You can also sign in with Google."
        code == "ERROR_EMAIL_ALREADY_IN_USE" || raw.contains("already in use", ignoreCase = true) ->
            if (isPl) "Ten adres e-mail jest już zarejestrowany. Użyj zakładki Logowanie."
            else "This email address is already registered. Please use the Sign In tab."
        code == "ERROR_WEAK_PASSWORD" ->
            if (isPl) "Hasło jest zbyt słabe — użyj min. 8 znaków."
            else "Password is too weak — please use at least 8 characters."
        code == "ERROR_INVALID_EMAIL" ->
            if (isPl) "Nieprawidłowy format adresu e-mail."
            else "Invalid email address format."
        code == "ERROR_USER_NOT_FOUND" || code == "ERROR_WRONG_PASSWORD" || code == "ERROR_INVALID_CREDENTIAL" ->
            if (isPl) "Nieprawidłowy e-mail lub hasło."
            else "Invalid email or password."
        code == "ERROR_TOO_MANY_REQUESTS" ->
            if (isPl) "Zbyt wiele prób logowania. Spróbuj ponownie za chwilę."
            else "Too many failed attempts. Please try again shortly."
        else -> raw.ifBlank {
            if (isRegister) {
                if (isPl) "Nie udało się utworzyć konta." else "Unable to create account."
            } else {
                if (isPl) "Nie udało się zalogować." else "Unable to sign in."
            }
        }
    }
}

fun signOut(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                AnalyticsHelper.logLogout()
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
