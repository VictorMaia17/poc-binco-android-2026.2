package br.edu.ifce.ads.poc_bingo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BallNumberColor = Color(0xFF0B2F7A)

/** Paleta de uma bola (claro -> escuro). */
class BallPalette(val light: Color, val mid: Color, val dark: Color) {
    companion object {
        val Blue = BallPalette(Color(0xFF7CC8FF), Color(0xFF2B8CF0), Color(0xFF0F4DC9))
        val Yellow = BallPalette(Color(0xFFFFE08A), Color(0xFFFFB92E), Color(0xFFE58A00))
        val Purple = BallPalette(Color(0xFFB58CFF), Color(0xFF7B4DE0), Color(0xFF4B2AA8))
    }
}

/** Bola de bingo com medalhão branco e o número no centro. */
@Composable
fun LottoBall(
    text: String,
    ballSize: Dp,
    palette: BallPalette,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(ballSize)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.light, palette.mid, palette.dark),
                        center = Offset(size.width * 0.35f, size.height * 0.30f),
                        radius = size.width * 0.85f
                    )
                )
                drawOval(
                    color = Color.White.copy(alpha = 0.30f),
                    topLeft = Offset(size.width * 0.18f, size.height * 0.08f),
                    size = Size(size.width * 0.36f, size.height * 0.18f)
                )
                drawCircle(Color.White, radius = size.minDimension * 0.31f)
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = BallNumberColor,
            fontSize = (ballSize.value * 0.28f).sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1
        )
    }
}

/** Logo da tela de entrada: bola "75" + BINGO + slogan. */
@Composable
fun BingoWordmark(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(66.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val ray = Color(0xFFFFC93C)
                val u = 1.dp.toPx()
                drawLine(ray, Offset(14 * u, 8 * u), Offset(10 * u, 2 * u), 2.5f * u, StrokeCap.Round)
                drawLine(ray, Offset(26 * u, 5 * u), Offset(26 * u, -1 * u), 2.5f * u, StrokeCap.Round)
                drawLine(ray, Offset(38 * u, 8 * u), Offset(42 * u, 2 * u), 2.5f * u, StrokeCap.Round)
            }
            LottoBall(
                text = "75",
                ballSize = 56.dp,
                palette = BallPalette.Blue,
                modifier = Modifier.offset(y = 3.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "BINGO",
                color = Color(0xFF0B2A78),
                fontSize = 44.sp,
                lineHeight = 48.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = "JOGUE · CONECTE · GANHE",
                color = Color(0xFF1B3F8F),
                fontSize = 9.sp,
                lineHeight = 12.sp,
                letterSpacing = 1.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

/** Ilustração do card: porta aberta com ícone de pessoas e três bolas. */
@Composable
fun JoinIllustration(modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(width = 220.dp, height = 118.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            val u = 1.dp.toPx()

            // sombra no chão
            drawOval(
                color = Color(0x1F1456C8),
                topLeft = Offset(20 * u, 100 * u),
                size = Size(180 * u, 14 * u)
            )

            // painel de trás da porta
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF2A74F0), Color(0xFF0F3FA8)),
                    startY = 6 * u,
                    endY = 104 * u
                ),
                topLeft = Offset(82 * u, 6 * u),
                size = Size(36 * u, 98 * u),
                cornerRadius = CornerRadius(5 * u)
            )

            // porta aberta (painel da frente)
            val front = Path().apply {
                moveTo(114 * u, 12 * u)
                lineTo(160 * u, 18 * u)
                lineTo(160 * u, 100 * u)
                lineTo(114 * u, 104 * u)
                close()
            }
            val frontBrush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF59B2FF), Color(0xFF1D74F0)),
                startX = 114 * u,
                endX = 160 * u
            )
            drawPath(front, frontBrush)
            drawPath(front, frontBrush, style = Stroke(width = 4 * u, join = StrokeJoin.Round))

            // ícone de pessoas
            val people = Color.White
            drawCircle(people.copy(alpha = 0.75f), radius = 4.5f * u, center = Offset(124 * u, 52 * u))
            drawCircle(people.copy(alpha = 0.75f), radius = 4.5f * u, center = Offset(150 * u, 52 * u))
            drawArc(
                color = people.copy(alpha = 0.75f),
                startAngle = 180f, sweepAngle = 180f, useCenter = true,
                topLeft = Offset(116 * u, 58 * u), size = Size(16 * u, 14 * u)
            )
            drawArc(
                color = people.copy(alpha = 0.75f),
                startAngle = 180f, sweepAngle = 180f, useCenter = true,
                topLeft = Offset(142 * u, 58 * u), size = Size(16 * u, 14 * u)
            )
            drawCircle(people, radius = 6 * u, center = Offset(137 * u, 47 * u))
            drawArc(
                color = people,
                startAngle = 180f, sweepAngle = 180f, useCenter = true,
                topLeft = Offset(126 * u, 55 * u), size = Size(22 * u, 20 * u)
            )

            // faíscas
            val spark = Color(0xFFFFC93C)
            drawLine(spark, Offset(30 * u, 26 * u), Offset(38 * u, 34 * u), 3 * u, StrokeCap.Round)
            drawLine(spark, Offset(16 * u, 38 * u), Offset(30 * u, 42 * u), 3 * u, StrokeCap.Round)
            drawLine(spark, Offset(178 * u, 36 * u), Offset(188 * u, 26 * u), 3 * u, StrokeCap.Round)
        }

        LottoBall("12", 42.dp, BallPalette.Blue, Modifier.offset(x = 20.dp, y = 52.dp))
        LottoBall("56", 42.dp, BallPalette.Purple, Modifier.offset(x = 158.dp, y = 48.dp))
        LottoBall("34", 34.dp, BallPalette.Yellow, Modifier.offset(x = 93.dp, y = 82.dp))
    }
}
