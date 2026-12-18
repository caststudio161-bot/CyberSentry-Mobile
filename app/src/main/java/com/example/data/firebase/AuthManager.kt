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
                onAuthSuccess()
            } else {
                onAuthError("Unexpected Google credential type")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In cancelled: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: NoCredentialException) {
            Log.w("Auth", "No Google credentials found on device: ${e.message}", e)
            onAuthError("No Google account found on this device. Please add a Google account in Settings.")
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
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
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
