package com.valstudio.tv.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private const val CARD_NUMBER = "2200153629429698"
private const val RECIPIENT = "Митин Александр Александрович"
private val AlfaRed = Color(0xFFEF3124)

/** Номер карты группами по четыре цифры: 2200 1536 2942 9698. */
private fun formattedCard(): String = CARD_NUMBER.chunked(4).joinToString(" ")

/** Нарисованная чашечка кофе с паром, блюдцем и сердечком. */
@Composable
fun CoffeeCupIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // пар
        for (k in 0..2) {
            val x = w * (0.30f + 0.17f * k)
            val steam = Path().apply {
                moveTo(x, h * 0.30f)
                cubicTo(x - w * 0.07f, h * 0.22f, x + w * 0.07f, h * 0.14f, x, h * 0.05f)
            }
            drawPath(
                path = steam,
                color = Color.White.copy(alpha = 0.75f),
                style = Stroke(width = w * 0.04f, cap = StrokeCap.Round)
            )
        }
        // блюдце
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFF3F4F6), Color(0xFF9CA3AF))),
            topLeft = Offset(w * 0.06f, h * 0.86f),
            size = Size(w * 0.80f, h * 0.075f),
            cornerRadius = CornerRadius(h * 0.04f)
        )
        // ручка
        drawArc(
            color = Color(0xFFE5E7EB),
            startAngle = -90f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.64f, h * 0.42f),
            size = Size(w * 0.26f, h * 0.30f),
            style = Stroke(width = w * 0.065f, cap = StrokeCap.Round)
        )
        // корпус чашки
        val body = Path().apply {
            moveTo(w * 0.12f, h * 0.34f)
            lineTo(w * 0.78f, h * 0.34f)
            lineTo(w * 0.78f, h * 0.62f)
            cubicTo(w * 0.78f, h * 0.78f, w * 0.66f, h * 0.87f, w * 0.45f, h * 0.87f)
            cubicTo(w * 0.24f, h * 0.87f, w * 0.12f, h * 0.78f, w * 0.12f, h * 0.62f)
            close()
        }
        drawPath(body, Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFD1D5DB)), startY = h * 0.34f, endY = h * 0.87f))
        // кофе
        drawOval(
            color = Color(0xFF6F4E37),
            topLeft = Offset(w * 0.14f, h * 0.305f),
            size = Size(w * 0.62f, h * 0.085f)
        )
        drawOval(
            color = Color(0xFFB08968).copy(alpha = 0.7f),
            topLeft = Offset(w * 0.22f, h * 0.322f),
            size = Size(w * 0.30f, h * 0.035f)
        )
        // сердечко на чашке
        val hc = Color(0xFFEF4444)
        val cx = w * 0.45f
        val cy = h * 0.58f
        val r = w * 0.065f
        drawCircle(hc, r, Offset(cx - r * 0.95f, cy))
        drawCircle(hc, r, Offset(cx + r * 0.95f, cy))
        val tip = Path().apply {
            moveTo(cx - r * 1.95f, cy + r * 0.25f)
            lineTo(cx + r * 1.95f, cy + r * 0.25f)
            lineTo(cx, cy + r * 2.5f)
            close()
        }
        drawPath(tip, hc)
    }
}

/** Кнопка-плашка «Купить автору кофе» для раздела «О приложении». */
@Composable
fun CoffeeButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .tvFocusable(RoundedCornerShape(22.dp), onClick)
            .glass3D(cornerRadius = 22.dp, elevation = 12.dp)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CoffeeCupIcon(modifier = Modifier.size(52.dp))
        Column {
            Text("Купить автору кофе", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Text("Поддержать разработчика переводом", color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
        }
    }
}

/** Стеклянное окно с реквизитами для благодарности автору. */
@Composable
fun CoffeeDialog(onDismiss: () -> Unit) {
    val closeFocus = remember { FocusRequester() }
    val openedAt = remember { System.currentTimeMillis() }
    LaunchedEffect(Unit) { runCatching { closeFocus.requestFocus() } }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier.navThrottle()
                .width(640.dp)
                .glass3D(cornerRadius = 30.dp, elevation = 0.dp, tint = 0.9f)
                .padding(horizontal = 32.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CoffeeCupIcon(modifier = Modifier.size(76.dp))
            Text("Купить автору кофе", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(
                text = "Если вам понравился лаунчер и вы хотите отблагодарить автора, вы можете купить ему чашечку кофе: переведите любую выбранную вами сумму на карту Альфа-Банка.",
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(AlfaRed)
                    .padding(horizontal = 18.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Альфа-Банк", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            }
            Text(
                text = formattedCard(),
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center,
                style = TextStyle(fontFeatureSettings = "tnum"),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.35f))
                    .padding(vertical = 14.dp)
            )
            Text(
                text = "Получатель: $RECIPIENT",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Перед отправкой сверьте данные. Спасибо, что пользуетесь лаунчером!",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            UpdateButton(
                text = "Закрыть",
                primary = false,
                requester = closeFocus,
                modifier = Modifier.fillMaxWidth(),
                onClick = { if (System.currentTimeMillis() - openedAt > 400L) onDismiss() }
            )
        }
    }
}
