package com.nothing.vpn.ui.screens

import androidx.compose.foundation.border
import com.nothing.vpn.ui.components.FastestFlag
import com.nothing.vpn.ui.components.NothingIcons
import com.nothing.vpn.ui.components.NothingPill
import com.nothing.vpn.ui.theme.NothingInkMuted
import com.nothing.vpn.ui.theme.NothingLine2
import com.nothing.vpn.ui.theme.NothingAccentText
import com.nothing.vpn.ui.theme.NothingWarning
import com.nothing.vpn.ui.components.nothingDashedBorder
import com.nothing.vpn.ui.components.NothingDotGlyph
import com.nothing.vpn.ui.components.NothingSegmentedBar
import com.nothing.vpn.ui.components.NothingPrimaryButton
import com.nothing.vpn.ui.theme.NothingSurface
import com.nothing.vpn.ui.theme.NothingError
import com.nothing.vpn.ui.theme.NothingDisplayInk
import com.nothing.vpn.ui.theme.NothingDesignMotion
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.expandVertically
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedVisibility
import com.nothing.vpn.ui.theme.NothingDialog
import com.nothing.vpn.ui.theme.NothingText
import com.nothing.vpn.ui.theme.NothingRadius
import com.nothing.vpn.ui.theme.NothingStroke
import com.nothing.vpn.ui.theme.NothingSpace
import com.nothing.vpn.ui.theme.NothingSizes
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.nothing.vpn.data.ServerEntity
import com.nothing.vpn.data.ServerCategory
import com.nothing.vpn.data.SubscriptionEntity
import com.nothing.vpn.data.categoryLabel
import androidx.compose.runtime.SideEffect
import androidx.compose.material3.IconButton
import androidx.compose.ui.text.style.TextOverflow
import java.util.Locale
import com.nothing.vpn.data.favoriteKey
import com.nothing.vpn.ui.components.NothingTopSquareButton
import com.nothing.vpn.ui.components.NothingDottedDivider
import com.nothing.vpn.ui.components.NothingPillTabRow
import com.nothing.vpn.ui.theme.NothingScreenPadding
import com.nothing.vpn.ui.theme.NothingInk
import com.nothing.vpn.ui.theme.NothingInkSecondary
import com.nothing.vpn.ui.theme.NothingBorder
import com.nothing.vpn.ui.theme.NothingCanvas
import com.nothing.vpn.ui.theme.NothingInvertedSurface
import com.nothing.vpn.ui.theme.NothingOnCanvas
import com.nothing.vpn.ui.theme.NothingOnInvertedSurface
import com.nothing.vpn.ui.theme.NothingSurfaceElevated
import com.nothing.vpn.ui.theme.NothingTopBtnBorder
import com.nothing.vpn.ui.theme.NothingTopBtnFill

@Composable
fun CountryServerListScreen(
    servers: List<ServerEntity>,
    categories: List<ServerCategory> = listOf(
        ServerCategory(ServerCategory.ALL_KEY, "All"),
        ServerCategory(ServerCategory.DEFAULT_KEY, "Default")
    ),
    selectedCategoryKey: String = ServerCategory.ALL_KEY,
    bottomContentPadding: Dp = 0.dp,
    onSelectCategory: (String) -> Unit = {},
    favoriteKeys: Set<String> = emptySet(),
    isTestingFastest: Boolean = false,
    isLoading: Boolean = false,
    onToggleFavorite: (ServerEntity) -> Unit = {},
    subscriptions: List<SubscriptionEntity> = emptyList(),
    onDeleteSubscription: (String) -> Unit = {},
    onCopySubscription: (String) -> Unit = {},
    onConnectFastest: (List<ServerEntity>) -> Unit = {},
    onSelectServer: (ServerEntity) -> Unit,
    onRefresh: () -> Unit,
    onOpenSettings: () -> Unit,
    addServerActions: AddServerActions,
    onPingServer: (ServerEntity) -> Unit,
    onRepingAll: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    onShareQr: (ServerEntity) -> Unit = {},
    onInspectJson: (ServerEntity) -> Unit,
    onDeleteServer: (ServerEntity) -> Unit,
    onEditServer: (ServerEntity, String) -> String? = { _, _ -> null },
    totalServerCount: Int = servers.size,
    onDeleteServersByIds: (Set<Long>) -> Unit = {},
    onDeleteDuplicates: () -> Unit = {},
    onDeleteInvalid: () -> Unit = {},
    onExportAllServers: () -> Unit = {},
    onDeleteAllServers: () -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var overflowMenuExpanded by remember { mutableStateOf(false) }
    val addServerState = rememberAddServerState()
    var isSelectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(emptySet<Long>()) }
    var sortMode by remember { mutableStateOf(ServerSortMode.Latency) }
    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var menuPage by remember { mutableStateOf("main") }
    var confirmDel by remember { mutableStateOf<ServerDelAction?>(null) }
    var deletingSubscription by remember { mutableStateOf<SubscriptionEntity?>(null) }
    var editingServer by remember { mutableStateOf<ServerEntity?>(null) }
    val searchFocus = remember { FocusRequester() }
    LaunchedEffect(searching) { if (searching) runCatching { searchFocus.requestFocus() } }

    val expanded = remember { mutableStateMapOf<String, Boolean>() }

    var favoritesOnly by remember { mutableStateOf(false) }
    val hasFavorites = favoriteKeys.isNotEmpty()
    val favOnly = favoritesOnly && hasFavorites

    val displayedServers = remember(servers, sortMode, favoriteKeys, favOnly, query) {
        val pool = (if (favOnly) servers.filter { it.favoriteKey() in favoriteKeys } else servers)
            .filter { query.isBlank() || it.countryName.contains(query, true) || it.host.contains(query, true) }
        when (sortMode) {
            ServerSortMode.Default -> pool
            ServerSortMode.Name -> pool.sortedBy { it.countryName.lowercase() }
            ServerSortMode.Protocol -> pool.sortedBy { it.protocolCore }
            ServerSortMode.Latency -> pool.sortedBy { if (it.pingMs > 0) it.pingMs else Int.MAX_VALUE }
        }
    }

    AddServerOverlays(state = addServerState, actions = addServerActions)

    var subBarHeightPx by remember { mutableStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NothingCanvas)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = NothingSizes.MaxContent)
                .fillMaxSize()
                .align(Alignment.TopCenter)
                .padding(horizontal = NothingScreenPadding)
        ) {
            if (searching) {
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = NothingSizes.TopBar),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = NothingText.Data.copy(color = NothingOnCanvas),
                        cursorBrush = SolidColor(NothingDisplayInk),
                        modifier = Modifier.weight(1f).focusRequester(searchFocus).testTag("server_search_field"),
                        decorationBox = { inner ->
                            Box {
                                if (query.isEmpty()) {
                                    Text("SEARCH SERVERS", style = NothingText.Label, color = NothingInkMuted)
                                }
                                inner()
                            }
                        }
                    )
                    NothingTopSquareButton(
                        containerColor = NothingTopBtnFill,
                        contentColor = NothingOnCanvas,
                        borderColor = NothingTopBtnBorder,
                        contentDescription = "Close search",
                        onClick = { searching = false; query = "" },
                        modifier = Modifier.testTag("server_search_close")
                    ) { tint ->
                        Icon(NothingIcons.Close, null, tint = tint, modifier = Modifier.size(NothingSizes.Icon))
                    }
                }
            } else Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = NothingSizes.TopBar),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SERVERS",
                        style = NothingText.Headline,
                        maxLines = 1,
                        color = NothingOnCanvas
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(NothingSpace.Xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NothingTopSquareButton(
                        containerColor = NothingTopBtnFill,
                        contentColor = NothingOnCanvas,
                        borderColor = NothingTopBtnBorder,
                        contentDescription = "Search servers",
                        onClick = { searching = true },
                        modifier = Modifier.testTag("server_search")
                    ) { tint ->
                        Icon(NothingIcons.Search, null, tint = tint, modifier = Modifier.size(NothingSizes.Icon))
                    }

                    AddServerButton(state = addServerState, actions = addServerActions)

                    Box {
                        NothingTopSquareButton(
                            containerColor = if (overflowMenuExpanded) NothingInvertedSurface else NothingTopBtnFill,
                            contentColor = if (overflowMenuExpanded) NothingOnInvertedSurface else NothingOnCanvas,
                            borderColor = if (overflowMenuExpanded) NothingInvertedSurface else NothingTopBtnBorder,
                            contentDescription = "More server actions",
                            onClick = { menuPage = "main"; overflowMenuExpanded = true },
                            modifier = Modifier.testTag("country_more_menu")
                        ) { tint ->
                            Icon(
                                imageVector = NothingIcons.MoreHoriz,
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(NothingSizes.Icon)
                            )
                        }

                        DropdownMenu(
                            expanded = overflowMenuExpanded,
                            onDismissRequest = { overflowMenuExpanded = false },
                            offset = DpOffset(x = 0.dp, y = 8.dp),
                            containerColor = NothingSurface,
                            shape = RoundedCornerShape(NothingRadius.Sm),
                            border = BorderStroke(NothingStroke.Hairline, NothingLine2),
                            modifier = Modifier.widthIn(min = 220.dp)
                        ) {
                            when (menuPage) {
                                "sort" -> {
                                    ServerMenuHeader("Sort") { menuPage = "main" }
                                    ServerSortMode.values().forEach { m ->
                                        ServerMenuChoice(m.label, m == sortMode) {
                                            sortMode = m
                                            overflowMenuExpanded = false
                                        }
                                    }
                                }
                                "delete" -> {
                                    ServerMenuHeader("Delete") { menuPage = "main" }
                                    val invalidCount = servers.count { it.pingMs <= 0 }
                                    val dupeCount = servers.size - servers
                                        .distinctBy { "${it.host.lowercase()}:${it.port}:${it.protocolCore.lowercase()}:${it.uuidOrPassword}" }
                                        .size
                                    ServerOverflowMenuItem(
                                        icon = NothingIcons.Delete,
                                        label = "Invalid / unreachable",
                                        color = NothingError,
                                        enabled = invalidCount > 0,
                                        trailing = { ServerMenuCount(invalidCount) },
                                        onClick = {
                                            overflowMenuExpanded = false
                                            confirmDel = ServerDelAction(
                                                "Delete $invalidCount invalid server(s)?",
                                                "These servers failed the last test or can't be turned into a working configuration.",
                                                onDeleteInvalid
                                            )
                                        }
                                    )
                                    ServerOverflowMenuItem(
                                        icon = NothingIcons.Delete,
                                        label = "Duplicates",
                                        color = NothingError,
                                        enabled = dupeCount > 0,
                                        trailing = { ServerMenuCount(dupeCount) },
                                        onClick = {
                                            overflowMenuExpanded = false
                                            confirmDel = ServerDelAction(
                                                "Delete $dupeCount duplicate(s)?",
                                                "One copy of each server is kept. The selected server is kept first.",
                                                onDeleteDuplicates
                                            )
                                        }
                                    )
                                    ServerOverflowMenuItem(
                                        icon = NothingIcons.Delete,
                                        label = "All servers",
                                        color = NothingError,
                                        onClick = {
                                            overflowMenuExpanded = false
                                            confirmDel = ServerDelAction(
                                                "Delete all servers?",
                                                "All ${servers.size} server(s) will be removed from your device. You can re-fetch from your subscription anytime.",
                                                onDeleteAllServers
                                            )
                                        }
                                    )
                                }
                                else -> {
                                    ServerOverflowMenuItem(
                                        icon = NothingIcons.Bolt,
                                        label = if (isTestingFastest) "Testing…" else "Test latency",
                                        color = NothingInk,
                                        onClick = {
                                            overflowMenuExpanded = false
                                            if (!isTestingFastest) onRepingAll()
                                        }
                                    )
                                    ServerOverflowMenuItem(
                                        icon = NothingIcons.Tune,
                                        label = "Sort",
                                        color = NothingInk,
                                        trailing = { ServerMenuChevron() },
                                        onClick = { menuPage = "sort" }
                                    )
                                    ServerOverflowMenuItem(
                                        icon = NothingIcons.Refresh,
                                        label = "Update subscription",
                                        color = NothingInk,
                                        onClick = {
                                            overflowMenuExpanded = false
                                            onRefresh()
                                        }
                                    )
                                    ServerOverflowMenuItem(
                                        icon = NothingIcons.Delete,
                                        label = "Delete",
                                        color = NothingError,
                                        trailing = { ServerMenuChevron() },
                                        onClick = { menuPage = "delete" }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(NothingSpace.Lg))

            val favTabKey = "__favorites__"
            val tabEntries = remember(categories, hasFavorites) {
                val base = categories.map { it.key to it.label }
                if (hasFavorites) base.toMutableList().apply { add(minOf(1, size), favTabKey to "Favorites") } else base
            }
            val pillIndex = if (favOnly) tabEntries.indexOfFirst { it.first == favTabKey }.coerceAtLeast(0)
            else tabEntries.indexOfFirst { it.first == selectedCategoryKey }.coerceAtLeast(0)
            NothingPillTabRow(
                tabs = tabEntries.map { it.second },
                selectedIndex = pillIndex,
                onSelectTab = { idx ->
                    val key = tabEntries.getOrNull(idx)?.first
                    if (key == favTabKey) {
                        favoritesOnly = true
                        if (selectedCategoryKey != ServerCategory.ALL_KEY) onSelectCategory(ServerCategory.ALL_KEY)
                    } else if (key != null) {
                        favoritesOnly = false
                        onSelectCategory(key)
                    }
                },
                tabTestTags = tabEntries.map { if (it.first == favTabKey) "server_category_favorites" else "server_category_${it.first.hashCode()}" },
                onLongPressTab = { idx ->
                    val key = tabEntries.getOrNull(idx)?.first
                    deletingSubscription = subscriptions.firstOrNull { it.url.trim() == key }
                }
            )

            AnimatedVisibility(
                visible = isLoading,
                enter = fadeIn(tween(NothingDesignMotion.Standard)) + expandVertically(tween(NothingDesignMotion.Standard)),
                exit = fadeOut(tween(NothingDesignMotion.Fast)) + shrinkVertically(tween(NothingDesignMotion.Fast))
            ) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().padding(top = NothingSpace.Sm).height(NothingSizes.Spinner),
                    color = NothingDisplayInk,
                    trackColor = NothingBorder
                )
            }

            if (isSelectionMode) {
                Spacer(modifier = Modifier.height(NothingSpace.Md))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = com.nothing.vpn.ui.theme.NothingBar.CardShape,
                    color = com.nothing.vpn.ui.theme.NothingBar.Fill,
                    border = BorderStroke(NothingStroke.Hairline, com.nothing.vpn.ui.theme.NothingBar.Border)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = NothingSpace.Xl, vertical = NothingSpace.Md),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${selectedIds.size} SELECTED",
                            style = NothingText.Label,
                            color = NothingInk
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(NothingSpace.Sm)) {
                            TextButton(
                                onClick = {
                                    isSelectionMode = false
                                    selectedIds = emptySet()
                                }
                            ) {
                                Text("CANCEL", style = NothingText.ButtonSmall, color = NothingInkSecondary)
                            }
                            NothingPrimaryButton(
                                onClick = {
                                    if (selectedIds.isNotEmpty()) {
                                        onDeleteServersByIds(selectedIds)
                                    }
                                    isSelectionMode = false
                                    selectedIds = emptySet()
                                },
                                enabled = selectedIds.isNotEmpty()
                            ) {
                                Text("DELETE", style = NothingText.ButtonSmall)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(NothingSpace.Lg))

            val isDefaultCategory = selectedCategoryKey == ServerCategory.DEFAULT_KEY

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("server_lazy_column"),
                contentPadding = PaddingValues(bottom = NothingSpace.Xxl + bottomContentPadding + with(LocalDensity.current) { subBarHeightPx.toDp() })
            ) {
                if (displayedServers.isEmpty()) {
                    item(key = "empty_state") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = NothingSpace.Md)
                                .nothingDashedBorder(NothingLine2)
                                .padding(NothingSpace.Xxl),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(NothingSpace.Lg)
                        ) {
                            NothingDotGlyph("signal", size = 48.dp, color = NothingInk)
                            Text(
                                text = if (isDefaultCategory) "No default servers" else "No matching servers",
                                style = NothingText.Heading,
                                color = NothingInk
                            )
                            NothingPrimaryButton(
                                onClick = {
                                    if (isDefaultCategory) addServerState.showManual = true
                                    else addServerState.menuOpen = true
                                },
                                modifier = Modifier.testTag("empty_add_server_button")
                            ) {
                                Text(if (isDefaultCategory) "ADD CUSTOM SERVER" else "ADD SERVER", style = NothingText.ButtonSmall)
                            }
                        }
                    }
                } else {
                    item(key = "list_header") {
                        Text(
                            text = "ALL SERVERS [${displayedServers.size}]",
                            style = NothingText.Section,
                            color = com.nothing.vpn.ui.theme.NothingAccentText,
                            modifier = Modifier.padding(bottom = NothingSpace.Sm)
                        )
                    }
                    if (query.isBlank() && !favOnly && selectedCategoryKey == ServerCategory.ALL_KEY) {
                        item(key = "fastest_server") {
                            FastestServerRow(
                                isTesting = isTestingFastest,
                                onClick = { onConnectFastest(displayedServers) }
                            )
                            NothingDottedDivider()
                        }
                    }
                    itemsIndexed(displayedServers, key = { _, server -> server.id }) { idx, server ->
                        val isChecked = server.id in selectedIds
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (isSelectionMode) {
                                            selectedIds = if (isChecked) {
                                                selectedIds - server.id
                                            } else {
                                                selectedIds + server.id
                                            }
                                        } else {
                                            onSelectServer(server)
                                        }
                                    }
                                    .testTag("server_row_${server.id}")
                            ) {
                                ServerItemRowContent(
                                    server = server,
                                    showLightningBadge = server.isSelected,
                                    onSelect = { onSelectServer(server) },
                                    onPing = { onPingServer(server) },
                                    onInspectJson = { onInspectJson(server) },
                                    onDelete = { onDeleteServer(server) },
                                    onCopyFeedback = onShowMessage,
                                    onShareQr = { onShareQr(server) },
                                    onEdit = { editingServer = server },
                                    isSelectionMode = isSelectionMode,
                                    isCheckedForBatch = isChecked,
                                    onToggleBatchCheck = {
                                        selectedIds = if (isChecked) {
                                            selectedIds - server.id
                                        } else {
                                            selectedIds + server.id
                                        }
                                    },
                                    showCountryBadge = true,
                                    isFavorite = server.favoriteKey() in favoriteKeys,
                                    onToggleFavorite = { onToggleFavorite(server) }
                                )
                            }
                            if (idx < displayedServers.lastIndex) {
                                NothingDottedDivider()
                            }
                        }
                    }
                }
            }

        }

        val activeSub = if (favOnly) null else subscriptions.firstOrNull { it.url.trim() == selectedCategoryKey }
        val lastSub = remember { mutableStateOf<SubscriptionEntity?>(null) }
        SideEffect { if (activeSub != null) lastSub.value = activeSub }
        AnimatedVisibility(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = NothingSizes.MaxContent)
                .fillMaxWidth()
                .padding(horizontal = NothingScreenPadding)
                .padding(bottom = bottomContentPadding)
                .onSizeChanged { subBarHeightPx = it.height },
            visible = activeSub != null,
            enter = fadeIn(tween(NothingDesignMotion.Standard)) + expandVertically(tween(NothingDesignMotion.Standard)),
            exit = fadeOut(tween(NothingDesignMotion.Fast)) + shrinkVertically(tween(NothingDesignMotion.Fast))
        ) {
            (activeSub ?: lastSub.value)?.let { sub ->
                SubscriptionInfoBar(sub = sub, onCopy = { onCopySubscription(sub.url.trim()) })
            }
        }
    }

    editingServer?.let { srv ->
        EditServerDialog(
            server = srv,
            onDismiss = { editingServer = null },
            onSave = { newLink -> onEditServer(srv, newLink).also { err -> if (err == null) editingServer = null } }
        )
    }

    deletingSubscription?.let { sub ->
        AlertDialog(
            onDismissRequest = { deletingSubscription = null },
            modifier = Modifier.border(NothingStroke.Hairline, NothingLine2, NothingDialog.Shape),
            containerColor = NothingDialog.containerColor,
            shape = NothingDialog.Shape,
            title = { Text(text = "Delete subscription?", style = NothingText.Heading, color = NothingDisplayInk) },
            text = {
                Text(
                    text = "${sub.categoryLabel()} and its servers will be removed.",
                    style = NothingText.Small,
                    color = NothingInk
                )
            },
            confirmButton = {
                NothingPrimaryButton(onClick = { onDeleteSubscription(sub.url.trim()); deletingSubscription = null }) {
                    Text("DELETE", style = NothingText.ButtonSmall)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingSubscription = null }) {
                    Text("CANCEL", style = NothingText.ButtonSmall, color = NothingInk)
                }
            }
        )
    }

    confirmDel?.let { d ->
        AlertDialog(
            onDismissRequest = { confirmDel = null },
            modifier = Modifier.border(NothingStroke.Hairline, NothingLine2, NothingDialog.Shape),
            containerColor = NothingDialog.containerColor,
            shape = NothingDialog.Shape,
            title = { Text(text = d.title, style = NothingText.Heading, color = NothingDisplayInk) },
            text = { Text(text = d.text, style = NothingText.Small, color = NothingInkSecondary) },
            confirmButton = {
                NothingPrimaryButton(onClick = { confirmDel = null; d.onConfirm() }) {
                    Text("DELETE", style = NothingText.ButtonSmall)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDel = null }) { Text("CANCEL", style = NothingText.ButtonSmall, color = NothingInk) }
            }
        )
    }
}

enum class ServerSortMode(val label: String) {
    Default("Default"), Name("Name"), Latency("Latency"), Protocol("Protocol")
}

private class ServerDelAction(val title: String, val text: String, val onConfirm: () -> Unit)

@Composable
private fun ServerMenuChevron() {
    Icon(NothingIcons.ChevronRight, null, tint = NothingInkSecondary, modifier = Modifier.size(NothingSizes.Icon))
}

@Composable
private fun ServerMenuCount(n: Int) {
    Text("$n", style = NothingText.Small, color = NothingInkSecondary)
}

@Composable
private fun ServerMenuHeader(title: String, onBack: () -> Unit) {
    DropdownMenuItem(
        text = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(NothingSpace.Md)
            ) {
                Icon(NothingIcons.ArrowBack, null, tint = NothingInk, modifier = Modifier.size(NothingSizes.IconSm))
                Text(title, style = NothingText.Data, color = NothingInk)
            }
        },
        onClick = onBack
    )
}

@Composable
private fun ServerMenuChoice(label: String, selected: Boolean, onClick: () -> Unit) {
    DropdownMenuItem(
        text = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(NothingSpace.Md)
            ) {
                Text(label, style = NothingText.Data, color = NothingInk, modifier = Modifier.weight(1f, fill = false))
                if (selected) Icon(NothingIcons.Check, null, tint = NothingInk, modifier = Modifier.size(NothingSizes.IconSm))
            }
        },
        onClick = onClick
    )
}

@Composable
private fun FastestServerRow(
    isTesting: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = NothingSizes.ServerRow)
            .clickable(enabled = !isTesting, onClick = onClick)
            .padding(vertical = NothingSpace.Md)
            .testTag("server_fastest_row"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FastestFlag()
        Spacer(modifier = Modifier.width(NothingSpace.Lg))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = "Fastest server", style = NothingText.Body, color = NothingInk, maxLines = 1)
            if (isTesting) {
                Text(text = "[TESTING SERVERS…]", style = NothingText.Caption, color = NothingInkSecondary, maxLines = 1)
            }
        }
    }
}

@Composable
private fun ServerOverflowMenuItem(
    icon: ImageVector,
    label: String,
    color: Color,
    enabled: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        enabled = enabled,
        text = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(NothingSpace.Md),
                modifier = Modifier.padding(vertical = NothingSpace.Xxs)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(NothingSizes.IconSm)
                )
                Text(
                    text = label,
                    style = NothingText.Data,
                    color = color,
                    modifier = if (trailing != null) Modifier.weight(1f) else Modifier
                )
                trailing?.invoke()
            }
        },
        onClick = onClick
    )
}

private fun fmtBinarySize(bytes: Long): String {
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    var v = bytes.toDouble()
    var i = 0
    while (v >= 1024 && i < units.lastIndex) { v /= 1024; i++ }
    return if (i == 0) "$bytes B" else String.format(Locale.US, if (v >= 100) "%.0f %s" else "%.1f %s", v, units[i])
}

@Composable
private fun SubscriptionInfoBar(sub: SubscriptionEntity, onCopy: () -> Unit) {
    val now = System.currentTimeMillis()
    val hasExpiry = sub.expireAt > 0L
    val left = sub.expireAt * 1000L - now
    val days = (left + 86_399_999L) / 86_400_000L
    val expired = hasExpiry && left <= 0L
    val exhausted = sub.totalBytes > 0L && sub.usedBytes >= sub.totalBytes
    val expText = when {
        !hasExpiry -> null
        expired -> "Expired"
        left < 86_400_000L -> "${maxOf(1L, left / 3_600_000L)}h left"
        else -> "$days days left"
    }
    val expColor = when {
        expired -> NothingError
        days <= 7 -> NothingWarning
        else -> NothingInkSecondary
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = com.nothing.vpn.ui.theme.NothingBar.CardShape,
        color = com.nothing.vpn.ui.theme.NothingBar.Fill,
        border = BorderStroke(NothingStroke.Hairline, com.nothing.vpn.ui.theme.NothingBar.Border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = NothingSpace.Xl, end = NothingSpace.Xs, top = NothingSpace.Md, bottom = NothingSpace.Md)
                .testTag("subscription_info_bar"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = sub.categoryLabel(),
                        style = NothingText.Small,
                        color = NothingInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (expText != null) {
                        Spacer(Modifier.width(NothingSpace.Sm))
                        if (expired) NothingPill(text = expText, signal = true)
                        else Text(text = expText, style = NothingText.Caption, color = expColor, maxLines = 1)
                    }
                }
                if (sub.totalBytes > 0L || sub.usedBytes > 0L) {
                    Text(
                        text = if (sub.totalBytes > 0L) {
                            "${fmtBinarySize(sub.usedBytes)} of ${fmtBinarySize(sub.totalBytes)} used"
                        } else {
                            "${fmtBinarySize(sub.usedBytes)} used · Unlimited"
                        },
                        style = NothingText.Caption,
                        color = if (exhausted) NothingError else NothingInkSecondary,
                        maxLines = 1
                    )
                    if (sub.totalBytes > 0L) {
                        val frac = (sub.usedBytes.toFloat() / sub.totalBytes).coerceIn(0f, 1f)
                        Spacer(Modifier.height(NothingSpace.Sm))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            NothingSegmentedBar(
                                fraction = frac,
                                overLimit = exhausted,
                                cellHeight = 7.dp,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(NothingSpace.Md))
                            Text(
                                text = "${(frac * 100).toInt()}%",
                                style = NothingText.NumeralSm,
                                color = if (exhausted) NothingAccentText else NothingDisplayInk
                            )
                        }
                    }
                }
            }
            IconButton(onClick = onCopy) {
                Icon(
                    imageVector = NothingIcons.Copy,
                    contentDescription = "Copy subscription link",
                    tint = NothingInkSecondary,
                    modifier = Modifier.size(NothingSizes.IconSm)
                )
            }
        }
    }
}
