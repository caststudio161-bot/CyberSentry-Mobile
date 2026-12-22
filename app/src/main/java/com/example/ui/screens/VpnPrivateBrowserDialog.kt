package com.example.ui.screens

import android.annotation.SuppressLint
import android.os.Build
import android.webkit.CookieManager
import android.webkit.GeolocationPermissions
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VpnLock
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.service.CyberSentryVpnService
import com.example.ui.components.StatusPill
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
import java.io.ByteArrayInputStream

/**
 * Built-in hardened CyberSentry Shield Private Browser:
 * - Blocks trackers, ad networks, crypto-miners, and parental-restricted domains live.
 * - Enforces HTTPS, strips third-party cookies, blocks WebView geolocation leakage,
 *   sends DNT / Sec-GPC headers, and masks browser fingerprint.
 * - Wipes session cache/cookies/storage on 1 tap or dialog dismissal.
 */
@OptIn(ExperimentalLayoutApi::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun CyberSentryPrivateBrowserDialog(
    initialUrl: String = "https://duckduckgo.com",
    vpnConnected: Boolean,
    exitNodeLabel: String,
    maskedExitIp: String,
    dnsResolver: String,
    onDismiss: () -> Unit
) {
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    var urlInput by remember { mutableStateOf(initialUrl) }
    var currentUrl by remember { mutableStateOf(initialUrl) }
    var pageProgress by remember { mutableIntStateOf(0) }
    var blockedInSession by remember { mutableIntStateOf(0) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    fun normalizeAndLoad(raw: String) {
        val trimmed = raw.trim()
        val target = when {
            trimmed.isBlank() -> "https://duckduckgo.com"
            trimmed.startsWith("https://", true) -> trimmed
            trimmed.startsWith("http://", true) -> "https://" + trimmed.removePrefix("http://").removePrefix("HTTP://")
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> "https://duckduckgo.com/?q=${java.net.URLEncoder.encode(trimmed, "UTF-8")}"
        }
        urlInput = target
        currentUrl = target
        val headers = mapOf(
            "DNT" to "1",
            "Sec-GPC" to "1",
            "X-CyberSentry-Shield" to if (vpnConnected) "DNS-Encrypted" else "Local-Guard"
        )
        webViewRef?.loadUrl(target, headers)
    }

    fun wipeEphemeralSession() {
        webViewRef?.apply {
            clearCache(true)
            clearHistory()
            clearFormData()
        }
        runCatching {
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
            WebStorage.getInstance().deleteAllData()
        }
        blockedInSession = 0
    }

    DisposableEffect(Unit) {
        onDispose {
            wipeEphemeralSession()
            webViewRef?.destroy()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = CyberObsidian,
            modifier = Modifier
                .fillMaxSize()
                .testTag("vpn_private_browser_dialog")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Shield Status Header
                Surface(
                    color = CyberMidnight,
                    border = BorderStroke(1.dp, if (vpnConnected) CyberEmerald.copy(alpha = 0.55f) else CyberBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VpnLock,
                                    contentDescription = null,
                                    tint = if (vpnConnected) CyberEmerald else CyberCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = if (isPl) "Bezpieczna Przeglądarka CyberSentry" else "CyberSentry Shield Browser",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CyberTextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (vpnConnected) {
                                            "$exitNodeLabel • IP: $maskedExitIp • DNS: $dnsResolver"
                                        } else {
                                            if (isPl) "Tarcza Trackerów aktywna • Połącz VPN dla szyfrowanego DNS" else "Tracker Shield active • Connect VPN for Encrypted DNS"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (vpnConnected) CyberEmerald else CyberAmber,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            StatusPill(
                                text = if (isPl) "Zablok.: $blockedInSession" else "Blocked: $blockedInSession",
                                color = CyberCyan
                            )
                            IconButton(
                                onClick = {
                                    wipeEphemeralSession()
                                    normalizeAndLoad("https://duckduckgo.com")
                                },
                                modifier = Modifier.testTag("private_browser_wipe_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteSweep,
                                    contentDescription = if (isPl) "Wyczyść sesję" else "Wipe Session",
                                    tint = CyberAmber
                                )
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("private_browser_close_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = if (isPl) "Zamknij" else "Close",
                                    tint = CyberCrimson
                                )
                            }
                        }

                        // Address Bar + Navigation Controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = { if (webViewRef?.canGoBack() == true) webViewRef?.goBack() },
                                modifier = Modifier.testTag("private_browser_back_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CyberCyan)
                            }
                            IconButton(
                                onClick = { if (webViewRef?.canGoForward() == true) webViewRef?.goForward() },
                                modifier = Modifier.testTag("private_browser_forward_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Forward", tint = CyberCyan)
                            }
                            OutlinedTextField(
                                value = urlInput,
                                onValueChange = { urlInput = it },
                                singleLine = true,
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (currentUrl.startsWith("https://")) Icons.Filled.Lock else Icons.Filled.Public,
                                        contentDescription = null,
                                        tint = if (currentUrl.startsWith("https://")) CyberEmerald else CyberAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                placeholder = { Text(if (isPl) "Wpisz adres lub wyszukaj..." else "Enter URL or search...") },
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                                keyboardActions = KeyboardActions(onGo = { normalizeAndLoad(urlInput) }),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyberCyan,
                                    unfocusedBorderColor = CyberBorder,
                                    focusedTextColor = CyberTextPrimary,
                                    unfocusedTextColor = CyberTextPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("private_browser_url_input")
                            )
                            IconButton(
                                onClick = { webViewRef?.reload() },
                                modifier = Modifier.testTag("private_browser_reload_btn")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = "Reload", tint = CyberCyan)
                            }
                        }

                        // Quick Privacy Shortcuts
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val quickLinks = listOf(
                                "DuckDuckGo" to "https://duckduckgo.com",
                                (if (isPl) "Sprawdź IP" else "Check IP") to "https://ifconfig.me",
                                (if (isPl) "Test DNS" else "DNS Leak Test") to "https://dnsleaktest.com",
                                "Wikipedia" to "https://en.wikipedia.org"
                            )
                            quickLinks.forEach { (label, link) ->
                                AssistChip(
                                    onClick = { normalizeAndLoad(link) },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Shield, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(14.dp))
                                    },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = CyberObsidian,
                                        labelColor = CyberTextPrimary
                                    )
                                )
                            }
                        }
                    }
                }

                if (pageProgress in 1..99) {
                    LinearProgressIndicator(
                        progress = { pageProgress / 100f },
                        color = CyberCyan,
                        trackColor = CyberMidnight,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Hardened WebView Canvas
                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(CyberObsidian)
                        .testTag("private_browser_webview"),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            webViewRef = this
                            CookieManager.getInstance().setAcceptCookie(true)
                            CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)
                            settings.apply {
                                javaScriptEnabled = false
                                domStorageEnabled = true
                                allowFileAccess = false
                                allowContentAccess = false
                                setGeolocationEnabled(false)
                                databaseEnabled = false
                                cacheMode = WebSettings.LOAD_NO_CACHE
                                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                userAgentString = "Mozilla/5.0 (Linux; Android 15; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    safeBrowsingEnabled = true
                                }
                            }
                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    pageProgress = newProgress
                                }

                                override fun onGeolocationPermissionsShowPrompt(
                                    origin: String?,
                                    callback: GeolocationPermissions.Callback?
                                ) {
                                    // Always deny geolocation leakage in Shield Private Browser
                                    callback?.invoke(origin, false, false)
                                }
                            }
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val scheme = request?.url?.scheme?.lowercase().orEmpty()
                                    if (scheme != "https") {
                                        // Block cleartext HTTP, file://, content://, and javascript: navigation
                                        return true
                                    }
                                    val host = request?.url?.host.orEmpty()
                                    return CyberSentryVpnService.isBlockedHost(host)
                                }

                                override fun shouldInterceptRequest(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): WebResourceResponse? {
                                    val host = request?.url?.host.orEmpty()
                                    if (CyberSentryVpnService.isBlockedHost(host)) {
                                        blockedInSession++
                                        return WebResourceResponse(
                                            "text/plain",
                                            "UTF-8",
                                            ByteArrayInputStream(ByteArray(0))
                                        )
                                    }
                                    return super.shouldInterceptRequest(view, request)
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    if (!url.isNullOrBlank()) {
                                        currentUrl = url
                                        urlInput = url
                                    }
                                }
                            }
                            normalizeAndLoad(initialUrl)
                        }
                    }
                )
            }
        }
    }
}
