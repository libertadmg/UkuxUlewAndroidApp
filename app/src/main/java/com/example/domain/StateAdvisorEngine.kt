package com.example.domain

enum class QualityTendency {
    MOVEMENT_DRYNESS,
    HEAT_INTENSITY,
    HEAVINESS_STAGNATION,
    SERENE_BALANCE
}

data class AdvisorOption(
    val id: String,
    val label: String,
    val tendency: QualityTendency
)

data class AdvisorQuestion(
    val id: String,
    val category: String,
    val prompt: String,
    val options: List<AdvisorOption>
)

data class StateGuidanceResult(
    val tendency: QualityTendency,
    val titleRoman: String,
    val titleItalic: String,
    val summary: String,
    val foodAdjustment: String,
    val apothecaryItemId: String,
    val apothecaryName: String,
    val apothecaryWhy: String,
    val breathRhythmId: String,
    val breathLabel: String,
    val breathWhy: String
)

object StateAdvisorEngine {

    val questions = listOf(
        AdvisorQuestion(
            id = "digestion",
            category = "Digestión",
            prompt = "¿Cómo percibes tu apetito y digestión en las últimas horas?",
            options = listOf(
                AdvisorOption("dig_var", "Irregular, con gases o tendencia a olvidar comidas", QualityTendency.MOVEMENT_DRYNESS),
                AdvisorOption("dig_hot", "Hambre intensa, sensación de calor o acidez leve", QualityTendency.HEAT_INTENSITY),
                AdvisorOption("dig_slow", "Digestión lenta, pesadez o poca hambre al despertar", QualityTendency.HEAVINESS_STAGNATION),
                AdvisorOption("dig_bal", "Apetito claro y digestión ligera sin molestias", QualityTendency.SERENE_BALANCE)
            )
        ),
        AdvisorQuestion(
            id = "temperature",
            category = "Temperatura percibida",
            prompt = "¿Qué sensación térmica y de humedad predomina hoy en tu cuerpo?",
            options = listOf(
                AdvisorOption("temp_dry", "Manos o pies fríos, piel seca o sensibilidad al viento", QualityTendency.MOVEMENT_DRYNESS),
                AdvisorOption("temp_warm", "Calor corporal, sed marcada o preferencia por lo fresco", QualityTendency.HEAT_INTENSITY),
                AdvisorOption("temp_damp", "Sensación de humedad, pesadez corporal o congestión", QualityTendency.HEAVINESS_STAGNATION),
                AdvisorOption("temp_bal", "Temperatura cómoda y equilibrada", QualityTendency.SERENE_BALANCE)
            )
        ),
        AdvisorQuestion(
            id = "mind",
            category = "Ritmo mental",
            prompt = "¿Cómo se siente el ritmo de tus pensamientos hoy?",
            options = listOf(
                AdvisorOption("mind_fast", "Disperso, acelerado o saltando entre muchas tareas", QualityTendency.MOVEMENT_DRYNESS),
                AdvisorOption("mind_sharp", "Muy enfocado pero con tensión, prisa o irritabilidad", QualityTendency.HEAT_INTENSITY),
                AdvisorOption("mind_slow", "Nublado, lento o con dificultad para iniciar acciones", QualityTendency.HEAVINESS_STAGNATION),
                AdvisorOption("mind_calm", "Presente, claro y con margen de calma", QualityTendency.SERENE_BALANCE)
            )
        ),
        AdvisorQuestion(
            id = "rest",
            category = "Descanso",
            prompt = "¿Cómo sentiste tu último descanso nocturno?",
            options = listOf(
                AdvisorOption("rest_light", "Sueño ligero, despertares frecuentes o mente activa", QualityTendency.MOVEMENT_DRYNESS),
                AdvisorOption("rest_warm", "Descanso corto, calor nocturno o sueños intensos", QualityTendency.HEAT_INTENSITY),
                AdvisorOption("rest_heavy", "Dormí muchas horas pero amanecí con letargo", QualityTendency.HEAVINESS_STAGNATION),
                AdvisorOption("rest_good", "Profundo y reparador al despertar", QualityTendency.SERENE_BALANCE)
            )
        )
    )

    fun evaluate(answers: Map<String, QualityTendency>): StateGuidanceResult {
        val counts = answers.values.groupingBy { it }.eachCount()
        val nonBalance = counts.filterKeys { it != QualityTendency.SERENE_BALANCE }
        val dominant = if (nonBalance.isEmpty() || (counts[QualityTendency.SERENE_BALANCE] ?: 0) >= 3) {
            QualityTendency.SERENE_BALANCE
        } else {
            nonBalance.maxByOrNull { it.value }?.key ?: QualityTendency.SERENE_BALANCE
        }

        return when (dominant) {
            QualityTendency.MOVEMENT_DRYNESS -> StateGuidanceResult(
                tendency = dominant,
                titleRoman = "Hoy predomina ",
                titleItalic = "movimiento y sequedad",
                summary = "Tu cuerpo y mente piden anclaje, calidez y menos prisa. No es un defecto ni una etiqueta fija: simplemente una invitación a bajar el ritmo hoy.",
                foodAdjustment = "Elige platos tibios, húmedos y reconfortantes (sopas, guisos suaves, avena cocida o verduras asadas con un toque de ghee o aceite de oliva) y evita comidas frías o secas de paso.",
                apothecaryItemId = "manzanilla",
                apothecaryName = "Manzanilla",
                apothecaryWhy = "Acompaña el sistema nervioso con suavidad y reconforta el abdomen al final del día.",
                breathRhythmId = "equilibrio",
                breathLabel = "Respiración coherente (5.5s – 5.5s)",
                breathWhy = "Un ritmo continuo y sin retenciones forzadas aporta tierra y serenidad."
            )
            QualityTendency.HEAT_INTENSITY -> StateGuidanceResult(
                tendency = dominant,
                titleRoman = "Hoy predomina ",
                titleItalic = "calor e intensidad",
                summary = "Hay mucha energía de enfoque y temperatura activa. Conviene ofrecer frescura, pausas reales entre compromisos y sabores gentiles.",
                foodAdjustment = "Prefiere alimentos frescos y jugosos de temporada, hojas verdes, pepino o calabacín suave; reduce hoy el picante intenso, el exceso de café y las comidas muy ácidas.",
                apothecaryItemId = "hinojo",
                apothecaryName = "Hinojo dulce",
                apothecaryWhy = "Alivia la digestión y aporta frescura aromática sin apagar tu fuego natural.",
                breathRhythmId = "calma",
                breathLabel = "Calma y descanso (4-7-8)",
                breathWhy = "La exhalación larga libera tensión acumulada y enfría la prisa mental."
            )
            QualityTendency.HEAVINESS_STAGNATION -> StateGuidanceResult(
                tendency = dominant,
                titleRoman = "Hoy predomina ",
                titleItalic = "pesadez y quietud",
                summary = "Tu ritmo hoy se siente más denso o lento. En lugar de exigirte con rigidez, acompaña al cuerpo con ligereza, calidez y movimiento suave.",
                foodAdjustment = "Opta por platos sencillos, tibios y especiados (caldos ligeros, vegetales salteados con comino o jengibre) y escucha el hambre real antes de repetir porción.",
                apothecaryItemId = "jengibre",
                apothecaryName = "Jengibre fresco",
                apothecaryWhy = "Despierta el fuego digestivo con calidez y aligera la sensación de embotamiento.",
                breathRhythmId = "pausa",
                breathLabel = "Pausa laboral cuadrada (4-4-4-4)",
                breathWhy = "Oxigena con claridad y despeja la mente en pocos minutos, ideal antes de caminar 10 minutos."
            )
            QualityTendency.SERENE_BALANCE -> StateGuidanceResult(
                tendency = dominant,
                titleRoman = "Hoy percibes ",
                titleItalic = "equilibrio sereno",
                summary = "Tus señales de digestión, temperatura y descanso muestran armonía. El mejor cuidado hoy es sostener la sencillez y disfrutar tus comidas con presencia.",
                foodAdjustment = "Mantén tus horarios habituales con alimentos frescos de estación, buena hidratación tibia o al tiempo y una cena ligera antes de oscurecer.",
                apothecaryItemId = "comino",
                apothecaryName = "Comino entero",
                apothecaryWhy = "Una infusión suave de comino o mezcla CCF sostiene la asimilación cotidiana sin alterar tu balance.",
                breathRhythmId = "equilibrio",
                breathLabel = "Respiración coherente (5.5s – 5.5s)",
                breathWhy = "Tres minutos de pausa amable preservan la claridad y el bienestar de hoy."
            )
        }
    }
}
