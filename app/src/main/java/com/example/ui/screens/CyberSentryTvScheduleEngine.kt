package com.example.ui.screens

import java.util.Calendar
import java.util.Locale

/**
 * A single wall-clock time slot inside CyberSentry TV's linear 24/7 broadcast schedule (ramówka).
 * Every slot has deterministic start/end wall-clock seconds of the day [0..86400)
 * so tuning in at 16:15 for a 16:00 program seeks directly to minute 15:00!
 */
data class ScheduledBroadcastSlot(
    val slotId: String,
    val program: BroadcastProgram,
    val startSecOfDay: Int,
    val endSecOfDay: Int,
    val isPinnedSlot: Boolean = false
) {
    val durationSec: Int
        get() = (endSecOfDay - startSecOfDay).coerceAtLeast(1)

    val startTimeLabel: String
        get() = BroadcastScheduleClockEngine.formatSecOfDay(startSecOfDay)

    val endTimeLabel: String
        get() = BroadcastScheduleClockEngine.formatSecOfDay(endSecOfDay)

    val timeRangeLabel: String
        get() = "$startTimeLabel–$endTimeLabel"
}

/**
 * Exact real-time playback resolution for a channel at the current wall-clock time.
 */
data class LiveBroadcastResolution(
    val activeSlotIndex: Int,
    val activeSlot: ScheduledBroadcastSlot,
    val liveOffsetMs: Long,
    val elapsedSec: Int,
    val remainingSec: Int,
    val progressFraction: Float
)

/**
 * Multi-channel EPG row used in the Admin Studio TV Schedule Grid & Live Channel Guide.
 */
data class ChannelEpgRow(
    val category: TvBroadcastCategory,
    val slots: List<ScheduledBroadcastSlot>,
    val liveResolution: LiveBroadcastResolution
)

/**
 * Deterministic 24/7 Linear TV Broadcast Clock Engine.
 *
 * Keeps video playback 100% synchronized with wall-clock time:
 * - Parses pinned admin airTimes (e.g., "16:00", "4:00 PM", "4pm", "16:30").
 * - Tiles the channel's playlist across the 24-hour broadcast day (00:00..24:00) using each
 *   program's real video duration (or Canva slide duration), splicing pinned admin slots at their
 *   exact wall-clock time.
 * - Resolves the active slot at `nowSecOfDay` and computes the exact `liveOffsetMs` into the video
 *   (e.g., if a show started at 16:00 and the viewer joins at 16:15:30, `liveOffsetMs == 930_000L`).
 */
object BroadcastScheduleClockEngine {
    const val SECONDS_PER_DAY = 86_400

    fun currentSecondOfDay(nowMillis: Long = System.currentTimeMillis()): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val h = cal.get(Calendar.HOUR_OF_DAY)
        val m = cal.get(Calendar.MINUTE)
        val s = cal.get(Calendar.SECOND)
        return (h * 3600 + m * 60 + s).coerceIn(0, SECONDS_PER_DAY - 1)
    }

    fun formatSecOfDay(secOfDay: Int): String {
        val normalized = ((secOfDay % SECONDS_PER_DAY) + SECONDS_PER_DAY) % SECONDS_PER_DAY
        val h = normalized / 3600
        val m = (normalized % 3600) / 60
        return String.format(Locale.US, "%02d:%02d", h, m)
    }

    fun formatElapsedLabel(elapsedSec: Int, isPl: Boolean): String {
        val safe = elapsedSec.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return when {
            mins >= 60 -> {
                val h = mins / 60
                val remM = mins % 60
                if (isPl) "+${h}h ${remM}m transmisji" else "+${h}h ${remM}m in progress"
            }
            mins > 0 -> {
                if (isPl) "+${mins} min (od ${mins}:${String.format(Locale.US, "%02d", secs)})"
                else "+${mins}m (at ${mins}:${String.format(Locale.US, "%02d", secs)})"
            }
            else -> {
                if (isPl) "Start +${secs}s" else "Live +${secs}s"
            }
        }
    }

    /**
     * Parses wall-clock strings like "16:00", "4:00 PM", "4pm", "04:15 pm", "16:30 • 4:30 PM"
     * into seconds since midnight [0..86399]. Returns null for "AUTO", "LIVE", "STUDIO", etc.
     */
    fun parseAirTimeToSecondOfDay(raw: String): Int? {
        val clean = raw.trim().lowercase(Locale.US)
        if (clean.isBlank() || clean == "auto" || clean == "live" || clean == "studio") return null

        // Match 24h "16:00" or 12h "4:00 pm" / "4pm"
        val regex = Regex("""(\d{1,2})(?::(\d{2}))?\s*(am|pm)?""")
        val match = regex.find(clean) ?: return null
        val hourRaw = match.groupValues[1].toIntOrNull() ?: return null
        val minuteRaw = match.groupValues[2].toIntOrNull() ?: 0
        val amPm = match.groupValues[3]

        if (minuteRaw !in 0..59) return null
        val hour24 = when (amPm) {
            "am" -> {
                if (hourRaw !in 1..12) return null
                if (hourRaw == 12) 0 else hourRaw
            }
            "pm" -> {
                if (hourRaw !in 1..12) return null
                if (hourRaw == 12) 12 else hourRaw + 12
            }
            else -> {
                if (hourRaw !in 0..23) return null
                hourRaw
            }
        }
        return hour24 * 3600 + minuteRaw * 60
    }

    /**
     * Builds the rolling broadcast timeline window around `nowSecOfDay` (covering past 30 min through
     * upcoming 5 hours, anchored deterministically to 00:00 midnight so the schedule stays rock-steady
     * across app restarts and category switches!).
     */
    fun buildChannelScheduleTimeline(
        lineup: List<BroadcastProgram>,
        category: TvBroadcastCategory,
        nowSecOfDay: Int = currentSecondOfDay()
    ): List<ScheduledBroadcastSlot> {
        val safeLineup = lineup.ifEmpty { BroadcastFeedVault.initialSeedLineup }

        // Separate pinned admin time-slots from continuous rolling playlist items
        val pinnedSlots = mutableListOf<ScheduledBroadcastSlot>()
        val rollingItems = mutableListOf<BroadcastProgram>()

        safeLineup.forEachIndexed { idx, prog ->
            val pinnedSec = parseAirTimeToSecondOfDay(prog.pinnedAirTime)
            if (pinnedSec != null) {
                val dur = effectiveSlotDurationSec(prog)
                pinnedSlots.add(
                    ScheduledBroadcastSlot(
                        slotId = "pin_${category.name}_${prog.id}_$idx",
                        program = prog.copy(airTime = formatSecOfDay(pinnedSec)),
                        startSecOfDay = pinnedSec,
                        endSecOfDay = (pinnedSec + dur).coerceAtMost(SECONDS_PER_DAY),
                        isPinnedSlot = true
                    )
                )
            } else {
                rollingItems.add(prog)
            }
        }

        val effectiveRolling = rollingItems.ifEmpty { safeLineup }
        val sortedPinned = pinnedSlots.sortedBy { it.startSecOfDay }

        // Tile rolling items deterministically from 00:00:00 across the 24-hour day,
        // respecting pinned admin blocks whenever the clock reaches a pinned slot!
        val fullDay = mutableListOf<ScheduledBroadcastSlot>()
        var cursorSec = 0
        var rollingIdx = 0
        var pinnedCursor = 0
        var guardCounter = 0

        while (cursorSec < SECONDS_PER_DAY && guardCounter < 600) {
            guardCounter++

            // Advance past pinned slots already behind cursor
            while (pinnedCursor < sortedPinned.size && sortedPinned[pinnedCursor].endSecOfDay <= cursorSec) {
                pinnedCursor++
            }

            val nextPinned = sortedPinned.getOrNull(pinnedCursor)
            if (nextPinned != null && nextPinned.startSecOfDay <= cursorSec) {
                fullDay.add(nextPinned)
                cursorSec = nextPinned.endSecOfDay.coerceAtLeast(cursorSec + 1)
                pinnedCursor++
                continue
            }

            val prog = effectiveRolling[rollingIdx % effectiveRolling.size]
            val nominalDur = effectiveSlotDurationSec(prog)
            val proposedEnd = (cursorSec + nominalDur).coerceAtMost(SECONDS_PER_DAY)

            // If a pinned admin slot starts before this rolling show ends, trim cleanly or yield at pinned start
            val clampedEnd = if (nextPinned != null && nextPinned.startSecOfDay < proposedEnd && nextPinned.startSecOfDay > cursorSec) {
                nextPinned.startSecOfDay
            } else {
                proposedEnd
            }

            val actualDur = (clampedEnd - cursorSec).coerceAtLeast(1)
            if (actualDur >= 3) {
                val startLabel = formatSecOfDay(cursorSec)
                fullDay.add(
                    ScheduledBroadcastSlot(
                        slotId = "epg_${category.name}_${prog.id}_$cursorSec",
                        program = prog.copy(airTime = startLabel),
                        startSecOfDay = cursorSec,
                        endSecOfDay = clampedEnd,
                        isPinnedSlot = false
                    )
                )
            }
            cursorSec = clampedEnd
            rollingIdx++
        }

        if (fullDay.isEmpty()) {
            val fallback = safeLineup.first()
            return listOf(
                ScheduledBroadcastSlot(
                    slotId = "epg_fallback_${category.name}",
                    program = fallback.copy(airTime = formatSecOfDay(nowSecOfDay)),
                    startSecOfDay = 0,
                    endSecOfDay = SECONDS_PER_DAY,
                    isPinnedSlot = false
                )
            )
        }

        // Return a clean operational EPG window: the currently active slot + up to 15 upcoming slots
        val activeIdx = fullDay.indexOfFirst { nowSecOfDay in it.startSecOfDay until it.endSecOfDay }
            .takeIf { it >= 0 } ?: 0
        val startSlice = (activeIdx - 1).coerceAtLeast(0)
        val endSlice = (activeIdx + 16).coerceAtMost(fullDay.size)
        return fullDay.subList(startSlice, endSlice)
    }

    /**
     * Resolves which scheduled slot is ON AIR RIGHT NOW at `nowSecOfDay` and calculates the exact
     * millisecond offset into that video so linear playback starts mid-program (e.g. 15:00 if 4:15 PM
     * for a 4:00 PM show).
     */
    fun resolveLiveBroadcastSlot(
        timeline: List<ScheduledBroadcastSlot>,
        nowSecOfDay: Int = currentSecondOfDay()
    ): LiveBroadcastResolution {
        val activeIndex = timeline.indexOfFirst { nowSecOfDay in it.startSecOfDay until it.endSecOfDay }
            .takeIf { it >= 0 } ?: 0
        val slot = timeline[activeIndex]
        val elapsedSec = (nowSecOfDay - slot.startSecOfDay).coerceIn(0, slot.durationSec - 1)
        val remainingSec = (slot.endSecOfDay - nowSecOfDay).coerceAtLeast(1)
        val progress = (elapsedSec.toFloat() / slot.durationSec.toFloat()).coerceIn(0f, 1f)
        return LiveBroadcastResolution(
            activeSlotIndex = activeIndex,
            activeSlot = slot,
            liveOffsetMs = elapsedSec * 1000L,
            elapsedSec = elapsedSec,
            remainingSec = remainingSec,
            progressFraction = progress
        )
    }

    /**
     * Builds the full multi-channel EPG grid across all CyberSentry TV thematic channels.
     */
    fun buildMultiChannelEpgGrid(
        internetPrograms: List<BroadcastProgram>,
        studioItems: List<com.example.data.model.TvStudioBroadcastItem>,
        nowSecOfDay: Int = currentSecondOfDay()
    ): List<ChannelEpgRow> {
        return TvBroadcastCategory.entries.map { cat ->
            val lineup = BroadcastFeedVault.buildUnifiedBroadcastLineup(
                selectedCategory = cat,
                internetPrograms = internetPrograms,
                studioItems = studioItems
            )
            val timeline = buildChannelScheduleTimeline(
                lineup = lineup,
                category = cat,
                nowSecOfDay = nowSecOfDay
            )
            val live = resolveLiveBroadcastSlot(timeline, nowSecOfDay)
            ChannelEpgRow(
                category = cat,
                slots = timeline,
                liveResolution = live
            )
        }
    }

    private fun effectiveSlotDurationSec(prog: BroadcastProgram): Int {
        return if (prog.isCanvaImageSlide) {
            prog.slideDurationSeconds.coerceIn(5, 180)
        } else {
            // Video programs use their real duration (typically 15–60 min), minimum 30s for short ads/intros
            prog.durationSeconds.coerceIn(30, 7200)
        }
    }
}
