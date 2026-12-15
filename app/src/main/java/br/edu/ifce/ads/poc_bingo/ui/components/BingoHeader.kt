package br.edu.ifce.ads.poc_bingo.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifce.ads.poc_bingo.ui.theme.BingoBlueDeep
import br.edu.ifce.ads.poc_bingo.ui.theme.BingoBlueHeaderEnd
import br.edu.ifce.ads.poc_bingo.ui.theme.BingoConnected
import br.edu.ifce.ads.poc_bingo.ui.theme.BingoConnecting

@Composable
fun BingoHeader(connected: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(BingoBlueDeep, BingoBlueHeaderEnd)))
    ) {
        Column {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BingoLogo(logoSize = 60.dp)
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bingo",
                        color = Color.White,
                        fontSize = 34.sp,
                        lineHeight = 40.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = "Boa sorte! Aguarde os números...",
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(Modifier.width(8.dp))
                ConnectionChip(connected = connected)
            }
            HeaderWave(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
            )
        }
    }
}

/** Ondas na base do cabeçalho. */
@Composable
private fun HeaderWave(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height

        val back = Path().apply {
            moveTo(0f, h * 0.20f)
            cubicTo(w * 0.22f, h * 0.60f, w * 0.40f, h * 0.05f, w * 0.60f, h * 0.30f)
            cubicTo(w * 0.78f, h * 0.55f, w * 0.90f, h * 0.10f, w, h * 0.25f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(back, Color(0xFF0F4FC0))

        val front = Path().apply {
            moveTo(0f, h * 0.55f)
            cubicTo(w * 0.18f, h * 0.05f, w * 0.34f, h * 0.30f, w * 0.52f, h * 0.60f)
            cubicTo(w * 0.70f, h * 0.90f, w * 0.86f, h * 0.35f, w, h * 0.45f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            front,
            Brush.horizontalGradient(listOf(Color(0xFF1B63D8), Color(0xFF3B8BF7)))
        )
    }
}

/** Bola azul com a letra B e uma coroa. */
@Composable
fun BingoLogo(logoSize: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(logoSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val s = size.minDimension / 64f
            fun p(x: Float, y: Float) = Offset(x * s, y * s)

            // faíscas à esquerda
            val spark = Color(0xFFFFE08A)
            val sparkWidth = 2.2f * s
            drawLine(spark, p(3f, 24f), p(9f, 27f), strokeWidth = sparkWidth, cap = StrokeCap.Round)
            drawLine(spark, p(1f, 34f), p(8f, 34f), strokeWidth = sparkWidth, cap = StrokeCap.Round)
            drawLine(spark, p(3f, 44f), p(9f, 41f), strokeWidth = sparkWidth, cap = StrokeCap.Round)

            // coroa (atrás da bola)
            val crownPoints = listOf(
                p(24f, 22f), p(23f, 8f), p(29f, 14f), p(34f, 6f),
                p(40f, 14f), p(46f, 8f), p(44f, 22f)
            )
            val crown = Path().apply {
                moveTo(crownPoints[0].x, crownPoints[0].y)
                crownPoints.drop(1).forEach { lineTo(it.x, it.y) }
                close()
            }
            drawPath(crown, Color(0xFFFFC93C))

            // esfera
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF7CC0FF), Color(0xFF2B7BF0), Color(0xFF0E4ACB)),
                    center = p(26f, 28f),
                    radius = 34f * s
                ),
                radius = 22f * s,
                center = p(32f, 38f)
            )
            // brilho
            drawOval(
                color = Color.White.copy(alpha = 0.35f),
                topLeft = p(18f, 22f),
                size = Size(12f * s, 7f * s)
            )
            // medalhão branco
            drawCircle(Color.White, radius = 11f * s, center = p(32f, 38f))
        }
        Text(
            text = "B",
            color = Color(0xFF1456D6),
            fontSize = (logoSize.value * 0.27f).sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.offset(y = logoSize * (6f / 64f))
        )
    }
}

@Composable
private fun ConnectionChip(connected: Boolean) {
    val accent by animateColorAsState(
        targetValue = if (connected) BingoConnected else BingoConnecting,
        label = "connectionAccent"
    )
    val shape = RoundedCornerShape(18.dp)

    Row(
        modifier = Modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(listOf(Color(0xFF0F55C5), Color(0xFF0A48AE)))
            )
            .border(1.5.dp, Color(0xFF2C70DC), shape)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SignalIcon(color = accent, iconSize = 22.dp)
        Spacer(Modifier.width(8.dp))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(8.dp)
                        .background(accent, CircleShape)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = if (connected) "Conectado" else "Conectando",
                    color = Color.White,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
            Text(
                text = if (connected) "Recebendo números" else "Aguardando números",
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 10.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}
