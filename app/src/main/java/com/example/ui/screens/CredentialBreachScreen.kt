package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.Locale

data class KAnonymityAuditResult(
    val emailHashPrefix: String,
    val passwordExposedCount: Int?,
    val apiReachable: Boolean,
    val emailDomainNote: String
)

@Composable
fun CredentialBreachScreen(
    isDesktopLayout: Boolean,
    initialEmail: String = ""
) {
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val scope = rememberCoroutineScope()
    var emailInput by remember(initialEmail) { mutableStateOf(initialEmail) }
    var passwordInput by remember { mutableStateOf("") }
    var scanning by remember { mutableStateOf(false) }
    var auditResult by remember { mutableStateOf<KAnonymityAuditResult?>(null) }

    val runKAnonymityCheck: () -> Unit = {
        if (emailInput.isNotBlank() || passwordInput.isNotBlank()) {
            scope.launch {
                scanning = true
                auditResult = withContext(Dispatchers.IO) {
                    val emailSha256 = if (emailInput.isNotBlank()) {
                        shaHex("SHA-256", emailInput.trim().lowercase(Locale.US))
                    } else ""

                    val domain = emailInput.substringAfter("@", "").lowercase(Locale.US)
                    val emailNote = when {
                        emailInput.isBlank() -> if (isPl) "Nie podano adresu e-mail." else "No email address provided."
                        !emailInput.contains("@") || !domain.contains(".") ->
                            if (isPl) "Nieprawidłowy format adresu e-mail." else "Invalid email format."
                        else -> if (isPl) {
                            "Domena '$domain' zweryfikowana lokalnie. Użyj unikalnego hasła i uwierzytelniania 2FA."
                        } else {
                            "Domain '$domain' verified locally. Enforce unique passwords and 2FA."
                        }
                    }

                    var pwnedCount: Int? = null
                    var reachable = true
                    if (passwordInput.isNotEmpty()) {
                        val sha1 = shaHex("SHA-1", passwordInput).uppercase(Locale.US)
                        val prefix = sha1.take(5)
                        val suffix = sha1.drop(5)
                        try {
                            val conn = (URL("https://api.pwnedpasswords.com/range/$prefix").openConnection() as HttpURLConnection).apply {
                                connectTimeout = 6000
                                readTimeout = 6000
                                setRequestProperty("Add-Padding", "true")
                                setRequestProperty("User-Agent", "CyberSentry-Android-Security")
                            }
                            if (conn.responseCode == 200) {
                                val body = conn.inputStream.bufferedReader().use { it.readText() }
                                val matchLine = body.lineSequence().firstOrNull { line ->
                                    line.startsWith(suffix, ignoreCase = true)
                                }
                                pwnedCount = matchLine?.substringAfter(":")?.trim()?.toIntOrNull() ?: 0
                            } else {
                                reachable = false
                            }
                            conn.disconnect()
                        } catch (_: Exception) {
                            reachable = false
                        }
                    }

                    KAnonymityAuditResult(
                        emailHashPrefix = emailSha256.take(24),
                        passwordExposedCount = pwnedCount,
                        apiReachable = reachable,
                        emailDomainNote = emailNote
                    )
                }
                scanning = false
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberObsidian)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CyberCyan)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LockOpen,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isPl) "Sprawdzanie Wycieków Haseł (K-Anonymity)" else "Credential Breach Checker (K-Anonymity)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CyberTextPrimary
                            )
                            Text(
                                text = if (isPl) {
                                    "Wysyła wyłącznie pierwsze 5 znaków skrótu SHA-1 do Have I Been Pwned — hasło nigdy nie opuszcza telefonu"
                                } else {
                                    "Sends only the 5-char SHA-1 prefix to Have I Been Pwned — plaintext password never leaves your device"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberCyan
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text(if (isPl) "Adres e-mail konta (opcjonalnie)" else "Account Email (optional)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("breach_email_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CyberBorder,
                            focusedLabelColor = CyberCyan,
                            unfocusedLabelColor = CyberTextSecondary
                        )
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text(if (isPl) "Hasło do sprawdzenia w bazie wycieków" else "Password to check against breach database") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("breach_password_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CyberBorder,
                            focusedLabelColor = CyberCyan,
                            unfocusedLabelColor = CyberTextSecondary
                        )
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = runKAnonymityCheck,
                        enabled = !scanning && (emailInput.isNotBlank() || passwordInput.isNotBlank()),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("run_breach_check_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = CyberObsidian)
                    ) {
                        Icon(Icons.Filled.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (scanning) {
                                if (isPl) "Weryfikacja K-Anonymity..." else "Querying K-Anonymity Range..."
                            } else {
                                if (isPl) "Sprawdź bezpieczeństwo poświadczeń" else "Verify Credentials (Live K-Anonymity)"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (scanning) {
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = CyberCyan,
                            trackColor = CyberObsidian
                        )
                    }
                }
            }
        }

        auditResult?.let { res ->
            item {
                val exposed = res.passwordExposedCount ?: 0
                val borderColor = when {
                    !res.apiReachable && passwordInput.isNotEmpty() -> CyberAmber
                    exposed > 0 -> CyberCrimson
                    else -> CyberEmerald
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, borderColor)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (exposed > 0) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = borderColor,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = when {
                                    passwordInput.isEmpty() -> if (isPl) "Weryfikacja adresu e-mail" else "Email Audit Complete"
                                    !res.apiReachable -> if (isPl) "Brak połączenia z bazą HIBP" else "Unable to reach HIBP API"
                                    exposed > 0 -> if (isPl) "UWAGA: Hasło znalezione w $exposed wyciekach!" else "EXPOSED: Found in $exposed public breaches!"
                                    else -> if (isPl) "BEZPIECZNE: Hasło nie występuje w publicznych wyciekach" else "CLEAN: Password not found in public breaches"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = borderColor
                            )
                        }
                        Text(
                            text = res.emailDomainNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextPrimary
                        )
                        if (res.emailHashPrefix.isNotBlank()) {
                            Surface(
                                color = CyberObsidian,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, CyberBorder)
                            ) {
                                Text(
                                    text = "SHA-256 Fingerprint: ${res.emailHashPrefix}...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberTextSecondary,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun shaHex(algorithm: String, input: String): String {
    val digest = MessageDigest.getInstance(algorithm)
    val hashBytes = digest.digest(input.toByteArray(Charsets.UTF_8))
    return hashBytes.joinToString("") { "%02x".format(it) }
}
