package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarViewWeek
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.TvBroadcastConfig
import com.example.data.model.TvStudioBroadcastItem
import com.example.data.model.TvStudioItemType
import com.example.data.model.TvStudioMediaFormat
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberViolet
import kotlinx.coroutines.launch

/**
 * Admin-only Canva, TV Schedule Grid (EPG) & Playlist Manager Studio Card.
 * Strictly visible ONLY when authenticated with verified Google admin account skolawa8@gmail.com.
 *
 * Tabs:
 *  0) Playlist Manager — add, edit, reorder (up/down), filter by category, toggle, play now, delete
 *  1) TV Schedule Grid (EPG) — live multi-channel wall-clock timeline across all categories
 *  2) Canva Station Ident — station backdrop graphic, ident theme, featured premiere banner
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CyberSentryTvAdminStudioCard(
    isPl: Boolean,
    broadcastConfig: TvBroadcastConfig,
    studioItems: List<TvStudioBroadcastItem>,
    epgRows: List<ChannelEpgRow>,
    selectedCategory: TvBroadcastCategory,
    nowSecOfDay: Int,
    onTuneChannel: (TvBroadcastCategory) -> Unit,
    onBackdropUpdated: (Bitmap?) -> Unit,
    onPreviewBumper: () -> Unit,
    onPublishBranding: (
        canvaGraphicUrl: String,
        themeIndex: Int,
        featuredPromoTime: String,
        featuredPromoTitle: String,
        onResult: (Result<Unit>) -> Unit
    ) -> Unit,
    onAddStudioItem: (
        title: String,
        subtitle: String,
        itemType: TvStudioItemType,
        mediaFormat: TvStudioMediaFormat,
        mediaUrl: String,
        category: String,
        airTime: String,
        durationSeconds: Int,
        onResult: (Result<Unit>) -> Unit
    ) -> Unit,
    onUpdateStudioItem: (
        itemId: String,
        title: String,
        subtitle: String,
        itemType: TvStudioItemType,
        mediaFormat: TvStudioMediaFormat,
        mediaUrl: String,
        category: String,
        airTime: String,
        durationSeconds: Int,
        enabled: Boolean,
        orderIndex: Int,
        onResult: (Result<Unit>) -> Unit
    ) -> Unit,
    onMoveStudioItemOrder: (itemId: String, moveUp: Boolean) -> Unit,
    onToggleStudioItem: (itemId: String, enabled: Boolean) -> Unit,
    onDeleteStudioItem: (itemId: String) -> Unit,
    onPlayStudioItemNow: (TvStudioBroadcastItem) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var studioTab by remember { mutableIntStateOf(0) } // 0 = Playlist Manager, 1 = TV Schedule Grid (EPG), 2 = Canva Ident
    var playlistCategoryFilter by remember { mutableStateOf(TvBroadcastCategory.ALL) }

    // Station Branding state
    var adminCanvaUrlInput by remember(broadcastConfig.canvaGraphicUrl) { mutableStateOf(broadcastConfig.canvaGraphicUrl) }
    var adminThemeInput by remember(broadcastConfig.themeIndex) { mutableIntStateOf(broadcastConfig.themeIndex) }
    var adminPromoTimeInput by remember(broadcastConfig.featuredPromoTime) {
        mutableStateOf(broadcastConfig.featuredPromoTime.ifBlank { "16:00 • 4:00 PM" })
    }
    var adminPromoTitleInput by remember(broadcastConfig.featuredPromoTitle) {
        mutableStateOf(broadcastConfig.featuredPromoTitle.ifBlank { "How Fix Your Screen — Live Repair & Protection Desk" })
    }

    // Add / Edit Playlist Slot Form State
    var editingItem by remember { mutableStateOf<TvStudioBroadcastItem?>(null) }
    var newItemType by remember { mutableStateOf(TvStudioItemType.STATION_INTRO) }
    var newMediaFormat by remember { mutableStateOf(TvStudioMediaFormat.CANVA_IMAGE) }
    var newCategory by remember { mutableStateOf(TvBroadcastCategory.ALL) }
    var newTitle by remember { mutableStateOf("") }
    var newSubtitle by remember { mutableStateOf("") }
    var newMediaUrl by remember { mutableStateOf("") }
    var newAirTime by remember { mutableStateOf("AUTO") }
    var newDurationSec by remember { mutableStateOf("10") }

    var adminSyncStatus by remember {
        mutableStateOf(
            if (isPl) "Studio Admina (skolawa8@gmail.com) • Siatka EPG, menadżer playlisty i oprawa Canva"
            else "Admin Studio (skolawa8@gmail.com) • EPG Schedule Grid, Playlist Manager & Canva Ident"
        )
    }

    fun resetForm() {
        editingItem = null
        newTitle = ""
        newSubtitle = ""
        newMediaUrl = ""
        newAirTime = "AUTO"
        newDurationSec = if (newMediaFormat == TvStudioMediaFormat.VIDEO_STREAM) "1800" else "10"
    }

    fun beginEdit(item: TvStudioBroadcastItem) {
        editingItem = item
        newItemType = item.itemTypeEnum()
        newMediaFormat = item.mediaFormatEnum()
        newCategory = TvBroadcastCategory.entries.firstOrNull { it.name == item.category } ?: TvBroadcastCategory.ALL
        newTitle = item.title
        newSubtitle = item.subtitle
        newMediaUrl = item.mediaUrl
        newAirTime = item.airTime.ifBlank { "AUTO" }
        newDurationSec = item.durationSeconds.toString()
        studioTab = 0
        adminSyncStatus = if (isPl) "Edycja pozycji playlisty: ${item.title}" else "Editing playlist item: ${item.title}"
    }

    val sortedStudioItems = remember(studioItems) {
        studioItems.sortedWith(compareBy<TvStudioBroadcastItem> { it.orderIndex }.thenBy { it.createdAt?.seconds ?: 0L })
    }
    val filteredStudioItems = remember(sortedStudioItems, playlistCategoryFilter) {
        if (playlistCategoryFilter == TvBroadcastCategory.ALL) {
            sortedStudioItems
        } else {
            sortedStudioItems.filter {
                it.category == playlistCategoryFilter.name || it.category == TvBroadcastCategory.ALL.name
            }
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = CyberMidnight),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, CyberViolet),
        modifier = Modifier.testTag("admin_canva_broadcast_studio_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isPl) "Broadcast Studio & EPG (Admin)" else "Broadcast Studio & EPG (Admin)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = CyberTextPrimary
                    )
                }
                Surface(color = CyberViolet.copy(alpha = 0.25f), shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = "ADMIN",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberAmber,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = if (isPl) {
                    "Konto administratora: skolawa8@gmail.com. Zarządzaj kolejnością playlisty, planuj godziny emisji (np. 16:00) w siatce EPG i publikuj oprawę Canva dla wszystkich widzów."
                } else {
                    "Admin account: skolawa8@gmail.com. Manage playlist order, schedule exact wall-clock slots (e.g. 16:00) in the EPG grid, and publish Canva station branding."
                },
                style = MaterialTheme.typography.bodySmall,
                color = CyberTextSecondary
            )

            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = studioTab == 0,
                    onClick = { studioTab = 0 },
                    label = {
                        Text(
                            if (isPl) "Menadżer playlisty (${studioItems.size})" else "Playlist Manager (${studioItems.size})",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    leadingIcon = { Icon(Icons.Filled.PlaylistPlay, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberViolet,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("admin_studio_tab_materials")
                )
                FilterChip(
                    selected = studioTab == 1,
                    onClick = { studioTab = 1 },
                    label = {
                        Text(
                            if (isPl) "Siatka ramówki EPG" else "TV Schedule Grid",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    leadingIcon = { Icon(Icons.Filled.CalendarViewWeek, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberEmerald,
                        selectedLabelColor = CyberObsidian
                    ),
                    modifier = Modifier.testTag("admin_studio_tab_schedule_grid")
                )
                FilterChip(
                    selected = studioTab == 2,
                    onClick = { studioTab = 2 },
                    label = {
                        Text(
                            if (isPl) "Oprawa Canva" else "Canva Ident",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    leadingIcon = { Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberCyan,
                        selectedLabelColor = CyberObsidian
                    ),
                    modifier = Modifier.testTag("admin_studio_tab_branding")
                )
            }

            Spacer(Modifier.height(12.dp))

            when (studioTab) {
                0 -> {
                    // === TAB 0: PLAYLIST MANAGER (ADD / EDIT / REORDER / CATEGORY FILTER) ===
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (editingItem != null) {
                                if (isPl) "Edycja pozycji playlisty" else "Edit Playlist Slot"
                            } else {
                                if (isPl) "Dodaj pozycję do playlisty i ramówki" else "Add Item to Playlist & Schedule"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold
                        )
                        if (editingItem != null) {
                            IconButton(onClick = { resetForm() }) {
                                Icon(Icons.Filled.Close, contentDescription = "Cancel edit", tint = CyberCrimson, modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            TvStudioItemType.STATION_INTRO to (if (isPl) "Intro stacji" else "Station Intro"),
                            TvStudioItemType.COMMERCIAL_AD to (if (isPl) "Reklama / Spot" else "Commercial Ad"),
                            TvStudioItemType.CUSTOM_VIDEO to (if (isPl) "Własne wideo" else "Custom Video"),
                            TvStudioItemType.CANVA_BUMPER to (if (isPl) "Plansza Canva" else "Canva Bumper")
                        ).forEach { (type, label) ->
                            FilterChip(
                                selected = newItemType == type,
                                onClick = {
                                    newItemType = type
                                    if (type == TvStudioItemType.CUSTOM_VIDEO) {
                                        newMediaFormat = TvStudioMediaFormat.VIDEO_STREAM
                                        if (newDurationSec == "10") newDurationSec = "1800"
                                    } else if (type == TvStudioItemType.CANVA_BUMPER) {
                                        newMediaFormat = TvStudioMediaFormat.CANVA_IMAGE
                                        if (newDurationSec == "1800") newDurationSec = "10"
                                    }
                                },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberAmber,
                                    selectedLabelColor = CyberObsidian
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = newMediaFormat == TvStudioMediaFormat.VIDEO_STREAM,
                            onClick = {
                                newMediaFormat = TvStudioMediaFormat.VIDEO_STREAM
                                if (newDurationSec == "10") newDurationSec = "1800"
                            },
                            label = { Text(if (isPl) "Wideo (HTTPS MP4/HLS)" else "Video (HTTPS MP4/HLS)", style = MaterialTheme.typography.labelSmall) },
                            leadingIcon = { Icon(Icons.Filled.Movie, contentDescription = null, modifier = Modifier.size(15.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberEmerald,
                                selectedLabelColor = CyberObsidian
                            )
                        )
                        FilterChip(
                            selected = newMediaFormat == TvStudioMediaFormat.CANVA_IMAGE,
                            onClick = {
                                newMediaFormat = TvStudioMediaFormat.CANVA_IMAGE
                                if (newDurationSec == "1800") newDurationSec = "10"
                            },
                            label = { Text(if (isPl) "Grafika Canva (PNG/JPG)" else "Canva Graphic (PNG/JPG)", style = MaterialTheme.typography.labelSmall) },
                            leadingIcon = { Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(15.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberViolet,
                                selectedLabelColor = Color.White
                            )
                        )
                    }

                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TvBroadcastCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = newCategory == cat,
                                onClick = { newCategory = cat },
                                label = { Text(if (isPl) cat.labelPl else cat.labelEn, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberCyan.copy(alpha = 0.25f),
                                    selectedLabelColor = CyberCyan
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text(if (isPl) "Tytuł w ramówce (np. How Fix Your Screen)" else "Schedule Title (e.g. How Fix Your Screen)", color = CyberTextSecondary) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("studio_item_title_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberViolet,
                            unfocusedBorderColor = CyberBorder,
                            focusedTextColor = CyberTextPrimary,
                            unfocusedTextColor = CyberTextPrimary
                        )
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = newSubtitle,
                        onValueChange = { newSubtitle = it },
                        label = { Text(if (isPl) "Opis na pasku dolnym (opcjonalnie)" else "Lower-third description (optional)", color = CyberTextSecondary) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CyberBorder,
                            focusedTextColor = CyberTextPrimary,
                            unfocusedTextColor = CyberTextPrimary
                        )
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = newMediaUrl,
                        onValueChange = { newMediaUrl = it },
                        label = {
                            Text(
                                if (newMediaFormat == TvStudioMediaFormat.CANVA_IMAGE) {
                                    if (isPl) "Link HTTPS do grafiki Canva (PNG/JPG)" else "Canva Graphic Export URL (HTTPS PNG/JPG)"
                                } else {
                                    if (isPl) "Link HTTPS do wideo (MP4 / HLS .m3u8)" else "Video Stream URL (HTTPS MP4 / HLS .m3u8)"
                                },
                                color = CyberTextSecondary
                            )
                        },
                        placeholder = { Text("https://...", color = CyberTextSecondary.copy(alpha = 0.55f)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("studio_item_url_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberViolet,
                            unfocusedBorderColor = CyberBorder,
                            focusedTextColor = CyberTextPrimary,
                            unfocusedTextColor = CyberTextPrimary
                        )
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newAirTime,
                            onValueChange = { newAirTime = it },
                            label = { Text(if (isPl) "Godzina (np. 16:00 lub AUTO)" else "Air Time (16:00 or AUTO)", color = CyberTextSecondary) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1.1f)
                                .testTag("studio_item_airtime_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = CyberBorder,
                                focusedTextColor = CyberTextPrimary,
                                unfocusedTextColor = CyberTextPrimary
                            )
                        )
                        OutlinedTextField(
                            value = newDurationSec,
                            onValueChange = { raw -> newDurationSec = raw.filter { it.isDigit() }.take(4) },
                            label = { Text(if (isPl) "Czas (sek)" else "Duration (sec)", color = CyberTextSecondary) },
                            singleLine = true,
                            modifier = Modifier.weight(0.9f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = CyberBorder,
                                focusedTextColor = CyberTextPrimary,
                                unfocusedTextColor = CyberTextPrimary
                            )
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(text = adminSyncStatus, style = MaterialTheme.typography.labelSmall, color = CyberEmerald)
                    Spacer(Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val cleanTitle = newTitle.trim()
                                val cleanUrl = newMediaUrl.trim()
                                if (cleanTitle.isBlank()) {
                                    adminSyncStatus = if (isPl) "Podaj tytuł materiału do ramówki." else "Enter a title for the studio item."
                                    return@Button
                                }
                                if (!BroadcastFeedVault.isSafeHttpsMediaUrl(cleanUrl)) {
                                    adminSyncStatus = if (isPl) "Adres materiału musi zaczynać się od https://." else "Media URL must be a valid public https:// URL."
                                    return@Button
                                }
                                val duration = (newDurationSec.toIntOrNull() ?: if (newMediaFormat == TvStudioMediaFormat.VIDEO_STREAM) 1800 else 10)
                                    .coerceIn(3, 7200)
                                val airTimeClean = newAirTime.trim().ifBlank { "AUTO" }
                                val targetEdit = editingItem
                                if (targetEdit != null) {
                                    adminSyncStatus = if (isPl) "Zapisywanie zmian w playliście..." else "Saving playlist changes..."
                                    onUpdateStudioItem(
                                        targetEdit.id,
                                        cleanTitle,
                                        newSubtitle.trim(),
                                        newItemType,
                                        newMediaFormat,
                                        cleanUrl,
                                        newCategory.name,
                                        airTimeClean,
                                        duration,
                                        targetEdit.enabled,
                                        targetEdit.orderIndex
                                    ) { res ->
                                        if (res.isSuccess) {
                                            resetForm()
                                            adminSyncStatus = if (isPl) "Zaktualizowano pozycję w playliście!" else "Playlist item updated live!"
                                        } else {
                                            adminSyncStatus = res.exceptionOrNull()?.localizedMessage ?: "Update failed"
                                        }
                                    }
                                } else {
                                    adminSyncStatus = if (isPl) "Dodawanie materiału do ramówki w chmurze..." else "Adding studio material to live schedule..."
                                    onAddStudioItem(
                                        cleanTitle,
                                        newSubtitle.trim(),
                                        newItemType,
                                        newMediaFormat,
                                        cleanUrl,
                                        newCategory.name,
                                        airTimeClean,
                                        duration
                                    ) { res ->
                                        if (res.isSuccess) {
                                            resetForm()
                                            adminSyncStatus = if (isPl) "Dodano materiał do emisji na żywo!" else "Material added to live broadcast lineup!"
                                        } else {
                                            adminSyncStatus = res.exceptionOrNull()?.localizedMessage ?: "Failed to add item"
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberObsidian),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("admin_add_studio_item_button")
                        ) {
                            Icon(
                                imageVector = if (editingItem != null) Icons.Filled.Save else Icons.Filled.AddCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (editingItem != null) {
                                    if (isPl) "Zapisz zmiany" else "Save Changes"
                                } else {
                                    if (isPl) "Dodaj do playlisty" else "Add to Playlist"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = { CanvaBroadcastBridge.openCanvaStudio(context) },
                            border = BorderStroke(1.dp, CyberCyan),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("canva_open_studio_button")
                        ) {
                            Icon(Icons.Filled.OpenInNew, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isPl) "Otwórz Canva" else "Open Canva", color = CyberCyan)
                        }
                    }

                    // Existing studio playlist queue with category filter + Up/Down reordering + Edit
                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = CyberBorder)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (isPl) "Kolejka playlisty studia (${filteredStudioItems.size}/${sortedStudioItems.size})" else "Studio Playlist Queue (${filteredStudioItems.size}/${sortedStudioItems.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = CyberAmber,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TvBroadcastCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = playlistCategoryFilter == cat,
                                onClick = { playlistCategoryFilter = cat },
                                label = { Text(cat.channelCode, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberAmber.copy(alpha = 0.25f),
                                    selectedLabelColor = CyberAmber
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    if (filteredStudioItems.isEmpty()) {
                        Text(
                            text = if (isPl) {
                                "Brak własnych pozycji dla tego kanału — dodaj wideo, reklamę lub intro powyżej albo zaplanuj slot w zakładce Siatka ramówki EPG."
                            } else {
                                "No custom studio items for this channel yet — add a video, ad, or intro above or pick a slot in TV Schedule Grid."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                    } else {
                        filteredStudioItems.forEachIndexed { visibleIdx, item ->
                            val globalIdx = sortedStudioItems.indexOfFirst { it.id == item.id }
                            val typeBadge = when (item.itemTypeEnum()) {
                                TvStudioItemType.STATION_INTRO -> "INTRO"
                                TvStudioItemType.COMMERCIAL_AD -> if (isPl) "REKLAMA" else "AD"
                                TvStudioItemType.CANVA_BUMPER -> "CANVA"
                                TvStudioItemType.CUSTOM_VIDEO -> "VIDEO"
                            }
                            val catCode = TvBroadcastCategory.entries.firstOrNull { it.name == item.category }?.channelCode ?: "CH-01"
                            val iconVec = when (item.itemTypeEnum()) {
                                TvStudioItemType.COMMERCIAL_AD -> Icons.Filled.Campaign
                                TvStudioItemType.CANVA_BUMPER -> Icons.Filled.Slideshow
                                else -> Icons.Filled.Movie
                            }

                            Surface(
                                color = CyberObsidian,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (editingItem?.id == item.id) CyberAmber else if (item.enabled) CyberViolet else CyberBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .testTag("admin_studio_item_${item.id}")
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(iconVec, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "#${visibleIdx + 1} • ${item.title}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = CyberTextPrimary,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val durLabel = if (item.durationSeconds >= 60) {
                                                "${item.durationSeconds / 60} min"
                                            } else {
                                                "${item.durationSeconds}s"
                                            }
                                            Text(
                                                text = "$typeBadge • $catCode • ${item.airTime} • $durLabel",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CyberCyan,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Switch(
                                            checked = item.enabled,
                                            onCheckedChange = { checked -> onToggleStudioItem(item.id, checked) },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = CyberEmerald,
                                                checkedTrackColor = CyberEmerald.copy(alpha = 0.35f)
                                            )
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = { onMoveStudioItemOrder(item.id, true) },
                                            enabled = globalIdx > 0,
                                            modifier = Modifier.testTag("studio_move_up_${item.id}")
                                        ) {
                                            Icon(
                                                Icons.Filled.ArrowUpward,
                                                contentDescription = if (isPl) "Przesuń wyżej" else "Move up",
                                                tint = if (globalIdx > 0) CyberCyan else CyberBorder,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onMoveStudioItemOrder(item.id, false) },
                                            enabled = globalIdx in 0 until sortedStudioItems.lastIndex,
                                            modifier = Modifier.testTag("studio_move_down_${item.id}")
                                        ) {
                                            Icon(
                                                Icons.Filled.ArrowDownward,
                                                contentDescription = if (isPl) "Przesuń niżej" else "Move down",
                                                tint = if (globalIdx in 0 until sortedStudioItems.lastIndex) CyberCyan else CyberBorder,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { beginEdit(item) },
                                            modifier = Modifier.testTag("studio_edit_${item.id}")
                                        ) {
                                            Icon(
                                                Icons.Filled.Edit,
                                                contentDescription = if (isPl) "Edytuj pozycję" else "Edit item",
                                                tint = CyberAmber,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onPlayStudioItemNow(item) },
                                            modifier = Modifier.testTag("studio_play_now_${item.id}")
                                        ) {
                                            Icon(
                                                Icons.Filled.PlayArrow,
                                                contentDescription = if (isPl) "Odtwórz teraz" else "Play now",
                                                tint = CyberEmerald,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteStudioItem(item.id) },
                                            modifier = Modifier.testTag("studio_delete_${item.id}")
                                        ) {
                                            Icon(
                                                Icons.Filled.Delete,
                                                contentDescription = if (isPl) "Usuń materiał" else "Delete item",
                                                tint = CyberCrimson,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // === TAB 1: MULTI-CHANNEL TV SCHEDULE GRID (EPG) ===
                    AdminTvScheduleGridSection(
                        epgRows = epgRows,
                        selectedCategory = selectedCategory,
                        nowSecOfDay = nowSecOfDay,
                        isPl = isPl,
                        onTuneChannel = onTuneChannel,
                        onQuickScheduleSlot = { cat, timeSlot ->
                            editingItem = null
                            newCategory = cat
                            newAirTime = timeSlot
                            newItemType = TvStudioItemType.CUSTOM_VIDEO
                            newMediaFormat = TvStudioMediaFormat.VIDEO_STREAM
                            newDurationSec = "1800"
                            studioTab = 0
                            adminSyncStatus = if (isPl) {
                                "Wybrano slot $timeSlot w kanale ${cat.channelCode} — dodaj tytuł i link HTTPS."
                            } else {
                                "Selected slot $timeSlot on ${cat.channelCode} — enter title & HTTPS URL."
                            }
                        }
                    )
                }

                else -> {
                    // === TAB 2: CANVA STATION IDENT & FEATURED PROMO ===
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            if (isPl) "Oprawa Cyan News" else "Cyan News Ident",
                            if (isPl) "Oprawa Violet SOC" else "Violet SOC Ident",
                            if (isPl) "Oprawa Amber Live" else "Amber Breaking Desk"
                        ).forEachIndexed { idx, label ->
                            FilterChip(
                                selected = adminThemeInput == idx,
                                onClick = { adminThemeInput = idx },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberViolet,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = adminCanvaUrlInput,
                        onValueChange = { adminCanvaUrlInput = it },
                        label = {
                            Text(
                                if (isPl) "Link do tła oprawy Canva (HTTPS PNG/JPG)" else "Canva Station Backdrop URL (HTTPS PNG/JPG)",
                                color = CyberTextSecondary
                            )
                        },
                        placeholder = { Text("https://images.canva.com/...", color = CyberTextSecondary.copy(alpha = 0.55f)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("canva_broadcast_url_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberViolet,
                            unfocusedBorderColor = CyberBorder,
                            focusedTextColor = CyberTextPrimary,
                            unfocusedTextColor = CyberTextPrimary
                        )
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = adminPromoTimeInput,
                            onValueChange = { adminPromoTimeInput = it },
                            label = { Text(if (isPl) "Godzina zapowiedzi" else "Promo Time", color = CyberTextSecondary) },
                            singleLine = true,
                            modifier = Modifier.weight(0.42f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = CyberBorder,
                                focusedTextColor = CyberTextPrimary,
                                unfocusedTextColor = CyberTextPrimary
                            )
                        )
                        OutlinedTextField(
                            value = adminPromoTitleInput,
                            onValueChange = { adminPromoTitleInput = it },
                            label = { Text(if (isPl) "Zapowiedź programu" else "Featured Show Promo", color = CyberTextSecondary) },
                            singleLine = true,
                            modifier = Modifier.weight(0.58f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = CyberBorder,
                                focusedTextColor = CyberTextPrimary,
                                unfocusedTextColor = CyberTextPrimary
                            )
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(text = adminSyncStatus, style = MaterialTheme.typography.labelSmall, color = CyberEmerald)
                    Spacer(Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val cleanUrl = adminCanvaUrlInput.trim()
                                adminSyncStatus = if (isPl) "Publikowanie oprawy Canva w chmurze..." else "Publishing Canva branding to broadcast cloud..."
                                scope.launch {
                                    if (cleanUrl.isNotEmpty()) {
                                        val bmpRes = CanvaBroadcastBridge.fetchCanvaGraphicBitmap(cleanUrl)
                                        if (bmpRes.isFailure) {
                                            adminSyncStatus = if (isPl) {
                                                "Błąd grafiki Canva: ${bmpRes.exceptionOrNull()?.localizedMessage}"
                                            } else {
                                                "Canva asset error: ${bmpRes.exceptionOrNull()?.localizedMessage}"
                                            }
                                            return@launch
                                        }
                                        onBackdropUpdated(bmpRes.getOrNull())
                                    } else {
                                        onBackdropUpdated(null)
                                    }
                                    onPublishBranding(
                                        cleanUrl,
                                        adminThemeInput,
                                        adminPromoTimeInput,
                                        adminPromoTitleInput
                                    ) { saveRes ->
                                        adminSyncStatus = if (saveRes.isSuccess) {
                                            onPreviewBumper()
                                            if (isPl) "Opublikowano oprawę Canva na żywo!" else "Published Canva station branding live!"
                                        } else {
                                            saveRes.exceptionOrNull()?.localizedMessage ?: "Publish failed"
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberViolet, contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("canva_sync_button")
                        ) {
                            Text(if (isPl) "Opublikuj oprawę Canva" else "Publish Canva Branding", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = onPreviewBumper,
                            border = BorderStroke(1.dp, CyberEmerald),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("tv_preview_bumper_button")
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isPl) "Podgląd przejścia" else "Preview Ident", color = CyberEmerald)
                        }
                    }
                }
            }
        }
    }
}
