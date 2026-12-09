package com.nothing.vpn.vpn

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.IpPrefix
import android.net.VpnService
import android.os.Build
import android.os.SystemClock
import android.os.ParcelFileDescriptor
import android.provider.Settings
import android.util.Base64
import android.util.Log
import androidx.core.app.NotificationCompat
import com.nothing.vpn.MainActivity
import com.nothing.vpn.R
import com.nothing.vpn.data.ActiveTunnelSnapshot
import com.nothing.vpn.data.AppSettingsState
import com.nothing.vpn.data.ProbeUrls
import com.nothing.vpn.data.ServerEntity
import com.nothing.vpn.data.UsageSession
import com.nothing.vpn.data.UsageStore
import com.nothing.vpn.data.VpnDatabase
import com.nothing.vpn.data.VpnPreferencesStore
import go.Seq
import java.net.InetAddress
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.ArrayDeque
import java.util.Date
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import libv2ray.CoreCallbackHandler
import libv2ray.CoreController
import libv2ray.Libv2ray

data class TunnelTrafficSnapshot(
    val uploadBytes: Long = 0L,
    val downloadBytes: Long = 0L,
    val uploadBytesPerSec: Long = 0L,
    val downloadBytesPerSec: Long = 0L,
    val elapsedSeconds: Long = 0L
)

class XrayVpnService : VpnService() {

    private val worker: ExecutorService = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "nothing-vpn-worker")
    }
    private val statsScheduler: ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor { runnable ->
        Thread(runnable, "nothing-vpn-stats").apply { isDaemon = true }
    }
    private val commandGeneration = AtomicInteger(0)

    @Volatile
    private var vpnInterface: ParcelFileDescriptor? = null

    @Volatile
    private var coreController: CoreController? = null

    @Volatile
    private var coreEnvInitialized = false

    @Volatile
    private var statsTask: ScheduledFuture<*>? = null

    @Volatile
    private var activeIncludeDirectStats = false

    @Volatile
    private var networkMonitor: NetworkMonitor? = null

    @Volatile private var rootCore: RootXrayCore? = null

    @Volatile
    private var activeHost: String = ""

    @Volatile
    private var activePort: Int = 443

    @Volatile
    private var isFailoverInProgress = false

    private enum class NState { Idle, Connecting, Connected, Reconnecting }

    @Volatile private var notifState = NState.Idle
    @Volatile private var notifCountry = ""
    @Volatile private var notifSubtitle = ""
    @Volatile private var notifDetail = ""
    @Volatile private var lastTrafficNotifAt = 0L

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val usageLock = Any()
    private var usageSessionStart = 0L
    private var usageSessionServer = ""
    private var usageSessionUp = 0L
    private var usageSessionDown = 0L
    private var usagePendingUp = 0L
    private var usagePendingDown = 0L
    private var usageLastFlush = 0L

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_DISCONNECT) {
            appendLog("Disconnect requested by user")
            notifState = NState.Idle
            getSystemService(NotificationManager::class.java)?.cancel(ERROR_NOTIFICATION_ID)
            val gen = commandGeneration.incrementAndGet()
            clearLastError()
            setConnectStage(0)
            _isServiceRunning.value = false
            _trafficSnapshot.value = TunnelTrafficSnapshot()
            NothingTileService.requestTileUpdate(applicationContext)
            NothingJobScheduler.scheduleCatchUpRefresh(applicationContext)
            enqueueCleanup(expectedGen = gen, stopServiceAfter = true)
            return START_NOT_STICKY
        }

        val isExplicitConnect = intent?.action == ACTION_CONNECT
        val fallbackSnapshot: ActiveTunnelSnapshot? = if (!isExplicitConnect) {
            VpnPreferencesStore(applicationContext).loadActiveTunnelSnapshot()
        } else {
            null
        }

        val country = intent?.getStringExtra(EXTRA_SERVER_COUNTRY)
            ?: fallbackSnapshot?.country
            ?: "Server"
        val host = intent?.getStringExtra(EXTRA_SERVER_HOST)
            ?: fallbackSnapshot?.host.orEmpty()
        val port = intent?.getIntExtra(EXTRA_SERVER_PORT, fallbackSnapshot?.port ?: 443)
            ?: (fallbackSnapshot?.port ?: 443)
        val protocol = intent?.getStringExtra(EXTRA_SERVER_PROTOCOL)
            ?: fallbackSnapshot?.protocol
            ?: "VLESS (V2Ray)"
        val xrayJson = intent?.getStringExtra(EXTRA_XRAY_JSON)
            ?: fallbackSnapshot?.xrayJson.orEmpty()
        val tunMode = intent?.getBooleanExtra(EXTRA_TUN_MODE, fallbackSnapshot?.tunMode ?: true)
            ?: (fallbackSnapshot?.tunMode ?: true)
        val enableIpv6 = intent?.getBooleanExtra(EXTRA_ENABLE_IPV6, fallbackSnapshot?.enableIpv6 ?: false)
            ?: (fallbackSnapshot?.enableIpv6 ?: false)
        val dnsMode = intent?.getStringExtra(EXTRA_DNS_MODE)
            ?: fallbackSnapshot?.dnsMode
            ?: "Auto (DoH)"
        val routingMode = intent?.getStringExtra(EXTRA_ROUTING_MODE)
            ?: fallbackSnapshot?.routingMode
            ?: "Global"
        val perAppProxyEnabled = intent?.getBooleanExtra(
            EXTRA_PER_APP_PROXY_ENABLED,
            fallbackSnapshot?.perAppProxyEnabled ?: false
        ) ?: (fallbackSnapshot?.perAppProxyEnabled ?: false)
        val bypassSelectedApps = intent?.getBooleanExtra(
            EXTRA_BYPASS_SELECTED_APPS,
            fallbackSnapshot?.bypassSelectedApps ?: false
        ) ?: (fallbackSnapshot?.bypassSelectedApps ?: false)
        val selectedAppPackages = intent?.getStringArrayListExtra(EXTRA_SELECTED_APP_PACKAGES)?.toSet()
            ?: fallbackSnapshot?.selectedAppPackages
            ?: emptySet()

        val netShieldEnabled = intent?.getBooleanExtra(
            EXTRA_NETSHIELD_ENABLED,
            fallbackSnapshot?.netShieldEnabled ?: false
        ) ?: (fallbackSnapshot?.netShieldEnabled ?: false)
        val blockAdultContent = intent?.getBooleanExtra(
            EXTRA_BLOCK_ADULT_CONTENT,
            fallbackSnapshot?.blockAdultContent ?: false
        ) ?: (fallbackSnapshot?.blockAdultContent ?: false)
        val splitExcludeIps = intent?.getStringArrayListExtra(EXTRA_SPLIT_EXCLUDE_IPS)?.toList()
            ?: fallbackSnapshot?.splitExcludeIps
            ?: emptyList()
        val splitIncludeIps = intent?.getStringArrayListExtra(EXTRA_SPLIT_INCLUDE_IPS)?.toList()
            ?: fallbackSnapshot?.splitIncludeIps
            ?: emptyList()

        val rootModeOn = VpnPreferencesStore(applicationContext).loadSettings().rootMode
        if (tunMode && !rootModeOn && prepare(this) != null) {
            fail("VPN permission denied")
            stopSelf()
            return START_NOT_STICKY
        }
        if (host.isBlank() || xrayJson.isBlank()) {
            fail("Server has no usable config")
            stopSelf()
            return START_NOT_STICKY
        }

        val gen = commandGeneration.incrementAndGet()
        clearLastError()
        setConnectStage(1)
        _isServiceRunning.value = false
        _trafficSnapshot.value = TunnelTrafficSnapshot()
        appendLog(
            "Starting tunnel -> $country ($host:$port) · " +
                "${if (tunMode) "TUN" else "Proxy"} · DNS=$dnsMode · Route=$routingMode"
        )

        val subtitle = if (tunMode) "$protocol · $host" else "Proxy 127.0.0.1:10808 · $host"
        if (!ensureForeground(country, subtitle)) {
            stopSelf()
            return START_NOT_STICKY
        }

        try {
            worker.execute {
                startTunnelInternal(
                    gen = gen,
                    country = country,
                    host = host,
                    port = port,
                    protocol = protocol,
                    xrayJson = xrayJson,
                    tunMode = tunMode,
                    enableIpv6 = enableIpv6,
                    dnsMode = dnsMode,
                    routingMode = routingMode,
                    perAppProxyEnabled = perAppProxyEnabled,
                    bypassSelectedApps = bypassSelectedApps,
                    selectedAppPackages = selectedAppPackages,
                    netShieldEnabled = netShieldEnabled,
                    blockAdultContent = blockAdultContent,
                    splitExcludeIps = splitExcludeIps,
                    splitIncludeIps = splitIncludeIps
                )
            }
        } catch (e: Exception) {
            fail("Couldn't schedule VPN worker: ${e.message}")
            stopSelf()
            return START_NOT_STICKY
        }

        return START_STICKY
    }

    private fun startTunnelInternal(
        gen: Int,
        country: String,
        host: String,
        port: Int,
        protocol: String,
        xrayJson: String,
        tunMode: Boolean,
        enableIpv6: Boolean,
        dnsMode: String,
        routingMode: String,
        perAppProxyEnabled: Boolean,
        bypassSelectedApps: Boolean,
        selectedAppPackages: Set<String>,
        netShieldEnabled: Boolean = false,
        blockAdultContent: Boolean = false,
        splitExcludeIps: List<String> = emptyList(),
        splitIncludeIps: List<String> = emptyList()
    ) {
        if (commandGeneration.get() != gen) return
        teardownActiveResources()
        if (commandGeneration.get() != gen) return

        val rootSettings = VpnPreferencesStore(applicationContext).loadSettings()
        if (rootSettings.rootMode && tunMode) {
            startRootTunnel(
                gen = gen,
                mtu = rootSettings.mtu,
                snapshot = ActiveTunnelSnapshot(
                    country = country,
                    host = host,
                    port = port,
                    protocol = protocol,
                    xrayJson = xrayJson,
                    tunMode = tunMode,
                    enableIpv6 = enableIpv6,
                    dnsMode = dnsMode,
                    routingMode = routingMode,
                    perAppProxyEnabled = perAppProxyEnabled,
                    bypassSelectedApps = bypassSelectedApps,
                    selectedAppPackages = selectedAppPackages,
                    netShieldEnabled = netShieldEnabled,
                    blockAdultContent = blockAdultContent,
                    splitExcludeIps = splitExcludeIps,
                    splitIncludeIps = splitIncludeIps
                )
            )
            return
        }

        try {
            setConnectStage(2)
            var tunFd = 0
            if (tunMode) {
                val settingsNow = VpnPreferencesStore(applicationContext).loadSettings()
                val tunMtu = settingsNow.mtu
                val dnsServers = effectiveDnsServers(dnsMode, netShieldEnabled, blockAdultContent, settingsNow)
                val builder = Builder()
                    .setSession("Nothing VPN - $country ($host)")
                    .setMtu(tunMtu)
                    .addAddress("10.26.0.1", 30)
                    .addAddress("fd00:26::1", 126)
                dnsServers.forEach { builder.addDnsServer(it) }
                configureRoutes(
                    builder = builder,
                    splitEnabled = perAppProxyEnabled,
                    bypassSelected = bypassSelectedApps,
                    includeIps = splitIncludeIps,
                    excludeIps = splitExcludeIps
                )

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    builder.setMetered(false)
                }
                configurePerAppRouting(builder, perAppProxyEnabled, bypassSelectedApps, selectedAppPackages)

                val established = builder.establish()
                    ?: error("Android OS rejected TUN interface creation")

                if (commandGeneration.get() != gen) {
                    try {
                        established.close()
                    } catch (_: Exception) {
                    }
                    return
                }
                vpnInterface = established
                tunFd = established.fd
                appendLog(
                    "TUN interface up (MTU=$tunMtu, DNS=${dnsServers.joinToString()}, IPv6=$enableIpv6" +
                        (if (netShieldEnabled) ", NetShield${if (blockAdultContent) "+adult" else ""}" else "") + ")"
                )
            }

            initializeXray()
            if (commandGeneration.get() != gen) {
                teardownActiveResources()
                return
            }

            val core = Libv2ray.newCoreController(CoreCallback(gen))
            coreController = core
            core.startLoop(xrayJson, tunFd)
            appendLog("Xray core loop started (${if (tunMode) "fd=$tunFd" else "SOCKS 10808"})")

            if (commandGeneration.get() != gen) {
                teardownActiveResources()
                return
            }

            setConnectStage(3)
            val verifiedDelay = verifyLiveTunnelDelay(core)
            if (commandGeneration.get() != gen) {
                teardownActiveResources()
                return
            }
            if (verifiedDelay <= 0L || !core.isRunning) {
                fail(if (hasInternet(applicationContext)) "$host:$port unreachable" else MSG_NO_INTERNET)
                teardownActiveResources()
                try {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                } catch (_: Exception) {
                }
                stopSelf()
                return
            }
            appendLog("Tunnel verified live HTTP 204 probe (${verifiedDelay} ms)")

            VpnPreferencesStore(applicationContext).saveActiveTunnelSnapshot(
                ActiveTunnelSnapshot(
                    country = country,
                    host = host,
                    port = port,
                    protocol = protocol,
                    xrayJson = xrayJson,
                    tunMode = tunMode,
                    enableIpv6 = enableIpv6,
                    dnsMode = dnsMode,
                    routingMode = routingMode,
                    perAppProxyEnabled = perAppProxyEnabled,
                    bypassSelectedApps = bypassSelectedApps,
                    selectedAppPackages = selectedAppPackages,
                    netShieldEnabled = netShieldEnabled,
                    blockAdultContent = blockAdultContent,
                    splitExcludeIps = splitExcludeIps,
                    splitIncludeIps = splitIncludeIps
                )
            )

            activeHost = host
            activePort = port
            activeIncludeDirectStats = false
            _lastError.value = null
            _trafficSnapshot.value = TunnelTrafficSnapshot()
            setConnectStage(0)
            _isServiceRunning.value = true
            beginUsageSession(country)
            NothingTileService.requestTileUpdate(applicationContext)
            startTrafficStatsPolling(gen, core)
            startNetworkMonitor(gen)

            val verifiedSubtitle = if (tunMode) {
                if (enableIpv6) "IPv4 + IPv6 · $host" else "$host"
            } else {
                "Proxy 127.0.0.1:10808 · $host"
            }
            updateForegroundNotification(country, verifiedSubtitle)
        } catch (e: Throwable) {
            if (commandGeneration.get() == gen) {
                fail("Connection failed: ${e.message ?: "native VPN engine unavailable"}")
                teardownActiveResources()
                try {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                } catch (_: Exception) {
                }
                stopSelf()
            }
        }
    }

    private fun startRootTunnel(gen: Int, mtu: Int, snapshot: ActiveTunnelSnapshot) {
        teardownActiveResources()
        if (commandGeneration.get() != gen) return
        try {
            setConnectStage(2)
            if (!RootXrayCore.isAvailable(this)) {
                error("Root mode needs the Xray binary (libxray.so), which is not bundled in this build")
            }
            if (!RootShell.granted(20_000)) {
                error("Root access was not granted. Allow root for Nothing VPN or turn Root mode off")
            }
            val iface = RootXrayCore.activeInterface(this) ?: error("No active network to tunnel through")
            val core = RootXrayCore(applicationContext)
            rootCore = core
            appendLog("Root mode: starting Xray as root on $iface (MTU=$mtu)")
            core.start(RootXrayCore.buildConfig(snapshot.xrayJson, iface, mtu), iface, mtu, snapshot.enableIpv6)
            if (commandGeneration.get() != gen) {
                teardownActiveResources()
                return
            }
            setConnectStage(3)
            appendLog("Root mode: TUN ${RootXrayCore.IFACE} is up")

            VpnPreferencesStore(applicationContext).saveActiveTunnelSnapshot(snapshot)
            activeHost = snapshot.host
            activePort = snapshot.port
            activeIncludeDirectStats = false
            _lastError.value = null
            _trafficSnapshot.value = TunnelTrafficSnapshot()
            setConnectStage(0)
            _isServiceRunning.value = true
            beginUsageSession(snapshot.country)
            NothingTileService.requestTileUpdate(applicationContext)
            startRootStatsPolling(gen, core)
            startRootNetworkMonitor(gen, core, snapshot, mtu, iface)
            updateForegroundNotification(snapshot.country, "Root mode · ${snapshot.host}")
        } catch (e: Throwable) {
            if (commandGeneration.get() == gen) {
                fail("Root mode failed: ${e.message ?: e.javaClass.simpleName}")
                teardownActiveResources()
                try {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                } catch (_: Exception) {
                }
                stopSelf()
            }
        }
    }

    private fun startRootStatsPolling(gen: Int, core: RootXrayCore) {
        statsTask?.cancel(false)
        var lastUp = -1L
        var lastDown = -1L
        statsTask = statsScheduler.scheduleAtFixedRate(
            {
                if (commandGeneration.get() != gen || !_isServiceRunning.value) return@scheduleAtFixedRate
                val (up, down) = core.totals()
                if (lastUp >= 0L) {
                    val upDelta = (up - lastUp).coerceAtLeast(0L)
                    val downDelta = (down - lastDown).coerceAtLeast(0L)
                    recordUsage(upDelta, downDelta)
                    val prev = _trafficSnapshot.value
                    _trafficSnapshot.value = TunnelTrafficSnapshot(
                        uploadBytes = prev.uploadBytes + upDelta,
                        downloadBytes = prev.downloadBytes + downDelta,
                        uploadBytesPerSec = upDelta,
                        downloadBytesPerSec = downDelta,
                        elapsedSeconds = prev.elapsedSeconds + 1L
                    )
                    refreshTrafficNotification()
                }
                lastUp = up
                lastDown = down
            },
            1L,
            1L,
            TimeUnit.SECONDS
        )
    }

    private fun startRootNetworkMonitor(
        gen: Int,
        core: RootXrayCore,
        snapshot: ActiveTunnelSnapshot,
        mtu: Int,
        startIface: String
    ) {
        networkMonitor?.stop()
        val cm = getSystemService(ConnectivityManager::class.java) ?: return
        var currentIface = startIface
        val monitor = NetworkMonitor(cm) { reason ->
            if (commandGeneration.get() != gen || !_isServiceRunning.value) return@NetworkMonitor
            val newIface = RootXrayCore.activeInterface(applicationContext) ?: return@NetworkMonitor
            if (newIface == currentIface) return@NetworkMonitor
            appendLog("Root mode: network changed ($reason) $currentIface -> $newIface, rebinding")
            worker.execute {
                if (commandGeneration.get() != gen) return@execute
                try {
                    core.start(RootXrayCore.buildConfig(snapshot.xrayJson, newIface, mtu), newIface, mtu, snapshot.enableIpv6)
                    currentIface = newIface
                } catch (e: Throwable) {
                    fail("Root connection lost: ${e.message ?: e.javaClass.simpleName}")
                }
            }
        }
        networkMonitor = monitor
        monitor.start()
    }

    private fun startNetworkMonitor(gen: Int) {
        networkMonitor?.stop()
        val cm = getSystemService(ConnectivityManager::class.java) ?: return
        val monitor = NetworkMonitor(cm) { reason ->
            if (commandGeneration.get() != gen || !_isServiceRunning.value) return@NetworkMonitor
            appendLog("Network handover detected: $reason")
            VpnPreferencesStore(applicationContext).invalidateBaseline()
            val core = coreController ?: return@NetworkMonitor
            val delay = verifyLiveTunnelDelay(core)
            if (delay > 0L && core.isRunning) {
                appendLog("Tunnel survived handover (${delay} ms)")
            } else {
                appendLog("Tunnel unresponsive after handover — checking reserve")
                triggerReserveFailover(expectedGen = gen, reason = "Network handover ($reason)")
            }
        }
        networkMonitor = monitor
        monitor.start()
    }

    private fun triggerReserveFailover(expectedGen: Int, reason: String) {
        if (isFailoverInProgress || commandGeneration.get() != expectedGen) return
        isFailoverInProgress = true
        showReconnectingNotification(reason)
        serviceScope.launch {
            try {
                val dao = VpnDatabase.getInstance(applicationContext).vpnDao()
                val prefsStore = VpnPreferencesStore(applicationContext)
                val settings = prefsStore.loadSettings()
                val all = dao.getAllServersOnce()

                val failedServer = all.firstOrNull { it.host == activeHost && it.port == activePort }
                if (failedServer != null) {
                    dao.updateServer(failedServer.copy(failCount = failedServer.failCount + 1, isSelected = false))
                }

                val candidates = all
                    .filterNot { it.host == activeHost && it.port == activePort }
                    .sortedWith(
                        compareBy<com.nothing.vpn.data.ServerEntity> { it.failCount }
                            .thenBy { if (it.pingMs > 0) it.pingMs else Int.MAX_VALUE }
                            .thenBy { it.protocolTier }
                    )

                val parser = V2RayParserAndFetcher()
                var chosen: com.nothing.vpn.data.ServerEntity? = null
                for (candidate in candidates.take(6)) {
                    val probe = parser.measureRealXrayDelayOrNull(applicationContext, candidate, settings)
                    if (probe is XrayProbeResult.Success) {
                        chosen = candidate.copy(
                            pingMs = probe.delayMs,
                            lastAliveAt = System.currentTimeMillis(),
                            failCount = 0
                        )
                        break
                    }
                }

                if (chosen == null) {
                    _serviceNotice.value = "No reserve server reachable ($reason)"
                    restoreConnectedNotification()
                    return@launch
                }

                dao.clearSelection()
                dao.updateServer(chosen.copy(isSelected = true))
                val baseJson = parser.resolveConfigJson(chosen)
                val runtimeJson = parser.applyRuntimeSettingsToXrayJson(baseJson, settings)
                val nextGen = commandGeneration.incrementAndGet()
                appendLog("Smart failover -> ${chosen.countryName} (${chosen.host}:${chosen.port}) [$reason]")
                _serviceNotice.value = "Switched to ${chosen.countryName} ($reason)"

                worker.execute {
                    startTunnelInternal(
                        gen = nextGen,
                        country = chosen.countryName,
                        host = chosen.host,
                        port = chosen.port,
                        protocol = chosen.protocolCore,
                        xrayJson = runtimeJson,
                        tunMode = settings.tunMode,
                        enableIpv6 = settings.ipv6Enabled,
                        dnsMode = settings.dnsMode,
                        routingMode = settings.routingMode,
                        perAppProxyEnabled = settings.perAppProxyEnabled,
                        bypassSelectedApps = settings.bypassSelectedApps,
                        selectedAppPackages = settings.activeSplitApps,
                        netShieldEnabled = settings.netShieldEnabled,
                        blockAdultContent = settings.blockAdultContent,
                        splitExcludeIps = settings.splitExcludeIps,
                        splitIncludeIps = settings.splitIncludeIps
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                appendLog("Failover skipped: ${e.message}")
                restoreConnectedNotification()
            } finally {
                isFailoverInProgress = false
            }
        }
    }

    private fun startTrafficStatsPolling(gen: Int, core: CoreController) {
        statsTask?.cancel(false)
        statsTask = statsScheduler.scheduleAtFixedRate(
            {
                if (commandGeneration.get() != gen || !_isServiceRunning.value) return@scheduleAtFixedRate
                val raw = try {
                    core.queryAllOutboundTrafficStats().orEmpty()
                } catch (_: Throwable) {
                    ""
                }
                val (upDelta, downDelta) = parseOutboundTrafficStats(
                    rawStats = raw,
                    includeDirect = activeIncludeDirectStats
                )
                recordUsage(upDelta, downDelta)
                val prev = _trafficSnapshot.value
                _trafficSnapshot.value = TunnelTrafficSnapshot(
                    uploadBytes = prev.uploadBytes + upDelta,
                    downloadBytes = prev.downloadBytes + downDelta,
                    uploadBytesPerSec = upDelta,
                    downloadBytesPerSec = downDelta,
                    elapsedSeconds = prev.elapsedSeconds + 1L
                )
                refreshTrafficNotification()
            },
            1L,
            1L,
            TimeUnit.SECONDS
        )
    }

    private fun verifyLiveTunnelDelay(core: CoreController): Long {
        val settings = VpnPreferencesStore(applicationContext).loadSettings()
        val primary = try {
            core.measureDelay(ProbeUrls.primaryFor(settings))
        } catch (_: Throwable) {
            -1L
        }
        if (primary > 0L) return primary
        return try {
            core.measureDelay(ProbeUrls.backupFor(settings))
        } catch (_: Throwable) {
            -1L
        }
    }

    private fun enqueueCleanup(expectedGen: Int, stopServiceAfter: Boolean) {
        try {
            worker.execute {
                if (commandGeneration.get() == expectedGen || stopServiceAfter) {
                    teardownActiveResources()
                    try {
                        stopForeground(STOP_FOREGROUND_REMOVE)
                    } catch (_: Exception) {
                    }
                    if (stopServiceAfter) {
                        stopSelf()
                    }
                }
            }
        } catch (_: Exception) {
            teardownActiveResources()
            try {
                stopForeground(STOP_FOREGROUND_REMOVE)
            } catch (_: Exception) {
            }
            if (stopServiceAfter) stopSelf()
        }
    }

    private fun teardownActiveResources() {
        finishUsageSession()
        networkMonitor?.stop()
        networkMonitor = null
        statsTask?.cancel(false)
        statsTask = null
        val coreToStop = coreController
        coreController = null
        if (coreToStop != null) {
            stopCoreWithGrace(coreToStop)
        }
        val rootToStop = rootCore
        rootCore = null
        if (rootToStop != null) {
            val t = Thread({ runCatching { rootToStop.stop() } }, "xray-root-stop").apply { isDaemon = true; start() }
            runCatching { t.join(STOP_GRACE_MILLIS * 2) }
        }
        val fdToClose = vpnInterface
        vpnInterface = null
        if (fdToClose != null) {
            try {
                fdToClose.close()
            } catch (_: Exception) {
            }
        }
    }

    private fun stopCoreWithGrace(core: CoreController) {
        val stopThread = Thread(
            {
                try {
                    core.stopLoop()
                } catch (e: Throwable) {
                    Log.w(TAG, "stopLoop threw: ${e.message}")
                }
            },
            "xray-stop"
        ).apply {
            isDaemon = true
            start()
        }
        try {
            stopThread.join(STOP_GRACE_MILLIS)
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        }
        if (stopThread.isAlive) {
            Log.w(TAG, "Xray stopLoop exceeded ${STOP_GRACE_MILLIS}ms grace period; detaching")
        }
    }

    private fun beginUsageSession(server: String) {
        synchronized(usageLock) {
            usageSessionStart = System.currentTimeMillis()
            usageSessionServer = server
            usageSessionUp = 0L
            usageSessionDown = 0L
            usagePendingUp = 0L
            usagePendingDown = 0L
            usageLastFlush = usageSessionStart
        }
    }

    private fun recordUsage(up: Long, down: Long) {
        if (up <= 0L && down <= 0L) return
        synchronized(usageLock) {
            if (usageSessionStart == 0L) return
            usageSessionUp += up
            usageSessionDown += down
            usagePendingUp += up
            usagePendingDown += down
            val now = System.currentTimeMillis()
            if (now - usageLastFlush >= USAGE_FLUSH_MILLIS) flushUsageLocked(now)
        }
    }

    private fun flushUsageLocked(now: Long) {
        UsageStore.addToday(applicationContext, usagePendingUp, usagePendingDown)
        usagePendingUp = 0L
        usagePendingDown = 0L
        usageLastFlush = now
    }

    private fun finishUsageSession() {
        synchronized(usageLock) {
            if (usageSessionStart == 0L) return
            val now = System.currentTimeMillis()
            flushUsageLocked(now)
            UsageStore.saveSession(
                applicationContext,
                UsageSession(usageSessionStart, now, usageSessionServer, usageSessionUp, usageSessionDown)
            )
            usageSessionStart = 0L
            usageSessionUp = 0L
            usageSessionDown = 0L
        }
    }

    private fun effectiveDnsServers(
        mode: String,
        netShield: Boolean,
        blockAdult: Boolean,
        settings: AppSettingsState
    ): List<String> = when {
        netShield -> AppSettingsState.netShieldDns(blockAdult)
        AppSettingsState.activeCustomDns(settings).isNotEmpty() -> AppSettingsState.activeCustomDns(settings)
        else -> listOf(selectedDns(mode))
    }

    private fun configureRoutes(
        builder: Builder,
        splitEnabled: Boolean,
        bypassSelected: Boolean,
        includeIps: List<String>,
        excludeIps: List<String>
    ) {
        val incIps = if (splitEnabled && !bypassSelected) includeIps else emptyList()
        val exIps = if (splitEnabled && bypassSelected) excludeIps else emptyList()

        if (incIps.isNotEmpty()) {
            var added = 0
            incIps.forEach { ip ->
                val ok = runCatching { builder.addRoute(ip.substringBefore('/'), IpRoutes.prefixLength(ip)) }.isSuccess
                if (ok) added++ else appendLog("Route $ip rejected by Android")
            }
            if (added == 0) error("None of the included IP addresses could be routed")
            return
        }

        if (exIps.isNotEmpty() && Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            var added = 0
            (IpRoutes.routes(false, exIps) + IpRoutes.routes(true, exIps)).forEach { (addr, len) ->
                if (runCatching { builder.addRoute(addr, len) }.isSuccess) added++
            }
            if (added == 0) error("No usable routes left after excluding IP addresses")
            return
        }

        builder.addRoute("0.0.0.0", 0)
        builder.addRoute("::", 0)
        if (exIps.isNotEmpty() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            exIps.forEach { ip ->
                runCatching {
                    builder.excludeRoute(
                        IpPrefix(InetAddress.getByName(ip.substringBefore('/')), IpRoutes.prefixLength(ip))
                    )
                }.onFailure { appendLog("Excluded address $ip rejected by Android") }
            }
        }
    }

    private fun configurePerAppRouting(
        builder: Builder,
        enabled: Boolean,
        bypassSelectedApps: Boolean,
        selectedPackages: Set<String>
    ) {
        val packages = selectedPackages.filter { it != packageName }.toSet()
        if (!enabled || packages.isEmpty()) {
            builder.addDisallowedApplication(packageName)
            return
        }
        packages.forEach { pkg ->
            try {
                if (bypassSelectedApps) builder.addDisallowedApplication(pkg)
                else builder.addAllowedApplication(pkg)
            } catch (_: PackageManager.NameNotFoundException) {
                Log.w(TAG, "Skipping unavailable per-app package: $pkg")
            }
        }
        if (bypassSelectedApps) {
            builder.addDisallowedApplication(packageName)
        }
    }

    private fun initializeXray() {
        if (coreEnvInitialized) return
        Seq.setContext(applicationContext)
        val androidId = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ANDROID_ID
        ).orEmpty()
        val deviceId = Base64.encodeToString(
            MessageDigest.getInstance("SHA-256")
                .digest("nothing:$androidId".toByteArray(Charsets.UTF_8))
                .copyOf(32),
            Base64.NO_PADDING or Base64.URL_SAFE or Base64.NO_WRAP
        )
        val assetPath = (applicationContext.getExternalFilesDir("assets")
            ?: applicationContext.getDir("assets", MODE_PRIVATE)).absolutePath
        Libv2ray.initCoreEnv(assetPath, deviceId)
        coreEnvInitialized = true
    }

    private fun selectedDns(mode: String): String = when {
        mode.contains("8.8.8.8") -> "8.8.8.8"
        mode.contains("9.9.9.9") -> "9.9.9.9"
        mode.contains("94.140.14.14") -> "94.140.14.14"
        else -> "1.1.1.1"
    }

    private fun fail(message: String) {
        Log.e(TAG, message)
        appendLog("ERROR: $message")
        setConnectStage(0)
        _isServiceRunning.value = false
        _trafficSnapshot.value = TunnelTrafficSnapshot()
        _lastError.value = message
        notifState = NState.Idle
        notifyFailure(message)
        NothingTileService.requestTileUpdate(applicationContext)
    }

    override fun onRevoke() {
        appendLog("VPN permission revoked by Android OS")
        val gen = commandGeneration.incrementAndGet()
        setConnectStage(0)
        _isServiceRunning.value = false
        _trafficSnapshot.value = TunnelTrafficSnapshot()
        _lastError.value = "VPN revoked by Android"
        notifState = NState.Idle
        notifyFailure("VPN revoked by Android")
        NothingTileService.requestTileUpdate(applicationContext)
        enqueueCleanup(expectedGen = gen, stopServiceAfter = true)
        super.onRevoke()
    }

    override fun onDestroy() {
        notifState = NState.Idle
        val gen = commandGeneration.incrementAndGet()
        setConnectStage(0)
        _isServiceRunning.value = false
        _trafficSnapshot.value = TunnelTrafficSnapshot()
        NothingTileService.requestTileUpdate(applicationContext)
        enqueueCleanup(expectedGen = gen, stopServiceAfter = false)
        statsScheduler.shutdownNow()
        worker.shutdown()
        super.onDestroy()
    }

    private fun ensureForeground(country: String, subtitle: String): Boolean {
        createNotificationChannel()
        getSystemService(NotificationManager::class.java)?.cancel(ERROR_NOTIFICATION_ID)
        notifCountry = country
        notifSubtitle = subtitle
        notifState = NState.Connecting
        return try {
            startForeground(NOTIFICATION_ID, buildForegroundNotification())
            true
        } catch (e: Exception) {
            fail("Couldn't start VPN notification: ${e.message}")
            false
        }
    }

    /** Connected (or Connecting) state with the server details shown under the title. */
    private fun updateForegroundNotification(country: String, subtitle: String) {
        notifCountry = country
        notifSubtitle = subtitle
        notifState = NState.Connected
        postForegroundNotification()
    }

    private fun showReconnectingNotification(reason: String) {
        if (notifState == NState.Idle) return
        notifDetail = reason
        notifState = NState.Reconnecting
        postForegroundNotification()
    }

    private fun restoreConnectedNotification() {
        if (notifState != NState.Reconnecting) return
        notifState = NState.Connected
        postForegroundNotification()
    }

    private fun postForegroundNotification() {
        if (notifState == NState.Idle) return
        try {
            val manager = getSystemService(NotificationManager::class.java) ?: return
            manager.notify(NOTIFICATION_ID, buildForegroundNotification())
        } catch (_: Exception) {
        }
    }

    /** Live speed/total line, refreshed at most every couple of seconds. */
    private fun refreshTrafficNotification() {
        if (notifState != NState.Connected || !_isServiceRunning.value) return
        val now = SystemClock.elapsedRealtime()
        if (now - lastTrafficNotifAt < TRAFFIC_NOTIF_REFRESH_MS) return
        lastTrafficNotifAt = now
        postForegroundNotification()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Nothing VPN Tunnel",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
        }
    }

    private fun openAppIntent(): PendingIntent = PendingIntent.getActivity(
        this,
        0,
        Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        },
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    private fun trafficLine(): String? {
        val t = _trafficSnapshot.value
        if (t.uploadBytes <= 0L && t.downloadBytes <= 0L && t.elapsedSeconds <= 0L) return null
        return "\u2193 ${fmtNotifBytes(t.downloadBytes)} \u00B7 ${fmtNotifSpeed(t.downloadBytesPerSec)}   " +
            "\u2191 ${fmtNotifBytes(t.uploadBytes)} \u00B7 ${fmtNotifSpeed(t.uploadBytesPerSec)}"
    }

    private fun buildForegroundNotification(): Notification {
        val disconnectIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, XrayVpnService::class.java).apply { action = ACTION_DISCONNECT },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val state = notifState
        val country = notifCountry
        val subtitle = notifSubtitle
        val traffic = if (state == NState.Connected) trafficLine() else null

        val title = when (state) {
            NState.Connecting -> "Connecting to $country"
            NState.Reconnecting -> "Reconnecting"
            else -> "Connected to $country"
        }
        val text = when {
            state == NState.Reconnecting -> notifDetail.ifBlank { country }
            traffic != null -> traffic
            else -> subtitle
        }
        val icon = when (state) {
            NState.Connected -> R.drawable.ic_vpn_shield
            else -> R.drawable.ic_stat_shield_connecting
        }
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(icon)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(openAppIntent())
            .addAction(0, "Disconnect", disconnectIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        if (traffic != null && subtitle.isNotBlank()) builder.setSubText(subtitle)
        return builder.build()
    }

    /** Dismissible failure notice that outlives the foreground notification. */
    private fun notifyFailure(message: String) {
        try {
            createNotificationChannel()
            val manager = getSystemService(NotificationManager::class.java) ?: return
            manager.notify(
                ERROR_NOTIFICATION_ID,
                NotificationCompat.Builder(this, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_stat_shield_off)
                    .setContentTitle("Connection error")
                    .setContentText(message)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                    .setContentIntent(openAppIntent())
                    .setAutoCancel(true)
                    .setOnlyAlertOnce(true)
                    .setShowWhen(false)
                    .setCategory(NotificationCompat.CATEGORY_ERROR)
                    .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                    .build()
            )
        } catch (_: Exception) {
        }
    }

    private fun fmtNotifBytes(bytes: Long): String {
        val b = bytes.coerceAtLeast(0L).toDouble()
        val (v, unit) = when {
            b < 1024.0 -> b to "B"
            b < 1024.0 * 1024.0 -> b / 1024.0 to "KB"
            b < 1024.0 * 1024.0 * 1024.0 -> b / (1024.0 * 1024.0) to "MB"
            else -> b / (1024.0 * 1024.0 * 1024.0) to "GB"
        }
        return String.format(java.util.Locale.US, if (v >= 10.0 || unit == "B") "%.0f %s" else "%.1f %s", v, unit)
    }

    private fun fmtNotifSpeed(bytesPerSec: Long): String = fmtNotifBytes(bytesPerSec) + "/s"

    private inner class CoreCallback(
        private val generation: Int
    ) : CoreCallbackHandler {
        override fun startup(): Long = 0

        override fun shutdown(): Long {
            Log.w(TAG, "Xray core reported shutdown")
            appendLog("Xray core reported shutdown")
            if (commandGeneration.get() == generation) {
                val expectedGen = commandGeneration.incrementAndGet()
                setConnectStage(0)
                _isServiceRunning.value = false
                _trafficSnapshot.value = TunnelTrafficSnapshot()
                enqueueCleanup(expectedGen = expectedGen, stopServiceAfter = true)
            }
            return 0
        }

        override fun onEmitStatus(level: Long, message: String?): Long {
            if (!message.isNullOrBlank()) {
                Log.d(TAG, "Xray[$level]: $message")
                appendLog("Xray[$level]: ${message.trim()}")
            }
            return 0
        }
    }

    companion object {
        fun connectIntent(
            ctx: Context,
            server: ServerEntity,
            settings: AppSettingsState,
            xrayJson: String
        ): Intent = Intent(ctx, XrayVpnService::class.java).apply {
            action = ACTION_CONNECT
            putExtra(EXTRA_SERVER_COUNTRY, server.countryName)
            putExtra(EXTRA_SERVER_HOST, server.host)
            putExtra(EXTRA_SERVER_PORT, server.port)
            putExtra(EXTRA_SERVER_PROTOCOL, server.protocolCore)
            putExtra(EXTRA_XRAY_JSON, xrayJson)
            putExtra(EXTRA_TUN_MODE, settings.tunMode)
            putExtra(EXTRA_ENABLE_IPV6, settings.ipv6Enabled)
            putExtra(EXTRA_DNS_MODE, settings.dnsMode)
            putExtra(EXTRA_ROUTING_MODE, settings.routingMode)
            putExtra(EXTRA_PER_APP_PROXY_ENABLED, settings.perAppProxyEnabled)
            putExtra(EXTRA_BYPASS_SELECTED_APPS, settings.bypassSelectedApps)
            putStringArrayListExtra(EXTRA_SELECTED_APP_PACKAGES, ArrayList(settings.activeSplitApps))
            putExtra(EXTRA_NETSHIELD_ENABLED, settings.netShieldEnabled)
            putExtra(EXTRA_BLOCK_ADULT_CONTENT, settings.blockAdultContent)
            putStringArrayListExtra(EXTRA_SPLIT_EXCLUDE_IPS, ArrayList(settings.splitExcludeIps))
            putStringArrayListExtra(EXTRA_SPLIT_INCLUDE_IPS, ArrayList(settings.splitIncludeIps))
        }

        const val ACTION_CONNECT = "com.nothing.vpn.vpn.ACTION_CONNECT"
        const val ACTION_DISCONNECT = "com.nothing.vpn.vpn.ACTION_DISCONNECT"
        const val EXTRA_SERVER_COUNTRY = "extra_server_country"
        const val EXTRA_SERVER_HOST = "extra_server_host"
        const val EXTRA_SERVER_PORT = "extra_server_port"
        const val EXTRA_SERVER_PROTOCOL = "extra_server_protocol"
        const val EXTRA_XRAY_JSON = "extra_xray_json"
        const val EXTRA_TUN_MODE = "extra_tun_mode"
        const val EXTRA_ENABLE_IPV6 = "extra_enable_ipv6"
        const val EXTRA_DNS_MODE = "extra_dns_mode"
        const val EXTRA_ROUTING_MODE = "extra_routing_mode"
        const val EXTRA_PER_APP_PROXY_ENABLED = "extra_per_app_proxy_enabled"
        const val EXTRA_BYPASS_SELECTED_APPS = "extra_bypass_selected_apps"
        const val EXTRA_SELECTED_APP_PACKAGES = "extra_selected_app_packages"
        const val EXTRA_NETSHIELD_ENABLED = "extra_netshield_enabled"
        const val EXTRA_BLOCK_ADULT_CONTENT = "extra_block_adult_content"
        const val EXTRA_SPLIT_EXCLUDE_IPS = "extra_split_exclude_ips"
        const val EXTRA_SPLIT_INCLUDE_IPS = "extra_split_include_ips"
        private const val USAGE_FLUSH_MILLIS = 10_000L
        private const val CHANNEL_ID = "v2ray_vpn_tunnel_channel"
        private const val NOTIFICATION_ID = 2048
        private const val ERROR_NOTIFICATION_ID = 2049
        private const val TRAFFIC_NOTIF_REFRESH_MS = 2_000L
        private const val STOP_GRACE_MILLIS = 5_000L
        private const val TAG = "XrayVpnService"
        private const val MAX_LOG_ENTRIES = 250

        private val logLock = Any()
        private val logBuffer = ArrayDeque<String>(MAX_LOG_ENTRIES)

        private val _isServiceRunning = MutableStateFlow(false)
        val isServiceRunning: StateFlow<Boolean> = _isServiceRunning.asStateFlow()
        private val _connectStage = MutableStateFlow(0)
        val connectStage: StateFlow<Int> = _connectStage.asStateFlow()
        private val _lastError = MutableStateFlow<String?>(null)
        val lastError: StateFlow<String?> = _lastError.asStateFlow()
        private val _serviceNotice = MutableStateFlow<String?>(null)
        val serviceNotice: StateFlow<String?> = _serviceNotice.asStateFlow()
        private val _trafficSnapshot = MutableStateFlow(TunnelTrafficSnapshot())
        val trafficSnapshot: StateFlow<TunnelTrafficSnapshot> = _trafficSnapshot.asStateFlow()
        private val _logs = MutableStateFlow<List<String>>(emptyList())
        val logs: StateFlow<List<String>> = _logs.asStateFlow()

        internal fun setConnectStage(stage: Int) {
            _connectStage.value = stage
        }

        fun clearLastError() {
            _lastError.value = null
        }

        fun clearServiceNotice() {
            _serviceNotice.value = null
        }

        internal fun appendLog(message: String) {
            val clean = message.trim()
            if (clean.isEmpty()) return
            val stamp = synchronized(logLock) {
                val ts = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
                if (logBuffer.size >= MAX_LOG_ENTRIES) {
                    logBuffer.removeFirst()
                }
                logBuffer.addLast("[$ts] $clean")
                logBuffer.toList()
            }
            _logs.value = stamp
        }

        fun clearLogs() {
            synchronized(logLock) {
                logBuffer.clear()
            }
            _logs.value = emptyList()
        }

        internal fun parseOutboundTrafficStats(
            rawStats: String,
            includeDirect: Boolean = false
        ): Pair<Long, Long> {
            if (rawStats.isBlank()) return 0L to 0L
            var uplink = 0L
            var downlink = 0L
            rawStats.split(';').forEach { entry ->
                val trimmed = entry.trim()
                if (trimmed.isEmpty()) return@forEach
                val parts = trimmed.split(',')
                if (parts.size < 3) return@forEach
                val tag = parts[0].trim().lowercase()
                val direction = parts[1].trim().lowercase()
                val value = parts[2].trim().toLongOrNull()?.coerceAtLeast(0L) ?: return@forEach
                if (tag == "block" || (tag == "direct" && !includeDirect)) return@forEach
                when (direction) {
                    "uplink" -> uplink += value
                    "downlink" -> downlink += value
                }
            }
            return uplink to downlink
        }
    }
}
