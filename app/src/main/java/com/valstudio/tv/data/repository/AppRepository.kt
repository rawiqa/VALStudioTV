package com.valstudio.tv.data.repository

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import com.valstudio.tv.data.model.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext

class AppRepository(private val context: Context) {

    fun observeInstalledApps(): Flow<List<AppInfo>> = callbackFlow {
        trySend(loadInstalledApps())

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                trySend(loadInstalledApps())
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            context.registerReceiver(receiver, filter)
        }

        awaitClose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    suspend fun getInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        loadInstalledApps()
    }

    private fun loadInstalledApps(): List<AppInfo> {
        val pm = context.packageManager
        val selfPkg = context.packageName
        val appMap = linkedMapOf<String, AppInfo>()

        val leanbackIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

        val leanbackResolved = queryActivities(pm, leanbackIntent)
        val standardResolved = queryActivities(pm, launcherIntent)

        leanbackResolved.forEach { info ->
            val pkg = info.activityInfo.packageName
            if (pkg != selfPkg && !appMap.containsKey(pkg)) {
                appMap[pkg] = AppInfo(
                    packageName = pkg,
                    label = info.loadLabel(pm).toString(),
                    icon = runCatching {
                        val ai = info.activityInfo
                        val hasIcon = ai.icon != 0 || ai.applicationInfo.icon != 0
                        if (hasIcon) info.loadIcon(pm) else (ai.loadBanner(pm) ?: info.loadIcon(pm))
                    }.getOrNull(),
                    isTvApp = true
                )
            }
        }

        standardResolved.forEach { info ->
            val pkg = info.activityInfo.packageName
            if (pkg != selfPkg && !appMap.containsKey(pkg)) {
                appMap[pkg] = AppInfo(
                    packageName = pkg,
                    label = info.loadLabel(pm).toString(),
                    icon = runCatching { info.loadIcon(pm) }.getOrNull(),
                    isTvApp = false
                )
            }
        }

        return appMap.values.sortedBy { it.label.lowercase() }
    }

    private fun queryActivities(pm: PackageManager, intent: Intent) =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

    fun launchApp(packageName: String): Boolean {
        val pm = context.packageManager
        val intent = pm.getLeanbackLaunchIntentForPackage(packageName)
            ?: pm.getLaunchIntentForPackage(packageName)
            ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
