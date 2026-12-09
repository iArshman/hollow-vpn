package com.nothing.vpn.vpn

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import com.nothing.vpn.data.AppSettingsState
import com.nothing.vpn.data.VpnDatabase
import com.nothing.vpn.data.VpnPreferencesStore
import com.nothing.vpn.data.withMeta
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

class NothingBackgroundJobService : JobService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var activeJob: Job? = null

    override fun onStartJob(params: JobParameters?): Boolean {
        val jobId = params?.jobId ?: return false
        activeJob?.cancel()
        activeJob = scope.launch {
            try {
                when (jobId) {
                    NothingJobScheduler.JOB_ID_PULSE -> runHealthPulse(applicationContext)
                    NothingJobScheduler.JOB_ID_REFRESH,
                    NothingJobScheduler.JOB_ID_CATCHUP -> runFullRefreshIfNeeded(applicationContext)
                }
            } finally {
                jobFinished(params, false)
            }
        }
        return true
    }

    override fun onStopJob(params: JobParameters?): Boolean {
        activeJob?.cancel()
        return true
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val ALIVE_TTL_MILLIS = 12L * 60 * 60 * 1000
        private const val HEALTHY_RESERVE_RATIO = 0.60

        internal suspend fun runHealthPulse(context: Context) {
            val dao = VpnDatabase.getInstance(context).vpnDao()
            val prefs = VpnPreferencesStore(context)
            val settings = prefs.loadSettings()
            val servers = dao.getAllServersOnce().take(40)
            if (servers.isEmpty()) return

            val parser = V2RayParserAndFetcher()
            val sem = Semaphore(4)
            val now = System.currentTimeMillis()

            coroutineScope {
                servers.map { server ->
                    async {
                        sem.withPermit {
                            val result = parser.measureRealXrayDelayOrNull(context, server, settings)
                            val updated = when (result) {
                                is XrayProbeResult.Success -> server.copy(
                                    pingMs = result.delayMs,
                                    lastAliveAt = now,
                                    failCount = 0
                                )
                                XrayProbeResult.NativeUnavailable -> {
                                    val tcp = parser.measureRealTcpLatencyOrNull(server.host, server.port, 1600)
                                    if (tcp != null) server.copy(pingMs = tcp, lastAliveAt = now, failCount = 0)
                                    else server.copy(pingMs = 0, failCount = server.failCount + 1)
                                }
                                XrayProbeResult.Unreachable -> server.copy(
                                    pingMs = 0,
                                    failCount = server.failCount + 1
                                )
                            }
                            dao.updateServer(updated)
                        }
                    }
                }.awaitAll()
            }
        }

        internal suspend fun runFullRefreshIfNeeded(context: Context) {
            if (XrayVpnService.isServiceRunning.value) return

            val prefs = VpnPreferencesStore(context)
            val settings = prefs.loadSettings()
            if (!settings.subAutoUpdate) return

            val dao = VpnDatabase.getInstance(context).vpnDao()
            val existing = dao.getAllServersOnce()
            val now = System.currentTimeMillis()
            val lastFetched = dao.getSubscriptionsOnce()
                .filter { it.isEnabled && it.url.isNotBlank() }
                .maxOfOrNull { it.lastFetchedAt } ?: 0L
            val intervalMs = NothingJobScheduler.intervalMillis(settings.updateIntervalLabel)
            val stale = lastFetched > 0L && now - lastFetched >= (intervalMs * 0.9).toLong()
            if (existing.isNotEmpty() && !stale) {
                val aliveRecently = existing.count {
                    it.pingMs > 0 && it.lastAliveAt > 0L && now - it.lastAliveAt <= ALIVE_TTL_MILLIS
                }
                val ratio = aliveRecently.toDouble() / existing.size.toDouble()
                if (ratio >= HEALTHY_RESERVE_RATIO) {
                    return
                }
            }

            val subs = dao.getSubscriptionsOnce().filter { it.isEnabled && it.url.isNotBlank() }
            val urls = subs.map { it.url }.ifEmpty {
                listOfNotNull(settings.activeSubscriptionUrl.trim().takeIf { it.isNotBlank() })
            }
            if (urls.isEmpty()) return

            val parser = V2RayParserAndFetcher()
            val result = parser.fetchMultipleSubscriptionsAndRankTop15(
                subscriptions = subs,
                fallbackUrls = urls,
                context = context,
                settings = settings,
                onSubscriptionMeta = { url, meta ->
                    val row = dao.getSubscriptionByUrl(url.trim()) ?: dao.getSubscriptionByUrl(url)
                    if (row != null) dao.updateSubscription(row.withMeta(meta))
                },
                onSubscriptionStats = { staleSub, ok, count ->
                    val sub = dao.getSubscriptionByUrl(staleSub.url) ?: staleSub
                    val updated = if (ok) {
                        sub.copy(
                            successPulls = sub.successPulls + 1,
                            lastFetchedAt = System.currentTimeMillis(),
                            serverCount = count
                        )
                    } else {
                        sub.copy(failedPulls = sub.failedPulls + 1)
                    }
                    dao.updateSubscription(updated)
                }
            )
            result.onSuccess { ranked ->
                if (settings.subReplaceExisting) {
                    dao.deleteFetchedServers()
                }
                dao.clearSelection()
                val marked = ranked.mapIndexed { idx, srv -> srv.copy(isSelected = idx == 0) }
                dao.insertServers(marked)
            }
        }
    }
}

object NothingJobScheduler {
    const val JOB_ID_PULSE = 4101
    const val JOB_ID_REFRESH = 4102
    const val JOB_ID_CATCHUP = 4103

    private const val PULSE_INTERVAL_MS = 3L * 60 * 60 * 1000
    private const val MIN_REFRESH_INTERVAL_MS = 15L * 60 * 1000
    private const val CATCHUP_DELAY_MS = 3L * 60 * 1000

    fun intervalMillis(label: String): Long {
        val lower = label.lowercase()
        val num = Regex("\\d+").find(lower)?.value?.toLongOrNull() ?: 1L
        return if (lower.contains("min")) num * 60_000L else num * 3_600_000L
    }

    fun schedulePeriodicMaintenance(context: Context, settings: AppSettingsState) {
        val scheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler ?: return
        val component = ComponentName(context, NothingBackgroundJobService::class.java)

        val pulseJob = JobInfo.Builder(JOB_ID_PULSE, component)
            .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
            .setPeriodic(PULSE_INTERVAL_MS)
            .setPersisted(true)
            .build()
        scheduler.schedule(pulseJob)

        if (settings.subAutoUpdate) {
            val refreshJob = JobInfo.Builder(JOB_ID_REFRESH, component)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_UNMETERED)
                .setPeriodic(intervalMillis(settings.updateIntervalLabel).coerceAtLeast(MIN_REFRESH_INTERVAL_MS))
                .setPersisted(true)
                .build()
            scheduler.schedule(refreshJob)
        } else {
            scheduler.cancel(JOB_ID_REFRESH)
        }
    }

    fun scheduleCatchUpRefresh(context: Context) {
        val scheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler ?: return
        val component = ComponentName(context, NothingBackgroundJobService::class.java)
        val catchUpJob = JobInfo.Builder(JOB_ID_CATCHUP, component)
            .setRequiredNetworkType(JobInfo.NETWORK_TYPE_UNMETERED)
            .setMinimumLatency(CATCHUP_DELAY_MS)
            .setOverrideDeadline(CATCHUP_DELAY_MS * 4)
            .build()
        scheduler.schedule(catchUpJob)
    }
}
