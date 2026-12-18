package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Phishing
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.*
import java.util.regex.Pattern

data class PhishingScanReport(
    val query: String,
    val isThreat: Boolean,
    val riskScore: Int,
    val extractedUrls: List<String>,
    val heuristicFlags: List<String>,
    val recommendation: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhishingScannerScreen(
    isDesktopLayout: Boolean
) {
    val strings = LocalStrings.current
    val clipboardManager = LocalClipboardManager.current
    var inputText by remember { mutableStateOf("") }
    var lastReport by remember { mutableStateOf<PhishingScanReport?>(null) }
    var scanning by remember { mutableStateOf(false) }

    val analyzeInput = { text: String ->
        if (text.isNotBlank()) {
            scanning = true
            // Heuristic & Regex analysis
            val urlPattern = Pattern.compile("https?://[\\w\\d:#@%/;$()~_?\\+-=\\\\.&]+|www\\.[\\w\\d:#@%/;$()~_?\\+-=\\\\.&]+")
            val matcher = urlPattern.matcher(text)
            val urls = mutableListOf<String>()
            while (matcher.find()) {
                urls.add(matcher.group())
            }
            if (urls.isEmpty() && (text.contains("http") || text.contains("www") || text.contains(".xyz") || text.contains(".top") || text.contains(".com"))) {
                urls.add("https://$text")
            }

            val flags = mutableListOf<String>()
            var risk = 10

            val lower = text.lowercase()
            val suspiciousKeywords = listOf("verify", "locked", "suspended", "urgent", "bank", "wallet", "login", "update", "airdrop", "crypto", "win", "prize")
            val matchesKeywords = suspiciousKeywords.count { lower.contains(it) }
            if (matchesKeywords > 0) {
                risk += matchesKeywords * 20
                flags.add("Social Engineering keywords detected ($matchesKeywords matching scam terms)")
            }

            val suspiciousTlds = listOf(".xyz", ".top", ".tk", ".cc", ".ru", ".cn", ".buzz", ".surf")
            val hasRiskyTld = suspiciousTlds.any { lower.contains(it) }
            if (hasRiskyTld) {
                risk += 40
                flags.add("Suspicious top-level domain (TLD) commonly used in phishing campaigns")
            }

            val isIpHost = lower.matches(Regex(".*\\b\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\b.*"))
            if (isIpHost) {
                risk += 50
                flags.add("Direct IP address used instead of reputable domain hostname")
            }

            val shorteners = listOf("bit.ly", "tinyurl.com", "t.co", "goo.gl", "shorturl.at")
            val isShortener = shorteners.any { lower.contains(it) }
            if (isShortener) {
                risk += 25
                flags.add("URL shortener obscures final destination website")
            }

            if (urls.isNotEmpty() && !urls.any { it.startsWith("https://") }) {
                risk += 15
                flags.add("Insecure HTTP protocol (unencrypted connection)")
            }

            risk = risk.coerceIn(0, 100)
            val isThreat = risk >= 40 || flags.isNotEmpty()

            val rec = if (isThreat) {
                "DO NOT click links, reply, or enter credentials. This message matches known SMS/URL phishing signatures."
            } else {
                "No active phishing signatures detected. Ensure website certificate is valid before entering credentials."
            }

            lastReport = PhishingScanReport(
                query = text,
                isThreat = isThreat,
                riskScore = risk,
                extractedUrls = urls,
                heuristicFlags = flags.ifEmpty { listOf("Domain structure verified clean") },
                recommendation = rec
            )
            scanning = false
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
                border = BorderStroke(1.dp, CyberBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Phishing,
                            contentDescription = null,
                            tint = CyberCrimson,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = strings.phishingScannerHeader,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CyberTextPrimary
                            )
                            Text(
                                text = "Regex pattern matching & heuristic SMS/URL scam detection",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberCyan
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        label = { Text("Paste SMS text message or URL link here...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("phishing_input_field"),
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CyberBorder,
                            focusedLabelColor = CyberCyan,
                            unfocusedLabelColor = CyberTextSecondary
                        )
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { analyzeInput(inputText) },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("scan_phishing_btn")
                        ) {
                            Icon(Icons.Filled.Security, contentDescription = null, tint = CyberObsidian, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Scan Phishing", color = CyberObsidian, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                clipboardManager.getText()?.text?.let {
                                    inputText = it
                                    analyzeInput(it)
                                }
                            },
                            modifier = Modifier.testTag("paste_sms_btn")
                        ) {
                            Icon(Icons.Filled.ContentPaste, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Paste SMS", color = CyberTextPrimary)
                        }
                    }
                }
            }
        }

        lastReport?.let { report ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberMidnight),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (report.isThreat) CyberCrimson else CyberEmerald)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (report.isThreat) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = if (report.isThreat) CyberCrimson else CyberEmerald,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (report.isThreat) "PHISHING / SCAM DETECTED" else "LINK VERIFIED SAFE",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (report.isThreat) CyberCrimson else CyberEmerald
                                    )
                                    Text(
                                        text = "Risk Score: ${report.riskScore}/100",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyberTextSecondary
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        if (report.extractedUrls.isNotEmpty()) {
                            Text(text = "Extracted URLs:", style = MaterialTheme.typography.labelMedium, color = CyberCyan)
                            report.extractedUrls.forEach { url ->
                                Text(text = "• $url", style = MaterialTheme.typography.bodySmall, color = CyberTextPrimary)
                            }
                            Spacer(Modifier.height(8.dp))
                        }

                        Text(text = "Heuristic & Regex Flags:", style = MaterialTheme.typography.labelMedium, color = CyberCyan)
                        report.heuristicFlags.forEach { flag ->
                            Text(text = "• $flag", style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
                        }

                        Spacer(Modifier.height(12.dp))

                        Surface(
                            color = CyberObsidian,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, CyberBorder)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(text = "SOC Recommendation:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = CyberCyan)
                                Spacer(Modifier.height(4.dp))
                                Text(text = report.recommendation, style = MaterialTheme.typography.bodySmall, color = CyberTextPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}
