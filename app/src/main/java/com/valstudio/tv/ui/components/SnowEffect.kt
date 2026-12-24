package com.valstudio.tv.ui.components

import android.app.ActivityManager
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random

/**
 * Частицы снега в плоских массивах: после создания новые объекты не появляются,
 * кадр только сдвигает числа. Размеры хранятся в пикселях.
 */
private class SnowField(val count: Int) {
    val x = FloatArray(count)
    val y = FloatArray(count)
    val vy = FloatArray(count)
    val r = FloatArray(count)
    val a = FloatArray(count)
    private val phase = FloatArray(count)
    private val sway = FloatArray(count)
    private val rnd = Random(7)
    private var w = 0f
    private var h = 0f
    private var d = 1f
    private var t = 0f
    private var ready = false

    fun ensure(width: Float, height: Float, density: Float) {
        if (ready && width == w && height == h) return
        w = width
        h = height
        d = density
        for (i in 0 until count) seed(i, true)
        ready = true
    }

    private fun seed(i: Int, anywhere: Boolean) {
        val s = rnd.nextFloat() // 0..1: от мелких к средним
        r[i] = (1.4f + s * 2.2f) * d
        vy[i] = (16f + s * 24f + rnd.nextFloat() * 8f) * d // медленное падение
        a[i] = 0.45f + rnd.nextFloat() * 0.4f
        phase[i] = rnd.nextFloat() * 6.2832f
        sway[i] = (5f + rnd.nextFloat() * 9f) * d
        x[i] = rnd.nextFloat() * w
        y[i] = if (anywhere) rnd.nextFloat() * h else -r[i] * 2f - rnd.nextFloat() * h * 0.1f
    }

    fun step(dt: Float) {
        t += dt
        for (i in 0 until count) {
            y[i] += vy[i] * dt
            if (y[i] - r[i] > h) seed(i, false)
        }
    }

    fun xAt(i: Int): Float = x[i] + sin(t * 0.6f + phase[i]) * sway[i]
}

private fun isLowEndDevice(context: Context): Boolean {
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    return (am?.isLowRamDevice == true) ||
        Runtime.getRuntime().availableProcessors() <= 2 ||
        (am?.memoryClass ?: 256) < 96
}

private fun findLifecycleOwner(context: Context): LifecycleOwner? {
    var c: Context? = context
    while (c is ContextWrapper) {
        if (c is LifecycleOwner) return c
        c = c.baseContext
    }
    return c as? LifecycleOwner
}

/**
 * Падающий снег одним лёгким слоем Canvas поверх обоев: 26 снежинок и 24 кадра в секунду
 * (на слабых устройствах 14 снежинок, 15 кадров и без ореола). Анимация стоит на паузе,
 * пока экран не виден (приложение в фоне), а при уходе с главного экрана слой просто убирается.
 * Номер кадра читается только при отрисовке, поэтому остальной интерфейс не пересобирается.
 */
@Composable
fun SnowEffect(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lowEnd = remember { isLowEndDevice(context) }
    val count = if (lowEnd) 14 else 26
    val fps = if (lowEnd) 15 else 24
    val field = remember(count) { SnowField(count) }
    val frame = remember { mutableLongStateOf(0L) }
    var visible by remember { mutableStateOf(true) }

    val owner = remember(context) { findLifecycleOwner(context) }
    DisposableEffect(owner) {
        if (owner == null) return@DisposableEffect onDispose { }
        visible = owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) visible = true
            else if (event == Lifecycle.Event.ON_PAUSE) visible = false
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(visible, field, fps) {
        if (!visible) return@LaunchedEffect
        val frameMs = 1000L / fps
        var last = System.nanoTime()
        while (true) {
            delay(frameMs)
            val now = System.nanoTime()
            val dt = ((now - last) / 1_000_000_000f).coerceIn(0f, 0.1f)
            last = now
            field.step(dt)
            frame.longValue = frame.longValue + 1L
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        if (frame.longValue < 0L) return@Canvas
        field.ensure(size.width, size.height, density)
        for (i in 0 until field.count) {
            val cx = field.xAt(i)
            val cy = field.y[i]
            val rr = field.r[i]
            if (!lowEnd && rr > 2.6f * density) {
                drawCircle(Color.White.copy(alpha = field.a[i] * 0.22f), rr * 2.2f, Offset(cx, cy))
            }
            drawCircle(Color.White.copy(alpha = field.a[i]), rr, Offset(cx, cy))
        }
    }
}
