package br.edu.ifce.ads.poc_bingo.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextStyle
import br.edu.ifce.ads.poc_bingo.domain.GameSession
import br.edu.ifce.ads.poc_bingo.ui.theme.BingoFontFamily
import br.edu.ifce.ads.poc_bingo.ui.theme.BingoNavy

/** Mantém a sessão ao girar a tela / recriar a Activity. */
private val GameSessionSaver = Saver<GameSession?, String>(
    save = { it?.toJson().orEmpty() },
    restore = { raw -> GameSession.fromJson(raw) }
)

/**
 * Raiz do app. Sem sessão -> [JoinRoomScreen]; com sessão -> [BingoScreen].
 * O botão voltar na cartela retorna para a tela de entrada.
 */
@Composable
fun BingoApp() {
    var session by rememberSaveable(stateSaver = GameSessionSaver) {
        mutableStateOf<GameSession?>(null)
    }

    ProvideTextStyle(TextStyle(fontFamily = BingoFontFamily, color = BingoNavy)) {
        Crossfade(targetState = session, label = "screen") { current ->
            if (current == null) {
                JoinRoomScreen(onJoined = { session = it })
            } else {
                BackHandler { session = null }
                BingoScreen(session = current)
            }
        }
    }
}
