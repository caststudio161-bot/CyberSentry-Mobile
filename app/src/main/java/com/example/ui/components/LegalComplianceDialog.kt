package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.security.LegalDocumentPdfGenerator
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import kotlinx.coroutines.launch

@Composable
fun LegalComplianceDialog(
    initialTabIsTerms: Boolean = false,
    accountEmail: String = "",
    membershipKey: String = "",
    onDocumentExportedToInbox: ((title: String, fileName: String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val scope = rememberCoroutineScope()
    val generator = remember(context) { LegalDocumentPdfGenerator(context) }
    val docs = remember { generator.getAllDocuments() }
    var selectedIdx by remember { mutableIntStateOf(if (initialTabIsTerms) 4 else 0) }
    var exporting by remember { mutableStateOf(false) }
    var exportNote by remember { mutableStateOf<String?>(null) }

    val currentDoc = docs[selectedIdx.coerceIn(docs.indices)]
    val docTitle = if (isPl) currentDoc.titlePl else currentDoc.titleEn
    val docSubtitle = if (isPl) currentDoc.subtitlePl else currentDoc.subtitleEn
    val docBody = if (isPl) currentDoc.bodyPl else currentDoc.bodyEn

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CyberMidnight,
        shape = RoundedCornerShape(20.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Filled.Policy,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isPl) "Dokumenty Prawne i Broszura PDF" else "Legal, Compliance & Manual PDFs",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = CyberTextPrimary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = CyberTextSecondary)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    docs.forEachIndexed { index, doc ->
                        FilterChip(
                            selected = selectedIdx == index,
                            onClick = {
                                selectedIdx = index
                                exportNote = null
                            },
                            label = {
                                Text(
                                    text = (if (isPl) doc.titlePl else doc.titleEn).take(22),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberCyan,
                                selectedLabelColor = CyberObsidian,
                                containerColor = CyberObsidian,
                                labelColor = CyberTextPrimary
                            )
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .background(CyberObsidian, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = docTitle,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = CyberCyan
                            )
                            Text(
                                text = docSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberEmerald
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Image(
                            painter = painterResource(id = R.drawable.ic_cybersentry_seal),
                            contentDescription = "Original Seal",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(44.dp)
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = docBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )
                }

                if (exportNote != null) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = CyberEmerald.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, CyberEmerald)
                    ) {
                        Text(
                            text = exportNote!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberEmerald,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (!exporting) {
                            scope.launch {
                                exporting = true
                                val res = generator.generateLegalDocumentPdf(
                                    docTemplate = currentDoc,
                                    isPl = isPl,
                                    accountEmail = accountEmail,
                                    membershipKey = membershipKey
                                )
                                exporting = false
                                res.onSuccess { uri ->
                                    exportNote = if (isPl) {
                                        "Wygenerowano oryginalny PDF z paskiem holograficznym i pieczęcią!"
                                    } else {
                                        "Generated original PDF with anti-copy holographic strip & seal!"
                                    }
                                    onDocumentExportedToInbox?.invoke(docTitle, "CyberSentry_${currentDoc.id}.pdf")
                                    runCatching {
                                        context.startActivity(
                                            Intent.createChooser(
                                                generator.buildSharePdfIntent(uri, docTitle, accountEmail),
                                                docTitle
                                            )
                                        )
                                    }
                                }.onFailure { err ->
                                    exportNote = err.localizedMessage ?: "PDF Error"
                                }
                            }
                        }
                    },
                    enabled = !exporting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("export_legal_pdf_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian)
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (exporting) {
                            if (isPl) "Generowanie PDF..." else "Generating PDF..."
                        } else {
                            if (isPl) "Pobierz / Udostępnij Oryginalny PDF (Hologram)" else "Download / Share Holographic PDF"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            OutlinedButton(
                onClick = onDismiss,
                border = BorderStroke(1.dp, CyberBorder)
            ) {
                Text(if (isPl) "Zamknij" else "Close", color = CyberCyan, fontWeight = FontWeight.Bold)
            }
        }
    )
}
