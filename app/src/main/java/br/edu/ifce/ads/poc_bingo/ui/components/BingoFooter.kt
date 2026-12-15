package br.edu.ifce.ads.poc_bingo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BingoFooter(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind { drawFooterWaves() }
            .navigationBarsPadding()
            .padding(top = 30.dp, bottom = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Sparkle(flip = false)
            StarIcon(color = Color(0xFFFFC93C), iconSize = 22.dp)
            Sparkle(flip = true)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Bingo é mais divertido\ncom você!",
            color = Color(0xFFB8D7FD),
            fontSize = 15.sp,
            lineHeight = 21.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
    }
}

/** Três tracinhos ao lado da estrela. */
@Composable
private fun Sparkle(flip: Boolean) {
    Canvas(Modifier.size(width = 18.dp, height = 12.dp)) {
        val w = size.width
        val h = size.height
        val color = Color(0xFF8FC0FF)
        val stroke = 1.6.dp.toPx()
        fun x(v: Float) = if (flip) w - v else v
        drawLine(color, Offset(x(0f), h * 0.10f), Offset(x(w * 0.95f), h * 0.30f), stroke, StrokeCap.Round)
        drawLine(color, Offset(x(w * 0.15f), h * 0.55f), Offset(x(w * 0.95f), h * 0.55f), stroke, StrokeCap.Round)
        drawLine(color, Offset(x(0f), h * 0.95f), Offset(x(w * 0.95f), h * 0.78f), stroke, StrokeCap.Round)
    }
}

internal fun DrawScope.drawFooterWaves() {
    val w = size.width
    val h = size.height

    // onda clara, visível apenas nos cantos
    val light = Path().apply {
        moveTo(0f, h * 0.20f)
        cubicTo(w * 0.10f, h * 0.05f, w * 0.22f, h * 0.12f, w * 0.30f, h * 0.30f)
        lineTo(w * 0.70f, h * 0.30f)
        cubicTo(w * 0.78f, h * 0.12f, w * 0.90f, h * 0.05f, w, h * 0.20f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(light, Color(0xFF4A9BFB))

    // onda principal com crista no centro
    val main = Path().apply {
        moveTo(0f, h * 0.42f)
        cubicTo(w * 0.22f, h * 0.42f, w * 0.30f, h * 0.02f, w * 0.50f, h * 0.02f)
        cubicTo(w * 0.70f, h * 0.02f, w * 0.78f, h * 0.42f, w, h * 0.42f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(main, Brush.verticalGradient(listOf(Color(0xFF1B63D8), Color(0xFF1049BA))))
}
