package com.nothing.vpn

import com.nothing.vpn.ui.theme.NothingOnInvertedSurface
import com.nothing.vpn.ui.theme.NothingInvertedSurface
import com.nothing.vpn.ui.theme.NothingDesignMotion
import com.nothing.vpn.ui.theme.NothingTransitions
import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.coroutineScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nothing.vpn.data.ServerEntity
import com.nothing.vpn.ui.VpnScreen
import com.nothing.vpn.ui.VpnViewModel
import com.nothing.vpn.ui.components.NothingBottomNavigationBar
import com.nothing.vpn.ui.components.NothingBottomTab
import com.nothing.vpn.ui.components.ServerQrShareDialog
import com.nothing.vpn.ui.screens.AddServerActions
import com.nothing.vpn.ui.screens.ConnectedHomeScreen
import com.nothing.vpn.ui.screens.CountryServerListScreen
import com.nothing.vpn.ui.screens.RawXrayJsonEditorDialog
import com.nothing.vpn.ui.screens.SettingsScreen
import com.nothing.vpn.ui.theme.NothingCream
import com.nothing.vpn.ui.theme.NothingCreamDivider
import com.nothing.vpn.ui.theme.NothingInk
import com.nothing.vpn.ui.theme.NothingInkSecondary
import com.nothing.vpn.ui.theme.NothingVpnTheme
import com.nothing.vpn.ui.theme.NothingMotion
import com.nothing.vpn.ui.theme.detectOledDisplay
import com.nothing.vpn.vpn.XrayVpnService

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NothingVpnApp()
        }
    }
}

@Composable
fun NothingVpnApp(
    vpnViewModel: VpnViewModel = viewModel()
) {
    val context = LocalContext.current
    val view = LocalView.current
    val currentScreen by vpnViewModel.currentScreen.collectAsStateWithLifecycle()
    val allServers by vpnViewModel.allServers.collectAsStateWithLifecycle()
    val filteredServers by vpnViewModel.filteredServers.collectAsStateWithLifecycle()
    val favoriteKeys by vpnViewModel.favoriteKeys.collectAsStateWithLifecycle()
    val isTestingFastest by vpnViewModel.isTestingFastest.collectAsStateWithLifecycle()
    val isRepingAll by vpnViewModel.isRepingAll.collectAsStateWithLifecycle()
    val serverCategories by vpnViewModel.serverCategories.collectAsStateWithLifecycle()
    val subscriptions by vpnViewModel.allSubscriptions.collectAsStateWithLifecycle()
    val selectedCategory by vpnViewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedServer by vpnViewModel.selectedServer.collectAsStateWithLifecycle()
    val telemetry by vpnViewModel.telemetry.collectAsStateWithLifecycle()
    val settings by vpnViewModel.settings.collectAsStateWithLifecycle()
    val fetchingStatus by vpnViewModel.fetchingStatusMessage.collectAsStateWithLifecycle()
    val fetchingProgress by vpnViewModel.fetchingProgress.collectAsStateWithLifecycle()
    val snackbarMessage by vpnViewModel.snackbarMessage.collectAsStateWithLifecycle()
    val addServerRequest by vpnViewModel.addServerRequest.collectAsStateWithLifecycle()
    val addServerActions = AddServerActions(
        settings = settings,
        request = addServerRequest,
        onConsumeRequest = vpnViewModel::consumeAddServerRequest,
        onUpdateSettings = vpnViewModel::updateSettings,
        onAddSubscription = vpnViewModel::addAndFetchSubscriptionUrl,
        onImportText = vpnViewModel::importFromTextOrClipboard,
        onAddManualServer = vpnViewModel::addManualCustomServer,
        onShowMessage = vpnViewModel::showMessage
    )
    val inspectingJsonServer by vpnViewModel.inspectingJsonServer.collectAsStateWithLifecycle()
    val sharingQrServer by vpnViewModel.sharingQrServer.collectAsStateWithLifecycle()
    val xrayLogs by XrayVpnService.logs.collectAsStateWithLifecycle()

    val systemDark = isSystemInDarkTheme()
    val isDarkTheme = when (settings.themeMode.lowercase()) {
        "light" -> false
        "system" -> systemDark
        else -> true
    }
    val isOledHardware = remember(context) { detectOledDisplay(context) }

    val snackbarHostState = remember { SnackbarHostState() }

    val isDarkSurfaceNow = isDarkTheme ||
        (currentScreen == VpnScreen.CONNECTED_HOME && (telemetry.isConnecting || telemetry.isConnected))

    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        val insetsController = WindowCompat.getInsetsController(window, view)
        insetsController.isAppearanceLightStatusBars = !isDarkSurfaceNow
        insetsController.isAppearanceLightNavigationBars = !isDarkSurfaceNow
    }

    NothingVpnTheme(
        darkTheme = isDarkTheme,
        oledDark = isOledHardware,
        displayScalePercent = settings.displayScalePercent
    ) {

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        coroutineScope {
            val shown = launch {
                snackbarHostState.showSnackbar(msg, duration = androidx.compose.material3.SnackbarDuration.Indefinite)
            }
            delay(2400)
            snackbarHostState.currentSnackbarData?.dismiss()
            shown.join()
        }
        vpnViewModel.clearSnackbar()
    }

    val vpnPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            vpnViewModel.toggleConnection()
        } else {
            vpnViewModel.showMessage("VPN permission denied")
        }
    }

    var pendingNotificationAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var notificationPromptedThisSession by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        pendingNotificationAction?.invoke()
        pendingNotificationAction = null
    }

    val runWithNotificationPermission: (() -> Unit) -> Unit = { action ->
        val shouldRequest = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !notificationPromptedThisSession &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        if (shouldRequest) {
            notificationPromptedThisSession = true
            pendingNotificationAction = action
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            action()
        }
    }

    val startOrToggleVpnConsent = {
        val prepareIntent = try {
            if (settings.tunMode && !settings.rootMode && !telemetry.isConnected && !telemetry.isConnecting) {
                VpnService.prepare(context)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
        if (prepareIntent != null && context is Activity) {
            vpnPermissionLauncher.launch(prepareIntent)
        } else {
            vpnViewModel.toggleConnection()
        }
    }

    val connectToServerWithPermission: (ServerEntity) -> Unit = { server ->
        runWithNotificationPermission {
            val prepareIntent = try {
                if (settings.tunMode && !settings.rootMode) VpnService.prepare(context) else null
            } catch (_: Exception) {
                null
            }
            if (prepareIntent != null && context is Activity) {
                vpnViewModel.selectServer(server, openConnectedScreen = true)
                vpnPermissionLauncher.launch(prepareIntent)
            } else {
                vpnViewModel.selectAndConnectServer(
                    server = server,
                    openConnectedScreen = true
                )
            }
        }
    }

    val requestOrToggleVpn = {
        if (telemetry.isConnected || telemetry.isConnecting) {
            vpnViewModel.toggleConnection()
        } else {
            runWithNotificationPermission(startOrToggleVpnConsent)
        }
    }

    val exportServersToClipboard: () -> Unit = {
        val servers = allServers
        val payload = vpnViewModel.buildExportBackupPayload(servers)
        if (payload.isBlank()) {
            vpnViewModel.showMessage("No saved servers to export")
        } else {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
            cm?.setPrimaryClip(android.content.ClipData.newPlainText("Nothing VPN Servers", payload))
            vpnViewModel.showMessage("Copied ${servers.size} server(s)")
        }
    }

    val copySubscriptionLink: (String) -> Unit = { url ->
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
        cm?.setPrimaryClip(android.content.ClipData.newPlainText("Subscription link", url))
        vpnViewModel.showMessage("Copied subscription link")
    }

    var settingsFullScreen by remember { mutableStateOf(false) }
    val showBottomNav = currentScreen == VpnScreen.CONNECTED_HOME ||
        currentScreen == VpnScreen.SERVER_LIST ||
        (currentScreen == VpnScreen.SETTINGS && !settingsFullScreen)

    val selectedBottomTab = when (currentScreen) {
        VpnScreen.CONNECTED_HOME -> NothingBottomTab.CONNECT
        VpnScreen.SERVER_LIST -> NothingBottomTab.SERVERS
        VpnScreen.SETTINGS -> NothingBottomTab.SETTINGS
        VpnScreen.SPLASH_FETCHING -> NothingBottomTab.CONNECT
    }

    val navBackgroundColor = NothingCream
    val navBorderColor = NothingCreamDivider
    val navIndicatorColor = NothingInvertedSurface
    val navActiveTextColor = NothingOnInvertedSurface
    val navInactiveTextColor = NothingInkSecondary

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = showBottomNav && maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavigationRail) {
                NavigationRail(
                    containerColor = navBackgroundColor,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Spacer(Modifier.weight(1f))
                    val railColors = NavigationRailItemDefaults.colors(
                        selectedIconColor = navActiveTextColor,
                        selectedTextColor = NothingInk,
                        unselectedIconColor = navInactiveTextColor,
                        unselectedTextColor = navInactiveTextColor,
                        indicatorColor = navIndicatorColor
                    )
                    NavigationRailItem(
                        selected = selectedBottomTab == NothingBottomTab.CONNECT,
                        onClick = { vpnViewModel.navigateTo(VpnScreen.CONNECTED_HOME) },
                        icon = { com.nothing.vpn.ui.components.NothingLineIcon("home", color = androidx.compose.material3.LocalContentColor.current) },
                        label = { Text("CONNECT", style = com.nothing.vpn.ui.theme.NothingText.ButtonSmall) },
                        colors = railColors
                    )
                    NavigationRailItem(
                        selected = selectedBottomTab == NothingBottomTab.SERVERS,
                        onClick = { vpnViewModel.navigateTo(VpnScreen.SERVER_LIST) },
                        icon = { com.nothing.vpn.ui.components.NothingLineIcon("grid", color = androidx.compose.material3.LocalContentColor.current) },
                        label = { Text("SERVERS", style = com.nothing.vpn.ui.theme.NothingText.ButtonSmall) },
                        colors = railColors
                    )
                    NavigationRailItem(
                        selected = selectedBottomTab == NothingBottomTab.SETTINGS,
                        onClick = { vpnViewModel.navigateTo(VpnScreen.SETTINGS) },
                        icon = { com.nothing.vpn.ui.components.NothingLineIcon("gear", color = androidx.compose.material3.LocalContentColor.current) },
                        label = { Text("SETTINGS", style = com.nothing.vpn.ui.theme.NothingText.ButtonSmall) },
                        colors = railColors
                    )
                    Spacer(Modifier.weight(1f))
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    val renderNavBar = showBottomNav && !useNavigationRail
                    if (renderNavBar) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AnimatedVisibility(
                                visible = renderNavBar,
                                enter = slideInVertically(
                                    animationSpec = tween(NothingDesignMotion.Standard, easing = NothingMotion.FluidEase)
                                ) { it } + fadeIn(tween(NothingDesignMotion.Fast)),
                                exit = slideOutVertically(
                                    animationSpec = tween(NothingDesignMotion.Standard, easing = NothingMotion.FluidEase)
                                ) { it } + fadeOut(tween(NothingDesignMotion.Fast))
                            ) {
                                NothingBottomNavigationBar(
                                    selectedTab = selectedBottomTab,
                                    backgroundColor = navBackgroundColor,
                                    borderColor = navBorderColor,
                                    activeIndicatorColor = navIndicatorColor,
                                    activeContentColor = navActiveTextColor,
                                    inactiveContentColor = navInactiveTextColor,
                                    onSelectConnect = { vpnViewModel.navigateTo(VpnScreen.CONNECTED_HOME) },
                                    onSelectServers = { vpnViewModel.navigateTo(VpnScreen.SERVER_LIST) },
                                    onSelectSettings = { vpnViewModel.navigateTo(VpnScreen.SETTINGS) },
                                    showBackdrop = false
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize()) {
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            val isModalFlow = targetState == VpnScreen.SPLASH_FETCHING ||
                                initialState == VpnScreen.SPLASH_FETCHING
                            val isPush = targetState == VpnScreen.SETTINGS ||
                                (targetState == VpnScreen.SERVER_LIST && initialState == VpnScreen.CONNECTED_HOME)
                            val isPop = initialState == VpnScreen.SETTINGS ||
                                (targetState == VpnScreen.CONNECTED_HOME && initialState == VpnScreen.SERVER_LIST)

                            when {
                                isModalFlow -> NothingTransitions.Modal
                                isPush && !isPop -> NothingTransitions.Push
                                isPop && !isPush -> NothingTransitions.Pop
                                else -> NothingTransitions.Fade
                            }
                        },
                        label = "vpn_screen_motion"
                    ) { screen ->
                        when (screen) {
                            VpnScreen.SPLASH_FETCHING -> Unit

                            VpnScreen.SERVER_LIST -> {
                                CountryServerListScreen(
                                    servers = filteredServers,
                                    categories = serverCategories,
                                    selectedCategoryKey = selectedCategory,
                                    bottomContentPadding = innerPadding.calculateBottomPadding(),
                                    onSelectCategory = vpnViewModel::setCategory,
                                    favoriteKeys = favoriteKeys,
                                    isTestingFastest = isTestingFastest,
                                    isLoading = fetchingProgress.isActive || isRepingAll || isTestingFastest,
                                    onToggleFavorite = vpnViewModel::toggleFavorite,
                                    subscriptions = subscriptions,
                                    onDeleteSubscription = vpnViewModel::deleteSubscription,
                                    onCopySubscription = copySubscriptionLink,
                                    onConnectFastest = { candidates ->
                                        vpnViewModel.testAndPickFastest(candidates) { server ->
                                            connectToServerWithPermission(server)
                                        }
                                    },
                                    onSelectServer = { server -> connectToServerWithPermission(server) },
                                    onRefresh = {
                                        vpnViewModel.runFetcherAutoFetchAndPingSweep(
                                            returnScreen = VpnScreen.SERVER_LIST
                                        )
                                    },
                                    onOpenSettings = {
                                        vpnViewModel.navigateTo(VpnScreen.SETTINGS)
                                    },
                                    addServerActions = addServerActions,
                                    onPingServer = vpnViewModel::pingSingleServer,
                                    onRepingAll = vpnViewModel::repingAllSavedServers,
                                    onShowMessage = vpnViewModel::showMessage,
                                    onShareQr = vpnViewModel::openQrShare,
                                    onInspectJson = vpnViewModel::openJsonInspector,
                                    onDeleteServer = vpnViewModel::deleteServer,
                                    onEditServer = vpnViewModel::editServerLink,
                                    totalServerCount = allServers.size,
                                    onDeleteServersByIds = vpnViewModel::deleteServersByIds,
                                    onDeleteDuplicates = vpnViewModel::deleteDuplicateServers,
                                    onDeleteInvalid = vpnViewModel::deleteInvalidServers,
                                    onExportAllServers = exportServersToClipboard,
                                    onDeleteAllServers = vpnViewModel::clearServerCacheAndReset,
                                    onBack = {
                                        if (!vpnViewModel.navigateBack()) {
                                            vpnViewModel.navigateTo(VpnScreen.CONNECTED_HOME)
                                        }
                                    }
                                )
                            }

                            VpnScreen.CONNECTED_HOME -> {
                                ConnectedHomeScreen(
                                    selectedServer = selectedServer,
                                    telemetry = telemetry,
                                    tunModeEnabled = settings.tunMode,
                                    bottomContentPadding = innerPadding.calculateBottomPadding(),
                                    onToggleConnect = requestOrToggleVpn,
                                    onOpenServerList = {
                                        vpnViewModel.navigateTo(VpnScreen.SERVER_LIST)
                                    },
                                    onOpenSettings = {
                                        vpnViewModel.navigateTo(VpnScreen.SETTINGS)
                                    },
                                    addServerActions = addServerActions,
                                    onRefreshRealIp = vpnViewModel::refreshRealPublicIp,
                                    onLoadServerDetails = vpnViewModel::loadServerIpDetails
                                )
                            }

                            VpnScreen.SETTINGS -> {
                                SettingsScreen(
                                    settings = settings,
                                    xrayLogs = xrayLogs,
                                    serverCount = allServers.size,
                                    bottomContentPadding = innerPadding.calculateBottomPadding(),
                                    onUpdateSettings = vpnViewModel::updateSettings,
                                    onClearXrayLogs = vpnViewModel::clearXrayLogs,
                                    onShowMessage = vpnViewModel::showMessage,
                                    onFullScreenChange = { settingsFullScreen = it },
                                    onBack = {
                                        if (!vpnViewModel.navigateBack()) {
                                            vpnViewModel.navigateTo(VpnScreen.CONNECTED_HOME)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    inspectingJsonServer?.let { server ->
                        RawXrayJsonEditorDialog(
                            server = server,
                            onDismiss = vpnViewModel::closeJsonInspector,
                            onSaveJson = { updatedJson ->
                                vpnViewModel.saveEditedServerJson(server, updatedJson)
                            }
                        )
                    }

                    sharingQrServer?.let { server ->
                        ServerQrShareDialog(
                            server = server,
                            onCopyPayload = { payload ->
                                if (payload.isNotBlank()) {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                                    cm?.setPrimaryClip(android.content.ClipData.newPlainText("Nothing VPN Server", payload))
                                    vpnViewModel.showMessage("Copied ${server.countryName} config")
                                    vpnViewModel.closeQrShare()
                                }
                            },
                            onDismiss = vpnViewModel::closeQrShare
                        )
                    }

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(top = 8.dp)
                    ) { data ->
                        com.nothing.vpn.ui.components.NothingStatusBanner(data.visuals.message)
                    }
                }
            }
        }
    }
    }
}
