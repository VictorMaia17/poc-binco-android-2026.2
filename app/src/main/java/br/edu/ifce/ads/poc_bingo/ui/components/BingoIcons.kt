package br.edu.ifce.ads.poc_bingo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Caminho de uma estrela de 5 pontas. */
fun starPath(cx: Float, cy: Float, outer: Float, inner: Float): Path {
    val path = Path()
    for (i in 0 until 10) {
        val radius = if (i % 2 == 0) outer else inner
        val angle = -PI / 2 + i * PI / 5
        val x = cx + (radius * cos(angle)).toFloat()
        val y = cy + (radius * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

/** Estrela com pontas levemente arredondadas. */
fun DrawScope.drawRoundedStar(center: Offset, outer: Float, color: Color) {
    val path = starPath(center.x, center.y, outer, outer * 0.45f)
    drawPath(path, color)
    drawPath(path, color, style = Stroke(width = outer * 0.25f, join = StrokeJoin.Round))
}

@Composable
fun StarIcon(color: Color, iconSize: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(iconSize)) {
        drawRoundedStar(center, this.size.minDimension * 0.4f, color)
    }
}

@Composable
fun ClockIcon(color: Color, iconSize: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(iconSize)) {
        val stroke = this.size.minDimension * 0.09f
        val r = this.size.minDimension / 2f - stroke
        drawCircle(color, radius = r, style = Stroke(width = stroke))
        drawLine(
            color,
            center,
            Offset(center.x, center.y - r * 0.55f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color,
            center,
            Offset(center.x + r * 0.45f, center.y + r * 0.25f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

/** Ícone de transmissão: ponto central com arcos dos dois lados. */
@Composable
fun SignalIcon(color: Color, iconSize: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(iconSize)) {
        val d = this.size.minDimension
        val stroke = d * 0.085f
        drawCircle(color, radius = d * 0.095f, center = center)
        listOf(0.26f, 0.44f).forEach { factor ->
            val r = d * factor
            val topLeft = Offset(center.x - r, center.y - r)
            val arcSize = Size(r * 2f, r * 2f)
            listOf(135f, -45f).forEach { startAngle ->
                drawArc(
                    color = color,
                    startAngle = startAngle,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
    }
}

/** Ícone de corrente (link). */
@Composable
fun LinkIcon(color: Color, iconSize: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(iconSize)) {
        val d = this.size.minDimension
        val linkWidth = d * 0.46f
        val linkHeight = d * 0.26f
        rotate(degrees = -45f, pivot = center) {
            listOf(-0.15f, 0.15f).forEach { dx ->
                drawRoundRect(
                    color = color,
                    topLeft = Offset(center.x + d * dx - linkWidth / 2f, center.y - linkHeight / 2f),
                    size = Size(linkWidth, linkHeight),
                    cornerRadius = CornerRadius(linkHeight / 2f),
                    style = Stroke(width = d * 0.08f)
                )
            }
        }
    }
}

/** Seta para a direita. */
@Composable
fun ArrowIcon(color: Color, iconSize: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(iconSize)) {
        val d = this.size.minDimension
        val stroke = d * 0.11f
        val tip = Offset(d * 0.88f, center.y)
        drawLine(color, Offset(d * 0.12f, center.y), tip, stroke, StrokeCap.Round)
        drawLine(color, Offset(d * 0.55f, d * 0.20f), tip, stroke, StrokeCap.Round)
        drawLine(color, Offset(d * 0.55f, d * 0.80f), tip, stroke, StrokeCap.Round)
    }
}
