package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DoNotDisturbOn
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.HearingDisabled
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SentimentDissatisfied
import androidx.compose.material.icons.outlined.SentimentSatisfied
import androidx.compose.material.icons.outlined.SlowMotionVideo
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.outlined.Wc
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import java.text.Normalizer

enum class PictogramCategory(val label: String) {
    ALL("Todos"),
    NEEDS("Necesidades"),
    CLASSROOM("Colegio"),
    ENVIRONMENT("Entorno"),
    COURTESY("Cortesía"),
    FEELINGS("Estado")
}

enum class SignPose {
    WAVE_HELLO,
    CHIN_THANK_YOU,
    PALMS_PLEASE,
    PALMS_HELP,
    INDEX_SILENCE,
    HANDS_PAUSE_CALM,
    EAR_NO_HEAR,
    EAR_NOISE,
    EYE_BRIGHT_LIGHT,
    THUMBS_YES,
    SHAKE_NO,
    HAND_WAIT,
    INDEX_SLOW,
    CUP_WATER,
    WC_BATHROOM,
    EAT_FOOD,
    BOOK_STUDY,
    ROOF_HOME,
    SCHOOL_HOUSE,
    HEART_GOOD,
    CROSS_BAD,
    HEAD_NOT_UNDERSTAND
}

data class EasyPictogram(
    val id: String,
    val label: String,
    val category: PictogramCategory,
    val icon: ImageVector,
    val accentHex: Long,
    val keywords: List<String>,
    val signPose: SignPose,
    val lseExecutionHint: String
) {
    val accentColor: Color get() = Color(accentHex)
}

sealed interface SignTranslationToken {
    val displayTitle: String

    data class WordSign(
        override val displayTitle: String,
        val pictogram: EasyPictogram
    ) : SignTranslationToken

    data class DactylSpelling(
        override val displayTitle: String,
        val cleanWord: String,
        val letters: List<Char>
    ) : SignTranslationToken
}

object PictogramSignCatalog {

    val pictograms: List<EasyPictogram> = listOf(
        EasyPictogram(
            id = "pic_hola",
            label = "Hola",
            category = PictogramCategory.COURTESY,
            icon = Icons.Outlined.PanTool,
            accentHex = 0xFF5C8D76,
            keywords = listOf("hola", "buenos dias", "buenas tardes", "saludo"),
            signPose = SignPose.WAVE_HELLO,
            lseExecutionHint = "Mano abierta a la altura del hombro con un ligero saludo lateral."
        ),
        EasyPictogram(
            id = "pic_gracias",
            label = "Gracias",
            category = PictogramCategory.COURTESY,
            icon = Icons.Outlined.ThumbUp,
            accentHex = 0xFF5C8D76,
            keywords = listOf("gracias", "muchas gracias", "agradecido"),
            signPose = SignPose.CHIN_THANK_YOU,
            lseExecutionHint = "Yemas de los dedos tocando suavemente la barbilla y saliendo hacia delante."
        ),
        EasyPictogram(
            id = "pic_por_favor",
            label = "Por favor",
            category = PictogramCategory.COURTESY,
            icon = Icons.Outlined.FavoriteBorder,
            accentHex = 0xFF4E7FA6,
            keywords = listOf("por favor", "favor"),
            signPose = SignPose.PALMS_PLEASE,
            lseExecutionHint = "Palmas juntas frente al pecho o movimiento circular suave sobre el pecho."
        ),
        EasyPictogram(
            id = "pic_si",
            label = "Sí",
            category = PictogramCategory.COURTESY,
            icon = Icons.Outlined.CheckCircle,
            accentHex = 0xFF5C8D76,
            keywords = listOf("si", "vale", "de acuerdo", "claro"),
            signPose = SignPose.THUMBS_YES,
            lseExecutionHint = "Puño cerrado con asentimiento firme de muñeca hacia delante (o cabeza)."
        ),
        EasyPictogram(
            id = "pic_no",
            label = "No",
            category = PictogramCategory.COURTESY,
            icon = Icons.Outlined.DoNotDisturbOn,
            accentHex = 0xFFC86D51,
            keywords = listOf("no", "tampoco", "nunca"),
            signPose = SignPose.SHAKE_NO,
            lseExecutionHint = "Dedo índice extendido moviéndose suavemente de lado a lado."
        ),
        EasyPictogram(
            id = "pic_ayuda",
            label = "Ayuda",
            category = PictogramCategory.NEEDS,
            icon = Icons.AutoMirrored.Outlined.HelpOutline,
            accentHex = 0xFFD49A42,
            keywords = listOf("ayuda", "ayudame", "necesito ayuda", "socorro"),
            signPose = SignPose.PALMS_HELP,
            lseExecutionHint = "Puño sobre palma abierta contraria, elevando ambas manos ligeramente hacia ti."
        ),
        EasyPictogram(
            id = "pic_pausa",
            label = "Pausa",
            category = PictogramCategory.NEEDS,
            icon = Icons.Outlined.PauseCircle,
            accentHex = 0xFF4E7FA6,
            keywords = listOf("pausa", "descanso", "descansar", "parar", "momento"),
            signPose = SignPose.HANDS_PAUSE_CALM,
            lseExecutionHint = "Ambas palmas hacia abajo bajando despacio frente al pecho en señal de calma."
        ),
        EasyPictogram(
            id = "pic_silencio",
            label = "Silencio",
            category = PictogramCategory.ENVIRONMENT,
            icon = Icons.AutoMirrored.Outlined.VolumeOff,
            accentHex = 0xFF4E7FA6,
            keywords = listOf("silencio", "callar", "tranquilo", "calma", "bajar volumen"),
            signPose = SignPose.INDEX_SILENCE,
            lseExecutionHint = "Dedo índice vertical delante de los labios cerrados, manteniendo la mirada."
        ),
        EasyPictogram(
            id = "pic_ruido",
            label = "Mucho ruido",
            category = PictogramCategory.ENVIRONMENT,
            icon = Icons.AutoMirrored.Outlined.VolumeUp,
            accentHex = 0xFFC86D51,
            keywords = listOf("ruido", "sonido", "volumen", "alto", "molesta"),
            signPose = SignPose.EAR_NOISE,
            lseExecutionHint = "Índices señalando las orejas con vibración suave o manos cubriendo los oídos."
        ),
        EasyPictogram(
            id = "pic_luz",
            label = "Mucha luz",
            category = PictogramCategory.ENVIRONMENT,
            icon = Icons.Outlined.LightMode,
            accentHex = 0xFFD49A42,
            keywords = listOf("luz", "brillo", "sol", "fuerte"),
            signPose = SignPose.EYE_BRIGHT_LIGHT,
            lseExecutionHint = "Mano abierta sobre los ojos haciendo visera o dedos abriéndose desde arriba."
        ),
        EasyPictogram(
            id = "pic_no_oigo",
            label = "No oigo / Uso signos",
            category = PictogramCategory.NEEDS,
            icon = Icons.Outlined.HearingDisabled,
            accentHex = 0xFF7E6B9E,
            keywords = listOf("sordo", "sorda", "no oigo", "no escucho", "signos", "lse"),
            signPose = SignPose.EAR_NO_HEAR,
            lseExecutionHint = "Señalar suavemente la oreja y cruzar o negar con la mano indicando sordera."
        ),
        EasyPictogram(
            id = "pic_despacio",
            label = "Más despacio",
            category = PictogramCategory.COURTESY,
            icon = Icons.Outlined.SlowMotionVideo,
            accentHex = 0xFF4E7FA6,
            keywords = listOf("despacio", "lento", "vocaliza", "repite", "otra vez"),
            signPose = SignPose.INDEX_SLOW,
            lseExecutionHint = "Palma abierta hacia abajo bajando muy lentamente delante del cuerpo."
        ),
        EasyPictogram(
            id = "pic_esperar",
            label = "Espera",
            category = PictogramCategory.COURTESY,
            icon = Icons.Outlined.AccessTime,
            accentHex = 0xFFD49A42,
            keywords = listOf("espera", "esperar", "un momento", "luego"),
            signPose = SignPose.HAND_WAIT,
            lseExecutionHint = "Manos abiertas con palmas hacia arriba o delante oscilando suavemente."
        ),
        EasyPictogram(
            id = "pic_no_entiendo",
            label = "No entiendo",
            category = PictogramCategory.CLASSROOM,
            icon = Icons.Outlined.Psychology,
            accentHex = 0xFFD49A42,
            keywords = listOf("no entiendo", "entiendo", "comprendo", "duda", "explica"),
            signPose = SignPose.HEAD_NOT_UNDERSTAND,
            lseExecutionHint = "Dedos junto a la frente con gesto interrogativo o movimiento lateral de negación."
        ),
        EasyPictogram(
            id = "pic_agua",
            label = "Agua / Sed",
            category = PictogramCategory.NEEDS,
            icon = Icons.Outlined.LocalDrink,
            accentHex = 0xFF4E7FA6,
            keywords = listOf("agua", "beber", "sed", "botella"),
            signPose = SignPose.CUP_WATER,
            lseExecutionHint = "Mano en forma de C inclinándose hacia la boca como sosteniendo un vaso."
        ),
        EasyPictogram(
            id = "pic_bano",
            label = "Baño",
            category = PictogramCategory.NEEDS,
            icon = Icons.Outlined.Wc,
            accentHex = 0xFF5C8D76,
            keywords = listOf("baño", "bano", "aseo", "servicio", "wc"),
            signPose = SignPose.WC_BATHROOM,
            lseExecutionHint = "Mano con pulgar e índice o letra B tocando suavemente la nariz o el hombro."
        ),
        EasyPictogram(
            id = "pic_comer",
            label = "Comer / Comedor",
            category = PictogramCategory.NEEDS,
            icon = Icons.Outlined.Restaurant,
            accentHex = 0xFFD49A42,
            keywords = listOf("comer", "comida", "hambre", "comedor", "almuerzo", "patio"),
            signPose = SignPose.EAT_FOOD,
            lseExecutionHint = "Yemas de los dedos agrupadas acercándose suavemente hacia la boca."
        ),
        EasyPictogram(
            id = "pic_estudiar",
            label = "Leer / Clase",
            category = PictogramCategory.CLASSROOM,
            icon = Icons.AutoMirrored.Outlined.MenuBook,
            accentHex = 0xFF5C8D76,
            keywords = listOf("leer", "libro", "estudiar", "tarea", "escribir", "examen"),
            signPose = SignPose.BOOK_STUDY,
            lseExecutionHint = "Ambas palmas juntas abriéndose hacia arriba como las páginas de un libro."
        ),
        EasyPictogram(
            id = "pic_colegio",
            label = "Colegio / Aula",
            category = PictogramCategory.CLASSROOM,
            icon = Icons.Outlined.School,
            accentHex = 0xFF5C8D76,
            keywords = listOf("colegio", "escuela", "clase", "aula", "instituto", "profesor", "profe"),
            signPose = SignPose.SCHOOL_HOUSE,
            lseExecutionHint = "Unión de dedos formando techo y movimiento paralelo de palmas o gesto de clase."
        ),
        EasyPictogram(
            id = "pic_casa",
            label = "Casa",
            category = PictogramCategory.CLASSROOM,
            icon = Icons.Outlined.Home,
            accentHex = 0xFF8D6E5C,
            keywords = listOf("casa", "familia", "volver"),
            signPose = SignPose.ROOF_HOME,
            lseExecutionHint = "Puntas de los dedos tocándose arriba en ángulo formando un tejado."
        ),
        EasyPictogram(
            id = "pic_bien",
            label = "Estoy bien",
            category = PictogramCategory.FEELINGS,
            icon = Icons.Outlined.SentimentSatisfied,
            accentHex = 0xFF5C8D76,
            keywords = listOf("bien", "contento", "contenta", "genial", "tranquilo"),
            signPose = SignPose.HEART_GOOD,
            lseExecutionHint = "Mano abierta sobre el pecho y pulgar arriba con expresión serena."
        ),
        EasyPictogram(
            id = "pic_mal",
            label = "Me siento mal",
            category = PictogramCategory.FEELINGS,
            icon = Icons.Outlined.SentimentDissatisfied,
            accentHex = 0xFFC86D51,
            keywords = listOf("mal", "agobiado", "agobiada", "dolor", "duele", "triste", "cansado"),
            signPose = SignPose.CROSS_BAD,
            lseExecutionHint = "Manos cruzadas frente al cuerpo o mano sobre el pecho bajando con gesto serio."
        )
    )

    private val stopWords = setOf(
        "el", "la", "los", "las", "un", "una", "unos", "unas", "de", "del", "al",
        "a", "en", "con", "y", "o", "que", "me", "te", "se", "es", "soy", "estoy",
        "tengo", "quiero", "necesito", "puedo", "hay", "aqui", "ahora", "muy"
    )

    fun translateToPictograms(rawText: String): List<EasyPictogram> {
        val normalized = normalize(rawText)
        if (normalized.isBlank()) return emptyList()
        val words = normalized.split(Regex("\\s+")).filter { it.isNotBlank() }
        val result = mutableListOf<EasyPictogram>()
        var i = 0
        while (i < words.size) {
            var matched: EasyPictogram? = null
            if (i + 1 < words.size) {
                val bigram = "${words[i]} ${words[i + 1]}"
                matched = pictograms.firstOrNull { pic -> pic.keywords.any { it == bigram } }
                if (matched != null) {
                    result.add(matched)
                    i += 2
                    continue
                }
            }
            val token = words[i]
            matched = pictograms.firstOrNull { pic ->
                pic.keywords.any {
                    it == token || (!stopWords.contains(token) && !it.contains(' ') && token.length >= 4 && it.startsWith(token))
                }
            }
            if (matched != null) {
                result.add(matched)
            }
            i++
        }
        return result.distinctBy { it.id }
    }

    fun translateToSignSequence(rawText: String): List<SignTranslationToken> {
        val normalized = normalize(rawText)
        if (normalized.isBlank()) return emptyList()
        val words = normalized.split(Regex("\\s+")).filter { it.isNotBlank() }
        val tokens = mutableListOf<SignTranslationToken>()
        var i = 0
        while (i < words.size) {
            if (i + 1 < words.size) {
                val bigram = "${words[i]} ${words[i + 1]}"
                val bigMatch = pictograms.firstOrNull { pic -> pic.keywords.any { it == bigram } }
                if (bigMatch != null) {
                    tokens.add(SignTranslationToken.WordSign(bigMatch.label, bigMatch))
                    i += 2
                    continue
                }
            }
            val word = words[i]
            val singleMatch = pictograms.firstOrNull { pic ->
                pic.keywords.any { it == word }
            }
            if (singleMatch != null) {
                tokens.add(SignTranslationToken.WordSign(singleMatch.label, singleMatch))
            } else if (!stopWords.contains(word)) {
                val letters = word.uppercase().filter { it in 'A'..'Z' || it == 'Ñ' }.toList()
                if (letters.isNotEmpty()) {
                    tokens.add(
                        SignTranslationToken.DactylSpelling(
                            displayTitle = word.replaceFirstChar { it.uppercase() },
                            cleanWord = word,
                            letters = letters
                        )
                    )
                }
            }
            i++
        }
        return tokens
    }

    fun dactylHintFor(letter: Char): String {
        return when (letter.uppercaseChar()) {
            'A' -> "Puño cerrado con el pulgar estirado al lateral."
            'B' -> "Cuatro dedos juntos hacia arriba y pulgar cruzado sobre la palma."
            'C' -> "Dedos curvados formando una letra C."
            'D' -> "Índice arriba; pulgar y resto de dedos tocándose en círculo."
            'E' -> "Cuatro dedos flexionados como garra suave sobre el pulgar."
            'F' -> "Índice y pulgar unidos en pinza; los otros tres dedos arriba."
            'G' -> "Puño cerrado con índice y pulgar señalando horizontalmente."
            'H' -> "Índice y corazón estirados juntos apuntando al lateral."
            'I' -> "Puño cerrado con solo el meñique levantado."
            'J' -> "Como la I, dibujando un pequeño gancho hacia abajo."
            'K' -> "Índice y corazón en V con pulgar apoyado entre ambos."
            'L' -> "Índice arriba y pulgar lateral formando una L."
            'M' -> "Tres dedos (índice, corazón, anular) bajados sobre la palma."
            'N' -> "Dos dedos (índice y corazón) bajados hacia abajo."
            'Ñ' -> "Igual que la N, con un suave movimiento lateral."
            'O' -> "Todos los dedos curvos tocándose con el pulgar en círculo."
            'P' -> "Índice arriba y corazón doblado hacia delante en ángulo."
            'Q' -> "Puño con pulgar e índice en pinza mirando hacia abajo."
            'R' -> "Índice y corazón cruzados suavemente hacia arriba."
            'S' -> "Puño cerrado firme con el pulgar por delante de los dedos."
            'T' -> "Índice curvado sobre el pulgar o entre pulgar y puño."
            'U' -> "Índice y meñique levantados (cuernos suaves)."
            'V' -> "Índice y corazón separados formando una V."
            'W' -> "Índice, corazón y anular levantados y separados."
            'X' -> "Índice flexionado en gancho con el resto cerrado."
            'Y' -> "Pulgar y meñique extendidos con los dedos centrales cerrados."
            'Z' -> "Índice estirado dibujando una Z en el aire."
            else -> "Signo manual alfabético."
        }
    }

    private fun normalize(input: String): String {
        val lower = input.lowercase().trim()
        // Keep ñ explicitly while stripping other diacritics
        val placeholder = lower.replace("ñ", "__enie__")
        val noAccents = Normalizer.normalize(placeholder, Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        return noAccents
            .replace("__enie__", "ñ")
            .replace(Regex("[^a-zñ0-9\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
