package com.example.ternakku.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Efek timbul: bayangan gelap di kanan-bawah, bayangan terang di kiri-atas. */
fun Modifier.neuRaised(
    radius: Dp = 22.dp,
    offset: Dp = 8.dp,
    blur: Dp = 16.dp,
    fill: Color = Bg
): Modifier = this.drawBehind {
    val r = radius.toPx()
    val o = offset.toPx()
    val b = blur.toPx()
    drawIntoCanvas { canvas ->
        val paint = android.graphics.Paint().apply {
            isAntiAlias = true
            color = fill.toArgb()
        }
        paint.setShadowLayer(b, o, o, ShadowDark.toArgb())
        canvas.nativeCanvas.drawRoundRect(0f, 0f, size.width, size.height, r, r, paint)
        paint.setShadowLayer(b, -o, -o, ShadowLight.toArgb())
        canvas.nativeCanvas.drawRoundRect(0f, 0f, size.width, size.height, r, r, paint)
    }
}

/** Efek tenggelam versi sederhana: isi berwarna + garis tipis. */
fun Modifier.neuInset(
    radius: Dp = 16.dp,
    fill: Color = FieldBlue,
    isError: Boolean = false
): Modifier {
    val shape = RoundedCornerShape(radius)
    return this
        .background(fill, shape)
        .border(
            width = if (isError) 1.5.dp else 1.dp,
            color = if (isError) Red else ShadowDark.copy(alpha = 0.45f),
            shape = shape
        )
}