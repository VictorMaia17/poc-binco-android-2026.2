package br.edu.ifce.ads.poc_bingo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifce.ads.poc_bingo.domain.GameSession
import br.edu.ifce.ads.poc_bingo.infra.gateways.network.BingoApiClient
import br.edu.ifce.ads.poc_bingo.infra.gateways.network.BingoApiException
import br.edu.ifce.ads.poc_bingo.ui.components.ArrowIcon
import br.edu.ifce.ads.poc_bingo.ui.components.BingoWordmark
import br.edu.ifce.ads.poc_bingo.ui.components.JoinIllustration
import br.edu.ifce.ads.poc_bingo.ui.components.LinkIcon
import br.edu.ifce.ads.poc_bingo.ui.components.drawFooterWaves
import br.edu.ifce.ads.poc_bingo.ui.theme.BingoBlue
import br.edu.ifce.ads.poc_bingo.ui.theme.BingoFontFamily
import br.edu.ifce.ads.poc_bingo.ui.theme.BingoNavy
import br.edu.ifce.ads.poc_bingo.ui.theme.BingoNavyLabel
import kotlinx.coroutines.launch

private val UuidRegex =
    Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")

private const val UuidLength = 36

private val ErrorColor = Color(0xFFD92D3A)
private val CardShape = RoundedCornerShape(26.dp)

private val JoinBackground = Brush.verticalGradient(
    0.00f to Color(0xFF2E7DEB),
    0.16f to Color(0xFFAED6FC),
    0.30f to Color(0xFFF6FAFE),
    1.00f to Color(0xFFEAF3FD)
)

/**
 * Tela "Entrar na sala": o jogador informa o UUID da sala, o app chama
 * `POST /api/v1/sheets` e, com a cartela recebida, chama [onJoined].
 */
@Composable
fun JoinRoomScreen(
    onJoined: (GameSession) -> Unit,
    modifier: Modifier = Modifier
) {
    var gameId by rememberSaveable { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    fun submit() {
        if (loading) return

        val id = gameId.trim().lowercase()
        if (!UuidRegex.matches(id)) {
            error = "Informe um UUID válido, no formato xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx."
            return
        }

        focusManager.clearFocus()
        error = null
        loading = true
        scope.launch {
            try {
                val sheet = BingoApiClient.generateSheet(id)
                onJoined(GameSession(gameId = id, sheet = sheet))
            } catch (e: BingoApiException) {
                error = e.message
            } finally {
                loading = false
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(JoinBackground)
    ) {
        // ondas na base da tela
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .drawBehind { drawFooterWaves() }
                .navigationBarsPadding()
                .height(56.dp)
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            val viewportHeight = maxHeight
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = viewportHeight)
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 56.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically)
            ) {
                BingoWordmark()
                JoinCard(
                    gameId = gameId,
                    onGameIdChange = { typed ->
                        gameId = typed.filter { !it.isWhitespace() }.take(UuidLength)
                        error = null
                    },
                    loading = loading,
                    error = error,
                    onSubmit = { submit() }
                )
            }
        }
    }
}

@Composable
private fun JoinCard(
    gameId: String,
    onGameIdChange: (String) -> Unit,
    loading: Boolean,
    error: String?,
    onSubmit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = CardShape,
                ambientColor = Color(0x331456C8),
                spotColor = Color(0x331456C8)
            )
            .clip(CardShape)
            .background(Brush.verticalGradient(listOf(Color.White, Color(0xFFF4F9FF))))
            .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        JoinIllustration()
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Entrar na sala",
            color = Color(0xFF0B2F7A),
            fontSize = 22.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Informe o UUID da sala para acessar e receber sua cartela.",
            color = Color(0xFF21437F),
            fontSize = 13.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(18.dp))

        UuidField(
            value = gameId,
            onValueChange = onGameIdChange,
            enabled = !loading,
            isError = error != null,
            onGo = onSubmit
        )
        if (error != null) {
            Text(
                text = error,
                color = ErrorColor,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, start = 4.dp)
            )
        }

        Spacer(Modifier.height(14.dp))
        JoinButton(loading = loading, onClick = onSubmit)
        Spacer(Modifier.height(14.dp))
        InfoBox()
    }
}

@Composable
private fun UuidField(
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    isError: Boolean,
    onGo: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    val borderColor = if (isError) ErrorColor else Color(0xFFD3E4F8)
    val iconColor = if (isError) ErrorColor else Color(0xFF5D7FB5)

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        singleLine = true,
        textStyle = TextStyle(
            fontFamily = BingoFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = BingoNavy
        ),
        cursorBrush = SolidColor(BingoBlue),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Ascii,
            imeAction = ImeAction.Go
        ),
        keyboardActions = KeyboardActions(onGo = { onGo() }),
        modifier = Modifier.fillMaxWidth(),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(shape)
                    .background(Color(0xFFF8FBFE))
                    .border(1.5.dp, borderColor, shape)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinkIcon(color = iconColor, iconSize = 20.dp)
                Spacer(Modifier.width(10.dp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = "UUID da sala",
                            color = Color(0xFF8FA3C0),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    innerTextField()
                }
            }
        }
    )
}

@Composable
private fun JoinButton(loading: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = Color(0x551456C8),
                spotColor = Color(0x551456C8)
            )
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(Color(0xFF0B41A1), Color(0xFF043590))))
            .clickable(enabled = !loading, role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = Color.White,
                strokeWidth = 2.5.dp
            )
        } else {
            ArrowIcon(color = Color.White, iconSize = 20.dp)
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = if (loading) "Entrando..." else "Entrar na sala",
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun InfoBox() {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFFDDEEFD))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(Color(0xFF1456D6), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "i",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = "O UUID é um identificador único da sala de bingo.",
            color = BingoNavyLabel,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
