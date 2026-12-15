package br.edu.ifce.ads.poc_bingo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BingoColorScheme = lightColorScheme(
    primary = BingoBlue,
    onPrimary = Color.White,
    secondary = BingoCyan,
    tertiary = BingoYellow,
    background = BingoBg,
    surface = BingoBg,
    onBackground = BingoNavy,
    onSurface = BingoNavy
)

/**
 * O visual do Bingo é sempre claro e usa a paleta própria do app,
 * por isso não segue o tema escuro do sistema nem as cores dinâmicas (Material You).
 */
@Composable
fun PocbingoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BingoColorScheme,
        typography = Typography,
        content = content
    )
}
