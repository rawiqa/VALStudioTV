package com.valstudio.tv.data.system

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.tv.TvContract
import android.media.tv.TvInputInfo
import android.media.tv.TvInputManager
import android.net.Uri
import android.os.Build
import android.provider.Settings

data class TvInputEntry(val id: String, val label: String, val passthrough: Boolean = true)

/** Настоящие аппаратные входы имеют id вида «пакет/.Сервис/HW3». Сервисы вроде «VK Видео» входами не являются. */
private val HARDWARE_INPUT_ID = Regex("/HW\\d+")

class TvSystemSettingsHelper(private val context: Context) {

    fun openSystemSettings(): Boolean = launchSafe(Intent(Settings.ACTION_SETTINGS))

    fun openWifiSettings(): Boolean = launchSafe(Intent(Settings.ACTION_WIFI_SETTINGS))

    fun openAppsSettings(): Boolean = launchSafe(Intent(Settings.ACTION_APPLICATION_SETTINGS))

    fun openDeviceInfoSettings(): Boolean = launchSafe(Intent(Settings.ACTION_DEVICE_INFO_SETTINGS))

    /**
     * Входы для окна «Входы ТВ»: антенна (один тюнер), AV и HDMI. Служебные сервисы приложений
     * (например «VK Видео») отбрасываются, а если тюнеров несколько (цифровой и аналоговый),
     * остаётся один, предпочтительно ATV. Тюнер идёт первым.
     */
    fun listInputs(): List<TvInputEntry> {
        val real = rawInputs().filter { it.passthrough || HARDWARE_INPUT_ID.containsMatchIn(it.id) }
        val tuners = real.filter { !it.passthrough }
        val keptTuner = if (tuners.size > 1) {
            tuners.firstOrNull { it.id.contains("analog", ignoreCase = true) || it.label.equals("ATV", ignoreCase = true) }
                ?: tuners.first()
        } else null
        return real.filter { it.passthrough || tuners.size <= 1 || it == keptTuner }
    }

    /** Все входы, которые отдаёт система, без фильтрации. Тюнер идёт первым. */
    private fun rawInputs(): List<TvInputEntry> = runCatching {
        val tm = context.getSystemService(Context.TV_INPUT_SERVICE) as TvInputManager
        tm.tvInputList
            .filter { !it.isHidden(context) }
            .map { info ->
                val label = info.loadCustomLabel(context)?.toString()?.takeIf { it.isNotBlank() }
                    ?: info.loadLabel(context)?.toString()?.takeIf { it.isNotBlank() }
                    ?: info.id
                TvInputEntry(info.id, label, info.isPassthroughInput)
            }
            .sortedBy { it.passthrough }
    }.getOrDefault(emptyList())

    fun openInput(input: TvInputEntry): Boolean {
        if (input.passthrough) {
            return launchSafe(Intent(Intent.ACTION_VIEW, TvContract.buildChannelUriForPassthroughInput(input.id)))
        }
        // тюнер (антенна): просим системное ТВ показать каналы этого входа
        return launchSafe(Intent(Intent.ACTION_VIEW, TvContract.buildChannelsUriForInput(input.id))) ||
            openLiveTv()
    }

    fun openLiveTv(): Boolean {
        val tuner = rawInputs().firstOrNull { !it.passthrough }
        if (tuner != null && launchSafe(Intent(Intent.ACTION_VIEW, TvContract.buildChannelsUriForInput(tuner.id)))) return true
        val pm = context.packageManager
        // Xiaomi: системное приложение «Live TV» (com.mitv.livetv) — эфирные каналы с антенны
        val candidates = mutableListOf(
            "com.mitv.livetv",
            "com.google.android.tv",
            "com.mediatek.wwtv.tvcenter",
            "com.xiaomi.mitv.tvplayer",
            "com.droidlogic.tvlive"
        )
        for (pkg in candidates) {
            val intent = pm.getLeanbackLaunchIntentForPackage(pkg) ?: pm.getLaunchIntentForPackage(pkg)
            if (intent != null && launchSafe(intent)) return true
        }
        return false
    }

    /**
     * Системный запрос роли «Главный экран» (Android 10+). Его нужно запускать из Activity через
     * startActivityForResult, без флага NEW_TASK, иначе система сразу закрывает окно и ничего не происходит.
     * Возвращает null, если роль недоступна или лаунчер уже главный.
     */
    fun homeRoleRequestIntent(): Intent? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        val roleManager = context.getSystemService(RoleManager::class.java) ?: return null
        if (!roleManager.isRoleAvailable(RoleManager.ROLE_HOME) || roleManager.isRoleHeld(RoleManager.ROLE_HOME)) return null
        return roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
    }

    /** Запасные пути: системный экран выбора главного экрана или приложений по умолчанию. */
    fun openHomeSettingsFallback(): Boolean =
        launchSafe(Intent(Settings.ACTION_HOME_SETTINGS)) ||
            launchSafe(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))

    fun isDefaultHomeLauncher(): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.resolveActivity(intent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        return resolveInfo?.activityInfo?.packageName == context.packageName
    }

    private fun launchSafe(intent: Intent): Boolean {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val canResolve = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.resolveActivity(intent, PackageManager.ResolveInfoFlags.of(0)) != null
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.resolveActivity(intent, 0) != null
        }
        if (!canResolve) return false
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
