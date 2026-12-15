package br.edu.ifce.ads.poc_bingo.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifce.ads.poc_bingo.ui.theme.BingoNavy
import br.edu.ifce.ads.poc_bingo.ui.theme.BingoNavyLabel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Card com o último número sorteado e o "próximo número". */
@Composable
fun StatusCard(lastNumber: Int?, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = Color(0x331456C8),
                spotColor = Color(0x331456C8)
            )
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xFFF8FBFF), Color(0xFFE9F4FD))))
            .border(1.dp, Color(0xFFD6E8FA), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BingoBall(text = lastNumber?.toString() ?: "--", ballSize = 52.dp)
        Spacer(Modifier.width(4.dp))
        Text(
            text = "Último número sorteado",
            color = BingoNavyLabel,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier
                .width(1.dp)
                .height(52.dp)
                .background(Color(0xFFC9DBEF))
        )
        Spacer(Modifier.width(12.dp))
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.Top
        ) {
            ClockIcon(color = BingoNavyLabel, iconSize = 22.dp)
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = "Próximo número",
                    color = BingoNavyLabel,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "--",
                    color = BingoNavy,
                    fontSize = 24.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

/**
 * Bola azul com o número. Quando o texto muda, a bola "salta" com uma animação.
 * O componente ocupa [ballSize] + 16.dp para acomodar as faíscas ao redor.
 */
@Composable
fun BingoBall(text: String, ballSize: Dp, modifier: Modifier = Modifier) {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(text) {
        scale.snapTo(0.55f)
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    Box(
        modifier = modifier
            .size(ballSize + 16.dp)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            },
        contentAlignment = Alignment.Center
    ) {
        // faíscas ao redor
        Canvas(Modifier.fillMaxSize()) {
            val r = ballSize.toPx() / 2f
            val tickColor = Color(0xFF2F7FEF)
            listOf(-165f, -125f, -35f, -8f, 150f).forEach { deg ->
                val rad = deg * PI / 180.0
                val dir = Offset(cos(rad).toFloat(), sin(rad).toFloat())
                val start = center + dir * (r + 3.dp.toPx())
                val end = center + dir * (r + 8.dp.toPx())
                drawLine(
                    color = tickColor,
                    start = start,
                    end = end,
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
        // esfera
        Box(
            modifier = Modifier
                .size(ballSize)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF6FB6FF),
                                Color(0xFF2478F0),
                                Color(0xFF0B47C4)
                            ),
                            center = Offset(size.width * 0.36f, size.height * 0.30f),
                            radius = size.width * 0.85f
                        )
                    )
                    drawOval(
                        color = Color.White.copy(alpha = 0.28f),
                        topLeft = Offset(size.width * 0.20f, size.height * 0.10f),
                        size = Size(size.width * 0.36f, size.height * 0.20f)
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = Color.White,
                fontSize = (ballSize.value * 0.42f).sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
    }
}
