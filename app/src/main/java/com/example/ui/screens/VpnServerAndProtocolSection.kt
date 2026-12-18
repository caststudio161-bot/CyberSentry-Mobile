package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.VpnProtocol
import com.example.data.model.VpnServerNode
import com.example.ui.components.CyberCard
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
import com.example.ui.theme.CyberViolet

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VpnProtocolSwitcherCard(
    activeProtocol: VpnProtocol,
    vpnConnected: Boolean,
    onSelectProtocol: (VpnProtocol) -> Unit,
    modifier: Modifier = Modifier
) {
    val isPl = LocalAppLanguage.current == AppLanguage.PL

    CyberCard(
        modifier = modifier.testTag("vpn_protocol_switcher_card"),
        borderColor = CyberCyan.copy(alpha = 0.7f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Filled.Tune,
                    contentDescription = null,
                    tint = CyberCyan
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (isPl) "Przełącznik Protokołu VPN" else "VPN Protocol Switcher",
                        style = MaterialTheme.typography.titleMedium,
                        color = CyberTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (vpnConnected) {
                            if (isPl) "Zmiana protokołu przełączy aktywny tunel na żywo"
                            else "Switching protocol reconfigures your active tunnel live"
                        } else {
                            if (isPl) "Wybierz protokół transportowy i szyfrowanie tunelu"
                            else "Choose tunnel transport protocol and cipher suite"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberTextSecondary
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            StatusPill(
                text = activeProtocol.shortLabel,
                color = if (vpnConnected) CyberEmerald else CyberCyan
            )
        }

        Spacer(Modifier.height(10.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            VpnProtocol.entries.forEach { protocol ->
                val selected = protocol == activeProtocol
                val badgeColor = when (protocol) {
                    VpnProtocol.WIREGUARD -> CyberEmerald
                    VpnProtocol.AUTO -> CyberCyan
                    VpnProtocol.OPENVPN_TCP -> CyberAmber
                    VpnProtocol.IKEV2 -> CyberViolet
                    VpnProtocol.OPENVPN_UDP -> CyberCyan
                }
                FilterChip(
                    selected = selected,
                    onClick = { onSelectProtocol(protocol) },
                    label = {
                        Text(
                            text = protocol.shortLabel,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    leadingIcon = if (selected) {
                        {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = badgeColor.copy(alpha = 0.24f),
                        selectedLabelColor = badgeColor,
                        selectedLeadingIconColor = badgeColor
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = CyberBorder,
                        selectedBorderColor = badgeColor
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("vpn_protocol_chip_${protocol.name.lowercase()}")
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Surface(
            color = CyberObsidian.copy(alpha = 0.72f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CyberBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = activeProtocol.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = CyberTextPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    StatusPill(
                        text = if (isPl) activeProtocol.badgePl else activeProtocol.badgeEn,
                        color = CyberEmerald
                    )
                }
                Text(
                    text = if (isPl) activeProtocol.summaryPl else activeProtocol.summaryEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextSecondary
                )
                HorizontalDivider(color = CyberBorder.copy(alpha = 0.55f))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${if (isPl) "Transport" else "Transport"}: ${activeProtocol.transportLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${if (isPl) "Szyfr" else "Cipher"}: ${activeProtocol.cipher}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberEmerald,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "MTU: ${activeProtocol.mtu}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberTextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun VpnServerLocationListCard(
    vpnServers: List<VpnServerNode>,
    selectedServer: VpnServerNode,
    vpnProbing: Boolean,
    vpnConnected: Boolean,
    activeProtocol: VpnProtocol,
    onSelectVpnServer: (VpnServerNode) -> Unit,
    onSelectFastestServer: () -> Unit,
    onProbeVpnServers: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    var searchQuery by remember { mutableStateOf("") }
    var selectedRegion by remember { mutableStateOf("All") }
    var sortByPing by remember { mutableStateOf(true) }
    var showAllServers by remember { mutableStateOf(false) }

    val regions = remember(vpnServers) {
        listOf("All") + vpnServers.map { it.region }.distinct()
    }

    val filteredServers = remember(vpnServers, searchQuery, selectedRegion, sortByPing) {
        val q = searchQuery.trim().lowercase()
        vpnServers
            .filter { server ->
                val matchesRegion = selectedRegion == "All" || server.region == selectedRegion
                val matchesQuery = q.isEmpty() ||
                    server.city.lowercase().contains(q) ||
                    server.country.lowercase().contains(q) ||
                    server.countryCode.lowercase().contains(q) ||
                    server.region.lowercase().contains(q)
                matchesRegion && matchesQuery
            }
            .sortedWith(
                if (sortByPing) {
                    compareBy<VpnServerNode> { it.latencyMs }.thenBy { it.loadPercent }
                } else {
                    compareBy<VpnServerNode> { it.loadPercent }.thenBy { it.latencyMs }
                }
            )
    }

    val visibleServers = remember(filteredServers, showAllServers, searchQuery) {
        if (showAllServers || searchQuery.isNotBlank() || filteredServers.size <= 7) {
            filteredServers
        } else {
            filteredServers.take(7)
        }
    }

    val fastestServer = remember(vpnServers) {
        vpnServers.filter { it.online }.minByOrNull { it.latencyMs }
    }

    CyberCard(
        modifier = modifier.testTag("vpn_server_location_list_card"),
        borderColor = CyberBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Filled.Public,
                    contentDescription = null,
                    tint = CyberCyan
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (isPl) "Lokalizacje Serwerów VPN" else "VPN Server Locations",
                        style = MaterialTheme.typography.titleMedium,
                        color = CyberTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isPl) {
                            "${vpnServers.size} węzłów globalnych • pomiar pingu TCP na żywo"
                        } else {
                            "${vpnServers.size} global nodes • live TCP ping latency"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberTextSecondary
                    )
                }
            }
            StatusPill(
                text = "${selectedServer.countryCode} • ${selectedServer.latencyMs} ms",
                color = latencyColor(selectedServer.latencyMs)
            )
        }

        Spacer(Modifier.height(10.dp))

        // Quick Action Row: Fastest Server + Live Ping Refresh
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onSelectFastestServer,
                border = BorderStroke(1.dp, CyberEmerald.copy(alpha = 0.7f)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("vpn_fastest_server_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = CyberEmerald,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (fastestServer != null) {
                        if (isPl) "Najszybszy (${fastestServer.latencyMs} ms)"
                        else "Fastest (${fastestServer.latencyMs} ms)"
                    } else {
                        if (isPl) "Najszybszy serwer" else "Fastest Server"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberEmerald,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            OutlinedButton(
                onClick = onProbeVpnServers,
                enabled = !vpnProbing,
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("probe_vpn_servers_button")
            ) {
                if (vpnProbing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = CyberCyan
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isPl) "Pinguj" else "Ping All",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberCyan,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    text = if (isPl) "Szukaj miasta, kraju lub kodu (np. Poland, US, Tokyo)..."
                    else "Search city, country, or code (e.g. Warsaw, UK, Tokyo)...",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = null, tint = CyberCyan)
            },
            trailingIcon = if (searchQuery.isNotEmpty()) {
                {
                    IconButton(
                        onClick = { searchQuery = "" },
                        modifier = Modifier.testTag("vpn_server_search_clear")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = if (isPl) "Wyczyść wyszukiwanie" else "Clear search",
                            tint = CyberTextSecondary
                        )
                    }
                }
            } else null,
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyberCyan,
                unfocusedBorderColor = CyberBorder,
                focusedTextColor = CyberTextPrimary,
                unfocusedTextColor = CyberTextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("vpn_server_search_input")
        )

        Spacer(Modifier.height(8.dp))

        // Region filter chips + Sort selector
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(regions) { region ->
                val label = when {
                    region == "All" && isPl -> "Wszystkie"
                    region == "Europe" && isPl -> "Europa"
                    region == "Americas" && isPl -> "Ameryki"
                    region == "Asia-Pacific" && isPl -> "Azja i Pacyfik"
                    else -> region
                }
                FilterChip(
                    selected = selectedRegion == region,
                    onClick = { selectedRegion = region },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberCyan.copy(alpha = 0.22f),
                        selectedLabelColor = CyberCyan
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("vpn_region_chip_${region.lowercase().replace("-", "_")}")
                )
            }
            item {
                FilterChip(
                    selected = sortByPing,
                    onClick = { sortByPing = !sortByPing },
                    label = {
                        Text(
                            if (sortByPing) {
                                if (isPl) "Sort: Ping ↑" else "Sort: Ping ↑"
                            } else {
                                if (isPl) "Sort: Obciążenie ↑" else "Sort: Load ↑"
                            }
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberEmerald.copy(alpha = 0.20f),
                        selectedLabelColor = CyberEmerald
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("vpn_sort_mode_chip")
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        // Latency quality legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LatencyLegendDot(color = CyberEmerald, label = "< 45 ms")
            LatencyLegendDot(color = CyberAmber, label = "45–110 ms")
            LatencyLegendDot(color = CyberCrimson, label = "> 110 ms")
        }

        Spacer(Modifier.height(8.dp))

        if (filteredServers.isEmpty()) {
            Surface(
                color = CyberObsidian.copy(alpha = 0.6f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, CyberBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isPl) "Brak serwerów pasujących do „$searchQuery”."
                    else "No VPN servers match \"$searchQuery\".",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextSecondary,
                    modifier = Modifier.padding(14.dp)
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                visibleServers.forEach { server ->
                    val isSelected = server.id == selectedServer.id
                    VpnServerLocationRow(
                        server = server,
                        selected = isSelected,
                        connectedToThis = isSelected && vpnConnected,
                        protocolLabel = activeProtocol.shortLabel,
                        onClick = { onSelectVpnServer(server) }
                    )
                }
            }

            if (filteredServers.size > 7 && searchQuery.isBlank()) {
                Spacer(Modifier.height(6.dp))
                TextButton(
                    onClick = { showAllServers = !showAllServers },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("vpn_toggle_all_servers_button")
                ) {
                    Icon(
                        imageVector = if (showAllServers) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (showAllServers) {
                            if (isPl) "Pokaż mniej serwerów" else "Show Fewer Servers"
                        } else {
                            if (isPl) "Pokaż wszystkie lokalizacje (${filteredServers.size})"
                            else "Show All Locations (${filteredServers.size})"
                        },
                        color = CyberCyan,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun VpnServerLocationRow(
    server: VpnServerNode,
    selected: Boolean,
    connectedToThis: Boolean,
    protocolLabel: String,
    onClick: () -> Unit
) {
    val isPl = LocalAppLanguage.current == AppLanguage.PL
    val pingColor = latencyColor(server.latencyMs)
    val rowBorder = when {
        connectedToThis -> CyberEmerald
        selected -> CyberCyan
        else -> CyberBorder.copy(alpha = 0.7f)
    }
    val rowBg = when {
        connectedToThis -> CyberEmerald.copy(alpha = 0.12f)
        selected -> CyberCyan.copy(alpha = 0.12f)
        else -> CyberObsidian.copy(alpha = 0.65f)
    }

    Surface(
        color = rowBg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, rowBorder),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("vpn_server_row_${server.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Country code badge
            Surface(
                color = CyberMidnight,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, if (selected) rowBorder else CyberBorder)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 40.dp, height = 36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = server.countryCode.ifBlank { "GL" },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) rowBorder else CyberCyan,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // City, country, host & load bar
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${server.city}, ${server.country}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberTextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (connectedToThis) {
                        StatusPill(
                            text = if (isPl) "AKTYWNY" else "ACTIVE",
                            color = CyberEmerald
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${server.region} • $protocolLabel • ${if (isPl) "Obciążenie" else "Load"} ${server.loadPercent}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                LinearProgressIndicator(
                    progress = { (server.loadPercent.coerceIn(5, 100)) / 100f },
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = when {
                        server.loadPercent < 40 -> CyberEmerald
                        server.loadPercent < 75 -> CyberAmber
                        else -> CyberCrimson
                    },
                    trackColor = CyberBorder.copy(alpha = 0.45f)
                )
            }

            // Ping Latency Indicator (3-bar signal strength + ms pill)
            PingLatencyIndicator(
                latencyMs = server.latencyMs,
                accent = pingColor
            )

            if (selected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = if (isPl) "Wybrany serwer" else "Selected server",
                    tint = rowBorder,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun PingLatencyIndicator(
    latencyMs: Int,
    accent: Color = latencyColor(latencyMs),
    modifier: Modifier = Modifier
) {
    val activeBars = when {
        latencyMs < 45 -> 3
        latencyMs <= 110 -> 2
        else -> 1
    }

    Column(
        modifier = modifier.semantics {
            contentDescription = "Ping latency $latencyMs milliseconds"
        },
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            listOf(6.dp, 10.dp, 14.dp).forEachIndexed { idx, barHeight ->
                val lit = idx < activeBars
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(barHeight)
                        .clip(RoundedCornerShape(1.dp))
                        .background(if (lit) accent else CyberBorder.copy(alpha = 0.5f))
                )
            }
        }
        Surface(
            color = accent.copy(alpha = 0.16f),
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
        ) {
            Text(
                text = "$latencyMs ms",
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun LatencyLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = CyberTextSecondary
        )
    }
}

private fun latencyColor(latencyMs: Int): Color = when {
    latencyMs < 45 -> CyberEmerald
    latencyMs <= 110 -> CyberAmber
    else -> CyberCrimson
}
