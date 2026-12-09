package com.nothing.vpn.ui.screens

import com.nothing.vpn.ui.components.NothingDottedDivider
import com.nothing.vpn.ui.components.NothingIcons
import com.nothing.vpn.ui.theme.NothingLine2
import com.nothing.vpn.ui.theme.NothingMonoFamily
import com.nothing.vpn.ui.theme.NothingInvertedSurface
import com.nothing.vpn.ui.theme.NothingText
import android.net.Uri
import com.nothing.vpn.ui.theme.NothingSansFamily
import com.nothing.vpn.ui.theme.NothingTracking
import com.nothing.vpn.ui.theme.NothingLineHeight
import com.nothing.vpn.data.AppLinks
import com.nothing.vpn.vpn.XrayVpnService
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import com.nothing.vpn.vpn.NothingWidget
import com.nothing.vpn.ui.theme.NothingType
import com.nothing.vpn.ui.theme.NothingDesignMotion
import com.nothing.vpn.ui.theme.NothingStroke
import com.nothing.vpn.ui.theme.NothingRadius
import com.nothing.vpn.ui.theme.NothingSpace
import com.nothing.vpn.ui.theme.NothingSizes
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nothing.vpn.BuildConfig
import com.nothing.vpn.data.AppSettingsState
import com.nothing.vpn.ui.components.NothingSwitch
import com.nothing.vpn.ui.components.NothingTopSquareButton
import com.nothing.vpn.ui.theme.NothingCream
import com.nothing.vpn.ui.theme.NothingDisplay
import com.nothing.vpn.ui.theme.NothingCreamSurface
import com.nothing.vpn.ui.theme.NothingInk
import com.nothing.vpn.ui.theme.NothingInkSecondary
import com.nothing.vpn.ui.theme.NothingScreenPadding
import com.nothing.vpn.ui.theme.NothingMotion
import com.nothing.vpn.ui.theme.NothingOnCanvas
import com.nothing.vpn.ui.theme.NothingPillActiveBg
import com.nothing.vpn.ui.theme.NothingPillActiveIcon
import com.nothing.vpn.ui.theme.NothingTopBtnBorder
import com.nothing.vpn.ui.theme.NothingTopBtnFill
import com.nothing.vpn.ui.theme.nothingPressScale

private enum class ActiveSettingDialog {
    ABOUT
}

private enum class SettingsPage {
    NET_SHIELD,
    SPLIT_TUNNELING,
    SPLIT_APPS,
    SPLIT_IPS,
    DEBUG_LOGS,
    USAGE_HISTORY,
    KILL_SWITCH,
    AUTO_UPDATE,
    LATENCY_TEST,
    ADVANCED,
    CUSTOM_DNS,
    MTU,
    APPEARANCE
}

internal fun nothingDebugInfo(serverCount: Int): String =
    "App ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})\n" +
        "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n" +
        "Device ${Build.MANUFACTURER} ${Build.MODEL}\n" +
        "Status ${if (XrayVpnService.isServiceRunning.value) "Connected" else "Disconnected"}\n" +
        "Servers $serverCount\n" +
        "Last error ${XrayVpnService.lastError.value ?: "none"}"

private fun onOff(value: Boolean) = if (value) "On" else "Off"

private fun advancedSummary(settings: AppSettingsState): String {
    val parts = buildList {
        if (settings.customDnsEnabled && settings.customDnsList.isNotEmpty()) add("Custom DNS")
        if (lanConnectionsOn(settings)) add("LAN")
        if (settings.ipv6Enabled) add("IPv6")
        if (!settings.blockQuic) add("QUIC allowed")
        if (settings.mtu != AppSettingsState.DEFAULT_MTU) add("MTU ${settings.mtu}")
        if (settings.autoConnectBoot) add("Boot connect")
        if (settings.rootMode) add("Root")
    }
    return if (parts.isEmpty()) "DNS, IPv6, QUIC, MTU and more" else parts.joinToString(" · ")
}

@Composable
fun SettingsScreen(
    settings: AppSettingsState,
    xrayLogs: List<String> = emptyList(),
    serverCount: Int = 0,
    bottomContentPadding: Dp = 0.dp,
    onUpdateSettings: ((AppSettingsState) -> AppSettingsState) -> Unit,
    onClearXrayLogs: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    onFullScreenChange: (Boolean) -> Unit = {},
    onBack: () -> Unit
) {
    var page by remember { mutableStateOf<SettingsPage?>(null) }
    BackHandler {
        when (page) {
            null -> onBack()
            SettingsPage.SPLIT_APPS, SettingsPage.SPLIT_IPS -> page = SettingsPage.SPLIT_TUNNELING
            SettingsPage.CUSTOM_DNS, SettingsPage.MTU -> page = SettingsPage.ADVANCED
            else -> page = null
        }
    }

    val context = LocalContext.current
    var activeDialog by remember { mutableStateOf<ActiveSettingDialog?>(null) }

    val fullScreen = page == SettingsPage.DEBUG_LOGS || page == SettingsPage.SPLIT_APPS || page == SettingsPage.SPLIT_IPS
    LaunchedEffect(fullScreen) { onFullScreenChange(fullScreen) }
    DisposableEffect(Unit) { onDispose { onFullScreenChange(false) } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NothingCream)
            .statusBarsPadding()
    ) {
        val fullPage = page
        if (fullPage == SettingsPage.DEBUG_LOGS || fullPage == SettingsPage.SPLIT_APPS || fullPage == SettingsPage.SPLIT_IPS) {
            Box(
                modifier = Modifier
                    .widthIn(max = NothingSizes.MaxContent)
                    .fillMaxSize()
                    .align(Alignment.TopCenter)
            ) {
                when (fullPage) {
                    SettingsPage.DEBUG_LOGS -> DebugLogsPage(
                        xrayLogs = xrayLogs,
                        debugInfo = { nothingDebugInfo(serverCount) },
                        onClear = onClearXrayLogs,
                        onShowMessage = onShowMessage,
                        onBack = { page = null }
                    )

                    SettingsPage.SPLIT_APPS -> {
                        val including = !settings.bypassSelectedApps
                        SplitAppsPage(
                            including = including,
                            initial = settings.activeSplitApps,
                            onSave = { packages ->
                                onUpdateSettings {
                                    if (including) it.copy(splitIncludeApps = packages)
                                    else it.copy(splitExcludeApps = packages)
                                }
                            },
                            onBack = { page = SettingsPage.SPLIT_TUNNELING }
                        )
                    }

                    else -> {
                        val including = !settings.bypassSelectedApps
                        SplitIpsPage(
                            including = including,
                            initial = if (including) settings.splitIncludeIps else settings.splitExcludeIps,
                            onSave = { list ->
                                onUpdateSettings {
                                    if (including) it.copy(splitIncludeIps = list)
                                    else it.copy(splitExcludeIps = list)
                                }
                            },
                            onBack = { page = SettingsPage.SPLIT_TUNNELING }
                        )
                    }
                }
            }
        } else {
        Column(
            modifier = Modifier
                .widthIn(max = NothingSizes.MaxContent)
                .fillMaxSize()
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = NothingScreenPadding)
        ) {
            val current = page
            if (current == null) {
                SettingsOverview(
                    settings = settings,
                    serverCount = serverCount,
                    xrayLogs = xrayLogs,
                    onOpenPage = { page = it },
                    onOpenLogs = { page = SettingsPage.DEBUG_LOGS },
                    onOpenAbout = { activeDialog = ActiveSettingDialog.ABOUT },
                    onShowMessage = onShowMessage
                )
            } else {
                SettingsDetail(
                    page = current,
                    settings = settings,
                    onUpdateSettings = onUpdateSettings,
                    onBack = {
                        page = when (current) {
                            SettingsPage.SPLIT_APPS, SettingsPage.SPLIT_IPS -> SettingsPage.SPLIT_TUNNELING
                            SettingsPage.CUSTOM_DNS, SettingsPage.MTU -> SettingsPage.ADVANCED
                            else -> null
                        }
                    },
                    onOpenPage = { page = it },
                    onShowMessage = onShowMessage,
                    onOpenSplitIps = { page = SettingsPage.SPLIT_IPS },
                    onOpenPerAppPicker = { page = SettingsPage.SPLIT_APPS },
                    onOpenSystemVpnSettings = {
                        try {
                            context.startActivity(
                                Intent(Settings.ACTION_VPN_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        } catch (_: Exception) {
                            onShowMessage("Couldn't open Android VPN settings")
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(NothingSpace.Xxl + bottomContentPadding))
            if (bottomContentPadding == 0.dp) {
                Spacer(modifier = Modifier.navigationBarsPadding())
            }
        }
        }
    }

    when (activeDialog) {
        ActiveSettingDialog.ABOUT -> {
            AboutNothingSheet(
                onCopyBuildInfo = onShowMessage,
                onDismiss = { activeDialog = null }
            )
        }

        null -> Unit
    }
}

@Composable
private fun SettingsOverview(
    settings: AppSettingsState,
    serverCount: Int,
    xrayLogs: List<String>,
    onOpenPage: (SettingsPage) -> Unit,
    onOpenLogs: () -> Unit,
    onOpenAbout: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val ctx = LocalContext.current
    var notifOn by remember { mutableStateOf(NotificationManagerCompat.from(ctx).areNotificationsEnabled()) }
    var widgetCount by remember { mutableStateOf(NothingWidget.widgetCount(ctx)) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notifOn = NotificationManagerCompat.from(ctx).areNotificationsEnabled()
                widgetCount = NothingWidget.widgetCount(ctx)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val debugInfo = { nothingDebugInfo(serverCount) }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        notifOn = NotificationManagerCompat.from(ctx).areNotificationsEnabled()
    }

    Box(
        modifier = Modifier.fillMaxWidth().heightIn(min = NothingSizes.TopBar),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = "SETTINGS",
            style = NothingText.Headline,
            maxLines = 1,
            color = NothingOnCanvas,
            modifier = Modifier.testTag("settings_title")
        )
    }

    SettingsSectionHeader("Features")
    SettingsRow(
        icon = NothingIcons.Security,
        title = "NetShield",
        subtitle = when {
            !settings.netShieldEnabled -> "Off"
            settings.blockAdultContent -> "Blocking ads, trackers, malware and adult content"
            else -> "Blocking ads, trackers and malware"
        },
        onClick = { onOpenPage(SettingsPage.NET_SHIELD) },
        testTag = "row_netshield"
    )
    SettingsRow(
        icon = NothingIcons.Apps,
        title = "Split tunneling",
        subtitle = if (settings.perAppProxyEnabled) "On" else "Off",
        onClick = { onOpenPage(SettingsPage.SPLIT_TUNNELING) },
        testTag = "row_per_app_selection"
    )
    SettingsRow(
        icon = NothingIcons.Lock,
        title = "Kill switch",
        subtitle = "Always-on VPN is managed by Android",
        onClick = { onOpenPage(SettingsPage.KILL_SWITCH) },
        testTag = "row_system_vpn_settings"
    )
    SettingsRow(
        icon = UsageHistoryIcon,
        title = "Usage & history",
        subtitle = "Data use, connection log and app usage",
        onClick = { onOpenPage(SettingsPage.USAGE_HISTORY) },
        testTag = "row_usage_history"
    )

    SettingsSectionHeader("Connection")
    SettingsRow(
        icon = LatencyTestIcon,
        title = "Latency test",
        subtitle = AppSettingsState.testUrlOption(settings.testUrlChoice).name,
        onClick = { onOpenPage(SettingsPage.LATENCY_TEST) },
        testTag = "row_latency_test"
    )
    SettingsRow(
        icon = NothingIcons.Cloud,
        title = "Auto-update subscriptions",
        subtitle = if (settings.subAutoUpdate) "On · every ${settings.updateIntervalLabel}" else "Off",
        onClick = { onOpenPage(SettingsPage.AUTO_UPDATE) },
        testTag = "row_update_interval"
    )
    SettingsRow(
        icon = AdvancedSettingsIcon,
        title = "Advanced settings",
        subtitle = advancedSummary(settings),
        onClick = { onOpenPage(SettingsPage.ADVANCED) },
        testTag = "row_advanced_settings"
    )

    SettingsSectionHeader("General")
    SettingsRow(
        icon = NothingIcons.Notifications,
        title = "Notifications",
        subtitle = onOff(notifOn),
        onClick = {
            val prefs = ctx.getSharedPreferences("ui", Context.MODE_PRIVATE)
            val asked = prefs.getBoolean("notif_asked", false)
            if (!notifOn && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !asked) {
                prefs.edit().putBoolean("notif_asked", true).apply()
                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { ctx.startActivity(intent) }
                    .onFailure { onShowMessage("Couldn't open notification settings") }
            }
        },
        testTag = "row_notifications"
    )
    SettingsRow(
        icon = NothingIcons.ThemeAuto,
        title = "Appearance",
        subtitle = settings.themeMode,
        onClick = { onOpenPage(SettingsPage.APPEARANCE) },
        testTag = "row_appearance"
    )
    SettingsRow(
        icon = NothingIcons.Widgets,
        title = "Widget",
        subtitle = if (widgetCount > 0) "Added to home screen" else "Add to home screen",
        onClick = {
            if (!NothingWidget.requestPin(ctx)) {
                onShowMessage("Long-press home screen, then Widgets > Nothing VPN")
            }
            widgetCount = NothingWidget.widgetCount(ctx)
        },
        testTag = "row_widget"
    )

    SettingsSectionHeader("Support")
    SettingsRow(
        icon = NothingIcons.Support,
        title = "Support contact",
        subtitle = null,
        onClick = { ctx.openUrl(AppLinks.REPO_URL, onShowMessage) },
        testTag = "row_support_contact",
        external = true
    )
    SettingsRow(
        icon = NothingIcons.Bug,
        title = "Report an issue",
        subtitle = null,
        onClick = { ctx.reportIssue(debugInfo(), onShowMessage) },
        testTag = "row_report_issue",
        external = true
    )
    SettingsRow(
        icon = NothingIcons.Terminal,
        title = "Debug logs",
        subtitle = if (xrayLogs.isEmpty()) "Empty" else "${xrayLogs.size} lines",
        onClick = onOpenLogs,
        testTag = "row_xray_logs"
    )

    Spacer(modifier = Modifier.height(NothingSpace.Xxl))
    Column(
        modifier = Modifier.fillMaxWidth().padding(NothingSpace.Lg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "App version: ${BuildConfig.VERSION_NAME}",
            fontFamily = NothingMonoFamily,
            fontSize = NothingType.Micro,
            lineHeight = NothingLineHeight.Micro,
            letterSpacing = NothingTracking.Micro,
            color = NothingInkSecondary,
            modifier = Modifier
                .clip(RoundedCornerShape(NothingRadius.Sm))
                .clickable(role = Role.Button, onClick = onOpenAbout)
                .padding(NothingSpace.Sm)
                .testTag("card_about_nothing")
        )
        Text(
            text = "THIRD PARTY LICENSES",
            style = NothingText.Label,
            color = NothingInk,
            modifier = Modifier
                .clip(RoundedCornerShape(NothingRadius.Sm))
                .clickable(role = Role.Button) { ctx.openUrl(AppLinks.LICENSE_URL, onShowMessage) }
                .padding(NothingSpace.Sm)
                .testTag("row_licenses")
        )
    }
    Spacer(modifier = Modifier.height(NothingSpace.Xxl))
}

@Composable
internal fun SettingsSectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = NothingText.Section,
        color = com.nothing.vpn.ui.theme.NothingAccentText,
        modifier = Modifier.padding(top = NothingSpace.Xxl, bottom = NothingSpace.Sm, start = NothingSpace.Xxs)
    )
}

@Composable
internal fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
    testTag: String,
    external: Boolean = false
) {
    Column(Modifier.fillMaxWidth()) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = NothingSizes.SettingRowMin)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = NothingSpace.Md)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = NothingInk,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.width(NothingSpace.Lg))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = NothingText.Body,
                color = NothingInk
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(NothingSpace.Xs))
                Text(
                    text = subtitle,
                    style = NothingText.Small,
                    color = NothingInkSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (external) {
            Icon(
                imageVector = NothingIcons.OpenInNew,
                contentDescription = null,
                tint = NothingInkSecondary,
                modifier = Modifier.padding(start = NothingSpace.Sm).size(NothingSizes.IconSm)
            )
        }
    }
    NothingDottedDivider()
    }
}

@Composable
private fun SettingsDetail(
    page: SettingsPage,
    settings: AppSettingsState,
    onUpdateSettings: ((AppSettingsState) -> AppSettingsState) -> Unit,
    onBack: () -> Unit,
    onOpenPage: (SettingsPage) -> Unit,
    onShowMessage: (String) -> Unit,
    onOpenSplitIps: () -> Unit,
    onOpenPerAppPicker: () -> Unit,
    onOpenSystemVpnSettings: () -> Unit
) {
    val title = when (page) {
        SettingsPage.NET_SHIELD -> "NetShield"
        SettingsPage.SPLIT_TUNNELING -> "Split tunneling"
        SettingsPage.SPLIT_APPS ->
            if (settings.bypassSelectedApps) "Excluded apps" else "Included apps"
        SettingsPage.SPLIT_IPS ->
            if (settings.bypassSelectedApps) "Excluded IP addresses" else "Included IP addresses"
        SettingsPage.DEBUG_LOGS -> "Log"
        SettingsPage.USAGE_HISTORY -> "Usage & history"
        SettingsPage.KILL_SWITCH -> "Kill switch"
        SettingsPage.AUTO_UPDATE -> "Auto-update subscriptions"
        SettingsPage.LATENCY_TEST -> "Latency test"
        SettingsPage.ADVANCED -> "Advanced settings"
        SettingsPage.CUSTOM_DNS -> "Custom DNS"
        SettingsPage.MTU -> "MTU"
        SettingsPage.APPEARANCE -> "Appearance"
    }

    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = NothingSizes.TopBar),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NothingTopSquareButton(
            containerColor = NothingTopBtnFill,
            contentColor = NothingOnCanvas,
            borderColor = NothingTopBtnBorder,
            contentDescription = "Back",
            onClick = onBack,
            modifier = Modifier.testTag("btn_navigate_back")
        ) { tint ->
            Icon(
                imageVector = NothingIcons.ChevronLeft,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(NothingSizes.Icon)
            )
        }
        Spacer(modifier = Modifier.width(NothingSpace.Lg))
        Text(
            text = title,
            style = NothingText.Subheadline,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = NothingOnCanvas
        )
    }
    Spacer(modifier = Modifier.height(NothingSpace.Lg))

    when (page) {
        SettingsPage.NET_SHIELD -> NetShieldPage(settings, onUpdateSettings)

        SettingsPage.SPLIT_TUNNELING -> SplitTunnelingPage(
            settings = settings,
            onUpdateSettings = onUpdateSettings,
            onOpenAppPicker = onOpenPerAppPicker,
            onOpenIps = onOpenSplitIps
        )

        SettingsPage.SPLIT_APPS, SettingsPage.SPLIT_IPS, SettingsPage.DEBUG_LOGS -> Unit

        SettingsPage.KILL_SWITCH -> KillSwitchPage(onOpenSystemVpnSettings)

        SettingsPage.USAGE_HISTORY -> UsageHistoryPage()

        SettingsPage.AUTO_UPDATE -> {
            DetailDescription("Keep your server list fresh by refreshing subscriptions in the background.")
            DetailToggleRow("Auto-update subscriptions", settings.subAutoUpdate, { v -> onUpdateSettings { it.copy(subAutoUpdate = v) } }, "switch_auto_configure")
            if (settings.subAutoUpdate) {
                Spacer(modifier = Modifier.height(NothingSpace.Sm))
                SettingsSectionHeader("Update interval")
                DetailRadioList(UPDATE_INTERVAL_OPTIONS, settings.updateIntervalLabel) { chosen ->
                    onUpdateSettings { it.copy(updateIntervalLabel = chosen) }
                }
            }
        }

        SettingsPage.LATENCY_TEST -> LatencyTestPage(settings, onUpdateSettings)

        SettingsPage.ADVANCED -> AdvancedSettingsPage(
            settings = settings,
            onUpdateSettings = onUpdateSettings,
            onOpenCustomDns = { onOpenPage(SettingsPage.CUSTOM_DNS) },
            onOpenMtu = { onOpenPage(SettingsPage.MTU) },
            onShowMessage = onShowMessage
        )

        SettingsPage.CUSTOM_DNS -> CustomDnsPage(settings, onUpdateSettings)

        SettingsPage.MTU -> MtuPage(settings, onUpdateSettings, onChosen = { onOpenPage(SettingsPage.ADVANCED) })

        SettingsPage.APPEARANCE -> {
            DetailDescription("Choose how Nothing looks.")
            ThemeModeInlineSelector(
                selectedMode = settings.themeMode,
                onSelectMode = { mode -> onUpdateSettings { it.copy(themeMode = mode) } }
            )
            Spacer(modifier = Modifier.height(NothingSpace.Xl))
            DisplaySizeStepper(
                percent = settings.displayScalePercent,
                onChange = { p ->
                    onUpdateSettings {
                        it.copy(displayScalePercent = p.coerceIn(NothingDisplay.MIN, NothingDisplay.MAX))
                    }
                }
            )
            DetailDescription("Makes text and controls across the app smaller or larger.")
        }
    }
}

@Composable
private fun DisplaySizeStepper(percent: Int, onChange: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = NothingSizes.Control)
            .testTag("row_display_size"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Display size",
            style = NothingText.Body,
            color = NothingInk,
            modifier = Modifier.weight(1f)
        )
        NothingTopSquareButton(
            containerColor = NothingTopBtnFill,
            contentColor = NothingOnCanvas,
            borderColor = NothingTopBtnBorder,
            contentDescription = "Decrease display size",
            onClick = { if (percent > NothingDisplay.MIN) onChange(percent - NothingDisplay.STEP) },
            modifier = Modifier.testTag("btn_display_size_minus")
        ) { tint ->
            Icon(
                imageVector = NothingIcons.Remove,
                contentDescription = null,
                tint = if (percent > NothingDisplay.MIN) tint else tint.copy(alpha = 0.3f),
                modifier = Modifier.size(NothingSizes.Icon)
            )
        }
        Box(modifier = Modifier.widthIn(min = 56.dp), contentAlignment = Alignment.Center) {
            Text(
                text = "$percent%",
                fontFamily = NothingSansFamily,
                fontWeight = FontWeight.Medium,
                fontSize = NothingType.Small,
                lineHeight = NothingLineHeight.Small,
                letterSpacing = NothingTracking.Small,
                color = NothingInk,
                maxLines = 1
            )
        }
        NothingTopSquareButton(
            containerColor = NothingTopBtnFill,
            contentColor = NothingOnCanvas,
            borderColor = NothingTopBtnBorder,
            contentDescription = "Increase display size",
            onClick = { if (percent < NothingDisplay.MAX) onChange(percent + NothingDisplay.STEP) },
            modifier = Modifier.testTag("btn_display_size_plus")
        ) { tint ->
            Icon(
                imageVector = NothingIcons.Add,
                contentDescription = null,
                tint = if (percent < NothingDisplay.MAX) tint else tint.copy(alpha = 0.3f),
                modifier = Modifier.size(NothingSizes.Icon)
            )
        }
    }
}

@Composable
internal fun DetailDescription(text: String) {
    Text(
        text = text,
        fontFamily = NothingMonoFamily,
        fontSize = NothingType.Micro,
        letterSpacing = NothingTracking.Micro,
        lineHeight = NothingLineHeight.Micro,
        color = NothingInkSecondary,
        modifier = Modifier.padding(start = NothingSpace.Xxs, bottom = NothingSpace.Sm)
    )
}

@Composable
internal fun DetailToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = NothingSizes.SettingRowMin)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = NothingSpace.Lg)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = NothingText.Body,
            color = NothingInk,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(NothingSpace.Md))
        NothingSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
internal fun DetailRadioList(
    options: List<SettingChoiceOption>,
    selectedValue: String,
    onSelect: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        options.forEach { option ->
            val selected = option.value.equals(selectedValue, ignoreCase = true)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable(role = Role.RadioButton) { onSelect(option.value) }
                    .padding(vertical = NothingSpace.Md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selected,
                    onClick = null,
                    colors = RadioButtonDefaults.colors(
                        selectedColor = NothingInvertedSurface,
                        unselectedColor = NothingInkSecondary
                    )
                )
                Spacer(modifier = Modifier.width(NothingSpace.Lg))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = option.label,
                        style = NothingText.Body,
                        color = NothingInk
                    )
                    Spacer(modifier = Modifier.height(NothingSpace.Xs))
                    Text(
                        text = option.subtitle,
                        fontFamily = NothingMonoFamily,
                        fontSize = NothingType.Micro,
                        letterSpacing = NothingTracking.Micro,
                        lineHeight = NothingLineHeight.Micro,
                        color = NothingInkSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeModeInlineSelector(
    selectedMode: String,
    onSelectMode: (String) -> Unit
) {
    val activeMode = when {
        selectedMode.equals("Light", ignoreCase = true) -> "Light"
        selectedMode.equals("System", ignoreCase = true) -> "System"
        else -> "Dark"
    }
    val selectedIndex = when (activeMode) {
        "Dark" -> 0
        "Light" -> 1
        else -> 2
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = NothingSpace.Sm),
        shape = RoundedCornerShape(NothingRadius.Sm),
        color = NothingCreamSurface,
        border = BorderStroke(NothingStroke.Hairline, NothingLine2)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(NothingSpace.Xs)
        ) {
            val gap = 4.dp
            val slotWidth = ((maxWidth - gap * 2) / 3f).coerceAtLeast(1.dp)
            val pillOffset by animateDpAsState(
                targetValue = (slotWidth + gap) * selectedIndex,
                animationSpec = NothingMotion.snappySpring(),
                label = "theme_pill_glide"
            )
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = pillOffset)
                    .width(slotWidth)
                    .height(NothingSizes.Chip)
                    .clip(RoundedCornerShape(NothingRadius.Xs))
                    .background(NothingPillActiveBg)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                ThemeModeSegment(
                    label = "Dark",
                    icon = NothingIcons.DarkMode,
                    selected = activeMode == "Dark",
                    onClick = { onSelectMode("Dark") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("theme_mode_dark")
                )
                ThemeModeSegment(
                    label = "Light",
                    icon = NothingIcons.LightMode,
                    selected = activeMode == "Light",
                    onClick = { onSelectMode("Light") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("theme_mode_light")
                )
                ThemeModeSegment(
                    label = "System",
                    icon = NothingIcons.ThemeAuto,
                    selected = activeMode == "System",
                    onClick = { onSelectMode("System") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("theme_mode_system")
                )
            }
        }
    }
}

@Composable
private fun ThemeModeSegment(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentTint by animateColorAsState(
        targetValue = if (selected) NothingPillActiveIcon else NothingInkSecondary,
        animationSpec = tween(NothingDesignMotion.Fast, easing = NothingMotion.FluidEase),
        label = "theme_seg_tint_$label"
    )
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .nothingPressScale(interactionSource, pressedScale = NothingDesignMotion.PressControl)
            .clip(RoundedCornerShape(NothingRadius.Xs))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.RadioButton,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(NothingSizes.Chip)
                .padding(horizontal = NothingSpace.Sm)
        ) {
            Text(
                text = label.uppercase(),
                style = NothingText.ButtonSmall,
                maxLines = 1,
                color = contentTint
            )
        }
    }
}

private fun Context.openUrl(url: String, onFail: (String) -> Unit) {
    runCatching {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.onFailure { onFail("Couldn\u2019t open the link") }
}

private fun Context.reportIssue(info: String, onFail: (String) -> Unit) {
    val body = "**What happened?**\n\n\n\n**Environment**\n```\n$info\n```\n"
    openUrl("${AppLinks.REPO_URL}/issues/new?body=${Uri.encode(body)}", onFail)
}
