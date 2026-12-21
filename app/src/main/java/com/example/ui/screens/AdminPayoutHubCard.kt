package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AdminPayoutConfig
import com.example.ui.components.CyberCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberViolet
import java.util.Locale

/**
 * Admin-only Payout & Merchant Settlement Hub (visible strictly to authenticated Google Admin: skolawa8@gmail.com).
 * Manages PayPal payout routing for all user subscriptions, Google Pay merchant sync, and masked bank/card settlement details.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminPayoutHubCard(
    adminEmail: String,
    payoutConfig: AdminPayoutConfig,
    collectedTotalUsd: Double,
    onSaveAdminPayoutConfig: (
        paypalEmail: String,
        paypalSynced: Boolean,
        googlePayMerchantId: String,
        googlePaySynced: Boolean,
        bankAccountHolder: String,
        bankName: String,
        bankAccountMasked: String,
        payoutCardLabel: String,
        autoRouteToPayPal: Boolean
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val isPl = LocalAppLanguage.current == AppLanguage.PL

    var paypalEmail by remember(payoutConfig.paypalPayoutEmail) { mutableStateOf(payoutConfig.paypalPayoutEmail) }
    var paypalSynced by remember(payoutConfig.paypalSynced) { mutableStateOf(payoutConfig.paypalSynced) }
    var googlePayId by remember(payoutConfig.googlePayMerchantId) { mutableStateOf(payoutConfig.googlePayMerchantId) }
    var googlePaySynced by remember(payoutConfig.googlePaySynced) { mutableStateOf(payoutConfig.googlePaySynced) }
    var bankHolder by remember(payoutConfig.bankAccountHolder) { mutableStateOf(payoutConfig.bankAccountHolder) }
    var bankName by remember(payoutConfig.bankName) { mutableStateOf(payoutConfig.bankName) }
    var bankAccountMasked by remember(payoutConfig.bankAccountMasked) { mutableStateOf(payoutConfig.bankAccountMasked) }
    var payoutCardLabel by remember(payoutConfig.payoutCardLabel) { mutableStateOf(payoutConfig.payoutCardLabel) }
    var autoRouteToPayPal by remember(payoutConfig.autoRouteAllSubscriptionsToPayPal) {
        mutableStateOf(payoutConfig.autoRouteAllSubscriptionsToPayPal)
    }

    CyberCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_payout_hub_card"),
        borderColor = CyberViolet
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = CyberViolet, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isPl) "Panel Odbioru Płatności Administratora" else "Admin Revenue Payout & Settlement Hub",
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberTextPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Google Admin: $adminEmail",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
                StatusPill(text = "ADMIN", color = CyberViolet)
            }

            Surface(
                color = CyberObsidian,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, CyberEmerald.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isPl) "Zarejestrowane wpływy subskrypcji" else "Recorded Subscription Settlements",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberTextSecondary
                        )
                        Text(
                            text = String.format(Locale.US, "$%.2f USD", collectedTotalUsd),
                            style = MaterialTheme.typography.titleLarge,
                            color = CyberEmerald,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    StatusPill(
                        text = if (autoRouteToPayPal) "PayPal ROUTE ON" else "MANUAL ROUTE",
                        color = if (autoRouteToPayPal) CyberEmerald else CyberAmber
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isPl) "Kieruj wszystkie przelewy subskrypcji na PayPal Administratora" else "Route all subscription transfers to Admin PayPal",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = autoRouteToPayPal,
                    onCheckedChange = { autoRouteToPayPal = it },
                    modifier = Modifier.testTag("admin_payout_paypal_route_switch"),
                    colors = SwitchDefaults.colors(checkedThumbColor = CyberObsidian, checkedTrackColor = CyberEmerald)
                )
            }

            // 1. PayPal Payout & Sync
            OutlinedTextField(
                value = paypalEmail,
                onValueChange = { paypalEmail = it },
                label = { Text(if (isPl) "Konto PayPal do odbioru przelewów" else "Admin PayPal Payout Email") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = CyberBorder,
                    focusedTextColor = CyberTextPrimary,
                    unfocusedTextColor = CyberTextPrimary
                ),
                modifier = Modifier.fillMaxWidth().testTag("admin_paypal_email_input")
            )

            // 2. Google Pay Merchant ID & Sync
            OutlinedTextField(
                value = googlePayId,
                onValueChange = { googlePayId = it },
                label = { Text(if (isPl) "Konto / Merchant ID Google Pay" else "Google Pay Merchant / Payout Account") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = CyberBorder,
                    focusedTextColor = CyberTextPrimary,
                    unfocusedTextColor = CyberTextPrimary
                ),
                modifier = Modifier.fillMaxWidth().testTag("admin_gpay_merchant_input")
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = { paypalSynced = !paypalSynced },
                    border = BorderStroke(1.dp, if (paypalSynced) CyberEmerald else CyberCyan),
                    modifier = Modifier.testTag("admin_sync_paypal_btn")
                ) {
                    Icon(
                        imageVector = if (paypalSynced) Icons.Filled.CheckCircle else Icons.Filled.Sync,
                        contentDescription = null,
                        tint = if (paypalSynced) CyberEmerald else CyberCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (paypalSynced) {
                            if (isPl) "PayPal Zsynchronizowany" else "PayPal Synced"
                        } else {
                            if (isPl) "Synchronizuj PayPal" else "Sync PayPal Account"
                        },
                        color = if (paypalSynced) CyberEmerald else CyberCyan,
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                OutlinedButton(
                    onClick = { googlePaySynced = !googlePaySynced },
                    border = BorderStroke(1.dp, if (googlePaySynced) CyberEmerald else CyberCyan),
                    modifier = Modifier.testTag("admin_sync_gpay_btn")
                ) {
                    Icon(
                        imageVector = if (googlePaySynced) Icons.Filled.CheckCircle else Icons.Filled.Sync,
                        contentDescription = null,
                        tint = if (googlePaySynced) CyberEmerald else CyberCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (googlePaySynced) {
                            if (isPl) "Google Pay Zsynchronizowany" else "Google Pay Synced"
                        } else {
                            if (isPl) "Synchronizuj Google Pay" else "Sync Google Pay Account"
                        },
                        color = if (googlePaySynced) CyberEmerald else CyberCyan,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            HorizontalDivider(color = CyberBorder.copy(alpha = 0.6f))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isPl) "Konto Bankowe i Karta Rozliczeniowa (Maskowane / Bezpieczne)" else "Bank Account & Payout Card Reference (Masked / PCI-Safe)",
                    style = MaterialTheme.typography.labelLarge,
                    color = CyberCyan,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedTextField(
                value = bankHolder,
                onValueChange = { bankHolder = it },
                label = { Text(if (isPl) "Właściciel rachunku bankowego" else "Bank Account Holder Name") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = CyberBorder,
                    focusedTextColor = CyberTextPrimary,
                    unfocusedTextColor = CyberTextPrimary
                ),
                modifier = Modifier.fillMaxWidth().testTag("admin_bank_holder_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text(if (isPl) "Nazwa banku" else "Bank Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = CyberBorder,
                        focusedTextColor = CyberTextPrimary,
                        unfocusedTextColor = CyberTextPrimary
                    ),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = bankAccountMasked,
                    onValueChange = { bankAccountMasked = it.take(36) },
                    label = { Text(if (isPl) "IBAN / Sort Code (końcówka)" else "Masked IBAN / Sort Code") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = CyberBorder,
                        focusedTextColor = CyberTextPrimary,
                        unfocusedTextColor = CyberTextPrimary
                    ),
                    modifier = Modifier.weight(1f).testTag("admin_bank_iban_input")
                )
            }

            OutlinedTextField(
                value = payoutCardLabel,
                onValueChange = { payoutCardLabel = it.take(40) },
                label = { Text(if (isPl) "Etykieta karty wypłat (np. Visa •••• 4242 — bez pełnego numeru/CVV)" else "Payout Card Reference (e.g. Visa •••• 4242 — never full PAN/CVV)") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = CyberBorder,
                    focusedTextColor = CyberTextPrimary,
                    unfocusedTextColor = CyberTextPrimary
                ),
                modifier = Modifier.fillMaxWidth().testTag("admin_payout_card_input")
            )

            Button(
                onClick = {
                    onSaveAdminPayoutConfig(
                        paypalEmail.trim(),
                        paypalSynced,
                        googlePayId.trim(),
                        googlePaySynced,
                        bankHolder.trim(),
                        bankName.trim(),
                        bankAccountMasked.trim(),
                        payoutCardLabel.trim(),
                        autoRouteToPayPal
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_save_payout_config_btn")
            ) {
                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isPl) "Zapisz Konfigurację Wypłat Administratora" else "Save Admin Payout & Sync Settings",
                    fontWeight = FontWeight.Bold
                )
            }
            val ctx = androidx.compose.ui.platform.LocalContext.current
            OutlinedButton(
                onClick = {
                    com.example.security.WebBridgeSyncEngine.openWebRoute(ctx, "/admin")
                },
                border = BorderStroke(1.dp, CyberViolet),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_open_web_panel_btn")
            ) {
                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = CyberViolet, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isPl) "Otwórz Wspólny Panel Admina (Web)" else "Open Unified Web Admin Panel",
                    color = CyberViolet,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
