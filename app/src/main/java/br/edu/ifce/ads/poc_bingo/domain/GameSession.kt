package br.edu.ifce.ads.poc_bingo.domain

import org.json.JSONException
import org.json.JSONObject

/** Sala em que o jogador entrou e a cartela que recebeu para ela. */
data class GameSession(
    val gameId: String,
    val sheet: BingoSheet
) {
    fun toJson(): String = JSONObject().apply {
        put("gameId", gameId)
        put("sheet", JSONObject(sheet.toJson()))
    }.toString()

    companion object {
        /** Devolve null se [raw] não for uma sessão válida (usado para restaurar o estado salvo). */
        fun fromJson(raw: String): GameSession? = try {
            val json = JSONObject(raw)
            GameSession(
                gameId = json.getString("gameId"),
                sheet = BingoSheet.fromJson(json.getJSONObject("sheet").toString())
            )
        } catch (e: JSONException) {
            null
        }
    }
}
