package br.edu.ifce.ads.poc_bingo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import br.edu.ifce.ads.poc_bingo.domain.GameSession
import br.edu.ifce.ads.poc_bingo.infra.gateways.network.BingoApiClient
import br.edu.ifce.ads.poc_bingo.infra.gateways.network.BingoSseClient
import br.edu.ifce.ads.poc_bingo.ui.components.BingoFooter
import br.edu.ifce.ads.poc_bingo.ui.components.BingoHeader
import br.edu.ifce.ads.poc_bingo.ui.components.StatusCard
import br.edu.ifce.ads.poc_bingo.ui.theme.BingoBg
import br.edu.ifce.ads.poc_bingo.ui.theme.BingoBgLow
import org.json.JSONObject


@Composable
fun BingoScreen(session: GameSession, modifier: Modifier = Modifier) {

    var numbers by remember {
        mutableStateOf<Set<Int>>(emptySet())
    }
    // último número sorteado (derivado dos números recebidos)
    var lastNumber by remember {
        mutableStateOf<Int?>(null)
    }
    // vira true quando o primeiro evento chega pelo SSE
    var connected by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(session.gameId) {
        BingoSseClient
            .observer(BingoApiClient.eventsUrl(session.gameId))
            .collect { resp ->
                val n = JSONObject(resp).getJSONArray("numbers")
                val received = n.let { (0 until it.length()).map(it::getInt).toSet() }
                android.util.Log.d("BINGO_SSE", "Resposta recebida: $resp")
                android.util.Log.d("BINGO_SSE", "Números recebidos: $received")
                android.util.Log.d("BINGO_SSE", "Números da cartela: ${session.sheet.columns}")
                val added = received - numbers
                val previousLast = lastNumber
                lastNumber = when {
                    received.isEmpty() -> null
                    added.isNotEmpty() -> added.last()
                    previousLast != null && received.contains(previousLast) -> previousLast
                    else -> received.last()
                }

                numbers = received
                connected = true
            }
        // o fluxo terminou (conexão encerrada)
        connected = false
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BingoBg, BingoBgLow)))
    ) {
        BingoHeader(connected = connected)

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val viewportHeight = maxHeight
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = viewportHeight)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
            ) {
                StatusCard(lastNumber = lastNumber)
                SheetScreen(sheet = session.sheet, numbers = numbers)
                BingoLegend()
            }
        }

        BingoFooter()
    }
}
