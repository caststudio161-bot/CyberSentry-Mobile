package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.LockPerson
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Phishing
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material.icons.filled.VpnLock
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Badge
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ActiveSubAccountSession
import com.example.data.model.CyberNavDestination
import com.example.ui.i18n.CyberStrings
import com.example.ui.theme.BrandHudFontFamily
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.MonoFontFamily

data class NavTabItem(
    val destination: CyberNavDestination,
    val label: String,
    val shortLabel: String,
    val icon: ImageVector
)

data class NavCategorySection(
    val id: String,
    val title: String,
    val defaultExpanded: Boolean,
    val items: List<NavTabItem>
)

fun buildCyberNavCategories(
    strings: CyberStrings,
    isSubAccountMode: Boolean
): List<NavCategorySection> {
    val overview = listOf(
        NavTabItem(CyberNavDestination.DASHBOARD, strings.navDashboard, strings.navDashboard, Icons.Filled.Dashboard),
        NavTabItem(CyberNavDestination.AI_ADVISOR, strings.navAiAdvisor, "AI", Icons.Filled.AutoAwesome),
        NavTabItem(CyberNavDestination.INBOX, strings.navInbox, strings.navInbox, Icons.Filled.Email)
    )
    val defense = listOf(
        NavTabItem(CyberNavDestination.ANTIVIRUS_PANEL, strings.navAntivirus, strings.navAntivirus, Icons.Filled.Security),
        NavTabItem(CyberNavDestination.SCANNED_FILES, strings.navScannedFiles, strings.navScannedFiles, Icons.Filled.FolderOpen),
        NavTabItem(CyberNavDestination.PHISHING_SCANNER, strings.navPhishingScanner, strings.navPhishingScanner, Icons.Filled.Phishing),
        NavTabItem(CyberNavDestination.CREDENTIAL_BREACH, strings.navCredentialBreach, strings.navCredentialBreachShort, Icons.Filled.LockOpen),
        NavTabItem(CyberNavDestination.THREAT_MAP, strings.navThreatMap, strings.navThreatMap, Icons.Filled.Public)
    )
    val network = listOf(
        NavTabItem(CyberNavDestination.PROTECTION_VPN, strings.navProtectionVpn, strings.navProtectionVpn, Icons.Filled.VpnLock),
        NavTabItem(CyberNavDestination.WIFI_SECURITY, strings.navWifiSecurity, "Wi-Fi", Icons.Filled.Wifi),
        NavTabItem(CyberNavDestination.NETWORK_MONITOR, strings.navNetworkMonitor, strings.navNetworkMonitor, Icons.Filled.NetworkCheck),
        NavTabItem(CyberNavDestination.APP_FIREWALL, strings.navAppFirewall, strings.navAppFirewall, Icons.Filled.Block),
        NavTabItem(CyberNavDestination.VAULT_AES256, strings.navVault, strings.navVault, Icons.Filled.EnhancedEncryption)
    )
    val devices = listOf(
        NavTabItem(CyberNavDestination.ANTI_THEFT, strings.navAntiTheft, strings.navAntiTheft, Icons.Filled.LockPerson),
        NavTabItem(CyberNavDestination.CLOUD_PC_SYNC, strings.navCloudPc, strings.navCloudPc, Icons.Filled.CloudSync),
        NavTabItem(CyberNavDestination.DESKTOP_PROTECTION, strings.navDesktopProtection, "Desktop", Icons.Filled.DesktopWindows),
        NavTabItem(CyberNavDestination.DIAGNOSTICS, strings.navDiagnostics, strings.navDiagnostics, Icons.Filled.Build),
        NavTabItem(CyberNavDestination.OBD_DIAGNOSTICS, strings.navObdDiagnostics, "OBD Base", Icons.Filled.Usb)
    )
    val accountAll = listOf(
        NavTabItem(CyberNavDestination.ACCOUNT_BILLING, strings.navAccountBilling, strings.navAccountBilling, Icons.Filled.AccountCircle),
        NavTabItem(CyberNavDestination.FAMILY_SAFETY, strings.navFamilySafety, strings.navFamilySafetyShort, Icons.Filled.FamilyRestroom),
        NavTabItem(CyberNavDestination.CYBERSENTRY_MARKET, strings.navCyberMarket, "Market", Icons.Filled.Storefront),
        NavTabItem(CyberNavDestination.CYBER_DISCOVER, strings.navCyberDiscover, "TV", Icons.Filled.Info)
    )
    // Strictly hide billing/subscriptions/main account profile and member management for Sub-Accounts
    val account = if (isSubAccountMode) {
        accountAll.filter {
            it.destination != CyberNavDestination.ACCOUNT_BILLING &&
                it.destination != CyberNavDestination.FAMILY_SAFETY
        }
    } else {
        accountAll
    }

    return listOf(
        NavCategorySection(id = "overview", title = strings.navSectionOverview, defaultExpanded = true, items = overview),
        NavCategorySection(id = "defense", title = strings.navSectionDefense, defaultExpanded = true, items = defense),
        NavCategorySection(id = "network", title = strings.navSectionNetwork, defaultExpanded = true, items = network),
        NavCategorySection(id = "devices", title = strings.navSectionDevices, defaultExpanded = false, items = devices),
        NavCategorySection(id = "account", title = strings.navSectionAccount, defaultExpanded = false, items = account)
    )
}

@Composable
fun CyberSentryDrawerContent(
    categories: List<NavCategorySection>,
    selectedDest: CyberNavDestination,
    strings: CyberStrings,
    isDesktopLayout: Boolean,
    isTabletLayout: Boolean,
    isSubAccountMode: Boolean,
    activeSubAccountSession: ActiveSubAccountSession?,
    unreadMemberRequestsCount: Int,
    onSelectDestination: (CyberNavDestination) -> Unit,
    onCloseDrawer: () -> Unit
) {
    var expandedSectionIds by rememberSaveable {
        mutableStateOf(
            categories.filter { it.defaultExpanded }.map { it.id }.toSet()
        )
    }

    // Automatically reveal the category containing the currently active destination.
    LaunchedEffect(selectedDest, categories) {
        val activeSection = categories.firstOrNull { section ->
            section.items.any { it.destination == selectedDest }
        }
        if (activeSection != null && activeSection.id !in expandedSectionIds) {
            expandedSectionIds = expandedSectionIds + activeSection.id
        }
    }

    ModalDrawerSheet(
        drawerContainerColor = CyberMidnight,
        drawerContentColor = CyberTextPrimary,
        modifier = Modifier.widthIn(max = 320.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Image(
                    painter = painterResource(id = R.drawable.cybersentry_logo),
                    contentDescription = "CyberSentry Logo",
                    modifier = Modifier.size(36.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "CYBERSENTRY",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = BrandHudFontFamily,
                            letterSpacing = 1.4.sp
                        ),
                        fontWeight = FontWeight.Bold,
                        color = CyberTextPrimary
                    )
                    Text(
                        text = when {
                            activeSubAccountSession != null ->
                                "MEMBERS (SUB-ACCOUNT) • ${activeSubAccountSession.mainOwnerName}"
                            isDesktopLayout -> "DESKTOP CONSOLE • SOC v6.0"
                            isTabletLayout -> "TABLET CONTROL CENTER • v6.0"
                            else -> "MOBILE SHIELD • SOC v6.0"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = MonoFontFamily,
                            letterSpacing = 0.7.sp
                        ),
                        color = if (activeSubAccountSession != null) CyberAmber else CyberCyan,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = onCloseDrawer,
                modifier = Modifier.testTag("close_drawer_menu_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = strings.drawerCloseMenuDesc,
                    tint = CyberCyan
                )
            }
        }

        if (activeSubAccountSession != null) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CyberAmber.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, CyberAmber.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .testTag("drawer_subaccount_linked_badge")
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "Members (Sub-Account) — Linked to: ${activeSubAccountSession.mainOwnerName}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = CyberAmber
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${strings.drawerSubAccountDeviceLimitPrefix} • ${
                            activeSubAccountSession.boundDeviceName.ifBlank { strings.drawerSubAccountAssignedFallback }
                        }",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberTextSecondary
                    )
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = CyberBorder)

        LazyColumn(
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            categories.forEach { section ->
                item(key = "section_${section.id}") {
                    val isExpanded = section.id in expandedSectionIds
                    val chevronRotation by animateFloatAsState(
                        targetValue = if (isExpanded) 0f else -90f,
                        label = "section_chevron_${section.id}"
                    )
                    val sectionHasUnread = !isSubAccountMode &&
                        unreadMemberRequestsCount > 0 &&
                        section.items.any {
                            it.destination == CyberNavDestination.INBOX ||
                                it.destination == CyberNavDestination.FAMILY_SAFETY
                        }
                    val sectionContainsSelected = section.items.any { it.destination == selectedDest }

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    expandedSectionIds = if (isExpanded) {
                                        expandedSectionIds - section.id
                                    } else {
                                        expandedSectionIds + section.id
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("drawer_section_${section.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = section.title.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = MonoFontFamily,
                                    letterSpacing = 1.sp
                                ),
                                fontWeight = FontWeight.Bold,
                                color = if (sectionContainsSelected) CyberCyan else CyberTextSecondary,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (!isExpanded && sectionHasUnread) {
                                    Badge(
                                        containerColor = CyberCrimson,
                                        contentColor = Color.White,
                                        modifier = Modifier.testTag("drawer_section_badge_${section.id}")
                                    ) {
                                        Text(unreadMemberRequestsCount.coerceAtMost(99).toString())
                                    }
                                } else {
                                    Text(
                                        text = section.items.size.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberTextSecondary.copy(alpha = 0.7f)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Filled.ExpandMore,
                                    contentDescription = if (isExpanded) {
                                        "${strings.drawerCollapseSectionDesc}: ${section.title}"
                                    } else {
                                        "${strings.drawerExpandSectionDesc}: ${section.title}"
                                    },
                                    tint = if (sectionContainsSelected) CyberCyan else CyberTextSecondary,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .rotate(chevronRotation)
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = isExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                section.items.forEach { item ->
                                    val selected = selectedDest == item.destination
                                    val showUnreadMemberBadge = !isSubAccountMode &&
                                        unreadMemberRequestsCount > 0 &&
                                        (item.destination == CyberNavDestination.INBOX ||
                                            item.destination == CyberNavDestination.FAMILY_SAFETY)
                                    NavigationDrawerItem(
                                        icon = {
                                            Icon(
                                                imageVector = item.icon,
                                                contentDescription = null,
                                                tint = if (selected) CyberObsidian else CyberCyan
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = item.label,
                                                color = if (selected) CyberObsidian else CyberTextPrimary,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        badge = if (showUnreadMemberBadge) {
                                            {
                                                Badge(
                                                    containerColor = CyberCrimson,
                                                    contentColor = Color.White,
                                                    modifier = Modifier.testTag(
                                                        "drawer_unread_badge_${item.destination.name.lowercase()}"
                                                    )
                                                ) {
                                                    Text(unreadMemberRequestsCount.coerceAtMost(99).toString())
                                                }
                                            }
                                        } else {
                                            null
                                        },
                                        selected = selected,
                                        onClick = { onSelectDestination(item.destination) },
                                        colors = NavigationDrawerItemDefaults.colors(
                                            selectedContainerColor = CyberCyan,
                                            unselectedContainerColor = Color.Transparent
                                        ),
                                        modifier = Modifier.testTag(
                                            "drawer_item_${item.destination.name.lowercase()}"
                                        )
                                    )
                                }
                            }
                        }

                        HorizontalDivider(
                            color = CyberBorder.copy(alpha = 0.45f),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            item {
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
