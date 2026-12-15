package com.valstudio.tv.data.system

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings

class TvSystemSettingsHelper(private val context: Context) {

    fun openSystemSettings(): Boolean = launchSafe(Intent(Settings.ACTION_SETTINGS))

    fun openWifiSettings(): Boolean = launchSafe(Intent(Settings.ACTION_WIFI_SETTINGS))

    fun openAppsSettings(): Boolean = launchSafe(Intent(Settings.ACTION_APPLICATION_SETTINGS))

    fun openDeviceInfoSettings(): Boolean = launchSafe(Intent(Settings.ACTION_DEVICE_INFO_SETTINGS))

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
