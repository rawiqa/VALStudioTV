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

data class TvInputEntry(val id: String, val label: String)

class TvSystemSettingsHelper(private val context: Context) {

    fun openSystemSettings(): Boolean = launchSafe(Intent(Settings.ACTION_SETTINGS))

    fun openWifiSettings(): Boolean = launchSafe(Intent(Settings.ACTION_WIFI_SETTINGS))

    fun openAppsSettings(): Boolean = launchSafe(Intent(Settings.ACTION_APPLICATION_SETTINGS))

    fun openDeviceInfoSettings(): Boolean = launchSafe(Intent(Settings.ACTION_DEVICE_INFO_SETTINGS))

    /** Внешние входы телевизора (HDMI, AV, USB и т.п.), которые отдаёт система. */
    fun listInputs(): List<TvInputEntry> = runCatching {
        val tm = context.getSystemService(Context.TV_INPUT_SERVICE) as TvInputManager
        tm.tvInputList
            .filter { it.isPassthroughInput }
            .map { info ->
                val label = info.loadCustomLabel(context)?.toString()?.takeIf { it.isNotBlank() }
                    ?: info.loadLabel(context)?.toString()?.takeIf { it.isNotBlank() }
                    ?: info.id
                TvInputEntry(info.id, label)
            }
    }.getOrDefault(emptyList())

    fun openInput(inputId: String): Boolean =
        launchSafe(Intent(Intent.ACTION_VIEW, TvContract.buildChannelUriForPassthroughInput(inputId)))

    /** Встроенное приложение эфирного ТВ (антенна). Системные приложения у производителей называются по-разному, поэтому несколько попыток. */
    fun openLiveTv(): Boolean {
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

    fun openHomeLauncherPicker(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME) && !roleManager.isRoleHeld(RoleManager.ROLE_HOME)) {
                val roleIntent = roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
                if (launchSafe(roleIntent)) return true
            }
        }
        if (launchSafe(Intent(Settings.ACTION_HOME_SETTINGS))) return true
        val chooser = Intent.createChooser(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
            "Выбор домашнего экрана"
        )
        return launchSafe(chooser)
    }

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
