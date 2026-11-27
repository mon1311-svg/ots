package com.example.util

import com.example.model.WorkOrderSort
import com.example.model.WorkOrderStatus
import com.example.model.WorkType
import java.text.Normalizer

data class VoiceCommandResult(
    val spokenText: String,
    val searchQuery: String? = null,
    val statusFilter: WorkOrderStatus? = null,
    val workTypeFilter: WorkType? = null,
    val forecastFilter: Boolean = false,
    val sortBy: WorkOrderSort? = null,
    val clearAllFilters: Boolean = false,
    val summaryFeedback: String
)

object VoiceCommandParser {

    private val COMBINING_MARKS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val PUNCTUATION_REGEX = Regex("[^\\p{L}\\p{N}\\s]")
    private val WHITESPACE_REGEX = Regex("\\s+")

    private val clearCommands = setOf(
        "limpiar",
        "limpiar filtros",
        "limpiar filtro",
        "limpiar busqueda",
        "borrar filtros",
        "borrar filtro",
        "borrar busqueda",
        "quitar filtros",
        "quitar filtro",
        "reiniciar",
        "reiniciar filtros",
        "mostrar todas",
        "mostrar todo",
        "ver todas",
        "ver todo",
        "todas las ordenes",
        "todas"
    )

    private val statusPatterns: List<Pair<WorkOrderStatus, List<String>>> = listOf(
        WorkOrderStatus.ENTREGADA_RO to listOf(
            "entregada a ro",
            "entregadas a ro",
            "entregada ro",
            "entregadas ro",
            "entregado ro"
        ),
        WorkOrderStatus.POR_ENVIAR_RO to listOf(
            "por enviar a ro",
            "por enviar ro",
            "por enviar"
        ),
        WorkOrderStatus.EN_REVISION to listOf(
            "en revision",
            "revision"
        ),
        WorkOrderStatus.EN_PROCESO to listOf(
            "en proceso",
            "proceso"
        ),
        WorkOrderStatus.PENDIENTE to listOf(
            "pendientes",
            "pendiente"
        ),
        WorkOrderStatus.APROBADA to listOf(
            "aprobadas",
            "aprobada",
            "aprobado"
        ),
        WorkOrderStatus.COMPLETADA to listOf(
            "completadas",
            "completada",
            "completado",
            "terminadas",
            "terminada",
            "terminado"
        )
    )

    private val workTypePatterns: List<Pair<WorkType, List<String>>> = listOf(
        WorkType.OLEOGASODUCTO to listOf("oleogasoductos", "oleogasoducto"),
        WorkType.AMARRE to listOf("amarre definitivo", "amarres definitivos", "amarres", "amarre"),
        WorkType.LINEA_DESCARGA to listOf("lineas de descarga", "linea de descarga", "descarga"),
        WorkType.INTERCONEXION to listOf("interconexiones", "interconexion"),
        WorkType.MODIFICACION to listOf("modificaciones", "modificacion"),
        WorkType.CABEZAL to listOf("cabezal bn", "cabezales", "cabezal", "bombeo neumatico")
    )

    private val forecastPatterns = listOf(
        "con pronostico",
        "pronostico"
    )

    private val sortPatterns: List<Pair<WorkOrderSort, List<String>>> = listOf(
        WorkOrderSort.URE_DESC to listOf("ordenar por mayor ure", "ordenar por ure", "mayor ure"),
        WorkOrderSort.OT_ASC to listOf("ordenar por ot"),
        WorkOrderSort.PTE_ASC to listOf("ordenar por pte"),
        WorkOrderSort.RECIENTES to listOf("ordenar por recientes", "ordenar por actualizadas", "mas recientes")
    )

    private val fillerPhrases = listOf(
        "filtrar por",
        "filtra por",
        "filtrar",
        "buscar por",
        "buscar",
        "busca",
        "mostrar solo",
        "mostrar las",
        "mostrar",
        "muestra",
        "ver solo",
        "ver las",
        "ver",
        "con estatus",
        "con estado",
        "estatus",
        "estado",
        "ordenes de",
        "ordenes con",
        "ordenes",
        "solo"
    )

    private val spanishTens = mapOf(
        "veinte" to 20,
        "treinta" to 30,
        "cuarenta" to 40,
        "cincuenta" to 50,
        "sesenta" to 60,
        "setenta" to 70,
        "ochenta" to 80,
        "noventa" to 90
    )

    private val spanishNumbers = mapOf(
        "cero" to 0,
        "uno" to 1,
        "una" to 1,
        "dos" to 2,
        "tres" to 3,
        "cuatro" to 4,
        "cinco" to 5,
        "seis" to 6,
        "siete" to 7,
        "ocho" to 8,
        "nueve" to 9,
        "diez" to 10,
        "once" to 11,
        "doce" to 12,
        "trece" to 13,
        "catorce" to 14,
        "quince" to 15,
        "dieciseis" to 16,
        "diecisiete" to 17,
        "dieciocho" to 18,
        "diecinueve" to 19,
        "veintiuno" to 21,
        "veintidos" to 22,
        "veintitres" to 23,
        "veinticuatro" to 24,
        "veinticinco" to 25,
        "veintiseis" to 26,
        "veintisiete" to 27,
        "veintiocho" to 28,
        "veintinueve" to 29
    ) + spanishTens

    fun parse(rawTranscript: String): VoiceCommandResult {
        val trimmedRaw = rawTranscript.trim()
        val normalized = normalize(trimmedRaw)
        if (normalized.isEmpty()) {
            return VoiceCommandResult(
                spokenText = trimmedRaw,
                summaryFeedback = "No se reconoció texto."
            )
        }

        if (normalized in clearCommands) {
            return VoiceCommandResult(
                spokenText = trimmedRaw,
                clearAllFilters = true,
                summaryFeedback = "Filtros limpiados"
            )
        }

        var working = normalized
        var matchedStatus: WorkOrderStatus? = null
        var matchedWorkType: WorkType? = null
        var matchedForecast = false
        var matchedSort: WorkOrderSort? = null

        for ((sort, phrases) in sortPatterns) {
            val hit = phrases.firstOrNull { containsPhrase(working, it) }
            if (hit != null) {
                matchedSort = sort
                working = removePhrase(working, hit)
                break
            }
        }

        for ((status, phrases) in statusPatterns) {
            val hit = phrases.firstOrNull { containsPhrase(working, it) }
            if (hit != null) {
                matchedStatus = status
                working = removePhrase(working, hit)
                break
            }
        }

        for ((workType, phrases) in workTypePatterns) {
            val hit = phrases.firstOrNull { containsPhrase(working, it) }
            if (hit != null) {
                matchedWorkType = workType
                working = removePhrase(working, hit)
                break
            }
        }

        val forecastHit = forecastPatterns.firstOrNull { containsPhrase(working, it) }
        if (forecastHit != null) {
            matchedForecast = true
            working = removePhrase(working, forecastHit)
        }

        for (filler in fillerPhrases) {
            working = removePhrase(working, filler)
        }

        // Remove dangling connector prepositions left behind after extracting filter phrases
        if (matchedStatus != null || matchedWorkType != null || matchedForecast || matchedSort != null) {
            working = working
                .split(WHITESPACE_REGEX)
                .dropWhile { it in setOf("de", "en", "con", "por", "para", "y", "la", "las", "el", "los") }
                .dropLastWhile { it in setOf("de", "en", "con", "por", "para", "y", "la", "las", "el", "los") }
                .joinToString(" ")
        }

        val normalizedQuery = normalizeSpokenFolioNumbers(working).trim().ifEmpty { null }

        val feedbackParts = buildList {
            matchedStatus?.let { add("Estatus: ${it.label}") }
            matchedWorkType?.let { add("Tipo: ${it.label}") }
            if (matchedForecast) add("Con pronóstico")
            matchedSort?.let { add("Orden: ${it.label}") }
            normalizedQuery?.let { add("Buscar: \"$it\"") }
        }

        val summary = if (feedbackParts.isNotEmpty()) {
            feedbackParts.joinToString(" · ")
        } else {
            "Sin coincidencias de comando"
        }

        return VoiceCommandResult(
            spokenText = trimmedRaw,
            searchQuery = normalizedQuery,
            statusFilter = matchedStatus,
            workTypeFilter = matchedWorkType,
            forecastFilter = matchedForecast,
            sortBy = matchedSort,
            clearAllFilters = false,
            summaryFeedback = summary
        )
    }

    private fun normalize(text: String): String {
        val decomposed = Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
        val noMarks = COMBINING_MARKS_REGEX.replace(decomposed, "")
        val noPunct = PUNCTUATION_REGEX.replace(noMarks, " ")
        return WHITESPACE_REGEX.replace(noPunct, " ").trim()
    }

    private fun containsPhrase(haystack: String, phrase: String): Boolean {
        val regex = Regex("(^|\\s)${Regex.escape(phrase)}(\\s|$)")
        return regex.containsMatchIn(haystack)
    }

    private fun removePhrase(haystack: String, phrase: String): String {
        val regex = Regex("(^|\\s)${Regex.escape(phrase)}(?=\\s|$)")
        return WHITESPACE_REGEX.replace(regex.replace(haystack, " "), " ").trim()
    }

    /**
     * Converts spoken Spanish number words following "pte" or "ot" (e.g. "pte doce" -> "pte 12",
     * "ot cuarenta y dos" -> "ot 42", "pte cero cinco" -> "pte 05") so technicians can speak folio IDs naturally.
     */
    private fun normalizeSpokenFolioNumbers(text: String): String {
        if (text.isBlank()) return text
        val tokens = text.split(WHITESPACE_REGEX).toMutableList()
        val out = mutableListOf<String>()
        var i = 0
        while (i < tokens.size) {
            val token = tokens[i]
            out.add(token)
            if ((token == "pte" || token == "ot") && i + 1 < tokens.size) {
                var leadingZeros = ""
                var cursor = i + 1
                while (cursor < tokens.size && tokens[cursor] == "cero") {
                    leadingZeros += "0"
                    cursor++
                }
                if (cursor < tokens.size) {
                    val parsedNumber = parseSpanishNumberAt(tokens, cursor)
                    if (parsedNumber != null) {
                        val (value, consumed) = parsedNumber
                        out.add("$leadingZeros$value")
                        i = cursor + consumed
                        continue
                    } else if (leadingZeros.isNotEmpty() && tokens[cursor].all { it.isDigit() }) {
                        out.add("$leadingZeros${tokens[cursor]}")
                        i = cursor + 1
                        continue
                    }
                }
                if (leadingZeros.isNotEmpty()) {
                    out.add(leadingZeros)
                    i = cursor
                    continue
                }
            }
            i++
        }
        return out.joinToString(" ")
    }

    private fun parseSpanishNumberAt(tokens: List<String>, index: Int): Pair<Int, Int>? {
        val word = tokens[index]
        val tens = spanishTens[word]
        if (tens != null && index + 2 < tokens.size && tokens[index + 1] == "y") {
            val ones = spanishNumbers[tokens[index + 2]]
            if (ones != null && ones in 1..9) {
                return (tens + ones) to 3
            }
        }
        val exact = spanishNumbers[word]
        if (exact != null) {
            return exact to 1
        }
        return null
    }
}
