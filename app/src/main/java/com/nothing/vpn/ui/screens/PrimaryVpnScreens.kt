package com.nothing.vpn.ui.screens

import com.nothing.vpn.ui.components.NothingClock
import com.nothing.vpn.ui.components.NothingDottedDivider
import com.nothing.vpn.ui.components.NothingIcons
import com.nothing.vpn.ui.components.NothingStateDot
import com.nothing.vpn.ui.theme.NothingInkMuted
import com.nothing.vpn.ui.theme.NothingText
import com.nothing.vpn.ui.theme.NothingTracking
import com.nothing.vpn.ui.theme.NothingLineHeight
import com.nothing.vpn.ui.theme.nothingPhaseColors
import com.nothing.vpn.ui.theme.NothingDisplayInk
import com.nothing.vpn.ui.theme.NothingSuccess
import com.nothing.vpn.ui.theme.NothingWarning
import com.nothing.vpn.ui.theme.NothingError
import com.nothing.vpn.ui.theme.NothingLine2
import com.nothing.vpn.ui.theme.NothingMonoFamily
import com.nothing.vpn.ui.theme.NothingInvertedSurface
import com.nothing.vpn.ui.theme.NothingOnInvertedSurface
import com.nothing.vpn.ui.theme.NothingSurface
import com.nothing.vpn.ui.theme.NothingType
import com.nothing.vpn.ui.theme.NothingDesignMotion
import com.nothing.vpn.ui.theme.NothingStroke
import com.nothing.vpn.ui.theme.NothingRadius
import com.nothing.vpn.ui.theme.NothingSpace
import com.nothing.vpn.ui.theme.NothingSizes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.nothing.vpn.vpn.ServerIpDetails
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nothing.vpn.data.ServerEntity
import com.nothing.vpn.ui.ConnectionTelemetryState
import com.nothing.vpn.ui.components.NothingSlideActionPill
import com.nothing.vpn.ui.components.NothingStatusBrandRow
import com.nothing.vpn.ui.components.NothingDotMatrixBackdrop
import com.nothing.vpn.ui.map.GeoPoint
import com.nothing.vpn.ui.map.MapColors
import com.nothing.vpn.ui.map.MapPin
import com.nothing.vpn.ui.map.WorldGeo
import com.nothing.vpn.ui.map.WorldMap
import com.nothing.vpn.ui.components.CountryFlag
import com.nothing.vpn.ui.theme.NothingScreenPadding
import com.nothing.vpn.ui.theme.DotoDisplayFamily
import com.nothing.vpn.ui.theme.NothingCream
import com.nothing.vpn.ui.theme.NothingCreamDivider
import com.nothing.vpn.ui.theme.NothingInk
import com.nothing.vpn.ui.theme.NothingInkSecondary
import com.nothing.vpn.ui.theme.NothingBackdropDot
import com.nothing.vpn.ui.theme.NothingMatrixGreen
import com.nothing.vpn.ui.theme.NothingMotion
import com.nothing.vpn.ui.theme.NothingOnCanvas
import com.nothing.vpn.ui.theme.NothingRed
import com.nothing.vpn.ui.theme.NothingSurfaceElevated
import com.nothing.vpn.ui.theme.NothingTopBtnBorder
import com.nothing.vpn.ui.theme.NothingTopBtnFill
import com.nothing.vpn.ui.theme.nothingPressScale
import java.util.Locale
import kotlin.math.max

internal fun formatConsumerProtocol(raw: String, transport: String? = null): String {
    val cleaned = raw
        .replace("(V2Ray)", "", ignoreCase = true)
        .replace("(Xray)", "", ignoreCase = true)
        .replace("V2Ray · ", "", ignoreCase = true)
        .replace("Xray ", "", ignoreCase = true)
        .trim()
        .ifBlank { "Auto" }

    val cleanTransport = transport?.trim().orEmpty()
    val joined = if (cleanTransport.isNotBlank() && !cleaned.contains(cleanTransport, ignoreCase = true)) {
        "$cleaned / $cleanTransport"
    } else {
        cleaned
    }
    return joined
        .replace(Regex("\\s*[·•∙*]\\s*"), " / ")
        .replace(Regex("\\s*/\\s*(/\\s*)+"), " / ")
        .trim()
}

@Composable
fun ConnectedHomeScreen(
    selectedServer: ServerEntity?,
    telemetry: ConnectionTelemetryState,
    tunModeEnabled: Boolean = true,
    bottomContentPadding: Dp = 0.dp,
    onToggleConnect: () -> Unit,
    onOpenServerList: () -> Unit,
    onOpenSettings: () -> Unit,
    addServerActions: AddServerActions,
    onRefreshRealIp: () -> Unit = {},
    onLoadServerDetails: suspend (String) -> ServerIpDetails? = { null }
) {
    val addServerState = rememberAddServerState()
    val homePhase = when {
        telemetry.isConnecting -> 1
        telemetry.isConnected -> 2
        else -> 0
    }

    val backgroundColor by animateColorAsState(
        targetValue = NothingCream,
        animationSpec = tween(durationMillis = NothingDesignMotion.Standard),
        label = "home_bg_color"
    )

    val appContext = LocalContext.current
    val geoReady by produceState(initialValue = WorldGeo.cached != null) {
        WorldGeo.load(appContext)
        value = WorldGeo.cached != null
    }
    val realPoint = remember(telemetry.realPublicLat, telemetry.realPublicLon, telemetry.realPublicCountryCode, geoReady) {
        val lat = telemetry.realPublicLat
        val lon = telemetry.realPublicLon
        if (lat != null && lon != null) GeoPoint(lon, lat)
        else telemetry.realPublicCountryCode.takeIf { it.length == 2 && !it.equals("XX", true) }
            ?.let { WorldGeo.centerOf(it) }
    }
    val serverPoint = remember(selectedServer?.countryCode, geoReady) {
        selectedServer?.countryCode?.takeIf { it.length == 2 }?.let { WorldGeo.centerOf(it) }
    }
    val mapTarget = if (homePhase == 0) realPoint ?: serverPoint else serverPoint ?: realPoint
    val mapCountry = if (homePhase == 0) telemetry.realPublicCountryCode.takeIf { it.length == 2 && !it.equals("XX", true) }
        else selectedServer?.countryCode?.takeIf { it.length == 2 }
    val displayInk = NothingDisplayInk
    val palette = MapColors(
        background = NothingCream, sphere = NothingCream,
        land = displayInk.copy(alpha = 0.07f), landActive = displayInk.copy(alpha = 0.18f),
        landLine = displayInk.copy(alpha = 0.14f)
    )
    val pinTone = when (homePhase) { 2 -> NothingSuccess; 1 -> NothingWarning; else -> NothingRed }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        if (mapTarget != null) {
            WorldMap(
                target = mapTarget,
                countryCode = mapCountry,
                dotColor = pinTone,
                colors = palette,
                centerY = 0.40f,
                pin = when (homePhase) { 2 -> MapPin.Connected; 1 -> MapPin.Connecting; else -> MapPin.Selected },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            NothingDotMatrixBackdrop(
                dotColor = NothingBackdropDot
            )
        }
        AddServerOverlays(state = addServerState, actions = addServerActions, handleRequests = false)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = bottomContentPadding)
        ) {
            AnimatedContent(
                targetState = homePhase,
                transitionSpec = {
                    val ease = NothingMotion.FluidEase
                    fadeIn(tween(NothingDesignMotion.Emphasized, easing = ease))
                        .togetherWith(fadeOut(tween(NothingDesignMotion.Fast, easing = ease)))
                },
                label = "home_phase_motion"
            ) { phase ->
                HomeContent(
                    phase = phase,
                    selectedServer = selectedServer,
                    telemetry = telemetry,
                    tunModeEnabled = tunModeEnabled,
                    onToggleConnect = onToggleConnect,
                    onOpenServerList = onOpenServerList,
                    onOpenSettings = onOpenSettings,
                    addServerState = addServerState,
                    addServerActions = addServerActions,
                    onRefreshRealIp = onRefreshRealIp,
                    onLoadServerDetails = onLoadServerDetails
                )
            }
        }
    }
}

@Composable
private fun HomeContent(
    phase: Int,
    selectedServer: ServerEntity?,
    telemetry: ConnectionTelemetryState,
    tunModeEnabled: Boolean,
    onToggleConnect: () -> Unit,
    onOpenServerList: () -> Unit,
    addServerState: AddServerState,
    addServerActions: AddServerActions,
    onOpenSettings: () -> Unit,
    onRefreshRealIp: () -> Unit,
    onLoadServerDetails: suspend (String) -> ServerIpDetails?
) {
    var detailsExpanded by remember { mutableStateOf(false) }
    val lookupIp = remember(selectedServer?.id, selectedServer?.resolvedIp, selectedServer?.host) {
        selectedServer?.let { it.resolvedIp.ifBlank { it.host } }.orEmpty()
    }
    val detailsLoad by produceState<Pair<Boolean, ServerIpDetails?>>(false to null, lookupIp, detailsExpanded) {
        if (detailsExpanded && IPV4_REGEX.matches(lookupIp)) {
            value = false to null
            value = true to onLoadServerDetails(lookupIp)
        } else if (!IPV4_REGEX.matches(lookupIp)) {
            value = true to null
        }
    }
    val cleanIpDisplay = remember(telemetry.realPublicIpLabel) {
        telemetry.realPublicIpLabel.substringBefore(" · ").ifBlank { telemetry.realPublicIpLabel }
    }
    val serverIp = selectedServer?.resolvedIp?.ifBlank { selectedServer.host } ?: telemetry.serverIpLabel
    val chipPlace = if (phase == 2) selectedServer?.countryName ?: "VPN" else telemetry.realPublicCity
    val chipIp = if (phase == 2) serverIp else cleanIpDisplay

    val protectedPhase = phase == 2
    val titleText = when (phase) { 2 -> "YOU ARE PROTECTED."; 1 -> "CONNECTING."; else -> "YOU ARE UNPROTECTED." }
    val pc = nothingPhaseColors(phase)
    val titleColor = when (phase) {
        0 -> NothingRed
        2 -> NothingSuccess
        else -> NothingDisplayInk
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    BoxWithConstraints(
        modifier = Modifier
            .widthIn(max = NothingSizes.MaxContent)
            .fillMaxSize()
            .padding(horizontal = NothingScreenPadding)
    ) {
        val screenMaxHeight = maxHeight
        val isCompact = screenMaxHeight < 580.dp
        val cardGap = if (isCompact) 8.dp else 12.dp

        Column(modifier = Modifier.fillMaxSize().clipToBounds()) {
            HomeTopBar(
                dotState = when (phase) { 2 -> NothingStateDot.Live; 1 -> NothingStateDot.Running; else -> NothingStateDot.NeedsInput },
                textColor = NothingDisplayInk,
                buttonContainer = NothingTopBtnFill, buttonContent = NothingOnCanvas, buttonBorder = NothingTopBtnBorder,
                addServerState = addServerState, addServerActions = addServerActions, onOpenSettings = onOpenSettings
            )

            Spacer(modifier = Modifier.height(if (isCompact) NothingSpace.Lg else NothingSpace.Xxl))

            Text(
                text = titleText,
                fontFamily = DotoDisplayFamily,
                fontWeight = FontWeight.Medium,
                fontSize = if (isCompact) NothingType.Title else NothingType.Heading,
                lineHeight = if (isCompact) NothingLineHeight.Title else NothingLineHeight.Heading,
                letterSpacing = NothingTracking.Heading,
                color = titleColor,
                modifier = Modifier.testTag("connection_status_text")
            )

            Spacer(modifier = Modifier.height(NothingSpace.Xxs))

            Spacer(modifier = Modifier.height(NothingSpace.Xs))
            HomeInfoChip(
                place = chipPlace,
                ip = chipIp,
                scramble = phase == 1,
                placeColor = pc.ink,
                ipColor = pc.muted,
                modifier = Modifier.testTag("row_real_ip")
            )

            Spacer(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 120.dp)
            )

            Spacer(modifier = Modifier.height(cardGap))

            val serverCardInteraction = remember { MutableInteractionSource() }
            if (protectedPhase) {
                ConnectionStatsCard(
                    telemetry = telemetry,
                    expanded = detailsExpanded,
                    onClick = { if (selectedServer != null) detailsExpanded = !detailsExpanded else onOpenServerList() },
                    modifier = Modifier.testTag("active_server_pill"),
                    expandedContent = {
                        if (selectedServer != null) {
                            ServerDetailsPanel(
                                server = selectedServer,
                                details = detailsLoad.second,
                                loading = !detailsLoad.first,
                                textColor = pc.ink,
                                mutedColor = pc.muted,
                                dividerColor = pc.border,
                                accentColor = pc.accent,
                                onManageServers = onOpenServerList
                            )
                        }
                    }
                )
            } else Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .nothingPressScale(serverCardInteraction, pressedScale = NothingDesignMotion.PressCard)
                    .clip(ServerCardShape)
                    .clickable(
                        interactionSource = serverCardInteraction,
                        indication = androidx.compose.material3.ripple(),
                        role = Role.Button
                    ) {
                        if (selectedServer != null) detailsExpanded = !detailsExpanded else addServerState.menuOpen = true
                    }
                    .testTag("active_server_pill"),
                shape = ServerCardShape,
                color = com.nothing.vpn.ui.theme.NothingBar.Fill,
                border = BorderStroke(NothingStroke.Hairline, com.nothing.vpn.ui.theme.NothingBar.Border)
            ) {
                Column(modifier = Modifier.fillMaxWidth().animateContentSize(tween(NothingDesignMotion.Standard))) {
                Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = NothingSpace.Xl, vertical = if (isCompact) NothingSpace.Md else NothingSpace.Md),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (selectedServer == null) {
                        Box(
                            modifier = Modifier
                                .size(NothingSizes.Chip)
                                .clip(RoundedCornerShape(NothingRadius.Sm))
                                .background(NothingSurfaceElevated)
                                .border(NothingStroke.Hairline, NothingCreamDivider, RoundedCornerShape(NothingRadius.Sm)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = NothingIcons.Add,
                                contentDescription = null,
                                tint = NothingInk,
                                modifier = Modifier.size(NothingSizes.Icon)
                            )
                        }
                        Spacer(modifier = Modifier.width(NothingSpace.Md))
                    } else {
                        CountryFlag(countryCode = selectedServer.countryCode)
                        Spacer(modifier = Modifier.width(NothingSpace.Md))
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedServer?.countryName ?: "Add a server",
                            style = NothingText.BodyMedium,
                            color = pc.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(NothingSpace.Xxs))
                        val subText = if (selectedServer != null) {
                            val host = selectedServer.resolvedIp.ifBlank { selectedServer.host }
                            "$host:${selectedServer.port}"
                        } else {
                            "Link, config or QR code"
                        }
                        Text(
                            text = subText,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = NothingType.Caption),
                            color = pc.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (selectedServer != null) {
                        val pingColor = when {
                            selectedServer.pingMs in 1..150 -> NothingMatrixGreen
                            selectedServer.pingMs in 151..450 -> NothingInk
                            selectedServer.pingMs > 450 -> NothingError
                            else -> NothingInkSecondary
                        }
                        Spacer(modifier = Modifier.width(NothingSpace.Sm))
                        Text(
                            text = if (selectedServer.pingMs > 0) "${selectedServer.pingMs} ms" else "—",
                            style = NothingText.SmallMedium,
                            color = pingColor,
                            maxLines = 1
                        )
                    } else {
                        Icon(
                            imageVector = NothingIcons.Add,
                            contentDescription = "Add server",
                            tint = NothingInkSecondary,
                            modifier = Modifier.size(NothingSizes.Icon)
                        )
                    }
                }
                if (selectedServer != null) {
                    TrayHandle(
                        color = pc.muted,
                        expanded = detailsExpanded,
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = NothingSpace.Xs)
                    )
                }
                }
                if (selectedServer != null) {
                    AnimatedVisibility(visible = detailsExpanded, enter = fadeIn(tween(NothingDesignMotion.Fast)) + expandVertically(tween(NothingDesignMotion.Standard)), exit = fadeOut(tween(NothingDesignMotion.Quick)) + shrinkVertically(tween(NothingDesignMotion.Fast))) {
                        ServerDetailsPanel(
                            server = selectedServer,
                            details = detailsLoad.second,
                            loading = !detailsLoad.first,
                            textColor = pc.ink,
                            mutedColor = pc.muted,
                            dividerColor = pc.border,
                            accentColor = pc.accent,
                            onManageServers = onOpenServerList
                        )
                    }
                }
                }
            }

            Spacer(modifier = Modifier.height(cardGap + NothingSpace.Sm))

            Column(modifier = Modifier.wrapContentHeight(align = Alignment.Top, unbounded = true)) {
                when (phase) {

                    2, 1 -> NothingSlideActionPill(
                        label = "Disconnect",
                        contentLabel = if (phase == 1) "Slide to cancel connecting" else "Slide to disconnect",
                        trackColor = com.nothing.vpn.ui.theme.NothingBar.Fill,
                        thumbColor = NothingInvertedSurface,
                        arrowColor = NothingOnInvertedSurface,
                        labelColor = NothingInk,
                        chevronColor = NothingInk,
                        borderColor = com.nothing.vpn.ui.theme.NothingBar.Border,
                        reverse = true,
                        onSlideComplete = onToggleConnect,
                        modifier = Modifier.testTag("bottom_disconnect_connect_button")
                    )
                    else -> NothingSlideActionPill(
                        label = "Connect",
                        contentLabel = "Slide to connect",
                        trackColor = com.nothing.vpn.ui.theme.NothingBar.Fill,
                        thumbColor = NothingInvertedSurface,
                        arrowColor = NothingOnInvertedSurface,
                        labelColor = NothingInk,
                        chevronColor = NothingInk,
                        borderColor = com.nothing.vpn.ui.theme.NothingBar.Border,
                        onSlideComplete = onToggleConnect,
                        modifier = Modifier.testTag("bottom_disconnect_connect_button")
                    )
                }

                Spacer(modifier = Modifier.height(NothingSpace.Lg))
            }
        }
    }
    }
}

private fun formatConnectedFor(seconds: Long): String {
    val s = seconds.coerceAtLeast(0L)
    return String.format(Locale.US, "%02d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60)
}

private fun formatSpeed2(bytesPerSec: Long): String {

    val b = bytesPerSec.coerceAtLeast(0L).toDouble()
    val (v, unit) = when {
        b < 1024.0 -> b to "B/s"
        b < 1024.0 * 1024.0 -> b / 1024.0 to "KB/s"
        b < 1024.0 * 1024.0 * 1024.0 -> b / (1024.0 * 1024.0) to "MB/s"
        else -> b / (1024.0 * 1024.0 * 1024.0) to "GB/s"
    }
    return String.format(Locale.US, if (v >= 10.0) "%.0f%s" else "%.1f%s", v, unit)
}

@Composable
private fun TrayHandle(color: Color, expanded: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .width(40.dp)
            .height(4.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.55f))
            .semantics { contentDescription = if (expanded) "Collapse server details" else "Expand server details" }
    )
}

private val ServerCardShape = com.nothing.vpn.ui.theme.NothingBar.CardShape

@Composable
private fun ConnectionStatsCard(
    telemetry: ConnectionTelemetryState,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    expandedContent: @Composable () -> Unit = {}
) {
    val downColor = NothingSuccess
    val upColor = NothingInk

    val barFill = com.nothing.vpn.ui.theme.NothingBar.Fill
    val cardFill by animateColorAsState(
        targetValue = if (expanded) barFill.copy(alpha = 1f) else barFill,
        animationSpec = tween(NothingDesignMotion.Standard),
        label = "stats_card_fill"
    )
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(ServerCardShape)
            .clickable(role = Role.Button, onClick = onClick),
        shape = ServerCardShape,
        color = cardFill,
        border = BorderStroke(NothingStroke.Hairline, com.nothing.vpn.ui.theme.NothingBar.Border)
    ) {
        Column(modifier = Modifier.fillMaxWidth().animateContentSize(tween(NothingDesignMotion.Standard))) {
        Box(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(com.nothing.vpn.ui.theme.NothingBar.Height)
                .padding(horizontal = NothingSpace.Lg),
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NothingClock(
                    text = formatConnectedFor(telemetry.elapsedSeconds),
                    style = NothingText.NumeralSm,
                    color = NothingDisplayInk,
                    modifier = Modifier.testTag("connection_timer_text")
                )
                Spacer(Modifier.width(NothingSpace.Md))
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(NothingSpace.Md, Alignment.End)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(NothingSpace.Xs)) {
                        Text("↓", fontFamily = NothingMonoFamily, fontSize = NothingType.Small, lineHeight = NothingLineHeight.Small, color = downColor)
                        Text(
                            formatSpeed2(telemetry.downloadBytesPerSec),
                            fontFamily = NothingMonoFamily, fontWeight = FontWeight.Normal,
                            fontSize = 12.sp, lineHeight = NothingLineHeight.Small,
                            color = NothingInk, maxLines = 1, softWrap = false,
                            textAlign = TextAlign.End,
                            modifier = Modifier.widthIn(min = 52.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(NothingSpace.Xs)) {
                        Text("↑", fontFamily = NothingMonoFamily, fontSize = NothingType.Small, lineHeight = NothingLineHeight.Small, color = upColor)
                        Text(
                            formatSpeed2(telemetry.uploadBytesPerSec),
                            fontFamily = NothingMonoFamily, fontWeight = FontWeight.Normal,
                            fontSize = 12.sp, lineHeight = NothingLineHeight.Small,
                            color = NothingInk, maxLines = 1, softWrap = false,
                            textAlign = TextAlign.End,
                            modifier = Modifier.widthIn(min = 52.dp)
                        )
                    }
                }
            }
        }
        TrayHandle(
            color = NothingInkMuted,
            expanded = expanded,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = NothingSpace.Xs)
        )
        }
        AnimatedVisibility(visible = expanded, enter = fadeIn(tween(NothingDesignMotion.Fast)) + expandVertically(tween(NothingDesignMotion.Standard)), exit = fadeOut(tween(NothingDesignMotion.Quick)) + shrinkVertically(tween(NothingDesignMotion.Fast))) {
            expandedContent()
        }
        }
    }
}

@Composable
private fun HomeInfoChip(
    place: String,
    ip: String,
    scramble: Boolean,
    placeColor: Color,
    ipColor: Color,
    modifier: Modifier = Modifier
) {
    val placeText = place.trim()
    val label = when {
        ip.isBlank() && placeText.isBlank() -> "Locating…"
        placeText.isBlank() -> ip
        ip.isBlank() -> placeText
        else -> "$placeText · $ip"
    }
    val highlight = if (placeText.isNotBlank()) placeText else ""
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    AnimatedVisibility(
        visible = shown,
        enter = fadeIn(tween(500)),
        modifier = modifier
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val style = androidx.compose.ui.text.TextStyle(
                fontFamily = NothingMonoFamily,
                fontWeight = FontWeight.Normal,
                fontSize = NothingType.Small,
                lineHeight = NothingLineHeight.Small,
                letterSpacing = NothingTracking.Small
            )
            if (scramble) {
                ScrambleText(label, highlight, style, normal = placeColor, weak = ipColor)
            } else {
                Text(
                    text = androidx.compose.ui.text.buildAnnotatedString {
                        append(label)
                        if (highlight.isNotEmpty()) addStyle(androidx.compose.ui.text.SpanStyle(color = placeColor), 0, highlight.length)
                    },
                    style = style,
                    color = ipColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ScrambleText(
    text: String,
    highlight: String,
    style: androidx.compose.ui.text.TextStyle,
    normal: Color,
    weak: Color
) {
    var shown by remember(text) { mutableStateOf(text) }
    LaunchedEffect(text) {
        val order = text.indices.filter { text[it] != '.' && text[it] != ' ' && text[it] != '-' && text[it] != '·' }.shuffled()
        val chars = text.toCharArray()
        for (i in order) {
            kotlinx.coroutines.delay(50)
            chars[i] = '*'
            shown = String(chars)
        }
    }
    val start = if (highlight.isNotEmpty()) text.indexOf(highlight) else -1
    val annotated = androidx.compose.ui.text.buildAnnotatedString {
        append(shown)
        if (start >= 0) addStyle(androidx.compose.ui.text.SpanStyle(color = normal), start, start + highlight.length)
    }
    Box {
        Text(text, style = style, color = Color.Transparent, maxLines = 1)
        Text(annotated, style = style, color = weak, maxLines = 1)
    }
}

private val IPV4_REGEX = Regex("""^\d{1,3}(\.\d{1,3}){3}$""")

private fun formatServerLocalTime(timezone: String): String? {
    if (timezone.isBlank()) return null
    return try {
        ZonedDateTime.now(ZoneId.of(timezone)).format(DateTimeFormatter.ofPattern("EEE, MMM d · hh:mm a", Locale.US))
    } catch (_: Exception) {
        null
    }
}

@Composable
private fun ServerDetailsPanel(
    server: ServerEntity,
    details: ServerIpDetails?,
    loading: Boolean,
    textColor: Color,
    mutedColor: Color,
    dividerColor: Color,
    accentColor: Color,
    onManageServers: () -> Unit
) {
    val ip = server.resolvedIp.ifBlank { server.host }
    val rows = buildList {
        add("IP address" to ip)
        add("Port" to server.port.toString())
        val location = listOf(details?.city, details?.region, details?.country ?: server.countryName.takeIf { it.isNotBlank() })
            .filter { !it.isNullOrBlank() }.distinct().joinToString(", ")
        if (location.isNotBlank()) add("Location" to location)
        details?.isp?.takeIf { it.isNotBlank() }?.let { add("ISP" to it) }
        details?.org?.takeIf { it.isNotBlank() && !it.equals(details?.isp, ignoreCase = true) }?.let { add("Company" to it) }
        details?.asn?.takeIf { it.isNotBlank() }?.let { add("ASN" to it) }
        details?.postal?.takeIf { it.isNotBlank() }?.let { add("Postal" to it) }
        details?.timezone?.takeIf { it.isNotBlank() }?.let { tz ->
            add("Timezone" to tz)
            formatServerLocalTime(tz)?.let { add("Local time" to it) }
        }
        if (details?.latitude != null && details.longitude != null) {
            add("Coordinates" to String.format(
                Locale.US, "%.4f° %s, %.4f° %s",
                kotlin.math.abs(details.latitude), if (details.latitude >= 0) "N" else "S",
                kotlin.math.abs(details.longitude), if (details.longitude >= 0) "E" else "W"
            ))
        }
        add("Protocol" to formatConsumerProtocol(server.protocolCore, server.transport))
        add("Latency" to if (server.pingMs > 0) "${server.pingMs} ms" else "—")
    }
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = NothingSpace.Lg).padding(bottom = NothingSpace.Md)) {
        NothingDottedDivider(color = dividerColor)
        Spacer(modifier = Modifier.height(NothingSpace.Sm))
        rows.forEach { (label, value) ->
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = NothingSpace.Xs), verticalAlignment = Alignment.Top) {
                Text(
                    text = label.uppercase(),
                    fontFamily = NothingMonoFamily,
                    fontSize = NothingType.Caption,
                    lineHeight = NothingLineHeight.Caption,
                    letterSpacing = NothingTracking.Micro,
                    color = mutedColor,
                    modifier = Modifier.width(96.dp)
                )
                Text(
                    text = value,
                    fontFamily = NothingMonoFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = NothingType.Caption,
                    lineHeight = NothingLineHeight.Caption,
                    letterSpacing = NothingTracking.Caption,
                    color = textColor,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (loading) {
            Spacer(modifier = Modifier.height(NothingSpace.Xs))
            Row(verticalAlignment = Alignment.CenterVertically) {
                com.nothing.vpn.ui.components.NothingSegmentedSpinner(size = NothingSizes.IconSm)
                Spacer(modifier = Modifier.width(NothingSpace.Sm))
                Text("[LOADING…]", fontFamily = NothingMonoFamily, fontSize = NothingType.Caption, letterSpacing = NothingTracking.Micro, color = mutedColor)
            }
        } else if (details == null) {
            Spacer(modifier = Modifier.height(NothingSpace.Xs))
            Text("Extra network info unavailable right now.", fontFamily = NothingMonoFamily, fontSize = NothingType.Caption, color = mutedColor)
        }
        Spacer(modifier = Modifier.height(NothingSpace.Xs))
        TextButton(onClick = onManageServers, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 0.dp, vertical = NothingSpace.Xs)) {
            Text("MANAGE SERVERS", style = NothingText.ButtonSmall, color = NothingInk)
            Spacer(modifier = Modifier.width(NothingSpace.Xs))
            Icon(NothingIcons.ArrowForward, contentDescription = null, tint = NothingInk, modifier = Modifier.size(NothingSizes.IconSm))
        }
    }
}

@Composable
private fun HomeTopBar(
    dotState: NothingStateDot,
    textColor: Color,
    buttonContainer: Color,
    buttonContent: Color,
    buttonBorder: Color?,
    addServerState: AddServerState,
    addServerActions: AddServerActions,
    @Suppress("UNUSED_PARAMETER") onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = NothingSizes.TopBar),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NothingStatusBrandRow(
            dotState = dotState,
            textColor = textColor
        )

        AddServerButton(
            state = addServerState,
            actions = addServerActions,
            containerColor = buttonContainer,
            contentColor = buttonContent,
            borderColor = buttonBorder,
            testTag = "home_add_server_button"
        )
    }
}

@Composable
fun ServerItemRowContent(
    server: ServerEntity,
    showLightningBadge: Boolean,
    onSelect: () -> Unit,
    onPing: () -> Unit,
    onInspectJson: () -> Unit,
    onDelete: () -> Unit,
    onCopyFeedback: (String) -> Unit = {},
    onShareQr: () -> Unit = {},
    isSelectionMode: Boolean = false,
    isCheckedForBatch: Boolean = false,
    onToggleBatchCheck: () -> Unit = {},
    showCountryBadge: Boolean = false,
    isFavorite: Boolean = false,
    onToggleFavorite: () -> Unit = {},
    onEdit: () -> Unit = {}
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val cleanProtocol = remember(server.protocolCore, server.transport) {
        formatConsumerProtocol(server.protocolCore, server.transport)
    }

    val pingColor = when {
        server.pingMs in 1..150 -> NothingMatrixGreen
        server.pingMs in 151..450 -> NothingInk
        else -> NothingError
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 0.dp, end = 0.dp, top = NothingSpace.Md, bottom = NothingSpace.Md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isSelectionMode) {
            Checkbox(
                checked = isCheckedForBatch,
                onCheckedChange = { onToggleBatchCheck() },
                colors = CheckboxDefaults.colors(
                    checkedColor = NothingInvertedSurface,
                    uncheckedColor = NothingLine2,
                    checkmarkColor = NothingOnInvertedSurface
                )
            )
            Spacer(modifier = Modifier.width(NothingSpace.Xs))
        }

        CountryFlag(countryCode = server.countryCode)
        Spacer(modifier = Modifier.width(NothingSpace.Lg))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(NothingSpace.Sm)
            ) {
                Text(
                    text = server.countryName.ifBlank { cleanProtocol },
                    style = NothingText.Body,
                    color = NothingInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (server.isSelected) {
                    Box(
                        modifier = Modifier
                            .size(NothingSizes.Dot)
                            .clip(CircleShape)
                            .background(NothingMatrixGreen)
                            .semantics { contentDescription = "Active server" }
                    )
                } else if (showLightningBadge) {
                    Surface(
                        shape = RoundedCornerShape(NothingRadius.Xs),
                        color = Color.Transparent,
                        border = BorderStroke(NothingStroke.Hairline, NothingLine2)
                    ) {
                        Text(
                            text = "FAST",
                            style = NothingText.Label,
                            color = NothingInk,
                            modifier = Modifier.padding(horizontal = NothingSpace.Xs, vertical = NothingSpace.Xxs)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(NothingSpace.Xxs))
            val addrText = "${server.resolvedIp.ifBlank { server.host }}:${server.port}"
            Text(
                text = addrText,
                style = NothingText.Small,
                color = NothingInkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = cleanProtocol,
                style = NothingText.Caption,
                color = NothingInkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(NothingSpace.Sm))
        Text(
            text = if (server.pingMs > 0) "${server.pingMs} ms" else "TIMEOUT",
            style = NothingText.Data.copy(fontFeatureSettings = "tnum"),
            color = pingColor,
            maxLines = 1
        )

        if (!isSelectionMode) {
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = if (isFavorite) NothingIcons.StarFilled else NothingIcons.Star,
                    contentDescription = if (isFavorite) "Remove ${server.countryName} from favorites" else "Add ${server.countryName} to favorites",
                    tint = if (isFavorite) NothingDisplayInk else NothingInkSecondary,
                    modifier = Modifier.size(NothingSizes.Icon)
                )
            }
        }

        if (!isSelectionMode) {
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = NothingIcons.MoreVert,
                        contentDescription = "Server Options for ${server.countryName}",
                        tint = NothingInkSecondary,
                        modifier = Modifier.size(NothingSizes.Icon)
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = NothingSurface,
                    shape = RoundedCornerShape(NothingRadius.Sm),
                    border = BorderStroke(NothingStroke.Hairline, NothingLine2)
                ) {
                    DropdownMenuItem(
                        text = { Text("Copy", style = NothingText.Data, color = NothingInk) },
                        onClick = {
                            menuExpanded = false
                            val payload = server.shareUri.ifBlank { server.rawConfigJson }
                            if (payload.isNotBlank()) {
                                val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                                cm?.setPrimaryClip(android.content.ClipData.newPlainText("Nothing VPN Server", payload))
                                onCopyFeedback("Copied server config for ${server.countryName}")
                            }
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Edit", style = NothingText.Data, color = NothingInk) },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete", style = NothingText.Data, color = NothingError) },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.width(NothingSpace.Sm))
        }
    }
}
