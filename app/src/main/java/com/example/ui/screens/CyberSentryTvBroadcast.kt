package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.util.Base64
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.TvStudioBroadcastItem
import com.example.data.model.TvStudioItemType
import com.example.data.model.TvStudioMediaFormat
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberViolet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

enum class TvBroadcastCategory(val labelEn: String, val labelPl: String, val channelCode: String) {
    ALL("All Channels 24/7", "Wszystkie 24/7", "CH-01 HD"),
    CYBER_NETWORK("Cyber Security & Network", "Cyberbezpieczeństwo i Sieć", "CH-02 SEC"),
    FIX_HARDWARE("Fix Tools & Hardware", "Naprawa Telefonów i PC", "CH-03 FIX"),
    VPN_PRIVACY("VPN & Zero-Trust", "VPN i Prywatność", "CH-04 VPN"),
    SOC_LIVE("SOC Live & Alerts", "Centrum SOC Na Żywo", "CH-05 SOC")
}

enum class BroadcastSlotKind {
    SCHEDULED_PROGRAM,
    STATION_INTRO,
    COMMERCIAL_AD,
    CUSTOM_STUDIO_VIDEO,
    CANVA_BUMPER_SLIDE
}

data class BroadcastProgram(
    val id: String,
    val airTime: String,
    val nowWatchingTitle: String,
    val subtitleEn: String,
    val subtitlePl: String,
    val category: TvBroadcastCategory,
    val hostDesk: String,
    val streamMirrors: List<String>,
    val slotKind: BroadcastSlotKind = BroadcastSlotKind.SCHEDULED_PROGRAM,
    val isCanvaImageSlide: Boolean = false,
    val slideDurationSeconds: Int = 8,
    val canvaSlideUrl: String = "",
    val isLiveDiscovered: Boolean = false,
    val durationSeconds: Int = 1800,
    val originalLanguageCode: String = "en",
    val subtitleTracks: List<BroadcastSubtitleTrack> = emptyList(),
    val pinnedAirTime: String = ""
) {
    val isNonEnglish: Boolean
        get() = !originalLanguageCode.equals("en", ignoreCase = true)
}

/**
 * Live Multi-Source Internet Broadcast Discovery Engine for CyberSentry TV.
 * Continuously discovers real, per-category cybersecurity, networking, hardware repair,
 * cryptography/VPN, and SOC broadcasts from global open tech archives — complete with real
 * durations, spoken language detection, and native VTT/SRT subtitle tracks.
 * Stream endpoints stay strictly internal and are NEVER exposed in the viewer UI.
 */
internal object BroadcastFeedVault {

    private val seedEncodedMirrors: Map<String, String> = mapOf(
        "ccc_37c3_drm_hd" to "aHR0cHM6Ly9jZG4ubWVkaWEuY2NjLmRlL2NvbmdyZXNzLzIwMjMvaDI2NC1oZC8zN2MzLTEyMTQyLWVuZy1CcmVha2luZ19EUk1faW5fUG9saXNoX3RyYWluc19oZC5tcDQ=",
        "ccc_37c3_drm_mob" to "aHR0cHM6Ly9jZG4ubWVkaWEuY2NjLmRlL2NvbmdyZXNzLzIwMjMvaDI2NC1tb2JpbGUvMzdjMy0xMjE0Mi1lbmctQnJlYWtpbmdfRFJNX2luX1BvbGlzaF90cmFpbnNfbW9iaWxlLm1wNA=="
    )

    private fun decodeInternal(key: String): String {
        val raw = seedEncodedMirrors[key] ?: return ""
        return runCatching { String(Base64.decode(raw, Base64.DEFAULT), Charsets.UTF_8) }.getOrDefault("")
    }

    /**
     * Verified on-topic CyberSentryTV instant-start seed broadcast so playback begins immediately
     * on cold launch while live per-category discovery pulls fresh HD streams (~0.5s).
     */
    val initialSeedLineup: List<BroadcastProgram> = listOf(
        BroadcastProgram(
            id = "seed_ccc_drm_hw",
            airTime = "LIVE",
            nowWatchingTitle = "Breaking DRM & Embedded Firmware Forensics",
            subtitleEn = "Real-world hardware diagnostics, firmware security analysis & embedded defense",
            subtitlePl = "Rzeczywista diagnostyka sprzętu, analiza firmware i bezpieczeństwo systemów wbudowanych",
            category = TvBroadcastCategory.FIX_HARDWARE,
            hostDesk = "CyberSentry TV • Global Security Archive",
            streamMirrors = listOf(
                decodeInternal("ccc_37c3_drm_hd"),
                decodeInternal("ccc_37c3_drm_mob")
            ).filter { it.isNotBlank() },
            slotKind = BroadcastSlotKind.SCHEDULED_PROGRAM,
            isLiveDiscovered = false,
            durationSeconds = 3540,
            originalLanguageCode = "en"
        )
    )

    fun isNetworkOnline(context: Context): Boolean = runCatching {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return@runCatching true
        val active = cm.activeNetwork ?: return@runCatching false
        val caps = cm.getNetworkCapabilities(active) ?: return@runCatching false
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }.getOrDefault(true)

    fun isSafeHttpsMediaUrl(rawUrl: String): Boolean {
        val clean = rawUrl.trim()
        if (!clean.startsWith("https://")) return false
        return runCatching {
            val host = URL(clean).host.lowercase(Locale.US)
            if (host.isBlank()) return@runCatching false
            if (host == "localhost" || host == "127.0.0.1" || host == "::1" || host == "0.0.0.0") return@runCatching false
            if (host.startsWith("10.") || host.startsWith("192.168.") || host.startsWith("169.254.")) return@runCatching false
            if (host.matches(Regex("^172\\.(1[6-9]|2[0-9]|3[0-1])\\..*"))) return@runCatching false
            true
        }.getOrDefault(false)
    }

    private fun isTrustedAutoDiscoveryHost(url: String): Boolean {
        if (!isSafeHttpsMediaUrl(url)) return false
        return runCatching {
            val host = URL(url).host.lowercase(Locale.US)
            host == "media.ccc.de" ||
                host.endsWith(".media.ccc.de") ||
                host == "archive.org" ||
                host.endsWith(".archive.org")
        }.getOrDefault(false)
    }

    /**
     * Live Per-Category Discovery Engine:
     * Fetches dedicated videos for EVERY station category in parallel:
     * - CH-02 CYBER_NETWORK: network security, firewall, DNS, Linux kernel
     * - CH-03 FIX_HARDWARE: smartphone, hardware repair, firmware, chip diagnostics
     * - CH-04 VPN_PRIVACY: cryptography, VPN, Tor, privacy, encryption
     * - CH-05 SOC_LIVE: malware, ransomware, forensics, threat hunting
     * Returns genuinely on-topic HD MP4 streams with real duration, original language, and VTT/SRT subtitles.
     */
    suspend fun discoverLiveCyberSentryBroadcasts(
        rotationOffset: Int = 0
    ): List<BroadcastProgram> = withContext(Dispatchers.IO) {
        coroutineScope {
            val categoryQueryPools: Map<TvBroadcastCategory, List<String>> = mapOf(
                TvBroadcastCategory.CYBER_NETWORK to listOf("network", "firewall", "security", "wifi", "dns"),
                TvBroadcastCategory.FIX_HARDWARE to listOf("hardware", "firmware", "smartphone", "repair", "embedded"),
                TvBroadcastCategory.VPN_PRIVACY to listOf("privacy", "crypto", "vpn", "encryption", "tor"),
                TvBroadcastCategory.SOC_LIVE to listOf("malware", "forensics", "exploit", "phishing", "incident")
            )

            // Always query EVERY thematic category so each channel has dedicated, matching videos!
            val perCategoryCccJobs = categoryQueryPools.entries.flatMap { (cat, terms) ->
                val primaryTerm = terms[rotationOffset % terms.size]
                val secondaryTerm = terms[(rotationOffset + 1) % terms.size]
                listOf(
                    async { fetchCccSearchEvents(primaryTerm, cat, limit = 4, forceCategory = cat) },
                    async { fetchCccSearchEvents(secondaryTerm, cat, limit = 3, forceCategory = cat) }
                )
            }
            val recentJob = async { fetchCccRecentEvents() }

            // Fetch Archive.org videos for two alternating categories per sync cycle
            val allCats = listOf(
                TvBroadcastCategory.CYBER_NETWORK,
                TvBroadcastCategory.FIX_HARDWARE,
                TvBroadcastCategory.VPN_PRIVACY,
                TvBroadcastCategory.SOC_LIVE
            )
            val archiveCatA = allCats[rotationOffset % allCats.size]
            val archiveCatB = allCats[(rotationOffset + 2) % allCats.size]
            val archiveJobA = async { fetchArchiveCategoryVideos(archiveCatA) }
            val archiveJobB = async { fetchArchiveCategoryVideos(archiveCatB) }

            val collected = mutableListOf<BroadcastProgram>()
            perCategoryCccJobs.awaitAll().forEach { collected.addAll(it) }
            collected.addAll(recentJob.await())
            collected.addAll(archiveJobA.await())
            collected.addAll(archiveJobB.await())

            // Deduplicate while ensuring balanced representation across all 4 categories
            val unique = linkedMapOf<String, BroadcastProgram>()
            for (prog in collected) {
                val key = prog.nowWatchingTitle.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "").take(48)
                if (key.length >= 4 && prog.streamMirrors.isNotEmpty() && !unique.containsKey(key)) {
                    unique[key] = prog
                }
            }

            if (unique.isEmpty()) {
                return@coroutineScope initialSeedLineup
            }

            // Interleave categories cleanly so CH-01 ALL rotates smoothly across all 4 thematic desks
            val byCategory = allCats.associateWith { cat ->
                unique.values.filter { it.category == cat }.take(8)
            }
            val balanced = mutableListOf<BroadcastProgram>()
            for (round in 0 until 8) {
                for (cat in allCats) {
                    byCategory[cat]?.getOrNull(round)?.let { balanced.add(it) }
                }
            }
            balanced.ifEmpty { unique.values.toList().take(28) }
        }
    }

    private fun httpGetJson(urlString: String, timeoutMs: Int = 8_500): String? = runCatching {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            instanceFollowRedirects = true
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "CyberSentryTV-LiveDiscovery/3.3 (Android)")
        }
        try {
            if (conn.responseCode !in 200..299) return@runCatching null
            conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }.getOrNull()

    private suspend fun fetchCccRecentEvents(): List<BroadcastProgram> = coroutineScope {
        val raw = httpGetJson("https://api.media.ccc.de/public/events/recent") ?: return@coroutineScope emptyList()
        val root = runCatching { JSONObject(raw) }.getOrNull() ?: return@coroutineScope emptyList()
        val events = root.optJSONArray("events") ?: return@coroutineScope emptyList()

        val candidates = mutableListOf<JSONObject>()
        for (i in 0 until minOf(events.length(), 28)) {
            val ev = events.optJSONObject(i) ?: continue
            val combinedText = buildString {
                append(ev.optString("title")).append(' ')
                append(ev.optString("subtitle")).append(' ')
                append(ev.optString("description"))
            }.lowercase(Locale.US)
            if (isOnTopicCyberTech(combinedText)) {
                candidates.add(ev)
            }
            if (candidates.size >= 8) break
        }

        candidates.map { ev ->
            async {
                parseCccEventToProgram(
                    eventObj = ev,
                    fallbackCategory = classifyCategory(ev.optString("title") + " " + ev.optString("description")),
                    preferFallbackCategory = false
                )
            }
        }.awaitAll().filterNotNull()
    }

    private suspend fun fetchCccSearchEvents(
        query: String,
        category: TvBroadcastCategory,
        limit: Int,
        forceCategory: TvBroadcastCategory? = null
    ): List<BroadcastProgram> = coroutineScope {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val raw = httpGetJson("https://api.media.ccc.de/public/events/search?q=$encoded")
            ?: return@coroutineScope emptyList()
        val root = runCatching { JSONObject(raw) }.getOrNull() ?: return@coroutineScope emptyList()
        val events = root.optJSONArray("events") ?: return@coroutineScope emptyList()

        val slice = mutableListOf<JSONObject>()
        for (i in 0 until minOf(events.length(), limit + 4)) {
            val ev = events.optJSONObject(i) ?: continue
            if (ev.optString("title").isNotBlank()) {
                slice.add(ev)
            }
            if (slice.size >= limit) break
        }

        slice.map { ev ->
            async {
                parseCccEventToProgram(
                    eventObj = ev,
                    fallbackCategory = forceCategory ?: category,
                    preferFallbackCategory = (forceCategory != null)
                )
            }
        }.awaitAll().filterNotNull()
    }

    private fun parseCccEventToProgram(
        eventObj: JSONObject,
        fallbackCategory: TvBroadcastCategory,
        preferFallbackCategory: Boolean
    ): BroadcastProgram? {
        val title = eventObj.optString("title").trim()
        if (title.isBlank()) return null

        var resolvedObj = eventObj
        var parsedMedia = extractCccMediaAndSubtitles(resolvedObj)

        // If search response omitted inline recordings, resolve detail JSON once
        if (parsedMedia.mirrors.isEmpty()) {
            val detailUrl = eventObj.optString("url").trim()
            val guid = eventObj.optString("guid").trim()
            val targetDetailUrl = when {
                detailUrl.startsWith("https://api.media.ccc.de/public/events/") -> detailUrl
                guid.isNotBlank() -> "https://api.media.ccc.de/public/events/$guid"
                else -> ""
            }
            if (targetDetailUrl.isNotBlank()) {
                val detailRaw = httpGetJson(targetDetailUrl, timeoutMs = 6_500)
                if (detailRaw != null) {
                    val detailJson = runCatching { JSONObject(detailRaw) }.getOrNull()
                    if (detailJson != null) {
                        resolvedObj = detailJson
                        parsedMedia = extractCccMediaAndSubtitles(detailJson)
                    }
                }
            }
        }

        val safeMirrors = parsedMedia.mirrors.filter { isTrustedAutoDiscoveryHost(it) }.distinct()
        if (safeMirrors.isEmpty()) return null

        val subtitleRaw = resolvedObj.optString("subtitle").trim()
            .ifBlank { resolvedObj.optString("description").trim().replace(Regex("\\s+"), " ").take(130) }
            .ifBlank { "Live CyberSentry TV Global Security & Technology Broadcast" }
        val cleanSubtitle = subtitleRaw.take(140)
        val slug = resolvedObj.optString("slug").ifBlank { resolvedObj.optString("guid") }
            .replace(Regex("[^a-zA-Z0-9_-]"), "_").take(36)

        val lengthSec = resolvedObj.optInt("length", 0)
            .takeIf { it in 60..7200 }
            ?: parsedMedia.durationSeconds.takeIf { it in 60..7200 }
            ?: 2400

        val rawLang = parsedMedia.primaryAudioLanguage
            .ifBlank { resolvedObj.optString("original_language") }
        val normalizedLang = CyberSentryTvSubtitleEngine.inferLanguageFromTextIfUnknown(
            rawLang = rawLang,
            title = title,
            subtitle = cleanSubtitle
        )

        val detectedCat = if (preferFallbackCategory) {
            fallbackCategory
        } else {
            classifyCategory("$title $cleanSubtitle", fallbackCategory)
        }

        return BroadcastProgram(
            id = "live_ccc_${slug.ifBlank { title.hashCode().toString() }}",
            airTime = "LIVE",
            nowWatchingTitle = title.take(96),
            subtitleEn = cleanSubtitle,
            subtitlePl = cleanSubtitle,
            category = detectedCat,
            hostDesk = "CyberSentry TV • ${detectedCat.channelCode}",
            streamMirrors = safeMirrors,
            slotKind = BroadcastSlotKind.SCHEDULED_PROGRAM,
            isLiveDiscovered = true,
            durationSeconds = lengthSec,
            originalLanguageCode = normalizedLang,
            subtitleTracks = parsedMedia.subtitleTracks.filter { isTrustedAutoDiscoveryHost(it.url) }
        )
    }

    private data class CccExtractedMedia(
        val mirrors: List<String>,
        val subtitleTracks: List<BroadcastSubtitleTrack>,
        val durationSeconds: Int,
        val primaryAudioLanguage: String
    )

    private fun extractCccMediaAndSubtitles(obj: JSONObject): CccExtractedMedia {
        val hd = mutableListOf<Pair<String, String>>() // url to lang
        val sd = mutableListOf<Pair<String, String>>()
        val subtitles = mutableListOf<BroadcastSubtitleTrack>()
        var detectedDuration = 0

        val recordings = obj.optJSONArray("recordings")
        if (recordings != null) {
            for (i in 0 until recordings.length()) {
                val rec = recordings.optJSONObject(i) ?: continue
                val mime = rec.optString("mime_type").lowercase(Locale.US)
                val url = rec.optString("recording_url").ifBlank { rec.optString("url") }.trim()
                val lang = rec.optString("language").lowercase(Locale.US)
                val recLen = rec.optInt("length", 0)
                if (recLen > detectedDuration && recLen <= 7200) {
                    detectedDuration = recLen
                }

                // Collect real WebVTT / SRT subtitle tracks!
                if (mime.contains("text/vtt") || mime.contains("subrip") || url.endsWith(".vtt", true) || url.endsWith(".srt", true)) {
                    if (url.startsWith("https://")) {
                        subtitles.add(
                            BroadcastSubtitleTrack(
                                languageCode = CyberSentryTvSubtitleEngine.normalizeLanguageCode(lang),
                                url = url,
                                mimeType = mime.ifBlank { "text/vtt" }
                            )
                        )
                    }
                    continue
                }

                if (!mime.contains("video/mp4")) continue
                if (!url.startsWith("https://") || !url.endsWith(".mp4", ignoreCase = true)) continue
                val highQuality = rec.optBoolean("high_quality", false)
                val isEngOrMulti = lang.contains("eng") || lang.isBlank()
                if (highQuality && isEngOrMulti) {
                    hd.add(0, url to lang)
                } else if (highQuality) {
                    hd.add(url to lang)
                } else if (isEngOrMulti) {
                    sd.add(0, url to lang)
                } else {
                    sd.add(url to lang)
                }
            }
        }

        // Format B: ActivityStreams "url" array of Link objects
        val urlArray = obj.optJSONArray("url")
        if (urlArray != null) {
            for (i in 0 until urlArray.length()) {
                val linkObj = urlArray.optJSONObject(i) ?: continue
                val mediaType = linkObj.optString("mediaType").lowercase(Locale.US)
                if (!mediaType.contains("video/mp4")) continue
                val href = linkObj.optString("href").trim()
                if (!href.startsWith("https://")) continue
                val height = linkObj.optInt("height", 0)
                if (height >= 720) hd.add(href to "") else sd.add(href to "")
            }
        }

        val combined = (hd + sd).distinctBy { it.first }.take(3)
        val primaryLang = combined.firstOrNull()?.second.orEmpty()

        return CccExtractedMedia(
            mirrors = combined.map { it.first },
            subtitleTracks = subtitles.distinctBy { it.url },
            durationSeconds = detectedDuration,
            primaryAudioLanguage = primaryLang
        )
    }

    private suspend fun fetchArchiveCategoryVideos(category: TvBroadcastCategory): List<BroadcastProgram> = coroutineScope {
        val topicQuery = when (category) {
            TvBroadcastCategory.CYBER_NETWORK -> "(\"DEF CON\" OR \"cybersecurity\" OR \"network security\")"
            TvBroadcastCategory.FIX_HARDWARE -> "(\"computer hardware\" OR \"electronics repair\" OR \"linux kernel\")"
            TvBroadcastCategory.VPN_PRIVACY -> "(\"cryptography\" OR \"privacy\" OR \"encryption\")"
            TvBroadcastCategory.SOC_LIVE -> "(\"hacking conference\" OR \"malware\" OR \"infosec\")"
            TvBroadcastCategory.ALL -> "(\"cybersecurity\" OR \"infosec\")"
        }
        val query = "mediatype:movies AND format:(MPEG4 OR h.264) AND $topicQuery"
        val encodedQ = URLEncoder.encode(query, "UTF-8")
        val searchUrl = "https://archive.org/advancedsearch.php?q=$encodedQ&fl[]=identifier&fl[]=title&fl[]=description&fl[]=language&sort[]=downloads+desc&rows=6&output=json"
        val raw = httpGetJson(searchUrl, timeoutMs = 8_500) ?: return@coroutineScope emptyList()
        val docs: JSONArray = runCatching {
            JSONObject(raw).optJSONObject("response")?.optJSONArray("docs")
        }.getOrNull() ?: return@coroutineScope emptyList()

        data class ArchiveDoc(val id: String, val title: String, val desc: String, val lang: String)
        val items = mutableListOf<ArchiveDoc>()
        for (i in 0 until minOf(docs.length(), 4)) {
            val doc = docs.optJSONObject(i) ?: continue
            val id = doc.optString("identifier").trim()
            val title = doc.optString("title").trim()
            val desc = doc.optString("description").trim().replace(Regex("<[^>]+>"), " ").replace(Regex("\\s+"), " ").take(130)
            val lang = doc.optString("language").trim()
            if (id.isNotBlank() && title.isNotBlank()) {
                items.add(ArchiveDoc(id, title, desc, lang))
            }
        }

        items.map { item ->
            async {
                val metaRaw = httpGetJson("https://archive.org/metadata/${item.id}", timeoutMs = 6_500) ?: return@async null
                val files = runCatching { JSONObject(metaRaw).optJSONArray("files") }.getOrNull() ?: return@async null
                val mp4Candidates = mutableListOf<Triple<Long, String, Int>>() // size, url, duration
                val subtitleTracks = mutableListOf<BroadcastSubtitleTrack>()

                for (fIdx in 0 until files.length()) {
                    val f = files.optJSONObject(fIdx) ?: continue
                    val name = f.optString("name").trim()
                    val encodedName = name.split("/").joinToString("/") { seg ->
                        URLEncoder.encode(seg, "UTF-8").replace("+", "%20")
                    }
                    val downloadUrl = "https://archive.org/download/${item.id}/$encodedName"

                    if (name.endsWith(".vtt", true) || name.endsWith(".srt", true)) {
                        if (isTrustedAutoDiscoveryHost(downloadUrl)) {
                            subtitleTracks.add(
                                BroadcastSubtitleTrack(
                                    languageCode = CyberSentryTvSubtitleEngine.normalizeLanguageCode(item.lang.ifBlank { "en" }),
                                    url = downloadUrl,
                                    mimeType = if (name.endsWith(".vtt", true)) "text/vtt" else "application/x-subrip"
                                )
                            )
                        }
                        continue
                    }

                    if (!name.endsWith(".mp4", ignoreCase = true)) continue
                    if (name.contains("ia.mp4", ignoreCase = true) || name.startsWith("__")) continue
                    val size = f.optString("size").toLongOrNull() ?: 0L
                    val lenSec = parseArchiveLengthSeconds(f.optString("length"))
                    if (size in 1_000_000L..1_500_000_000L && isTrustedAutoDiscoveryHost(downloadUrl)) {
                        mp4Candidates.add(Triple(size, downloadUrl, lenSec))
                    }
                }
                if (mp4Candidates.isEmpty()) return@async null
                val sorted = mp4Candidates.sortedBy { it.first }
                val duration = sorted.firstOrNull { it.third in 60..7200 }?.third ?: 2100
                val langCode = CyberSentryTvSubtitleEngine.inferLanguageFromTextIfUnknown(item.lang, item.title, item.desc)

                BroadcastProgram(
                    id = "live_ia_${item.id.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(32)}",
                    airTime = "LIVE",
                    nowWatchingTitle = item.title.take(96),
                    subtitleEn = item.desc.ifBlank { "CyberSentry TV Documentary & Security Conference Feed" },
                    subtitlePl = item.desc.ifBlank { "Dokument i transmisja konferencyjna CyberSentry TV" },
                    category = category,
                    hostDesk = "CyberSentry TV • ${category.channelCode}",
                    streamMirrors = sorted.map { it.second }.take(2),
                    slotKind = BroadcastSlotKind.SCHEDULED_PROGRAM,
                    isLiveDiscovered = true,
                    durationSeconds = duration,
                    originalLanguageCode = langCode,
                    subtitleTracks = subtitleTracks.distinctBy { it.url }
                )
            }
        }.awaitAll().filterNotNull()
    }

    private fun parseArchiveLengthSeconds(raw: String): Int {
        val clean = raw.trim()
        if (clean.isBlank()) return 0
        clean.toDoubleOrNull()?.let { return it.toInt().coerceIn(0, 7200) }
        val parts = clean.split(":").mapNotNull { it.toIntOrNull() }
        return when (parts.size) {
            3 -> (parts[0] * 3600 + parts[1] * 60 + parts[2]).coerceIn(0, 7200)
            2 -> (parts[0] * 60 + parts[1]).coerceIn(0, 7200)
            else -> 0
        }
    }

    private fun isOnTopicCyberTech(text: String): Boolean {
        val keywords = listOf(
            "security", "cyber", "network", "firewall", "vpn", "privacy", "encrypt", "crypto",
            "hack", "malware", "phishing", "ransomware", "forensic", "hardware", "firmware",
            "phone", "mobile", "android", "linux", "kernel", "repair", "chip", "cpu", "wifi",
            "bluetooth", "dns", "tls", "ssl", "zero-day", "exploit", "server", "cloud", "ai", "drm"
        )
        return keywords.any { text.contains(it) }
    }

    private fun classifyCategory(
        text: String,
        fallback: TvBroadcastCategory = TvBroadcastCategory.CYBER_NETWORK
    ): TvBroadcastCategory {
        val lower = text.lowercase(Locale.US)
        return when {
            listOf("hardware", "repair", "screen", "firmware", "smartphone", "chip", "solder", "battery", "pcb", "drm", "usb").any { lower.contains(it) } ->
                TvBroadcastCategory.FIX_HARDWARE
            listOf("vpn", "privacy", "tor", "encrypt", "crypto", "wireguard", "anonym", "zero-trust", "tls", "pgp").any { lower.contains(it) } ->
                TvBroadcastCategory.VPN_PRIVACY
            listOf("malware", "ransomware", "phishing", "soc", "forensic", "incident", "breach", "exploit", "botnet", "threat").any { lower.contains(it) } ->
                TvBroadcastCategory.SOC_LIVE
            listOf("network", "firewall", "security", "cyber", "linux", "kernel", "server", "dns", "packet", "wifi").any { lower.contains(it) } ->
                TvBroadcastCategory.CYBER_NETWORK
            else -> fallback
        }
    }

    /**
     * Builds the unified per-category linear TV playlist combining:
     * 1. Admin Studio STATION_INTRO materials (ordered by `orderIndex`)
     * 2. Admin CUSTOM_VIDEO programs (ordered by `orderIndex`, preserving pinned `airTime`)
     * 3. Category-matched real internet-discovered broadcasts
     * 4. Admin COMMERCIAL_AD spots and CANVA_BUMPER slides interleaved between shows
     */
    fun buildUnifiedBroadcastLineup(
        selectedCategory: TvBroadcastCategory,
        internetPrograms: List<BroadcastProgram>,
        studioItems: List<TvStudioBroadcastItem>
    ): List<BroadcastProgram> {
        val baseInternet = internetPrograms.ifEmpty { initialSeedLineup }
        val filteredInternet = if (selectedCategory == TvBroadcastCategory.ALL) {
            baseInternet
        } else {
            val strictMatch = baseInternet.filter { it.category == selectedCategory }
            strictMatch.ifEmpty { baseInternet }
        }

        val activeStudio = studioItems
            .sortedWith(compareBy<TvStudioBroadcastItem> { it.orderIndex }.thenBy { it.createdAt?.seconds ?: 0L })
            .filter { item ->
                item.enabled && isSafeHttpsMediaUrl(item.mediaUrl) &&
                    (selectedCategory == TvBroadcastCategory.ALL ||
                        item.category == TvBroadcastCategory.ALL.name ||
                        item.category == selectedCategory.name)
            }

        val intros = activeStudio.filter { it.itemTypeEnum() == TvStudioItemType.STATION_INTRO }
            .map { studioItemToProgram(it, BroadcastSlotKind.STATION_INTRO) }
        val customVideos = activeStudio.filter { it.itemTypeEnum() == TvStudioItemType.CUSTOM_VIDEO }
            .map { studioItemToProgram(it, BroadcastSlotKind.CUSTOM_STUDIO_VIDEO) }
        val interstitialAds = activeStudio.filter {
            val t = it.itemTypeEnum()
            t == TvStudioItemType.COMMERCIAL_AD || t == TvStudioItemType.CANVA_BUMPER
        }.map {
            val kind = if (it.itemTypeEnum() == TvStudioItemType.COMMERCIAL_AD) {
                BroadcastSlotKind.COMMERCIAL_AD
            } else {
                BroadcastSlotKind.CANVA_BUMPER_SLIDE
            }
            studioItemToProgram(it, kind)
        }

        val pinnedCustom = customVideos.filter { BroadcastScheduleClockEngine.parseAirTimeToSecondOfDay(it.pinnedAirTime) != null }
        val rollingCustom = customVideos.filter { BroadcastScheduleClockEngine.parseAirTimeToSecondOfDay(it.pinnedAirTime) == null }

        val mainPrograms = mutableListOf<BroadcastProgram>()
        mainPrograms.addAll(pinnedCustom)
        mainPrograms.addAll(rollingCustom)
        mainPrograms.addAll(filteredInternet)

        val result = mutableListOf<BroadcastProgram>()
        result.addAll(intros)

        if (interstitialAds.isEmpty()) {
            result.addAll(mainPrograms)
        } else {
            var adCursor = 0
            mainPrograms.forEachIndexed { idx, program ->
                result.add(program)
                if (idx < mainPrograms.lastIndex && BroadcastScheduleClockEngine.parseAirTimeToSecondOfDay(program.pinnedAirTime) == null) {
                    val spot = interstitialAds[adCursor % interstitialAds.size]
                    result.add(spot.copy(id = "${spot.id}_slot_$idx"))
                    adCursor++
                }
            }
        }

        return result.ifEmpty { initialSeedLineup }
    }

    private fun studioItemToProgram(
        item: TvStudioBroadcastItem,
        slotKind: BroadcastSlotKind
    ): BroadcastProgram {
        val cat = TvBroadcastCategory.entries.firstOrNull { it.name == item.category } ?: TvBroadcastCategory.ALL
        val isSlide = item.mediaFormatEnum() == TvStudioMediaFormat.CANVA_IMAGE
        val deskEn = when (slotKind) {
            BroadcastSlotKind.STATION_INTRO -> "CyberSentry TV • Station Branding & Intro"
            BroadcastSlotKind.COMMERCIAL_AD -> "CyberSentry TV • Commercial Break / Spot"
            BroadcastSlotKind.CANVA_BUMPER_SLIDE -> "CyberSentry TV • Schedule Bumper"
            else -> "CyberSentry TV • Original Studio Broadcast"
        }
        val deskPl = when (slotKind) {
            BroadcastSlotKind.STATION_INTRO -> "CyberSentry TV • Oprawa i Intro Stacji"
            BroadcastSlotKind.COMMERCIAL_AD -> "CyberSentry TV • Blok Reklamowy / Spot"
            BroadcastSlotKind.CANVA_BUMPER_SLIDE -> "CyberSentry TV • Plansza Ramówki"
            else -> "CyberSentry TV • Materiał Własny Studia"
        }
        val cleanAirTime = item.airTime.trim()
        val videoDuration = if (isSlide) {
            item.durationSeconds.coerceIn(5, 180)
        } else {
            // If admin entered a short duration for an intro/ad (e.g. 30s) respect it; if <= 15s on CUSTOM_VIDEO default to 1800s (30 min)
            if (slotKind == BroadcastSlotKind.CUSTOM_STUDIO_VIDEO && item.durationSeconds <= 15) {
                1800
            } else {
                item.durationSeconds.coerceIn(15, 7200)
            }
        }
        return BroadcastProgram(
            id = "studio_${item.id.ifBlank { item.title.hashCode().toString() }}",
            airTime = cleanAirTime.ifBlank { "STUDIO" },
            nowWatchingTitle = item.title,
            subtitleEn = item.subtitle.ifBlank { deskEn },
            subtitlePl = item.subtitle.ifBlank { deskPl },
            category = cat,
            hostDesk = deskEn,
            streamMirrors = if (isSlide) emptyList() else listOf(item.mediaUrl.trim()),
            slotKind = slotKind,
            isCanvaImageSlide = isSlide,
            slideDurationSeconds = item.durationSeconds.coerceIn(3, 120),
            canvaSlideUrl = if (isSlide) item.mediaUrl.trim() else "",
            isLiveDiscovered = false,
            durationSeconds = videoDuration,
            originalLanguageCode = CyberSentryTvSubtitleEngine.inferLanguageFromTextIfUnknown("", item.title, item.subtitle),
            pinnedAirTime = if (BroadcastScheduleClockEngine.parseAirTimeToSecondOfDay(cleanAirTime) != null) cleanAirTime else ""
        )
    }
}

/**
 * Fetches admin-published Canva broadcast graphics (HTTPS PNG/JPG/WebP) for live station transitions
 * and Canva schedule slides (intros, ads, bumpers).
 */
object CanvaBroadcastBridge {
    const val CANVA_STUDIO_TEMPLATES_URL = "https://www.canva.com/templates/?query=tv+broadcast+news+lower+third+bumper"

    fun openCanvaStudio(context: Context) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(CANVA_STUDIO_TEMPLATES_URL)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    suspend fun fetchCanvaGraphicBitmap(imageUrl: String): Result<Bitmap> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = imageUrl.trim()
            require(BroadcastFeedVault.isSafeHttpsMediaUrl(clean)) {
                "Broadcast graphic URL must be a valid public HTTPS link"
            }
            val conn = (URL(clean).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8_000
                readTimeout = 8_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "CyberSentryTV-Broadcast/3.3")
            }
            try {
                if (conn.responseCode !in 200..299) {
                    error("HTTP ${conn.responseCode}")
                }
                conn.inputStream.use { BitmapFactory.decodeStream(it) }
                    ?: error("Invalid image payload — use a direct exported PNG/JPG image link")
            } finally {
                conn.disconnect()
            }
        }
    }
}

/**
 * Full-bleed HD broadcast slide overlay used when an admin-scheduled Canva Graphic
 * (Station Intro, Commercial Banner Ad, or Canva Schedule Bumper) is currently airing.
 */
@Composable
fun CanvaSlideBroadcastOverlay(
    program: BroadcastProgram,
    slideBitmap: Bitmap?,
    remainingSeconds: Int,
    themeIndex: Int,
    isPl: Boolean
) {
    val accent = when (program.slotKind) {
        BroadcastSlotKind.COMMERCIAL_AD -> CyberAmber
        BroadcastSlotKind.STATION_INTRO -> CyberCyan
        else -> when (themeIndex % 3) {
            1 -> CyberViolet
            2 -> CyberAmber
            else -> CyberCyan
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF040916), Color(0xFF0B1730), Color(0xFF050B18))
                )
            )
    ) {
        if (slideBitmap != null) {
            Image(
                bitmap = slideBitmap.asImageBitmap(),
                contentDescription = program.nowWatchingTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.86f))
                        )
                    )
            )
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(2.dp, accent)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_cybersentry_tv_logo),
                        contentDescription = "CyberSentry TV Station Ident",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(64.dp)
                            .padding(6.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = program.nowWatchingTitle,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (program.subtitlePl.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isPl) program.subtitlePl else program.subtitleEn,
                        color = accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Surface(
            color = CyberObsidian.copy(alpha = 0.85f),
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.dp, accent),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 56.dp, end = 10.dp)
        ) {
            Text(
                text = if (isPl) "EMISJA • ${remainingSeconds}s" else "ON AIR • ${remainingSeconds}s",
                color = accent,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}

/**
 * Full-motion TV Station Ident & Schedule Bumper displayed automatically between consecutive videos.
 */
@Composable
fun BroadcastStationBumperOverlay(
    visible: Boolean,
    nextProgram: BroadcastProgram,
    countdownSeconds: Int,
    canvaBackdropBitmap: Bitmap?,
    themeIndex: Int,
    featuredPromoTime: String,
    featuredPromoTitle: String,
    isPl: Boolean
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(380)),
        exit = fadeOut(tween(420)),
        modifier = Modifier.fillMaxSize()
    ) {
        val infinite = rememberInfiniteTransition(label = "tv_bumper_motion")
        val sweepProgress by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "sweep_progress"
        )
        val pulseAlpha by infinite.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.95f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse_alpha"
        )

        val accentPrimary = when (themeIndex % 3) {
            1 -> CyberViolet
            2 -> CyberAmber
            else -> CyberCyan
        }
        val accentSecondary = when (themeIndex % 3) {
            1 -> CyberCyan
            2 -> CyberCrimson
            else -> CyberEmerald
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF040916), Color(0xFF0B1730), Color(0xFF050B18))
                    )
                )
        ) {
            if (canvaBackdropBitmap != null) {
                Image(
                    bitmap = canvaBackdropBitmap.asImageBitmap(),
                    contentDescription = "CyberSentry TV Station Ident Backdrop",
                    contentScale = ContentScale.Crop,
                    alpha = 0.42f,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                val beamX = -w * 0.3f + (w * 1.6f * sweepProgress)
                drawLine(
                    brush = Brush.linearGradient(
                        listOf(Color.Transparent, accentPrimary.copy(alpha = 0.28f), Color.Transparent)
                    ),
                    start = Offset(beamX, 0f),
                    end = Offset(beamX - h * 0.45f, h),
                    strokeWidth = w * 0.14f
                )

                val center = Offset(w * 0.18f, h * 0.48f)
                for (ring in 1..4) {
                    val radius = (h * 0.16f * ring) + (sweepProgress * 22f)
                    drawCircle(
                        color = accentPrimary.copy(alpha = (0.24f - ring * 0.045f).coerceAtLeast(0.04f)),
                        radius = radius,
                        center = center,
                        style = Stroke(width = 2.2f)
                    )
                }

                drawRect(
                    brush = Brush.horizontalGradient(listOf(accentPrimary, accentSecondary, accentPrimary)),
                    topLeft = Offset(0f, 0f),
                    size = androidx.compose.ui.geometry.Size(w, 5f)
                )
                drawRect(
                    brush = Brush.horizontalGradient(listOf(CyberCrimson, accentPrimary, accentSecondary)),
                    topLeft = Offset(0f, h - 5f),
                    size = androidx.compose.ui.geometry.Size(w, 5f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.5.dp, accentPrimary)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_cybersentry_tv_logo),
                                contentDescription = "CyberSentry TV Station Ident",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(34.dp)
                                    .padding(3.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "CYBERSENTRY TV • HD BROADCAST",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = if (isPl) "Studio Emisyjne SyncPower • Oprawa Stacji HD" else "SyncPower Live Broadcast Ident • Continuity",
                                color = accentPrimary,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Surface(
                        color = CyberCrimson.copy(alpha = pulseAlpha),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (isPl) "ZA ${countdownSeconds}s" else "IN ${countdownSeconds}s",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Surface(
                    color = CyberMidnight.copy(alpha = 0.90f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, accentPrimary.copy(alpha = 0.75f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text(
                            text = if (isPl) {
                                "JESZCZE DZIŚ W CYBERSENTRY TV • $featuredPromoTime"
                            } else {
                                "COMING UP TODAY ON CYBERSENTRY TV • $featuredPromoTime"
                            },
                            color = CyberAmber,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = featuredPromoTitle,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isPl) {
                                    "ZA CHWILĘ NA ANTENIE: ${nextProgram.nowWatchingTitle}"
                                } else {
                                    "UP NEXT ON AIR: ${nextProgram.nowWatchingTitle}"
                                },
                                color = CyberEmerald,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = nextProgram.category.channelCode,
                                color = accentPrimary,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(CyberEmerald)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isPl) {
                                "Zostań z CyberSentry TV — nadajemy bez przerwy 24/7 w jakości HD"
                            } else {
                                "Stay tuned to CyberSentry TV — continuous 24/7 HD broadcast"
                            },
                            color = CyberTextPrimary.copy(alpha = 0.9f),
                            fontSize = 9.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
