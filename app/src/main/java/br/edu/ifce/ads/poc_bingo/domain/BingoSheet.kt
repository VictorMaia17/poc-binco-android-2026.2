package br.edu.ifce.ads.poc_bingo.domain

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * Cartela devolvida por `POST /api/v1/sheets`.
 *
 * Cada coluna tem 5 números. O valor 0 em [listN] representa a casa LIVRE.
 */
data class BingoSheet(
    val listB: List<Int>,
    val listI: List<Int>,
    val listN: List<Int>,
    val listG: List<Int>,
    val listO: List<Int>,
    val hash: String
) {
    /** Colunas na ordem B, I, N, G, O. */
    val columns: List<List<Int>>
        get() = listOf(listB, listI, listN, listG, listO)

    fun toJson(): String = JSONObject().apply {
        put("listB", JSONArray(listB))
        put("listI", JSONArray(listI))
        put("listN", JSONArray(listN))
        put("listG", JSONArray(listG))
        put("listO", JSONArray(listO))
        put("hash", hash)
    }.toString()

    companion object {
        const val COLUMN_SIZE = 5

        /** @throws JSONException se o JSON estiver incompleto ou fora do contrato. */
        fun fromJson(raw: String): BingoSheet {
            val json = JSONObject(raw)

            fun column(key: String): List<Int> {
                val array = json.getJSONArray(key)

                val values = (0 until array.length()).map {
                    array.getInt(it)
                }.toMutableList()

                if (key == "listN") {
                    values.add(2, 0)
                }

                if (values.size != COLUMN_SIZE) {
                    throw JSONException("A coluna $key deve ter $COLUMN_SIZE números")
                }
                return values
            }

            return BingoSheet(
                listB = column("listB"),
                listI = column("listI"),
                listN = column("listN"),
                listG = column("listG"),
                listO = column("listO"),
                hash = json.optString("hash")
            )
        }
    }
}
