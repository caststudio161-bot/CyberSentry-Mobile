package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CalendarViewWeek
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberViolet
import java.util.Locale

/**
 * Multi-Channel TV Schedule Grid (EPG) rendered inside the Admin Studio.
 * Displays synchronized wall-clock program blocks across all CyberSentry TV thematic categories
 * (CH-01 ALL, CH-02 SEC, CH-03 FIX, CH-04 VPN, CH-05 SOC), live progress into the currently airing
 * video (e.g. +15m of a 16:00 show), original spoken language badges, and one-tap channel tuning
 * or quick-scheduling into the Playlist Manager.
 */
@Composable
fun AdminTvScheduleGridSection(
    epgRows: List<ChannelEpgRow>,
    selectedCategory: TvBroadcastCategory,
    nowSecOfDay: Int,
    isPl: Boolean,
    onTuneChannel: (TvBroadcastCategory) -> Unit,
    onQuickScheduleSlot: (TvBroadcastCategory, String) -> Unit
) {
    val nowLabel = BroadcastScheduleClockEngine.formatSecOfDay(nowSecOfDay)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_tv_schedule_grid")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Filled.CalendarViewWeek,
                    contentDescription = null,
                    tint = CyberCyan,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isPl) "Siatka ramówki EPG (czas rzeczywisty)" else "Live EPG TV Schedule Grid",
                    style = MaterialTheme.typography.labelLarge,
                    color = CyberTextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Surface(
                color = CyberCrimson.copy(alpha = 0.22f),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, CyberCrimson)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(CyberCrimson)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (isPl) "TERAZ $nowLabel" else "NOW $nowLabel",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        Text(
            text = if (isPl) {
                "Każdy kanał emituje wideo zsynchronizowane z zegarem (np. wejście o 16:15 uruchamia program z 16:00 od 15. minuty). Dotknij kanału, aby przełączyć, lub + aby zaplanować własny slot."
            } else {
                "Each channel airs clock-synchronized video (joining at 4:15 PM starts a 4:00 PM show at minute 15). Tap a channel to tune in or + to pin a studio slot."
            },
            style = MaterialTheme.typography.bodySmall,
            color = CyberTextSecondary
        )
        Spacer(Modifier.height(10.dp))

        epgRows.forEach { row ->
            val isCurrentChannel = row.category == selectedCategory
            val liveSlot = row.liveResolution.activeSlot
            val elapsedText = BroadcastScheduleClockEngine.formatElapsedLabel(row.liveResolution.elapsedSec, isPl)
            val horizontalState = rememberScrollState()

            Surface(
                color = CyberObsidian,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (isCurrentChannel) CyberEmerald else CyberBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .testTag("epg_channel_row_${row.category.name.lowercase()}")
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    // Channel Row Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = { onTuneChannel(row.category) },
                            color = if (isCurrentChannel) CyberEmerald.copy(alpha = 0.2f) else CyberViolet.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (isCurrentChannel) CyberEmerald else CyberCyan.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LiveTv,
                                    contentDescription = null,
                                    tint = if (isCurrentChannel) CyberEmerald else CyberCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = "${row.category.channelCode} • ${if (isPl) row.category.labelPl else row.category.labelEn}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CyberTextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${liveSlot.timeRangeLabel} • $elapsedText",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isCurrentChannel) CyberEmerald else CyberAmber,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.width(8.dp))

                        // Quick pin next hour slot into Playlist Manager
                        val nextSlotTime = row.slots.getOrNull(row.liveResolution.activeSlotIndex + 1)?.startTimeLabel ?: nowLabel
                        Surface(
                            onClick = { onQuickScheduleSlot(row.category, nextSlotTime) },
                            color = CyberCyan.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, CyberCyan),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("epg_quick_schedule_${row.category.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AddCircle,
                                    contentDescription = if (isPl) "Zaplanuj slot" else "Schedule slot",
                                    tint = CyberCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = nextSlotTime,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Horizontal EPG Time-Slot Blocks
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(horizontalState),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.slots.take(8).forEachIndexed { idx, slot ->
                            val isOnAir = idx == row.liveResolution.activeSlotIndex
                            val prog = slot.program
                            val blockWidth = when {
                                prog.isCanvaImageSlide -> 150.dp
                                slot.durationSec >= 2700 -> 230.dp
                                slot.durationSec >= 1200 -> 195.dp
                                else -> 165.dp
                            }
                            val slotAccent = when {
                                isOnAir -> CyberEmerald
                                slot.isPinnedSlot -> CyberAmber
                                prog.slotKind == BroadcastSlotKind.COMMERCIAL_AD -> CyberAmber
                                prog.slotKind == BroadcastSlotKind.STATION_INTRO -> CyberViolet
                                else -> CyberCyan
                            }

                            Surface(
                                onClick = {
                                    if (isOnAir) {
                                        onTuneChannel(row.category)
                                    } else {
                                        onQuickScheduleSlot(row.category, slot.startTimeLabel)
                                    }
                                },
                                color = if (isOnAir) CyberEmerald.copy(alpha = 0.14f) else Color(0xFF0A1426),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (isOnAir) CyberEmerald else slotAccent.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .width(blockWidth)
                                    .heightIn(min = 76.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Filled.Schedule,
                                                contentDescription = null,
                                                tint = slotAccent,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(Modifier.width(3.dp))
                                            Text(
                                                text = slot.timeRangeLabel,
                                                fontSize = 9.5.sp,
                                                color = slotAccent,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            if (prog.isNonEnglish) {
                                                Surface(
                                                    color = CyberAmber.copy(alpha = 0.25f),
                                                    shape = RoundedCornerShape(4.dp)
                                                ) {
                                                    Text(
                                                        text = "${prog.originalLanguageCode.uppercase(Locale.US)}•CC",
                                                        fontSize = 8.sp,
                                                        color = CyberAmber,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                            Surface(
                                                color = if (isOnAir) CyberEmerald else slotAccent.copy(alpha = 0.22f),
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = if (isOnAir) "LIVE" else if (slot.isPinnedSlot) "PIN" else "${(slot.durationSec / 60).coerceAtLeast(1)}m",
                                                    fontSize = 8.sp,
                                                    color = if (isOnAir) CyberObsidian else slotAccent,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = prog.nowWatchingTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberTextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    if (isOnAir) {
                                        Spacer(Modifier.height(5.dp))
                                        LinearProgressIndicator(
                                            progress = { row.liveResolution.progressFraction },
                                            color = CyberEmerald,
                                            trackColor = CyberBorder,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
