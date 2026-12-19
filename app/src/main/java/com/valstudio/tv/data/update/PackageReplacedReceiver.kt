package com.valstudio.tv.data.update

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.valstudio.tv.MainActivity

/**
 * После установки обновления система убивает лаунчер и показывает предыдущее приложение.
 * Этот приёмник срабатывает уже в новой версии и возвращает пользователя на главный экран.
 */
class PackageReplacedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val home = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_MAIN
            addCategory(Intent.CATEGORY_HOME)
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            )
        }
        runCatching { context.startActivity(home) }
    }
}
