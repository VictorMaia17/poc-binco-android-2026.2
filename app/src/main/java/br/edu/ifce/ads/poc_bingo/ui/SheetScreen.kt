package br.edu.ifce.ads.poc_bingo.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifce.ads.poc_bingo.domain.BingoSheet
import br.edu.ifce.ads.poc_bingo.ui.components.StarIcon
import br.edu.ifce.ads.poc_bingo.ui.theme.BingoBlueDark
import br.edu.ifce.ads.poc_bingo.ui.theme.BingoCyan
import br.edu.ifce.ads.poc_bingo.ui.theme.BingoCyanLight
import br.edu.ifce.ads.poc_bingo.ui.theme.BingoIndigo
import br.edu.ifce.ads.poc_bingo.ui.theme.BingoIndigoLight
import br.edu.ifce.ads.poc_bingo.ui.theme.BingoNavy
import br.edu.ifce.ads.poc_bingo.ui.theme.BingoNavyLabel
import br.edu.ifce.ads.poc_bingo.ui.theme.BingoYellow
import br.edu.ifce.ads.poc_bingo.ui.theme.BingoYellowLight

private val letters = listOf("B", "I", "N", "G", "O")

private val PendingBrush = Brush.linearGradient(listOf(BingoYellowLight, BingoYellow))
private val DrawnBrush = Brush.linearGradient(listOf(BingoCyanLight, BingoCyan))
private val FreeBrush = Brush.linearGradient(listOf(BingoIndigoLight, BingoIndigo))

private enum class CellState { Pending, Drawn, Free }

private fun CellState.brush(): Brush = when (this) {
    CellState.Pending -> PendingBrush
    CellState.Drawn -> DrawnBrush
    CellState.Free -> FreeBrush
}

private val HeaderHeight = 58.dp
private val BoardShape = RoundedCornerShape(22.dp)
private val CellGap = 7.dp

/** Cartela do bingo (dados vindos de POST /api/v1/sheets): cabeçalho "B I N G O" + 5 linhas de células. */
@Composable
fun SheetScreen(sheet: BingoSheet, numbers: Set<Int>, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth()) {
        // faixa azul com as letras; a parte de baixo fica escondida atrás do corpo branco
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(HeaderHeight + 28.dp)
                .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF1B66E4), BingoBlueDark)))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(HeaderHeight)
                    .padding(horizontal = 12.dp)
            ) {
                letters.forEach { letter ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = letter,
                            color = Color.White,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        // corpo branco com as células
        Column(
            modifier = Modifier
                .padding(top = HeaderHeight)
                .fillMaxWidth()
                .shadow(
                    elevation = 10.dp,
                    shape = BoardShape,
                    ambientColor = Color(0x331456C8),
                    spotColor = Color(0x331456C8)
                )
                .clip(BoardShape)
                .background(Brush.verticalGradient(listOf(Color.White, Color(0xFFF4F9FF))))
                .border(1.dp, Color(0xFFE1EDFA), BoardShape)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(CellGap)
        ) {
            repeat(5) { index ->
                Row(horizontalArrangement = Arrangement.spacedBy(CellGap)) {
                    letters.indices.forEach { column ->
                        val number = sheet.columns[column][index]
                        val state = when {
                            number == 0 -> CellState.Free
                            number in numbers -> CellState.Drawn
                            else -> CellState.Pending
                        }
                        BingoCell(
                            number = number,
                            state = state,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BingoCell(number: Int, state: CellState, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .aspectRatio(1.12f)
            .clip(RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Crossfade(
            targetState = state,
            animationSpec = tween(durationMillis = 350),
            label = "cellBackground"
        ) { target ->
            Box(
                Modifier
                    .fillMaxSize()
                    .background(target.brush())
            )
        }

        if (state == CellState.Free) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                StarIcon(color = Color.White, iconSize = 18.dp)
                Text(
                    text = "LIVRE",
                    color = Color.White,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        } else {
            Text(
                text = number.toString(),
                color = BingoNavy,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
    }
}

/** Legenda: Não sorteado / Sorteado / Livre. */
@Composable
fun BingoLegend(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LegendItem(label = "Não sorteado", brush = PendingBrush)
        LegendItem(label = "Sorteado", brush = DrawnBrush)
        LegendItem(label = "Livre", brush = FreeBrush)
    }
}

@Composable
private fun LegendItem(label: String, brush: Brush) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(16.dp)
                .background(brush, CircleShape)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            color = BingoNavyLabel,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}
