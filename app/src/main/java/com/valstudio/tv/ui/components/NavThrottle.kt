package com.valstudio.tv.ui.components

import android.os.SystemClock
import android.view.KeyEvent
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.nativeKeyEvent

/**
 * Ограничитель скорости навигации стрелками.
 *
 * Пока кнопка удерживается, система шлёт автоповтор очень часто (30-50 раз в секунду), и фокус
 * пролетает мимо нужного приложения или плашки. Здесь повторы пропускаются не чаще раза в
 * [FIRST_STEP_MS] первые несколько шагов, потом чуть чаще ([NEXT_STEP_MS]): движение ровное и предсказуемое.
 * Одиночные нажатия никогда не теряются. Кнопки OK, Назад и остальные не затрагиваются,
 * поэтому удержание OK (меню приложения) работает как раньше.
 */
class NavThrottle {
    private var lastKey = -1
    private var lastPass = 0L
    private var repeats = 0

    /** true, если событие нужно пропустить дальше; false, если его нужно проглотить. */
    fun allow(e: KeyEvent): Boolean {
        val k = e.keyCode
        if (k != KeyEvent.KEYCODE_DPAD_LEFT && k != KeyEvent.KEYCODE_DPAD_RIGHT &&
            k != KeyEvent.KEYCODE_DPAD_UP && k != KeyEvent.KEYCODE_DPAD_DOWN
        ) return true
        if (e.action == KeyEvent.ACTION_UP) {
            if (k == lastKey) repeats = 0
            return true
        }
        if (e.action != KeyEvent.ACTION_DOWN) return true
        val now = SystemClock.uptimeMillis()
        if (k != lastKey) {
            // новое направление: всегда сразу
            lastKey = k; lastPass = now; repeats = 0
            return true
        }
        val gap = now - lastPass
        if (e.repeatCount == 0) {
            // отдельное нажатие. Слишком быстрые «нажатия» подряд — это пульт, который сам имитирует повтор.
            if (gap < TAP_GUARD_MS) return false
            lastPass = now; repeats = 0
            return true
        }
        val need = if (repeats < SLOW_STEPS) FIRST_STEP_MS else NEXT_STEP_MS
        if (gap < need) return false
        lastPass = now
        repeats++
        return true
    }

    private companion object {
        const val TAP_GUARD_MS = 80L
        const val FIRST_STEP_MS = 210L
        const val NEXT_STEP_MS = 150L
        const val SLOW_STEPS = 4
    }
}

/** Для окон-диалогов: у них свои события клавиш, до Activity они не доходят. */
fun Modifier.navThrottle(): Modifier = composed {
    val throttle = remember { NavThrottle() }
    Modifier.onPreviewKeyEvent { !throttle.allow(it.nativeKeyEvent) }
}
