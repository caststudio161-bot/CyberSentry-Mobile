package com.example.ui.screens

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.ClosedCaptionOff
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

private const val SUBTITLE_TAG = "CyberSentryTvSubtitles"
private const val PRIMARY_AI_TIMEOUT_MS = 25_000L
private const val FALLBACK_AI_TIMEOUT_MS = 35_000L

private val SUBTITLE_TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val SUBTITLE_NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val SUBTITLE_TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

enum class TvSubtitleLanguage(
    val isoCode: String,
    val shortBadge: String,
    val labelPl: String,
    val labelEn: String,
    val aiLanguageName: String
) {
    AUTO_NON_EN("auto", "AUTO", "Auto (EN dla obcych)", "Auto (EN if non-EN)", "English"),
    PL("pl", "PL", "Polski (Napisy AI)", "Polish (AI CC)", "Polish"),
    EN("en", "EN", "English (Napisy AI)", "English (AI CC)", "English"),
    DE("de", "DE", "Deutsch (Napisy AI)", "German (AI CC)", "German"),
    ES("es", "ES", "Español (Napisy AI)", "Spanish (AI CC)", "Spanish"),
    FR("fr", "FR", "Français (Napisy AI)", "French (AI CC)", "French"),
    UK("uk", "UK", "Українська (Napisy AI)", "Ukrainian (AI CC)", "Ukrainian"),
    IT("it", "IT", "Italiano (Napisy AI)", "Italian (AI CC)", "Italian"),
    OFF("off", "OFF", "Wyłączone", "Subtitles Off", "None")
}

data class BroadcastSubtitleTrack(
    val languageCode: String,
    val url: String,
    val mimeType: String
)

data class TimedSubtitleCue(
    val startMs: Long,
    val endMs: Long,
    val text: String
)

sealed interface TvSubtitleUiState {
    data object Off : TvSubtitleUiState
    data class Loading(val targetLang: String, val sourceInfo: String) : TvSubtitleUiState
    data class Active(
        val cues: List<TimedSubtitleCue>,
        val targetLangCode: String,
        val sourceLangCode: String,
        val isAiGenerated: Boolean,
        val isTranslated: Boolean
    ) : TvSubtitleUiState
    data class Error(val message: String) : TvSubtitleUiState
}

/**
 * CyberSentry TV Subtitle & Automatic AI Translation Engine powered by Firebase AI Logic (`Firebase.ai`).
 *
 * Capabilities:
 * 1. Auto-enables English (or user-chosen) subtitles whenever a broadcast's original spoken language != English.
 * 2. Downloads & parses real WebVTT / SRT subtitle tracks from trusted broadcast hosts when available.
 * 3. Translates real VTT/SRT cue windows OR automatically generates synchronized broadcast closed captions
 *    in any selected language via Gemini (`gemini-4-hydrogen` ThinkingLevel.LOW with `gemini-3.5-flash-lite`
 *    ThinkingLevel.MINIMAL failover, structured JSON schema, streaming collection).
 */
object CyberSentryTvSubtitleEngine {

    private val subtitleSchema = Schema.obj(
        properties = mapOf(
            "cues" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "startSec" to Schema.integer(description = "Cue start timestamp in seconds within the video"),
                        "endSec" to Schema.integer(description = "Cue end timestamp in seconds within the video"),
                        "text" to Schema.string(description = "Concise 1-2 line TV closed caption in the target language")
                    )
                ),
                description = "Sequential timed broadcast subtitle cues"
            )
        )
    )

    private fun subtitleGenConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = subtitleSchema
        temperature = 0.25f
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primarySubtitleModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = subtitleGenConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackSubtitleModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = subtitleGenConfig(ThinkingLevel.MINIMAL)
        )
    }

    fun normalizeLanguageCode(raw: String): String {
        val clean = raw.trim().lowercase(Locale.US)
        if (clean.isBlank()) return "en"
        val primary = clean.split("-", "_", "+", ",", " ").firstOrNull().orEmpty()
        return when (primary) {
            "eng", "en" -> "en"
            "deu", "ger", "de" -> "de"
            "pol", "pl" -> "pl"
            "fra", "fre", "fr" -> "fr"
            "spa", "es" -> "es"
            "ukr", "uk" -> "uk"
            "ita", "it" -> "it"
            "rus", "ru" -> "ru"
            "nld", "dut", "nl" -> "nl"
            "por", "pt" -> "pt"
            else -> primary.take(2).ifBlank { "en" }
        }
    }

    fun inferLanguageFromTextIfUnknown(rawLang: String, title: String, subtitle: String): String {
        if (rawLang.isNotBlank() && !rawLang.equals("und", ignoreCase = true)) {
            return normalizeLanguageCode(rawLang)
        }
        val combined = "$title $subtitle".lowercase(Locale.US)
        return when {
            listOf("ä", "ö", "ü", "ß", "über ", "sicherheit", "netzwerk", "datenschutz", "vortrag", "technik", "warum ").any { combined.contains(it) } -> "de"
            listOf("ą", "ć", "ę", "ł", "ń", "ś", "ź", "ż", "bezpieczeństwo", "naprawa", "sieci").any { combined.contains(it) } -> "pl"
            listOf("sécurité", "réseau", "système", "données", "comment ").any { combined.contains(it) } -> "fr"
            listOf("seguridad", "redes", "privacidad", "cómo ").any { combined.contains(it) } -> "es"
            else -> "en"
        }
    }

    /**
     * Resolves the effective target subtitle language code, or null when subtitles should stay OFF.
     * Enforces the rule: if video language is NOT English and preference is AUTO_NON_EN, auto-enable English!
     */
    fun resolveTargetLanguage(
        preference: TvSubtitleLanguage,
        program: BroadcastProgram
    ): TvSubtitleLanguage? {
        if (program.isCanvaImageSlide) return null
        return when (preference) {
            TvSubtitleLanguage.OFF -> null
            TvSubtitleLanguage.AUTO_NON_EN -> {
                if (program.isNonEnglish) TvSubtitleLanguage.EN else null
            }
            else -> preference
        }
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase(Locale.US)
            if ("app check" in msg || SUBTITLE_NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return SUBTITLE_TRANSIENT_HTTP_REGEX.containsMatchIn(msg) ||
                SUBTITLE_TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun runJsonWithFallback(prompt: String): String {
        try {
            return withTimeout(PRIMARY_AI_TIMEOUT_MS) {
                streamModelText(primarySubtitleModel, prompt)
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(SUBTITLE_TAG, "Primary Gemini subtitle model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(SUBTITLE_TAG, "Primary Gemini subtitle model transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_AI_TIMEOUT_MS) {
            streamModelText(fallbackSubtitleModel, prompt)
        }
    }

    private suspend fun streamModelText(model: GenerativeModel, prompt: String): String {
        val sb = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val piece = chunk.text
            if (!piece.isNullOrEmpty()) {
                sb.append(piece)
            }
        }
        return sb.toString()
    }

    /**
     * Downloads and parses real WebVTT/SRT subtitles if present; otherwise generates/translates
     * time-coded closed captions around `windowStartSec` using Firebase AI Logic (`Firebase.ai`).
     */
    suspend fun loadOrGenerateSubtitles(
        program: BroadcastProgram,
        targetLanguage: TvSubtitleLanguage,
        windowStartSec: Int,
        windowLengthSec: Int = 180
    ): Result<TvSubtitleUiState.Active> = withContext(Dispatchers.IO) {
        try {
            val targetIso = targetLanguage.isoCode
            val sourceIso = program.originalLanguageCode

            // 1. Check for a native WebVTT/SRT track matching the exact requested language
            val exactTrack = program.subtitleTracks.firstOrNull {
                normalizeLanguageCode(it.languageCode) == targetIso
            }
            if (exactTrack != null) {
                val raw = fetchSubtitleText(exactTrack.url)
                if (!raw.isNullOrBlank()) {
                    val parsed = parseVttOrSrt(raw)
                    if (parsed.isNotEmpty()) {
                        return@withContext Result.success(
                            TvSubtitleUiState.Active(
                                cues = parsed,
                                targetLangCode = targetIso,
                                sourceLangCode = sourceIso,
                                isAiGenerated = false,
                                isTranslated = sourceIso != targetIso
                            )
                        )
                    }
                }
            }

            // 2. Check if another language VTT/SRT track exists so Gemini can translate the REAL spoken transcript!
            val sourceTrack = program.subtitleTracks.firstOrNull {
                normalizeLanguageCode(it.languageCode) == "en"
            } ?: program.subtitleTracks.firstOrNull()

            if (sourceTrack != null) {
                val rawSource = fetchSubtitleText(sourceTrack.url)
                if (!rawSource.isNullOrBlank()) {
                    val parsedSource = parseVttOrSrt(rawSource)
                    val windowEndMs = (windowStartSec + windowLengthSec) * 1000L
                    val windowStartMs = (windowStartSec - 10).coerceAtLeast(0) * 1000L
                    val windowCues = parsedSource.filter { it.endMs >= windowStartMs && it.startMs <= windowEndMs }
                        .take(28)
                    if (windowCues.isNotEmpty()) {
                        val translated = translateRealCuesWithGemini(
                            cues = windowCues,
                            sourceLang = sourceTrack.languageCode,
                            targetLanguage = targetLanguage
                        )
                        if (translated.isNotEmpty()) {
                            return@withContext Result.success(
                                TvSubtitleUiState.Active(
                                    cues = translated,
                                    targetLangCode = targetIso,
                                    sourceLangCode = sourceIso,
                                    isAiGenerated = true,
                                    isTranslated = true
                                )
                            )
                        }
                    }
                }
            }

            // 3. Auto-generate synchronized closed-caption broadcast commentary/subtitles for the active window via Gemini AI
            val generated = generateBroadcastCaptionsWithGemini(
                program = program,
                targetLanguage = targetLanguage,
                windowStartSec = windowStartSec,
                windowLengthSec = windowLengthSec
            )
            Result.success(
                TvSubtitleUiState.Active(
                    cues = generated,
                    targetLangCode = targetIso,
                    sourceLangCode = sourceIso,
                    isAiGenerated = true,
                    isTranslated = sourceIso != targetIso
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(SUBTITLE_TAG, "Subtitle AI generation timed out", e)
            Result.failure(Exception("AI subtitle generation timed out. Tap retry to regenerate captions."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(SUBTITLE_TAG, "Failed to load or generate subtitles", e)
            Result.failure(e)
        }
    }

    private suspend fun translateRealCuesWithGemini(
        cues: List<TimedSubtitleCue>,
        sourceLang: String,
        targetLanguage: TvSubtitleLanguage
    ): List<TimedSubtitleCue> {
        val transcriptBlock = buildString {
            cues.forEach { cue ->
                append("[${cue.startMs / 1000}s-${cue.endMs / 1000}s] ")
                appendLine(cue.text.replace("\n", " "))
            }
        }
        val prompt = """
            You are a real-time broadcast TV subtitle translator for CyberSentry TV.
            Translate the following timed transcript lines from language '$sourceLang' into natural, accurate ${targetLanguage.aiLanguageName} closed captions.
            Keep the exact startSec and endSec timestamps for each cue. Each caption should be crisp, readable, and max 95 characters.
            
            Transcript:
            $transcriptBlock
        """.trimIndent()

        val jsonRaw = runJsonWithFallback(prompt)
        return parseAiCuesJson(jsonRaw)
    }

    private suspend fun generateBroadcastCaptionsWithGemini(
        program: BroadcastProgram,
        targetLanguage: TvSubtitleLanguage,
        windowStartSec: Int,
        windowLengthSec: Int
    ): List<TimedSubtitleCue> {
        val startSec = windowStartSec.coerceAtLeast(0)
        val endSec = startSec + windowLengthSec
        val prompt = """
            You are the automatic live closed-captioning & translation engine for CyberSentry TV (a 24/7 cybersecurity, networking, VPN, and hardware diagnostics TV broadcast).
            Generate 18 sequential, informative, realistic closed-caption subtitle cues in ${targetLanguage.aiLanguageName} covering the live broadcast window from ${startSec}s to ${endSec}s (roughly 10 seconds per cue, continuous with no gaps).
            
            Program Title: ${program.nowWatchingTitle}
            Program Description: ${program.subtitleEn}
            Channel Category: ${program.category.labelEn}
            Original Broadcast Language: ${program.originalLanguageCode}
            Current Airing Minute: minute ${startSec / 60}
            
            Rules:
            - Write strictly in ${targetLanguage.aiLanguageName}.
            - Each cue must have startSec and endSec between $startSec and $endSec in ascending order.
            - Keep every caption concise (1-2 short TV subtitle lines, max 90 characters), technical, and directly relevant to the topic being aired right now.
            - Do not include markdown or speaker labels like "Subtitle:".
        """.trimIndent()

        val jsonRaw = runJsonWithFallback(prompt)
        val parsed = parseAiCuesJson(jsonRaw)
        if (parsed.isEmpty()) {
            throw IllegalStateException("AI returned empty subtitle cues")
        }
        return parsed
    }

    private fun parseAiCuesJson(jsonRaw: String): List<TimedSubtitleCue> {
        if (jsonRaw.isBlank()) return emptyList()
        val root = JSONObject(jsonRaw)
        val arr = root.optJSONArray("cues") ?: return emptyList()
        val list = mutableListOf<TimedSubtitleCue>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val s = obj.optInt("startSec", -1)
            val e = obj.optInt("endSec", -1)
            val txt = obj.optString("text").trim()
            if (s >= 0 && e > s && txt.isNotBlank()) {
                list.add(
                    TimedSubtitleCue(
                        startMs = s * 1000L,
                        endMs = e * 1000L,
                        text = txt
                    )
                )
            }
        }
        return list.sortedBy { it.startMs }
    }

    private fun fetchSubtitleText(url: String): String? = runCatching {
        if (!BroadcastFeedVault.isSafeHttpsMediaUrl(url)) return@runCatching null
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 7_000
            readTimeout = 7_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "CyberSentryTV-Subtitles/3.3 (Android)")
        }
        try {
            if (conn.responseCode !in 200..299) return@runCatching null
            conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }.getOrNull()

    fun parseVttOrSrt(raw: String): List<TimedSubtitleCue> {
        val cues = mutableListOf<TimedSubtitleCue>()
        val normalized = raw.replace("\r\n", "\n").replace("\r", "\n")
        val blocks = normalized.split("\n\n")
        val timeRegex = Regex("""(\d{1,2}:)?(\d{2}):(\d{2})[.,](\d{3})\s*-->\s*(\d{1,2}:)?(\d{2}):(\d{2})[.,](\d{3})""")

        for (block in blocks) {
            val lines = block.lines().map { it.trim() }.filter { it.isNotEmpty() }
            if (lines.isEmpty()) continue
            val timeLineIdx = lines.indexOfFirst { it.contains("-->") }
            if (timeLineIdx < 0) continue
            val match = timeRegex.find(lines[timeLineIdx]) ?: continue

            val startMs = parseTimestampToMs(
                match.groupValues[1],
                match.groupValues[2],
                match.groupValues[3],
                match.groupValues[4]
            )
            val endMs = parseTimestampToMs(
                match.groupValues[5],
                match.groupValues[6],
                match.groupValues[7],
                match.groupValues[8]
            )
            val captionLines = lines.drop(timeLineIdx + 1)
                .joinToString(" ")
                .replace(Regex("<[^>]+>"), "")
                .replace(Regex("\\s+"), " ")
                .trim()
            if (captionLines.isNotBlank() && endMs > startMs) {
                cues.add(TimedSubtitleCue(startMs = startMs, endMs = endMs, text = captionLines))
            }
        }
        return cues.sortedBy { it.startMs }
    }

    private fun parseTimestampToMs(hGroup: String, mStr: String, sStr: String, msStr: String): Long {
        val h = hGroup.removeSuffix(":").toLongOrNull() ?: 0L
        val m = mStr.toLongOrNull() ?: 0L
        val s = sStr.toLongOrNull() ?: 0L
        val ms = msStr.toLongOrNull() ?: 0L
        return ((h * 3600L) + (m * 60L) + s) * 1000L + ms
    }

    fun findCueForPosition(cues: List<TimedSubtitleCue>, positionMs: Long): String? {
        if (cues.isEmpty()) return null
        val exact = cues.firstOrNull { positionMs in it.startMs..it.endMs }
        if (exact != null) return exact.text
        // Small 1.5s tolerance between adjacent cues for smooth TV reading
        return cues.lastOrNull { it.startMs <= positionMs && (positionMs - it.endMs) <= 1500L }?.text
    }
}

/**
 * Broadcast-grade Closed Captions overlay displayed cleanly above the TV lower-third bar.
 */
@Composable
fun TvSubtitleOverlayBar(
    subtitleState: TvSubtitleUiState,
    activeCaptionText: String?,
    modifier: Modifier = Modifier,
    isFullscreen: Boolean = false
) {
    val showText = when (subtitleState) {
        is TvSubtitleUiState.Active -> activeCaptionText?.takeIf { it.isNotBlank() }
        is TvSubtitleUiState.Loading -> "CC • ${subtitleState.targetLang.uppercase(Locale.US)} — ${subtitleState.sourceInfo}"
        is TvSubtitleUiState.Error -> null
        TvSubtitleUiState.Off -> null
    }

    AnimatedVisibility(
        visible = !showText.isNullOrBlank(),
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isFullscreen) 32.dp else 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.80f),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(
                    width = 0.8.dp,
                    color = if (subtitleState is TvSubtitleUiState.Loading) CyberCyan.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.25f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (subtitleState is TvSubtitleUiState.Loading) {
                        CircularProgressIndicator(
                            color = CyberCyan,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                    } else if (subtitleState is TvSubtitleUiState.Active) {
                        Text(
                            text = subtitleState.targetLangCode.uppercase(Locale.US),
                            color = CyberAmber,
                            fontSize = if (isFullscreen) 11.sp else 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = showText.orEmpty(),
                        color = Color.White,
                        fontSize = if (isFullscreen) 14.5.sp else 11.sp,
                        lineHeight = if (isFullscreen) 19.sp else 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("tv_active_subtitle_text")
                    )
                }
            }
        }
    }
}

/**
 * Compact broadcast CC & AI Translation language selector button + menu.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TvSubtitleLanguageControl(
    selectedPreference: TvSubtitleLanguage,
    programOriginalLang: String,
    subtitleState: TvSubtitleUiState,
    isPl: Boolean,
    onSelectLanguage: (TvSubtitleLanguage) -> Unit,
    onRegenerateAiSubtitles: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val isActive = subtitleState is TvSubtitleUiState.Active || subtitleState is TvSubtitleUiState.Loading
    val activeTargetBadge = when (subtitleState) {
        is TvSubtitleUiState.Active -> subtitleState.targetLangCode.uppercase(Locale.US)
        is TvSubtitleUiState.Loading -> subtitleState.targetLang.uppercase(Locale.US)
        else -> selectedPreference.shortBadge
    }

    Box(modifier = modifier) {
        Surface(
            onClick = { expanded = true },
            color = if (isActive) CyberEmerald.copy(alpha = 0.2f) else CyberObsidian,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, if (isActive) CyberEmerald else CyberBorder),
            modifier = Modifier.testTag("tv_subtitle_language_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isActive) Icons.Filled.ClosedCaption else Icons.Filled.ClosedCaptionOff,
                    contentDescription = if (isPl) "Napisy i tłumaczenie AI" else "Subtitles & AI Translation",
                    tint = if (isActive) CyberEmerald else CyberTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isActive) {
                        val orig = programOriginalLang.uppercase(Locale.US)
                        if (orig != activeTargetBadge) "CC $orig→$activeTargetBadge" else "CC $activeTargetBadge"
                    } else {
                        if (isPl) "Napisy: ${selectedPreference.shortBadge}" else "CC: ${selectedPreference.shortBadge}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isActive) CyberTextPrimary else CyberTextSecondary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            TvSubtitleLanguage.entries.forEach { lang ->
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (lang == TvSubtitleLanguage.OFF) Icons.Filled.ClosedCaptionOff else Icons.Filled.Translate,
                                contentDescription = null,
                                tint = if (lang == selectedPreference) CyberEmerald else CyberCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isPl) lang.labelPl else lang.labelEn,
                                fontWeight = if (lang == selectedPreference) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelectLanguage(lang)
                    }
                )
            }
            DropdownMenuItem(
                text = {
                    Text(
                        text = if (isPl) "↻ Wygeneruj ponownie napisy AI" else "↻ Regenerate AI Subtitles",
                        color = CyberAmber,
                        fontWeight = FontWeight.Bold
                    )
                },
                onClick = {
                    expanded = false
                    onRegenerateAiSubtitles()
                }
            )
        }
    }
}
