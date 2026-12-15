package br.edu.ifce.ads.poc_bingo.infra.gateways.network

import br.edu.ifce.ads.poc_bingo.domain.BingoSheet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Erro "amigável" para mostrar ao jogador. */
class BingoApiException(message: String, cause: Throwable? = null) : Exception(message, cause)

object BingoApiClient {

    const val BASE_URL = "https://projeto-bingo-backend.onrender.com"

    /** URL do stream SSE da sala (consumido pelo [BingoSseClient]). */
    fun eventsUrl(gameId: String): String = "$BASE_URL/api/v1/games/$gameId/events"

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .callTimeout(20, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    /**
     * POST /api/v1/sheets  —  corpo: `{ "gameId": "<uuid>" }`
     * Resposta: `{ listB, listI, listN, listG, listO, hash }`
     *
     * @throws BingoApiException com mensagem pronta para exibir na tela.
     */
    suspend fun generateSheet(gameId: String): BingoSheet = withContext(Dispatchers.IO) {
        val body = JSONObject()
            .put("gameId", gameId)
            .toString()
            .toRequestBody(jsonMediaType)

        val request = Request.Builder()
            .url("$BASE_URL/api/v1/sheets")
            .header("Accept", "application/json")
            .post(body)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                val raw = response.body.string()
                if (!response.isSuccessful) {
                    throw BingoApiException(messageFor(response.code))
                }
                try {
                    BingoSheet.fromJson(raw)
                } catch (e: JSONException) {
                    throw BingoApiException("Resposta inválida do servidor.", e)
                }
            }
        } catch (e: IOException) {
            throw BingoApiException(
                "Não foi possível conectar ao servidor. Verifique sua conexão e tente novamente.",
                e
            )
        }
    }

    private fun messageFor(code: Int): String = when (code) {
        400, 422 -> "Não foi possível gerar a cartela. Verifique o UUID da sala."
        404 -> "Sala não encontrada. Confira o UUID e tente novamente."
        in 500..599 -> "O servidor está indisponível no momento. Tente novamente em instantes."
        else -> "Erro inesperado (HTTP $code)."
    }
}
