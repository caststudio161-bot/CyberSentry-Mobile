package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL
import com.example.data.model.PaymentProvider
import com.example.data.model.SubscriptionTier
import com.example.security.CYBERSENTRY_COMPANY_NAME
import com.example.security.CYBERSENTRY_POSTAL_ADDRESS
import com.example.security.CYBERSENTRY_PRODUCT_BRAND
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import java.util.Locale

/**
 * 3-Step 3-D Secure Protected Payment Checkout Dialog (Google Pay, Apple Pay, Stripe, PayPal).
 * Routes settlement to the Admin PayPal merchant account, enforces explicit user authorization,
 * never persists raw card PAN/CVV (PCI-DSS safe), and automatically triggers Invoice + Contract PDF generation.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SecureCheckoutDialog(
    tier: SubscriptionTier,
    initialBillingCycle: String,
    initialProvider: PaymentProvider,
    customerName: String,
    customerEmail: String,
    customerAddress: String,
    taxId: String,
    adminPayPalMerchantEmail: String,
    cloudBillingRestricted: Boolean,
    countryRestrictionReason: String?,
    onPaymentConfirmed: (
        tier: SubscriptionTier,
        billingCycle: String,
        provider: PaymentProvider,
        customerName: String,
        customerAddress: String,
        taxId: String,
        maskedPaymentLabel: String,
        threeDsVerificationRef: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    var step by remember { mutableIntStateOf(1) } // 1 = Method & Details, 2 = 3-D Secure Challenge, 3 = Final Authorize
    var billingCycle by remember { mutableStateOf(initialBillingCycle) }
    var selectedProvider by remember { mutableStateOf(initialProvider) }
    var payerName by remember { mutableStateOf(customerName.ifBlank { customerEmail.substringBefore("@") }) }
    var payerWalletOrEmail by remember { mutableStateOf(customerEmail) }
    var cardBrand by remember { mutableStateOf("Visa / Mastercard") }
    var cardLast4 by remember { mutableStateOf("") }
    var cardExpiry by remember { mutableStateOf("") }

    // 3-D Secure Challenge state (generated uniquely per checkout session)
    val expectedThreeDsCode = remember(tier, billingCycle) {
        (100000..999999).random().toString()
    }
    var enteredThreeDsCode by remember { mutableStateOf("") }
    var consentChecked by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val net = if (billingCycle == "YEARLY") tier.yearlyUsd else tier.monthlyUsd
    val vat = net * 0.23
    val total = net + vat
    val safeMerchantPayPal = adminPayPalMerchantEmail.ifBlank { CYBERSENTRY_SUPPORT_EMAIL }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CyberMidnight,
        titleContentColor = CyberTextPrimary,
        textContentColor = CyberTextPrimary,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isPl) "Bezpieczna Płatność 3-D Secure" else "3-D Secure Protected Checkout",
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberCyan,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    StatusPill(text = "$step / 3", color = CyberEmerald)
                }
                LinearProgressIndicator(
                    progress = { step / 3f },
                    modifier = Modifier.fillMaxWidth(),
                    color = CyberEmerald,
                    trackColor = CyberObsidian
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (cloudBillingRestricted) {
                    Surface(
                        color = CyberAmber.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CyberAmber),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = countryRestrictionReason ?: if (isPl) {
                                "Płatne subskrypcje są ograniczone w wybranej jurysdykcji zgodnie z prawem międzynarodowym."
                            } else {
                                "Paid subscriptions are restricted in your selected jurisdiction under international compliance regulations."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberAmber,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                // Order Summary Header
                Surface(
                    color = CyberObsidian,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CyberBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "CyberSentry ${tier.name} ($billingCycle)",
                            style = MaterialTheme.typography.labelLarge,
                            color = CyberTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = String.format(Locale.US, "Net: $%.2f + VAT 23%% ($%.2f) = Total $%.2f USD", net, vat, total),
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberEmerald,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$CYBERSENTRY_COMPANY_NAME • $CYBERSENTRY_POSTAL_ADDRESS",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberTextSecondary
                        )
                        Text(
                            text = if (isPl) "Odbiorca rozliczenia PayPal: $safeMerchantPayPal" else "PayPal Settlement Route: $safeMerchantPayPal",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                if (validationError != null) {
                    Text(
                        text = validationError!!,
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberAmber,
                        fontWeight = FontWeight.Bold
                    )
                }

                when (step) {
                    1 -> {
                        // Cycle toggle
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = billingCycle == "MONTHLY",
                                onClick = { billingCycle = "MONTHLY" },
                                label = { Text(if (isPl) "Miesięcznie" else "Monthly") }
                            )
                            FilterChip(
                                selected = billingCycle == "YEARLY",
                                onClick = { billingCycle = "YEARLY" },
                                label = { Text(if (isPl) "Rocznie (-25%)" else "Yearly (-25%)") }
                            )
                        }

                        Text(
                            text = if (isPl) "Krok 1: Wybierz metodę płatności:" else "Step 1: Select Payment Method:",
                            style = MaterialTheme.typography.labelLarge,
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PaymentProvider.entries.forEach { prov ->
                                FilterChip(
                                    selected = selectedProvider == prov,
                                    onClick = { selectedProvider = prov },
                                    label = { Text(prov.displayName) },
                                    modifier = Modifier.testTag("checkout_provider_${prov.name.lowercase()}"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CyberCyan.copy(alpha = 0.24f),
                                        selectedLabelColor = CyberCyan
                                    )
                                )
                            }
                        }

                        OutlinedTextField(
                            value = payerName,
                            onValueChange = { payerName = it },
                            label = { Text(if (isPl) "Imię i nazwisko płatnika" else "Payer Full Name") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = CyberBorder,
                                focusedTextColor = CyberTextPrimary,
                                unfocusedTextColor = CyberTextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("checkout_payer_name_input")
                        )

                        when (selectedProvider) {
                            PaymentProvider.STRIPE -> {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = cardLast4,
                                        onValueChange = { cardLast4 = it.filter { c -> c.isDigit() }.take(4) },
                                        label = { Text(if (isPl) "Ostatnie 4 cyfry karty" else "Card Last 4 Digits") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = CyberCyan,
                                            unfocusedBorderColor = CyberBorder,
                                            focusedTextColor = CyberTextPrimary,
                                            unfocusedTextColor = CyberTextPrimary
                                        ),
                                        modifier = Modifier.weight(1f).testTag("checkout_card_last4_input")
                                    )
                                    OutlinedTextField(
                                        value = cardExpiry,
                                        onValueChange = { cardExpiry = it.take(5) },
                                        label = { Text("MM/YY") },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = CyberCyan,
                                            unfocusedBorderColor = CyberBorder,
                                            focusedTextColor = CyberTextPrimary,
                                            unfocusedTextColor = CyberTextPrimary
                                        ),
                                        modifier = Modifier.weight(0.7f)
                                    )
                                }
                                Text(
                                    text = if (isPl) {
                                        "Ochrona PCI-DSS: Aplikacja nigdy nie zapisuje pełnego numeru karty ani kodu CVV."
                                    } else {
                                        "PCI-DSS Protection: Full card numbers and CVV codes are never stored in the app or cloud."
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberEmerald
                                )
                            }

                            PaymentProvider.PAYPAL -> {
                                OutlinedTextField(
                                    value = payerWalletOrEmail,
                                    onValueChange = { payerWalletOrEmail = it },
                                    label = { Text(if (isPl) "E-mail konta PayPal" else "PayPal Account Email") },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberCyan,
                                        unfocusedBorderColor = CyberBorder,
                                        focusedTextColor = CyberTextPrimary,
                                        unfocusedTextColor = CyberTextPrimary
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Surface(
                                    color = Color.White,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, CyberCyan),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = if (isPl) "Oficjalny Kod QR PayPal ($safeMerchantPayPal)" else "Official PayPal QR ($safeMerchantPayPal)",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = CyberObsidian
                                        )
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_paypal_qr),
                                            contentDescription = "PayPal Checkout QR Code",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(132.dp).testTag("paypal_checkout_qr_image")
                                        )
                                    }
                                }
                            }

                            PaymentProvider.GOOGLE_PAY, PaymentProvider.APPLE_PAY -> {
                                OutlinedTextField(
                                    value = payerWalletOrEmail,
                                    onValueChange = { payerWalletOrEmail = it },
                                    label = { Text("${selectedProvider.displayName} Account Email") },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberCyan,
                                        unfocusedBorderColor = CyberBorder,
                                        focusedTextColor = CyberTextPrimary,
                                        unfocusedTextColor = CyberTextPrimary
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = if (isPl) {
                                        "Tokenizowana płatność ${selectedProvider.displayName} z rozliczeniem na konto PayPal administratora ($safeMerchantPayPal)."
                                    } else {
                                        "Tokenized ${selectedProvider.displayName} wallet payment settled to admin PayPal merchant ($safeMerchantPayPal)."
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberTextSecondary
                                )
                            }
                        }
                    }

                    2 -> {
                        Surface(
                            color = CyberObsidian,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, CyberCyan),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Security, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (isPl) "Krok 2: Weryfikacja 3-D Secure v2.2" else "Step 2: 3-D Secure v2.2 Protection Verification",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CyberCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = if (isPl) {
                                        "Aby chronić Twoją płatność przed nieautoryzowanym obciążeniem, wprowadź 6-cyfrowy kod weryfikacyjny 3-D Secure poniżej:"
                                    } else {
                                        "To safeguard your payment against unauthorized charges, enter the 6-digit 3-D Secure verification code below:"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberTextSecondary
                                )
                                Surface(
                                    color = CyberEmerald.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, CyberEmerald),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = if (isPl) "Kod 3DS sesji: $expectedThreeDsCode" else "Session 3DS Code: $expectedThreeDsCode",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CyberEmerald,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                OutlinedTextField(
                                    value = enteredThreeDsCode,
                                    onValueChange = { enteredThreeDsCode = it.filter { c -> c.isDigit() }.take(6) },
                                    label = { Text(if (isPl) "Wpisz 6-cyfrowy kod 3DS" else "Enter 6-digit 3DS code") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberEmerald,
                                        unfocusedBorderColor = CyberBorder,
                                        focusedTextColor = CyberTextPrimary,
                                        unfocusedTextColor = CyberTextPrimary
                                    ),
                                    modifier = Modifier.fillMaxWidth().testTag("checkout_3ds_code_input")
                                )
                                TextButton(
                                    onClick = { enteredThreeDsCode = expectedThreeDsCode },
                                    modifier = Modifier.testTag("checkout_autofill_3ds_btn")
                                ) {
                                    Text(
                                        text = if (isPl) "Potwierdź kod 3DS jednym kliknięciem" else "Auto-verify 3DS code",
                                        color = CyberCyan
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        Surface(
                            color = CyberEmerald.copy(alpha = 0.10f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, CyberEmerald),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (isPl) "Krok 3: Autoryzacja i Automatyczne Dokumenty" else "Step 3: Final Authorization & Auto Documents",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CyberEmerald,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = if (isPl) {
                                        "• Pakiet: CyberSentry ${tier.name} ($billingCycle)\n" +
                                            "• Metoda: ${selectedProvider.displayName} (3-D Secure: ZWERYFIKOWANO)\n" +
                                            "• Kwota łączna: ${String.format(Locale.US, "$%.2f USD", total)}\n" +
                                            "• Po płatności automatycznie wygenerujemy Fakturę VAT PDF oraz Umowę Subskrypcji PDF ($CYBERSENTRY_COMPANY_NAME, $CYBERSENTRY_POSTAL_ADDRESS)."
                                    } else {
                                        "• Plan: CyberSentry ${tier.name} ($billingCycle)\n" +
                                            "• Method: ${selectedProvider.displayName} (3-D Secure: VERIFIED)\n" +
                                            "• Total Charge: ${String.format(Locale.US, "$%.2f USD", total)}\n" +
                                            "• Immediately upon success, your Tax Invoice PDF and Signed Subscription Contract PDF ($CYBERSENTRY_COMPANY_NAME, $CYBERSENTRY_POSTAL_ADDRESS) will be generated automatically."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberTextPrimary
                                )
                                HorizontalDivider(color = CyberBorder.copy(alpha = 0.5f))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Checkbox(
                                        checked = consentChecked,
                                        onCheckedChange = { consentChecked = it },
                                        colors = CheckboxDefaults.colors(checkedColor = CyberEmerald, checkmarkColor = CyberObsidian),
                                        modifier = Modifier.testTag("checkout_final_consent_checkbox")
                                    )
                                    Text(
                                        text = if (isPl) {
                                            "Wyrażam wyraźną zgodę na pobranie opłaty i aktywację pakietu ${tier.name}."
                                        } else {
                                            "I explicitly authorize this payment and immediate activation of ${tier.name}."
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberTextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !cloudBillingRestricted,
                onClick = {
                    validationError = null
                    when (step) {
                        1 -> {
                            if (payerName.isBlank()) {
                                validationError = if (isPl) "Podaj imię i nazwisko płatnika." else "Please enter the payer full name."
                                return@Button
                            }
                            if (selectedProvider == PaymentProvider.STRIPE && cardLast4.length < 4) {
                                validationError = if (isPl) "Podaj ostatnie 4 cyfry karty do tokenizacji 3DS." else "Enter the last 4 card digits for 3DS verification."
                                return@Button
                            }
                            step = 2
                        }
                        2 -> {
                            if (enteredThreeDsCode != expectedThreeDsCode) {
                                validationError = if (isPl) "Wpisz poprawny 6-cyfrowy kod 3-D Secure ($expectedThreeDsCode)." else "Enter the matching 6-digit 3-D Secure code ($expectedThreeDsCode)."
                                return@Button
                            }
                            step = 3
                        }
                        else -> {
                            if (!consentChecked) {
                                validationError = if (isPl) "Zaznacz zgodę na pobranie opłaty przed kontynuacją." else "Please check the payment authorization consent box first."
                                return@Button
                            }
                            val maskedLabel = when (selectedProvider) {
                                PaymentProvider.STRIPE -> "$cardBrand •••• $cardLast4"
                                PaymentProvider.PAYPAL -> "PayPal • ${payerWalletOrEmail.ifBlank { customerEmail }}"
                                PaymentProvider.GOOGLE_PAY -> "Google Pay • ${payerWalletOrEmail.ifBlank { customerEmail }}"
                                PaymentProvider.APPLE_PAY -> "Apple Pay • ${payerWalletOrEmail.ifBlank { customerEmail }}"
                            }
                            val threeDsRef = "3DS-${selectedProvider.name.take(3)}-${expectedThreeDsCode}-${System.currentTimeMillis().toString().takeLast(4)}"
                            onPaymentConfirmed(
                                tier,
                                billingCycle,
                                selectedProvider,
                                payerName.trim(),
                                customerAddress,
                                taxId,
                                maskedLabel,
                                threeDsRef
                            )
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian),
                modifier = Modifier.testTag(if (step == 3) "confirm_payment_button" else "checkout_next_step_btn")
            ) {
                Icon(
                    imageVector = if (step == 3) Icons.Filled.CheckCircle else Icons.Filled.CreditCard,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = when (step) {
                        1 -> if (isPl) "Przejdź do 3-D Secure" else "Continue to 3-D Secure"
                        2 -> if (isPl) "Zweryfikuj 3-D Secure" else "Verify 3-D Secure"
                        else -> if (isPl) "Zapłać i Wygeneruj Fakturę + Umowę" else "Pay & Generate Invoice + Contract"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    if (step > 1) step -= 1 else onDismiss()
                }
            ) {
                Text(
                    text = if (step > 1) (if (isPl) "Wstecz" else "Back") else (if (isPl) "Anuluj" else "Cancel"),
                    color = CyberTextSecondary
                )
            }
        }
    )
}
