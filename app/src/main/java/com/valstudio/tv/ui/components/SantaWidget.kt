package com.valstudio.tv.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.valstudio.tv.R

@Composable
fun SantaWidget(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    if (!visible) return

    Image(
        painter = painterResource(id = R.drawable.santa_claus),
        contentDescription = "Дед Мороз",
        modifier = modifier.size(width = 128.dp, height = 156.dp)
    )
}
