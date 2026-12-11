package com.example.model

import androidx.compose.ui.graphics.Color

enum class NexoTab(val label: String) {
    CONTROL("Control"),
    CANALES("Canales"),
    RUTINAS("Rutinas"),
    MAPAS("Mapas"),
    MENSAJES("Mensajes"),
    AJUSTES("Ajustes")
}

enum class NoiseType(val label: String, val description: String) {
    NONE("Sin ruido", "Audio ambiental apagado"),
    WHITE("Ruido blanco", "Espectro uniforme para enmascarar picos"),
    PINK("Ruido rosa", "Frecuencias suaves equilibradas para enfocar"),
    BROWN("Ruido marrón", "Graves profundos y cálidos de bajo estímulo"),
    RAIN("Lluvia suave", "Textura orgánica filtrada tipo llovizna")
}

enum class HapticPattern(val label: String, val simLabel: String) {
    OFF("Apagado", "Sin pulso"),
    SOFT("Pulso suave", "Pulso suave"),
    DYNAMIC("Rítmico", "Pulso dinámico"),
    HEARTBEAT("Latido lento", "Latido 55 ppm"),
    BREATHE("Ola respiratoria", "Ciclo lento")
}

enum class VisualPalette(
    val label: String,
    val bgColorHex: Long,
    val glowColorHex: Long,
    val description: String
) {
    DEFAULT("Neutro del tema", 0xFF121417, 0xFF5C8D76, "Usa el fondo estándar de la app"),
    FOREST("Bosque salvia", 0xFF17241E, 0xFF5C8D76, "Verde bosque tenue de baja fatiga"),
    OCEAN("Océano profundo", 0xFF13202B, 0xFF4E7FA6, "Azul sereno para descompresión visual"),
    AMBER("Ámbar crepuscular", 0xFF241C12, 0xFFD49A42, "Luz cálida sin componente azul"),
    LAVENDER("Lavanda nocturna", 0xFF1D1A29, 0xFF7E6B9E, "Violeta suave para descanso"),
    EARTH("Tierra cálida", 0xFF211B18, 0xFF8D6E5C, "Tonos neutros orgánicos")
}

enum class SupportNeed(val label: String) {
    NONE("Elige si te apetece (opcional)"),
    DOWN("Bajar estímulos"),
    UP("Activarme un poco"),
    MOVE("Explorar movimiento"),
    BREATH("Probar respiración guiada"),
    CALM("Estoy en calma; no cambiar nada"),
    UNSURE("No lo sé todavía")
}

enum class BreathingPattern(
    val label: String,
    val inhaleSec: Int,
    val holdSec: Int,
    val exhaleSec: Int,
    val restSec: Int
) {
    CALM_4_2_4("Calma (4-2-4)", 4, 2, 4, 1),
    BOX_4_4_4("Respiración cuadrada (4-4-4-4)", 4, 4, 4, 4),
    DEEP_4_7_8("Profunda (4-7-8)", 4, 7, 8, 0)
}

enum class SensoryLoadLevel(val label: String, val colorHex: Long) {
    LOW("Carga baja", 0xFF5C8D76),
    MEDIUM("Carga media", 0xFFD49A42),
    HIGH("Carga alta", 0xFFC86D51)
}

data class SensoryProfile(
    val id: String,
    val name: String,
    val subtitle: String,
    val accentColorHex: Long,
    val isCustom: Boolean = false,
    val audioAttenuationDb: Int = -20, // -40 to 0
    val voiceFocus: Boolean = true,
    val noiseType: NoiseType = NoiseType.PINK,
    val noiseLevel: Int = 25, // 0 to 100
    val lightKelvin: Int = 2700, // 2000 to 6500
    val lightBrightness: Int = 55, // 0 to 100
    val lensTintPercent: Int = 35, // 0 to 85
    val hapticIntensity: Int = 40, // 0 to 100
    val hapticPattern: HapticPattern = HapticPattern.SOFT
) {
    val accentColor: Color get() = Color(accentColorHex)
}

data class RoutineStep(
    val id: String,
    val text: String,
    val done: Boolean = false
)

data class RoutineItem(
    val id: String,
    val title: String,
    val schedule: String,
    val linkedProfileId: String,
    val steps: List<RoutineStep>
)

data class SensoryMapPlace(
    val id: String,
    val name: String,
    val category: String,
    val loadLevel: SensoryLoadLevel,
    val lightNote: String,
    val soundNote: String,
    val linkedProfileId: String
)

data class CommunicationCard(
    val id: String,
    val text: String,
    val category: String,
    val isCustom: Boolean = false
)

data class SensoryAutoprofile(
    val displayName: String = "",
    val schoolOrGroup: String = "",
    val referenceContact: String = "",
    val preferredCommunication: String = "Mixto",
    val auditorySensitivity: Int = 3, // 1..5
    val visualSensitivity: Int = 3,
    val tactileSensitivity: Int = 3,
    val movementPreference: Int = 3,
    val preferredNotes: String = ""
)

data class NexoPersistedState(
    val activeProfileId: String = "enfoque",
    val pauseProfileId: String = "descompresion",
    val profiles: List<SensoryProfile> = DefaultNexoData.defaultProfiles,
    val routines: List<RoutineItem> = DefaultNexoData.defaultRoutines,
    val places: List<SensoryMapPlace> = DefaultNexoData.defaultPlaces,
    val communicationCards: List<CommunicationCard> = DefaultNexoData.defaultCommunicationCards,
    val autoprofile: SensoryAutoprofile = SensoryAutoprofile(),
    val isDarkTheme: Boolean = true,
    val reducedMotion: Boolean = false,
    val showSimulator: Boolean = true,
    val hasCompletedOnboarding: Boolean = false,
    val visualPalette: VisualPalette = VisualPalette.DEFAULT
)

object DefaultNexoData {
    val defaultProfiles = listOf(
        SensoryProfile(
            id = "enfoque",
            name = "Concentración",
            subtitle = "Plantilla editable · combina sonido, luz y tacto",
            accentColorHex = 0xFF5C8D76,
            audioAttenuationDb = -20,
            voiceFocus = true,
            noiseType = NoiseType.PINK,
            noiseLevel = 25,
            lightKelvin = 3200,
            lightBrightness = 55,
            lensTintPercent = 35,
            hapticIntensity = 35,
            hapticPattern = HapticPattern.SOFT
        ),
        SensoryProfile(
            id = "transito",
            name = "Entorno intenso",
            subtitle = "Plantilla editable · cambia solo lo que te ayuda",
            accentColorHex = 0xFFD49A42,
            audioAttenuationDb = -30,
            voiceFocus = false,
            noiseType = NoiseType.BROWN,
            noiseLevel = 45,
            lightKelvin = 2400,
            lightBrightness = 35,
            lensTintPercent = 60,
            hapticIntensity = 50,
            hapticPattern = HapticPattern.HEARTBEAT
        ),
        SensoryProfile(
            id = "activacion",
            name = "Más estímulo",
            subtitle = "Plantilla editable · más señal en canales elegidos",
            accentColorHex = 0xFFC86D51,
            audioAttenuationDb = -5,
            voiceFocus = true,
            noiseType = NoiseType.NONE,
            noiseLevel = 0,
            lightKelvin = 5000,
            lightBrightness = 80,
            lensTintPercent = 15,
            hapticIntensity = 70,
            hapticPattern = HapticPattern.DYNAMIC
        ),
        SensoryProfile(
            id = "descompresion",
            name = "Menos estímulo",
            subtitle = "Plantilla editable · menos señal en canales elegidos",
            accentColorHex = 0xFF4E7FA6,
            audioAttenuationDb = -35,
            voiceFocus = false,
            noiseType = NoiseType.BROWN,
            noiseLevel = 30,
            lightKelvin = 2200,
            lightBrightness = 20,
            lensTintPercent = 75,
            hapticIntensity = 20,
            hapticPattern = HapticPattern.BREATHE
        )
    )

    val defaultRoutines = listOf(
        RoutineItem(
            id = "rut_manana",
            title = "Transición tranquila",
            schedule = "Mañana · 10 min",
            linkedProfileId = "enfoque",
            steps = listOf(
                RoutineStep("s1", "Ajustar luz cálida y filtro Lens"),
                RoutineStep("s2", "2 minutos de respiración guiada opcional"),
                RoutineStep("s3", "Revisar mapa del primer trayecto")
            )
        ),
        RoutineItem(
            id = "rut_pausa",
            title = "Pausa de recuperación",
            schedule = "Cuando lo necesites · 5 min",
            linkedProfileId = "descompresion",
            steps = listOf(
                RoutineStep("s4", "Activar botón de pausa (mantener 1s)"),
                RoutineStep("s5", "Encender ruido marrón suave o silencio"),
                RoutineStep("s6", "Soltar hombros y mirar un tono neutro")
            )
        )
    )

    val defaultPlaces = listOf(
        SensoryMapPlace(
            id = "place_biblio",
            name = "Biblioteca / Estudio",
            category = "Interior",
            loadLevel = SensoryLoadLevel.LOW,
            lightNote = "Fluorescentes suaves; ayuda un filtro al 30%",
            soundNote = "Silencio con ecos ocasionales; ruido rosa bajo",
            linkedProfileId = "enfoque"
        ),
        SensoryMapPlace(
            id = "place_transporte",
            name = "Transporte público",
            category = "Trayecto",
            loadLevel = SensoryLoadLevel.HIGH,
            lightNote = "Brillo variable; filtro Lens al 60%",
            soundNote = "Ruido continuo y avisos; atenuación -30 dB",
            linkedProfileId = "transito"
        )
    )

    val defaultCommunicationCards = listOf(
        CommunicationCard("c1", "Necesito un momento en silencio para regularme.", "Pausa"),
        CommunicationCard("c2", "Hay demasiado ruido aquí; ¿podemos ir a un lugar más tranquilo?", "Entorno"),
        CommunicationCard("c3", "Prefiero comunicarme por texto o señal ahora mismo.", "Comunicación"),
        CommunicationCard("c4", "Estoy bien, solo necesito un poco de espacio.", "Pausa"),
        CommunicationCard("c5", "Por favor, baja un poco el volumen o la intensidad de la luz.", "Entorno"),
        CommunicationCard("c6", "Gracias por esperar un momento mientras proceso.", "Comunicación")
    )
}
