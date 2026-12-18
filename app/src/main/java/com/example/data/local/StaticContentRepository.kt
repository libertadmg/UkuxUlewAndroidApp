package com.example.data.local

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

enum class PreparationType(val key: String, val label: String) {
    INFUSION("INFUSION", "Infusión (hojas, flores o semillas)"),
    DECOCCION("DECOCCION", "Decocción (raíces, cortezas o especias)");

    companion object {
        fun fromKey(key: String): PreparationType =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: INFUSION
    }
}

data class ApothecaryItem(
    val id: String,
    val nombre: String,
    val nombreBotanico: String,
    val categoria: String,
    val resumen: String,
    val perfilTradicional: String,
    val necesidades: List<String>,
    val preparacionCasera: String,
    val tipoPreparacion: PreparationType,
    val minutosReposo: Int,
    val proporcionPorTaza: String,
    val precauciones: String
)

data class GlossaryEntry(
    val id: String,
    val termino: String,
    val letra: String,
    val categoria: String,
    val definicion: String
)

class StaticContentRepository(private val context: Context) {

    @Volatile
    private var cachedApothecary: List<ApothecaryItem>? = null

    @Volatile
    private var cachedGlossary: List<GlossaryEntry>? = null

    suspend fun loadApothecary(): List<ApothecaryItem> = withContext(Dispatchers.IO) {
        cachedApothecary?.let { return@withContext it }
        val jsonText = context.assets.open("boticario.json").bufferedReader().use { it.readText() }
        val array = JSONArray(jsonText)
        val result = buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val needsArr = obj.optJSONArray("necesidades")
                val needs = buildList {
                    if (needsArr != null) {
                        for (j in 0 until needsArr.length()) {
                            add(needsArr.getString(j))
                        }
                    }
                }
                add(
                    ApothecaryItem(
                        id = obj.getString("id"),
                        nombre = obj.getString("nombre"),
                        nombreBotanico = obj.getString("nombreBotanico"),
                        categoria = obj.getString("categoria"),
                        resumen = obj.getString("resumen"),
                        perfilTradicional = obj.getString("perfilTradicional"),
                        necesidades = needs,
                        preparacionCasera = obj.getString("preparacionCasera"),
                        tipoPreparacion = PreparationType.fromKey(obj.optString("tipoPreparacion", "INFUSION")),
                        minutosReposo = obj.optInt("minutosReposo", 5),
                        proporcionPorTaza = obj.optString("proporcionPorTaza", "1 cdta por 250 ml"),
                        precauciones = obj.getString("precauciones")
                    )
                )
            }
        }
        cachedApothecary = result
        result
    }

    suspend fun loadGlossary(): List<GlossaryEntry> = withContext(Dispatchers.IO) {
        cachedGlossary?.let { return@withContext it }
        val jsonText = context.assets.open("glosario.json").bufferedReader().use { it.readText() }
        val array = JSONArray(jsonText)
        val result = buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(
                    GlossaryEntry(
                        id = obj.getString("id"),
                        termino = obj.getString("termino"),
                        letra = obj.getString("letra"),
                        categoria = obj.getString("categoria"),
                        definicion = obj.getString("definicion")
                    )
                )
            }
        }.sortedBy { it.termino }
        cachedGlossary = result
        result
    }
}
