package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Window
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.onEmailPasswordRegisterClicked
import com.example.data.firebase.onEmailPasswordSignInClicked
import com.example.data.firebase.onGoogleSignInClicked
import com.example.data.firebase.onOAuthProviderSignInClicked
import com.example.data.firebase.onPasswordResetEmailClicked
import com.example.data.model.ActiveSubAccountSession
import com.example.data.model.PaymentProvider
import com.example.data.model.SubscriptionTier
import com.example.security.SubAccountSecurityEngine
import com.example.ui.components.CyberCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.theme.BrandHudFontFamily
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    credentialManager: CredentialManager,
    skipAutoSignIn: Boolean = false,
    onAuthSuccess: () -> Unit,
    onSubAccountAuthSuccess: (ActiveSubAccountSession) -> Unit = {},
    onOptionalRegistrationPassword: (String) -> Unit = {},
    onContinueGuest: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val language = LocalAppLanguage.current
    val isPl = language == AppLanguage.PL

    var activeTab by remember { mutableIntStateOf(0) } // 0 = Login, 1 = Register, 2 = Plans, 3 = Sub-Account Login
    var isLoading by remember { mutableStateOf(false) }
    var autoChecking by remember { mutableStateOf(!skipAutoSignIn) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    // Email/Password Login fields
    var loginPassword by remember { mutableStateOf("") }
    var loginPasswordVisible by remember { mutableStateOf(false) }

    // Registration / Plan Selection draft fields (stored locally and applied upon verified Sign-In)
    var regFullName by remember { mutableStateOf("") }
    var regContactEmail by remember { mutableStateOf("") }
    var regOrganization by remember { mutableStateOf("") }
    var regOptionalPassword by remember { mutableStateOf("") }
    var regConfirmPassword by remember { mutableStateOf("") }
    var regPasswordVisible by remember { mutableStateOf(false) }
    var selectedPlan by remember { mutableStateOf(SubscriptionTier.FREE) }
    var selectedRegPaymentProvider by remember { mutableStateOf(PaymentProvider.PAYPAL) }

    // Sub-Account Login fields
    var subEmail by remember { mutableStateOf("") }
    var subPassword by remember { mutableStateOf("") }
    var subPasswordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(skipAutoSignIn) {
        if (skipAutoSignIn) {
            autoChecking = false
            return@LaunchedEffect
        }
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                autoChecking = false
                if (activeTab != 3) {
                    onAuthSuccess()
                }
            },
            onUnauthenticated = {
                autoChecking = false
            },
            scope = scope
        )
    }

    fun saveRegistrationDraft() {
        val requiresPayment = selectedPlan != SubscriptionTier.FREE
        context.getSharedPreferences("cybersentry_prod_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("pending_reg_name", regFullName.trim())
            .putString("pending_reg_email", regContactEmail.trim())
            .putString("pending_reg_org", regOrganization.trim())
            .putString("pending_selected_tier", selectedPlan.name)
            .putString("pending_payment_provider", selectedRegPaymentProvider.name)
            .putBoolean("pending_requires_payment", requiresPayment)
            .apply()
        val trimmedPwd = regOptionalPassword.trim()
        if (trimmedPwd.length >= 8) {
            onOptionalRegistrationPassword(trimmedPwd)
        } else {
            onOptionalRegistrationPassword("")
        }
    }

    fun launchGoogleAuth() {
        saveRegistrationDraft()
        errorMessage = null
        isLoading = true
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isLoading = false
                onAuthSuccess()
            },
            onAuthError = { err ->
                isLoading = false
                errorMessage = err
            },
            scope = scope,
            onAuthCancelled = {
                isLoading = false
            }
        )
    }

    fun launchOAuthProvider(providerId: String) {
        saveRegistrationDraft()
        errorMessage = null
        isLoading = true
        onOAuthProviderSignInClicked(
            context = context,
            providerId = providerId,
            isPl = isPl,
            isRegistration = (activeTab == 1),
            loginHintEmail = regContactEmail,
            onAuthSuccess = {
                isLoading = false
                onAuthSuccess()
            },
            onAuthError = { err ->
                isLoading = false
                errorMessage = err
            },
            onAuthCancelled = {
                isLoading = false
            }
        )
    }

    fun launchEmailLogin() {
        errorMessage = null
        infoMessage = null
        isLoading = true
        onEmailPasswordSignInClicked(
            email = regContactEmail,
            password = loginPassword,
            isPl = isPl,
            onAuthSuccess = {
                isLoading = false
                loginPassword = ""
                onAuthSuccess()
            },
            onAuthError = { err ->
                isLoading = false
                errorMessage = err
            },
            scope = scope
        )
    }

    fun launchPasswordReset() {
        errorMessage = null
        infoMessage = null
        isLoading = true
        onPasswordResetEmailClicked(
            email = regContactEmail,
            isPl = isPl,
            onSuccess = { msg ->
                isLoading = false
                infoMessage = msg
            },
            onError = { err ->
                isLoading = false
                errorMessage = err
            },
            scope = scope
        )
    }

    fun launchEmailRegister() {
        errorMessage = null
        infoMessage = null
        if (regOptionalPassword.length < 8) {
            errorMessage = if (isPl) "Hasło musi mieć co najmniej 8 znaków." else "Password must be at least 8 characters."
            return
        }
        if (regConfirmPassword.isNotBlank() && regOptionalPassword != regConfirmPassword) {
            errorMessage = if (isPl) "Hasła nie są identyczne." else "Passwords do not match."
            return
        }
        saveRegistrationDraft()
        // Password is already used directly for account creation — no need to double-link
        onOptionalRegistrationPassword("")
        isLoading = true
        onEmailPasswordRegisterClicked(
            email = regContactEmail,
            password = regOptionalPassword,
            displayName = regFullName,
            isPl = isPl,
            onAuthSuccess = {
                isLoading = false
                regOptionalPassword = ""
                regConfirmPassword = ""
                onAuthSuccess()
            },
            onAuthError = { err ->
                isLoading = false
                errorMessage = err
            },
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(CyberObsidian, CyberMidnight, CyberObsidian)
                )
            )
    ) {
        // Subtle futuristic SOC HUD telemetry grid backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 44.dp.toPx()
            val gridColor = CyberCyan.copy(alpha = 0.045f)
            var x = 0f
            while (x < size.width) {
                drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                y += step
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Devices,
                        contentDescription = null,
                        tint = CyberEmerald,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "ANDROID • iOS • WINDOWS • UBUNTU",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = MonoFontFamily,
                            letterSpacing = 0.8.sp
                        ),
                        color = CyberTextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                TextButton(
                    onClick = onToggleLanguage,
                    modifier = Modifier.testTag("auth_language_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Translate,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isPl) "PL / EN" else "EN / PL",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = MonoFontFamily,
                            letterSpacing = 0.8.sp
                        ),
                        color = CyberCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier.widthIn(max = 560.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Frameless dark-matched CyberSentry logo blending seamlessly into #050A14 background
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.98f)
                        .widthIn(max = 380.dp)
                        .height(185.dp)
                        .testTag("auth_hero_logo"),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.cybersentry_login_logo_dark_1797855928267),
                        contentDescription = "CyberSentry Real-Time Digital Protection & Threat Defense Logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Surface(
                    color = CyberMidnight.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "SECURITY & NETWORK // MULTI-OS SOC",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            letterSpacing = 1.2.sp
                        ),
                        color = CyberCyan,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    text = if (isPl) {
                        "Ochrona SOC AI, szyfrowany VPN i diagnostyka dla Android, iOS, Windows oraz Linux Ubuntu"
                    } else {
                        "AI SOC Protection, Encrypted VPN & Diagnostics for Android, iOS, Windows & Linux Ubuntu"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(
                        lineHeight = 18.sp
                    ),
                    color = CyberTextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                // Segmented Mode Tabs: Login | Register | Plans
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        label = { Text(if (isPl) "Logowanie" else "Sign In") },
                        leadingIcon = { Icon(Icons.Filled.Login, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberCyan,
                            selectedLabelColor = CyberObsidian
                        ),
                        modifier = Modifier.testTag("auth_tab_login")
                    )
                    FilterChip(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        label = { Text(if (isPl) "Rejestracja" else "Register") },
                        leadingIcon = { Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberEmerald,
                            selectedLabelColor = CyberObsidian
                        ),
                        modifier = Modifier.testTag("auth_tab_register")
                    )
                    FilterChip(
                        selected = activeTab == 2,
                        onClick = { activeTab = 2 },
                        label = { Text(if (isPl) "Wybór Planu" else "Select Plan") },
                        leadingIcon = { Icon(Icons.Filled.WorkspacePremium, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberViolet,
                            selectedLabelColor = CyberTextPrimary
                        ),
                        modifier = Modifier.testTag("auth_tab_plans")
                    )
                    FilterChip(
                        selected = activeTab == 3,
                        onClick = {
                            errorMessage = null
                            activeTab = 3
                        },
                        label = { Text(if (isPl) "Logowanie Subkonta" else "Sub-Account Login") },
                        leadingIcon = { Icon(Icons.Filled.Badge, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberAmber,
                            selectedLabelColor = CyberObsidian
                        ),
                        modifier = Modifier.testTag("auth_tab_subaccount")
                    )
                }

                if (errorMessage != null) {
                    Surface(
                        color = CyberCrimson.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CyberCrimson),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage!!,
                            color = CyberTextPrimary,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                if (infoMessage != null) {
                    Surface(
                        color = CyberEmerald.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CyberEmerald),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = infoMessage!!,
                            color = CyberEmerald,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                when (activeTab) {
                    0 -> {
                        // LOGIN PANEL
                        CyberCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = CyberCyan
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = CyberEmerald)
                                    Text(
                                        text = if (isPl) "Logowanie Key Holder / Członek" else "Key Holder / Member Sign-In",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CyberTextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Text(
                                    text = if (isPl) {
                                        "Zaloguj się zweryfikowanym kontem Google, Microsoft lub Apple, aby odblokować pełny panel SOC, osobistego Agenta AI, synchronizację Android/iOS/Windows/Ubuntu, Sejf AES-256 i raporty PDF."
                                    } else {
                                        "Sign in with your verified Google, Microsoft, or Apple account to unlock the full SOC dashboard, Personal AI Agent, Android/iOS/Windows/Ubuntu sync, AES-256 Vault, and PDF audit reports."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberTextSecondary
                                )

                                OutlinedTextField(
                                    value = regContactEmail,
                                    onValueChange = { regContactEmail = it },
                                    label = { Text(if (isPl) "Adres e-mail konta" else "Account email") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Email,
                                        autoCorrectEnabled = false,
                                        capitalization = KeyboardCapitalization.None
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_login_email_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberCyan,
                                        unfocusedBorderColor = CyberBorder,
                                        focusedTextColor = CyberTextPrimary,
                                        unfocusedTextColor = CyberTextPrimary
                                    )
                                )

                                OutlinedTextField(
                                    value = loginPassword,
                                    onValueChange = { loginPassword = it },
                                    label = { Text(if (isPl) "Hasło" else "Password") },
                                    singleLine = true,
                                    visualTransformation = if (loginPasswordVisible) {
                                        VisualTransformation.None
                                    } else {
                                        PasswordVisualTransformation()
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Password,
                                        autoCorrectEnabled = false,
                                        capitalization = KeyboardCapitalization.None
                                    ),
                                    trailingIcon = {
                                        IconButton(
                                            onClick = { loginPasswordVisible = !loginPasswordVisible },
                                            modifier = Modifier.testTag("auth_login_password_toggle")
                                        ) {
                                            Icon(
                                                imageVector = if (loginPasswordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                contentDescription = if (loginPasswordVisible) "Hide password" else "Show password",
                                                tint = CyberCyan
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_login_password_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberCyan,
                                        unfocusedBorderColor = CyberBorder,
                                        focusedTextColor = CyberTextPrimary,
                                        unfocusedTextColor = CyberTextPrimary
                                    )
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(
                                        onClick = { launchPasswordReset() },
                                        enabled = !isLoading,
                                        modifier = Modifier.testTag("auth_forgot_password_button")
                                    ) {
                                        Text(
                                            text = if (isPl) "Zapomniałeś hasła?" else "Forgot password?",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyberCyan
                                        )
                                    }
                                }

                                Button(
                                    onClick = { launchEmailLogin() },
                                    enabled = !isLoading && !autoChecking,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CyberEmerald,
                                        contentColor = CyberObsidian
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("auth_email_login_button")
                                ) {
                                    if (isLoading && !autoChecking) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = CyberObsidian,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            text = if (isPl) "Logowanie..." else "Signing in...",
                                            fontWeight = FontWeight.Bold
                                        )
                                    } else {
                                        Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = if (isPl) "Zaloguj przez E-mail i Hasło" else "Sign in with Email & Password",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    HorizontalDivider(modifier = Modifier.weight(1f), color = CyberBorder.copy(alpha = 0.5f))
                                    Text(
                                        text = if (isPl) "lub" else "or",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberTextSecondary
                                    )
                                    HorizontalDivider(modifier = Modifier.weight(1f), color = CyberBorder.copy(alpha = 0.5f))
                                }

                                Button(
                                    onClick = { launchGoogleAuth() },
                                    enabled = !isLoading && !autoChecking,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CyberCyan,
                                        contentColor = CyberObsidian
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("google_sign_in_button")
                                ) {
                                    if (isLoading || autoChecking) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = CyberObsidian,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            text = if (isPl) "Weryfikacja konta..." else "Verifying account...",
                                            fontWeight = FontWeight.Bold
                                        )
                                    } else {
                                        Icon(Icons.Filled.Login, contentDescription = null, modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = if (isPl) "Zaloguj przez Google" else "Sign in with Google",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                // Microsoft & Apple OAuth Sign-In Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { launchOAuthProvider("microsoft.com") },
                                        enabled = !isLoading && !autoChecking,
                                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(50.dp)
                                            .testTag("microsoft_sign_in_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Window,
                                            contentDescription = "Microsoft Account",
                                            tint = CyberCyan,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Microsoft",
                                            color = CyberTextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { launchOAuthProvider("apple.com") },
                                        enabled = !isLoading && !autoChecking,
                                        border = BorderStroke(1.dp, CyberTextPrimary.copy(alpha = 0.65f)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(50.dp)
                                            .testTag("apple_sign_in_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PhoneIphone,
                                            contentDescription = "Apple Account",
                                            tint = CyberTextPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Apple",
                                            color = CyberTextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }

                                TextButton(
                                    onClick = { activeTab = 1 },
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                ) {
                                    Text(
                                        text = if (isPl) "Nie masz konta? Zarejestruj się i wybierz plan" else "New user? Register account & choose a plan",
                                        color = CyberEmerald
                                    )
                                }
                            }
                        }
                    }

                    1 -> {
                        // REGISTRATION PANEL WITH PLAN SELECTION
                        CyberCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = CyberEmerald
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = if (isPl) "Rejestracja Nowego Konta Key Holder" else "Register New Key Holder Account",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CyberTextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                OutlinedTextField(
                                    value = regFullName,
                                    onValueChange = { regFullName = it },
                                    label = { Text(if (isPl) "Imię i nazwisko" else "Full Name") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_reg_name_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberEmerald,
                                        unfocusedBorderColor = CyberBorder,
                                        focusedTextColor = CyberTextPrimary,
                                        unfocusedTextColor = CyberTextPrimary
                                    )
                                )
                                OutlinedTextField(
                                    value = regContactEmail,
                                    onValueChange = { regContactEmail = it },
                                    label = { Text(if (isPl) "E-mail do faktur i powiadomień" else "Billing & Alert Email") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_reg_email_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberEmerald,
                                        unfocusedBorderColor = CyberBorder,
                                        focusedTextColor = CyberTextPrimary,
                                        unfocusedTextColor = CyberTextPrimary
                                    )
                                )
                                OutlinedTextField(
                                    value = regOrganization,
                                    onValueChange = { regOrganization = it },
                                    label = { Text(if (isPl) "Firma / Dom (opcjonalnie)" else "Company / Home Label (optional)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberEmerald,
                                        unfocusedBorderColor = CyberBorder,
                                        focusedTextColor = CyberTextPrimary,
                                        unfocusedTextColor = CyberTextPrimary
                                    )
                                )
                                OutlinedTextField(
                                    value = regOptionalPassword,
                                    onValueChange = { regOptionalPassword = it },
                                    label = {
                                        Text(
                                            if (isPl) "Hasło (aplikacja i cybersentry.syncpowerhost.com)"
                                            else "Password (app & cybersentry.syncpowerhost.com)"
                                        )
                                    },
                                    supportingText = {
                                        Text(
                                            text = if (isPl) {
                                                "Min. 8 znaków. Bezpieczna autoryzacja Firebase Auth (wspólne logowanie z cybersentry.syncpowerhost.com)."
                                            } else {
                                                "Min. 8 chars. Secure Firebase Auth (shared login with cybersentry.syncpowerhost.com)."
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyberTextSecondary
                                        )
                                    },
                                    singleLine = true,
                                    visualTransformation = if (regPasswordVisible) {
                                        VisualTransformation.None
                                    } else {
                                        PasswordVisualTransformation()
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Password,
                                        autoCorrectEnabled = false,
                                        capitalization = KeyboardCapitalization.None
                                    ),
                                    trailingIcon = {
                                        IconButton(
                                            onClick = { regPasswordVisible = !regPasswordVisible },
                                            modifier = Modifier.testTag("auth_reg_password_toggle")
                                        ) {
                                            Icon(
                                                imageVector = if (regPasswordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                contentDescription = if (regPasswordVisible) "Hide password" else "Show password",
                                                tint = CyberEmerald
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_reg_password_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberEmerald,
                                        unfocusedBorderColor = CyberBorder,
                                        focusedTextColor = CyberTextPrimary,
                                        unfocusedTextColor = CyberTextPrimary
                                    )
                                )
                                OutlinedTextField(
                                    value = regConfirmPassword,
                                    onValueChange = { regConfirmPassword = it },
                                    label = { Text(if (isPl) "Powtórz hasło" else "Confirm password") },
                                    singleLine = true,
                                    visualTransformation = if (regPasswordVisible) {
                                        VisualTransformation.None
                                    } else {
                                        PasswordVisualTransformation()
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Password,
                                        autoCorrectEnabled = false,
                                        capitalization = KeyboardCapitalization.None
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_reg_confirm_password_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberEmerald,
                                        unfocusedBorderColor = CyberBorder,
                                        focusedTextColor = CyberTextPrimary,
                                        unfocusedTextColor = CyberTextPrimary
                                    )
                                )

                                Text(
                                    text = if (isPl) "Wybierz pakiet startowy:" else "Select initial subscription plan:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.Bold
                                )

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        SubscriptionTier.FREE to "Free (£0)",
                                        SubscriptionTier.PRO to "Pro (£9.99/m)",
                                        SubscriptionTier.ULTIMATE to "Ultimate (£19.99/m)",
                                        SubscriptionTier.BUSINESS to "Business (£49.99/m)"
                                    ).forEach { (tier, label) ->
                                        FilterChip(
                                            selected = selectedPlan == tier,
                                            onClick = { selectedPlan = tier },
                                            label = { Text(label) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = CyberEmerald,
                                                selectedLabelColor = CyberObsidian
                                            ),
                                            modifier = Modifier.testTag("auth_reg_plan_${tier.name.lowercase()}")
                                        )
                                    }
                                }

                                if (selectedPlan != SubscriptionTier.FREE) {
                                    Surface(
                                        color = CyberAmber.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, CyberAmber),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("auth_reg_payment_required_card")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = if (isPl) {
                                                    "Wymagana bezpieczna płatność 3-D Secure przed aktywacją pakietu ${selectedPlan.name}"
                                                } else {
                                                    "3-D Secure payment required before activating ${selectedPlan.name}"
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                                color = CyberAmber,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (isPl) {
                                                    "Wybierz metodę płatności (po zalogowaniu otworzy się bezpieczny formularz 3-D Secure):"
                                                } else {
                                                    "Choose your payment method (3-D Secure checkout will open immediately after sign-in):"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CyberTextSecondary
                                            )
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                PaymentProvider.entries.forEach { prov ->
                                                    FilterChip(
                                                        selected = selectedRegPaymentProvider == prov,
                                                        onClick = { selectedRegPaymentProvider = prov },
                                                        label = { Text(prov.displayName, style = MaterialTheme.typography.labelSmall) },
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            selectedContainerColor = CyberCyan,
                                                            selectedLabelColor = CyberObsidian
                                                        ),
                                                        modifier = Modifier.testTag("auth_reg_gateway_${prov.name.lowercase()}")
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Button(
                                    onClick = { launchEmailRegister() },
                                    enabled = !isLoading,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CyberEmerald,
                                        contentColor = CyberObsidian
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("auth_email_register_button")
                                ) {
                                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (isPl) "Utwórz konto (E-mail i Hasło)" else "Create Account (Email & Password)",
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                OutlinedButton(
                                    onClick = { launchGoogleAuth() },
                                    enabled = !isLoading,
                                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.75f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("auth_register_submit_btn")
                                ) {
                                    Icon(Icons.Filled.Login, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (isPl) "Zarejestruj i Zweryfikuj przez Google" else "Register & Verify with Google",
                                        color = CyberCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { launchOAuthProvider("microsoft.com") },
                                        enabled = !isLoading,
                                        border = BorderStroke(1.dp, CyberEmerald.copy(alpha = 0.7f)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("auth_register_microsoft_btn")
                                    ) {
                                        Icon(Icons.Filled.Window, contentDescription = "Microsoft", tint = CyberEmerald, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Microsoft", color = CyberTextPrimary, fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = { launchOAuthProvider("apple.com") },
                                        enabled = !isLoading,
                                        border = BorderStroke(1.dp, CyberTextPrimary.copy(alpha = 0.65f)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("auth_register_apple_btn")
                                    ) {
                                        Icon(Icons.Filled.PhoneIphone, contentDescription = "Apple", tint = CyberTextPrimary, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Apple", color = CyberTextPrimary, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        // SUB-ACCOUNT (MEMBER) LOGIN PANEL
                        CyberCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = CyberAmber
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.Badge, contentDescription = null, tint = CyberAmber)
                                    Column {
                                        Text(
                                            text = if (isPl) "Logowanie Subkonta (Member)" else "Sub-Account (Member) Login",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = CyberTextPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (isPl) "Limit 1 urządzenia • Połączone z Kontem Głównym" else "1-Device Limit • Linked to Main Account",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyberAmber
                                        )
                                    }
                                }

                                Text(
                                    text = if (isPl) {
                                        "Wpisz adres e-mail oraz hasło otrzymane od Administratora Konta Głównego. Sesja zostanie bezpiecznie powiązana z tym urządzeniem."
                                    } else {
                                        "Enter the email and password provided by your Main Account owner. Your session will bind securely to this device (1 active device limit)."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberTextSecondary
                                )

                                OutlinedTextField(
                                    value = subEmail,
                                    onValueChange = {
                                        subEmail = it
                                        errorMessage = null
                                    },
                                    label = { Text(if (isPl) "E-mail Subkonta" else "Sub-Account Email") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Email,
                                        autoCorrectEnabled = false,
                                        capitalization = KeyboardCapitalization.None
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("subaccount_login_email_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberAmber,
                                        unfocusedBorderColor = CyberBorder,
                                        focusedTextColor = CyberTextPrimary,
                                        unfocusedTextColor = CyberTextPrimary
                                    )
                                )

                                OutlinedTextField(
                                    value = subPassword,
                                    onValueChange = {
                                        subPassword = it
                                        errorMessage = null
                                    },
                                    label = {
                                        Text(
                                            if (isPl) "Hasło otrzymane od użytkownika głównego"
                                            else "Password provided by your Main Account owner"
                                        )
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Password,
                                        autoCorrectEnabled = false,
                                        capitalization = KeyboardCapitalization.None
                                    ),
                                    visualTransformation = if (subPasswordVisible) {
                                        VisualTransformation.None
                                    } else {
                                        PasswordVisualTransformation()
                                    },
                                    trailingIcon = {
                                        IconButton(
                                            onClick = { subPasswordVisible = !subPasswordVisible },
                                            modifier = Modifier.testTag("subaccount_password_visibility_toggle")
                                        ) {
                                            Icon(
                                                imageVector = if (subPasswordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                contentDescription = if (subPasswordVisible) "Hide password" else "Show password",
                                                tint = CyberAmber
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("subaccount_login_password_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberAmber,
                                        unfocusedBorderColor = CyberBorder,
                                        focusedTextColor = CyberTextPrimary,
                                        unfocusedTextColor = CyberTextPrimary
                                    )
                                )

                                Button(
                                    onClick = {
                                        errorMessage = null
                                        val authOutcome = SubAccountSecurityEngine.authenticateSubAccount(
                                            context = context,
                                            emailInput = subEmail.trim(),
                                            passwordInput = subPassword.trim(),
                                            isPl = isPl
                                        )
                                        authOutcome.onSuccess { session ->
                                            subPassword = ""
                                            onSubAccountAuthSuccess(session)
                                        }.onFailure { err ->
                                            errorMessage = err.message ?: if (isPl) {
                                                "Logowanie Subkonta nie powiodło się."
                                            } else {
                                                "Sub-Account sign-in failed."
                                            }
                                        }
                                    },
                                    enabled = !isLoading,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CyberAmber,
                                        contentColor = CyberObsidian
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("subaccount_sign_in_button")
                                ) {
                                    Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (isPl) "Zaloguj do Subkonta" else "Sign In to Sub-Account",
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                Surface(
                                    color = CyberObsidian.copy(alpha = 0.7f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, CyberBorder)
                                ) {
                                    Text(
                                        text = if (isPl) {
                                            "Jeśli masz problem z logowaniem lub zmianą urządzenia, poproś Administratora Konta Głównego o reset hasła lub odłączenie urządzenia w panelu Członkowie (Subkonta)."
                                        } else {
                                            "If you have trouble signing in or need to switch devices, ask your Main Account Administrator to reset your password or disconnect your previous device under Members (Sub-Accounts)."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyberTextSecondary,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        // PLAN COMPARISON PANEL (FREE vs PRO vs ULTIMATE vs BUSINESS)
                        PlanBreakdownCard(
                            title = if (isPl) "FREE — Podstawowa Ochrona" else "FREE — Essential Protection",
                            price = "£0 / mo",
                            accent = CyberCyan,
                            selected = selectedPlan == SubscriptionTier.FREE,
                            features = if (isPl) listOf(
                                "Antywirus: skanowanie zainstalowanych aplikacji",
                                "Podstawowy tunel CyberSentry VPN",
                                "Lokalny Sejf AES-256 i diagnostyka podstawowa",
                                "Do 2 urządzeń (Android & Web)"
                            ) else listOf(
                                "Antivirus: installed package security scan",
                                "Standard CyberSentry VPN encrypted tunnel",
                                "Local AES-256 Vault & basic device diagnostics",
                                "Up to 2 devices (Android & Web)"
                            ),
                            onSelect = {
                                selectedPlan = SubscriptionTier.FREE
                                activeTab = 1
                            },
                            isPl = isPl
                        )

                        PlanBreakdownCard(
                            title = if (isPl) "PRO — Pełna Ochrona Mobile & Rodzina" else "PRO — Complete Protection",
                            price = "£9.99 / mo",
                            accent = CyberEmerald,
                            selected = selectedPlan == SubscriptionTier.PRO || selectedPlan == SubscriptionTier.PREMIUM,
                            features = if (isPl) listOf(
                                "Wszystko z planu Free + do 5 urządzeń",
                                "Zapora aplikacji (App Firewall) i monitor sieci",
                                "Anti-Theft: alarm na zdalnym urządzeniu, kamera intruza, Device Admin",
                                "Doradca CyberSentry AI + 4-stronicowe raporty PDF z wykresami",
                                "Subkonta Członków (Members) i faktury VAT PDF"
                            ) else listOf(
                                "Everything in Free + up to 5 devices",
                                "Per-App Firewall & live TrafficStats monitor",
                                "Anti-Theft: remote target siren, intruder photo, Device Admin",
                                "CyberSentry AI Advisor + 4-page diagnostic PDF charts",
                                "Sub-Account Member dashboards & VAT PDF invoices"
                            ),
                            onSelect = {
                                selectedPlan = SubscriptionTier.PRO
                                activeTab = 1
                            },
                            isPl = isPl
                        )

                        PlanBreakdownCard(
                            title = if (isPl) "ULTIMATE — SOC Mobile + PC Workstation" else "ULTIMATE — Mobile & PC SOC",
                            price = "£19.99 / mo",
                            accent = CyberAmber,
                            selected = selectedPlan == SubscriptionTier.ULTIMATE,
                            features = if (isPl) listOf(
                                "Do 10 urządzeń mobilnych i stacji roboczych PC",
                                "VPN z serwerami maskowanymi (Obfuscated) + Kill Switch",
                                "Priorytetowa Skrzynka Wsparcia z ochroną anty-XSS i dokumentami PDF",
                                "Pełny pakiet CyberSentry Fix Tools 🔧 + klucz członkowski Ultimate"
                            ) else listOf(
                                "Up to 10 mobile phones & PC Workstation SOC nodes",
                                "Obfuscated VPN servers + strict Kill Switch",
                                "Priority Anti-Spam Support Inbox & holographic legal PDF library",
                                "Full CyberSentry Fix Tools 🔧 + Ultimate Membership Key"
                            ),
                            onSelect = {
                                selectedPlan = SubscriptionTier.ULTIMATE
                                activeTab = 1
                            },
                            isPl = isPl
                        )

                        PlanBreakdownCard(
                            title = if (isPl) "BUSINESS — Flota Firmowa MDM" else "BUSINESS — Fleet MDM",
                            price = "£49.99 / mo",
                            accent = CyberViolet,
                            selected = selectedPlan == SubscriptionTier.BUSINESS,
                            features = if (isPl) listOf(
                                "Do 50 urządzeń firmowych (Mobile, Web & PC)",
                                "Panel IT Admin, audyty zgodności i zdalne wdrożenia OTA",
                                "Centralny Anti-Theft floty i zarządzanie subkontami",
                                "Priorytetowe faktury VAT PDF i opiekun konta"
                            ) else listOf(
                                "Up to 50 company devices (Mobile, Web & PC)",
                                "IT Admin dashboard, compliance audits & OTA deployment",
                                "Fleet Anti-Theft & sub-account orchestration",
                                "Priority VAT PDF invoices & dedicated account manager"
                            ),
                            onSelect = {
                                selectedPlan = SubscriptionTier.BUSINESS
                                activeTab = 1
                            },
                            isPl = isPl
                        )
                    }
                }

                HorizontalDivider(color = CyberBorder.copy(alpha = 0.6f))

                // Guest Basic Access CTA (Antivirus & VPN only)
                OutlinedButton(
                    onClick = onContinueGuest,
                    enabled = !isLoading,
                    border = BorderStroke(1.dp, CyberBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("guest_preview_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Security,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isPl) "Kontynuuj bez konta (Podstawowy Antywirus i VPN)" else "Continue without Account (Basic Antivirus & VPN)",
                        color = CyberTextPrimary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "SYNCPOWER DEV&IT SOLUTIONS • UNITED KINGDOM",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = MonoFontFamily,
                        letterSpacing = 0.9.sp
                    ),
                    color = CyberTextSecondary,
                    textAlign = TextAlign.Center
                )

                // Centered Bottom Version Badge: CyberSentry SOC v6.0
                Surface(
                    color = CyberMidnight.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f)),
                    modifier = Modifier.testTag("auth_bottom_version_badge")
                ) {
                    Text(
                        text = "CYBERSENTRY SOC v11.0",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = BrandHudFontFamily,
                            letterSpacing = 1.6.sp
                        ),
                        color = CyberCyan,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanBreakdownCard(
    title: String,
    price: String,
    accent: androidx.compose.ui.graphics.Color,
    selected: Boolean,
    features: List<String>,
    onSelect: () -> Unit,
    isPl: Boolean
) {
    CyberCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (selected) accent else CyberBorder
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                StatusPill(text = price, color = accent)
            }
            features.forEach { feat ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                    Text(feat, style = MaterialTheme.typography.bodySmall, color = CyberTextPrimary)
                }
            }
            Button(
                onClick = onSelect,
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = CyberObsidian),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isPl) "Wybierz ten plan i przejdź do rejestracji" else "Choose Plan & Register",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
