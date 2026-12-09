package com.nothing.vpn.data

internal object AppLinks {
    const val REPO_DISPLAY = "github.com/SyedTahseen/Nothing-VPN"
    const val REPO_URL = "https://github.com/SyedTahseen/Nothing-VPN"
    const val LICENSE_URL = "$REPO_URL/blob/HEAD/LICENSE"
}

internal object ProbeUrls {
    const val PRIMARY = "https://www.gstatic.com/generate_204"
    const val BACKUP = "https://cp.cloudflare.com/generate_204"

    fun primaryFor(settings: AppSettingsState): String = AppSettingsState.testUrlOption(settings.testUrlChoice).url

    fun backupFor(settings: AppSettingsState): String =
        if (AppSettingsState.testUrlOption(settings.testUrlChoice).url == BACKUP) PRIMARY else BACKUP
}
