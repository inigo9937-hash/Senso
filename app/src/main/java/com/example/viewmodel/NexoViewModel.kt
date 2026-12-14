package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.NexoRepository
import com.example.engine.HapticEngine
import com.example.engine.SensoryAudioEngine
import com.example.engine.SpeechEngine
import com.example.engine.StepCounterEngine
import com.example.model.BreathingPattern
import com.example.model.CommunicationCard
import com.example.model.HapticPattern
import com.example.model.NexoPersistedState
import com.example.model.NexoTab
import com.example.model.NoiseType
import com.example.model.RoutineItem
import com.example.model.RoutineStep
import com.example.model.SensoryAutoprofile
import com.example.model.SensoryLoadLevel
import com.example.model.SensoryMapPlace
import com.example.model.SensoryProfile
import com.example.model.SupportNeed
import com.example.model.VisualPalette
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class NexoUiState(
    val persisted: NexoPersistedState = NexoPersistedState(),
    val activeTab: NexoTab = NexoTab.CONTROL,
    val selectedNeed: SupportNeed = SupportNeed.NONE,
    val showSupportSuggestions: Boolean = false,
    val isNoiseAudioActive: Boolean = false,
    val isBreathingRunning: Boolean = false,
    val breathingPattern: BreathingPattern = BreathingPattern.CALM_4_2_4,
    val breathingPhaseLabel: String = "Listo cuando tú quieras",
    val breathingPhaseSecondsLeft: Int = 0,
    val breathingScaleTarget: Float = 0.85f,
    val breathingCyclesCompleted: Int = 0,
    val showBreathingDialog: Boolean = false,
    val isStepCounterActive: Boolean = false,
    val stepCount: Int = 0,
    val isHardwareAccelerometerAvailable: Boolean = true,
    val selectedMusicUri: String? = null,
    val selectedMusicName: String? = null,
    val isMusicPlaying: Boolean = false,
    val calmingImageUri: String? = null,
    val isFullScreenColorActive: Boolean = false,
    val fullScreenMessageText: String? = null,
    val customMessageDraft: String = "",
    val toastMessage: String? = null,
    val showCreateProfileDialog: Boolean = false,
    val showOnboardingDialog: Boolean = false
) {
    val activeProfile: SensoryProfile
        get() = persisted.profiles.find { it.id == persisted.activeProfileId }
            ?: persisted.profiles.first()

    val pauseProfile: SensoryProfile
        get() = persisted.profiles.find { it.id == persisted.pauseProfileId }
            ?: persisted.profiles.last()
}

class NexoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NexoRepository(application)
    private val audioEngine = SensoryAudioEngine(application)
    private val hapticEngine = HapticEngine(application)
    private val speechEngine = SpeechEngine(application)
    private val _uiState: MutableStateFlow<NexoUiState> = MutableStateFlow(NexoUiState())
    val uiState: StateFlow<NexoUiState> = _uiState.asStateFlow()

    private val stepCounterEngine: StepCounterEngine = StepCounterEngine(application) {
        _uiState.update { it.copy(stepCount = it.stepCount + 1) }
    }

    private var toastJob: Job? = null
    private var breathingJob: Job? = null

    init {
        _uiState.update {
            it.copy(isHardwareAccelerometerAvailable = stepCounterEngine.isHardwareSensorAvailable)
        }
        viewModelScope.launch {
            val saved = repository.persistedState.first()
            _uiState.update {
                it.copy(
                    persisted = saved,
                    activeTab = if (!saved.hasCompletedOnboarding) NexoTab.AJUSTES else it.activeTab,
                    showOnboardingDialog = false
                )
            }
        }
    }

    private fun updatePersisted(
        toast: String? = null,
        transform: (NexoPersistedState) -> NexoPersistedState
    ) {
        val next = transform(_uiState.value.persisted)
        _uiState.update { it.copy(persisted = next) }
        viewModelScope.launch {
            repository.saveState(next)
        }
        syncAudioWithActiveProfile()
        if (toast != null) showToast(toast)
    }

    fun showToast(message: String) {
        toastJob?.cancel()
        _uiState.update { it.copy(toastMessage = message) }
        toastJob = viewModelScope.launch {
            delay(2600L)
            _uiState.update { it.copy(toastMessage = null) }
        }
    }

    fun selectTab(tab: NexoTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun toggleSimulator() {
        updatePersisted { it.copy(showSimulator = !it.showSimulator) }
    }

    fun selectProfile(profileId: String) {
        val profile = _uiState.value.persisted.profiles.find { it.id == profileId } ?: return
        hapticEngine.triggerClickPulse(profile.hapticIntensity, _uiState.value.persisted.reducedMotion)
        updatePersisted(toast = "Ajuste aplicado: ${profile.name}") {
            it.copy(activeProfileId = profileId)
        }
    }

    fun selectPauseProfile(profileId: String) {
        val profile = _uiState.value.persisted.profiles.find { it.id == profileId } ?: return
        updatePersisted(toast = "Botón de pausa configurado: ${profile.name}") {
            it.copy(pauseProfileId = profileId)
        }
    }

    fun activatePauseButton() {
        val pauseProf = _uiState.value.pauseProfile
        hapticEngine.triggerPauseConfirmation()
        updatePersisted(toast = "Pausa activada · ${pauseProf.name}") {
            it.copy(activeProfileId = pauseProf.id)
        }
    }

    fun updateActiveProfileChannel(
        audioAttenuationDb: Int? = null,
        voiceFocus: Boolean? = null,
        noiseType: NoiseType? = null,
        noiseLevel: Int? = null,
        lightKelvin: Int? = null,
        lightBrightness: Int? = null,
        lensTintPercent: Int? = null,
        hapticIntensity: Int? = null,
        hapticPattern: HapticPattern? = null
    ) {
        val activeId = _uiState.value.persisted.activeProfileId
        updatePersisted { state ->
            val updated = state.profiles.map { p ->
                if (p.id == activeId) {
                    p.copy(
                        audioAttenuationDb = audioAttenuationDb ?: p.audioAttenuationDb,
                        voiceFocus = voiceFocus ?: p.voiceFocus,
                        noiseType = noiseType ?: p.noiseType,
                        noiseLevel = noiseLevel ?: p.noiseLevel,
                        lightKelvin = lightKelvin ?: p.lightKelvin,
                        lightBrightness = lightBrightness ?: p.lightBrightness,
                        lensTintPercent = lensTintPercent ?: p.lensTintPercent,
                        hapticIntensity = hapticIntensity ?: p.hapticIntensity,
                        hapticPattern = hapticPattern ?: p.hapticPattern
                    )
                } else p
            }
            state.copy(profiles = updated)
        }
    }

    fun toggleNoiseAudioPlayback() {
        val next = !_uiState.value.isNoiseAudioActive
        _uiState.update { it.copy(isNoiseAudioActive = next) }
        syncAudioWithActiveProfile()
        val active = _uiState.value.activeProfile
        if (next && active.noiseType == NoiseType.NONE) {
            updateActiveProfileChannel(noiseType = NoiseType.PINK, noiseLevel = 30)
            showToast("Audio ambiental activado (Ruido rosa)")
        } else {
            showToast(if (next) "Audio ambiental activado" else "Audio ambiental pausado")
        }
    }

    fun stopAllAudio() {
        audioEngine.stopNoise()
        audioEngine.pausePersonalMusic()
        _uiState.update { it.copy(isNoiseAudioActive = false, isMusicPlaying = false) }
        showToast("Audio silenciado")
    }

    private fun syncAudioWithActiveProfile() {
        val state = _uiState.value
        val active = state.activeProfile
        audioEngine.startOrUpdateNoise(
            noiseType = active.noiseType,
            levelPercent = active.noiseLevel,
            attenuationDb = active.audioAttenuationDb,
            enabled = state.isNoiseAudioActive
        )
    }

    fun testHapticPulse() {
        val active = _uiState.value.activeProfile
        if (active.hapticPattern == HapticPattern.OFF || active.hapticIntensity <= 0) {
            showToast("Activa una intensidad y patrón táctil primero")
            return
        }
        hapticEngine.triggerPatternPreview(active.hapticPattern, active.hapticIntensity)
        showToast("Pulso táctil enviado (${active.hapticPattern.label})")
    }

    fun setSupportNeed(need: SupportNeed) {
        _uiState.update {
            it.copy(
                selectedNeed = need,
                showSupportSuggestions = need != SupportNeed.NONE
            )
        }
    }

    fun revealSupportSuggestions() {
        _uiState.update { it.copy(showSupportSuggestions = true) }
    }

    fun setCreateProfileDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showCreateProfileDialog = visible) }
    }

    fun createCustomProfile(
        name: String,
        accentHex: Long,
        noiseType: NoiseType,
        lensTintPercent: Int,
        hapticPattern: HapticPattern
    ) {
        val cleanName = name.trim().ifEmpty { "Mi ajuste" }
        val newProfile = SensoryProfile(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            subtitle = "Combinación propia · editable",
            accentColorHex = accentHex,
            isCustom = true,
            audioAttenuationDb = -20,
            voiceFocus = true,
            noiseType = noiseType,
            noiseLevel = if (noiseType == NoiseType.NONE) 0 else 30,
            lightKelvin = 2900,
            lightBrightness = 50,
            lensTintPercent = lensTintPercent,
            hapticIntensity = if (hapticPattern == HapticPattern.OFF) 0 else 40,
            hapticPattern = hapticPattern
        )
        _uiState.update { it.copy(showCreateProfileDialog = false) }
        updatePersisted(toast = "Ajuste creado: $cleanName") {
            it.copy(
                profiles = it.profiles + newProfile,
                activeProfileId = newProfile.id
            )
        }
    }

    fun deleteCustomProfile(profileId: String) {
        val current = _uiState.value.persisted
        val target = current.profiles.find { it.id == profileId } ?: return
        if (!target.isCustom) return
        val remaining = current.profiles.filterNot { it.id == profileId }
        val fallbackId = remaining.first().id
        updatePersisted(toast = "Ajuste eliminado: ${target.name}") {
            it.copy(
                profiles = remaining,
                activeProfileId = if (it.activeProfileId == profileId) fallbackId else it.activeProfileId,
                pauseProfileId = if (it.pauseProfileId == profileId) fallbackId else it.pauseProfileId
            )
        }
    }

    // Breathing Exercise
    fun setBreathingDialogVisible(visible: Boolean) {
        if (!visible) stopBreathing()
        _uiState.update { it.copy(showBreathingDialog = visible) }
    }

    fun selectBreathingPattern(pattern: BreathingPattern) {
        val wasRunning = _uiState.value.isBreathingRunning
        if (wasRunning) stopBreathing()
        _uiState.update {
            it.copy(
                breathingPattern = pattern,
                breathingPhaseLabel = "Listo cuando tú quieras",
                breathingPhaseSecondsLeft = 0,
                breathingScaleTarget = 0.85f
            )
        }
    }

    fun toggleBreathing() {
        if (_uiState.value.isBreathingRunning) {
            stopBreathing()
        } else {
            startBreathing()
        }
    }

    private fun startBreathing() {
        breathingJob?.cancel()
        _uiState.update { it.copy(isBreathingRunning = true) }
        breathingJob = viewModelScope.launch {
            while (_uiState.value.isBreathingRunning) {
                val pattern = _uiState.value.breathingPattern
                runPhase("Inhala suavemente", pattern.inhaleSec, 1.15f)
                if (!_uiState.value.isBreathingRunning) break
                if (pattern.holdSec > 0) {
                    runPhase("Mantén sin tensión", pattern.holdSec, 1.15f)
                    if (!_uiState.value.isBreathingRunning) break
                }
                runPhase("Exhala despacio", pattern.exhaleSec, 0.82f)
                if (!_uiState.value.isBreathingRunning) break
                if (pattern.restSec > 0) {
                    runPhase("Descansa", pattern.restSec, 0.82f)
                    if (!_uiState.value.isBreathingRunning) break
                }
                _uiState.update { it.copy(breathingCyclesCompleted = it.breathingCyclesCompleted + 1) }
            }
        }
    }

    private suspend fun runPhase(label: String, seconds: Int, scaleTarget: Float) {
        hapticEngine.triggerClickPulse(25, _uiState.value.persisted.reducedMotion)
        for (sec in seconds downTo 1) {
            if (!_uiState.value.isBreathingRunning) return
            _uiState.update {
                it.copy(
                    breathingPhaseLabel = label,
                    breathingPhaseSecondsLeft = sec,
                    breathingScaleTarget = scaleTarget
                )
            }
            delay(1000L)
        }
    }

    fun stopBreathing() {
        breathingJob?.cancel()
        breathingJob = null
        _uiState.update {
            it.copy(
                isBreathingRunning = false,
                breathingPhaseLabel = "Pausado",
                breathingPhaseSecondsLeft = 0,
                breathingScaleTarget = 0.88f
            )
        }
    }

    // Step counter & movement
    fun toggleStepCounter() {
        val next = !_uiState.value.isStepCounterActive
        if (next) {
            stepCounterEngine.start()
            showToast("Contador de movimiento activo")
        } else {
            stepCounterEngine.stop()
            showToast("Contador de movimiento pausado")
        }
        _uiState.update { it.copy(isStepCounterActive = next) }
    }

    fun addManualStep() {
        _uiState.update { it.copy(stepCount = it.stepCount + 1) }
    }

    fun resetStepCount() {
        _uiState.update { it.copy(stepCount = 0) }
        showToast("Contador reiniciado")
    }

    // Personal Music
    fun setPersonalMusic(uri: Uri, displayName: String) {
        _uiState.update {
            it.copy(
                selectedMusicUri = uri.toString(),
                selectedMusicName = displayName,
                isMusicPlaying = false
            )
        }
        showToast("Pista cargada: $displayName")
    }

    fun togglePersonalMusic() {
        val uriStr = _uiState.value.selectedMusicUri ?: return
        val uri = Uri.parse(uriStr)
        if (_uiState.value.isMusicPlaying) {
            audioEngine.pausePersonalMusic()
            _uiState.update { it.copy(isMusicPlaying = false) }
        } else {
            val started = audioEngine.playPersonalMusic(
                uri = uri,
                onCompletion = { _uiState.update { it.copy(isMusicPlaying = false) } },
                onError = { err -> showToast(err) }
            )
            _uiState.update { it.copy(isMusicPlaying = started) }
        }
    }

    // Visual Palette & Calming Image
    fun selectVisualPalette(palette: VisualPalette) {
        updatePersisted(toast = "Paleta visual: ${palette.label}") {
            it.copy(visualPalette = palette)
        }
    }

    fun setFullScreenColorActive(active: Boolean) {
        _uiState.update { it.copy(isFullScreenColorActive = active) }
    }

    fun setCalmingImageUri(uri: Uri?) {
        _uiState.update { it.copy(calmingImageUri = uri?.toString()) }
        if (uri != null) showToast("Imagen de calma cargada")
    }

    // Routines
    fun toggleRoutineStep(routineId: String, stepId: String) {
        updatePersisted { state ->
            state.copy(
                routines = state.routines.map { routine ->
                    if (routine.id == routineId) {
                        routine.copy(
                            steps = routine.steps.map { step ->
                                if (step.id == stepId) step.copy(done = !step.done) else step
                            }
                        )
                    } else routine
                }
            )
        }
    }

    fun addRoutine(title: String, schedule: String, linkedProfileId: String, stepTexts: List<String>) {
        val cleanTitle = title.trim().ifEmpty { "Nueva rutina" }
        val steps = stepTexts.mapIndexedNotNull { idx, raw ->
            val t = raw.trim()
            if (t.isEmpty()) null else RoutineStep("step_${System.currentTimeMillis()}_$idx", t)
        }.ifEmpty { listOf(RoutineStep("step_${System.currentTimeMillis()}", "Tomar un momento tranquilo")) }

        val newRoutine = RoutineItem(
            id = "rut_${UUID.randomUUID().toString().take(8)}",
            title = cleanTitle,
            schedule = schedule.trim().ifEmpty { "Flexible" },
            linkedProfileId = linkedProfileId,
            steps = steps
        )
        updatePersisted(toast = "Rutina guardada: $cleanTitle") {
            it.copy(routines = it.routines + newRoutine)
        }
    }

    fun deleteRoutine(routineId: String) {
        updatePersisted(toast = "Rutina eliminada") {
            it.copy(routines = it.routines.filterNot { r -> r.id == routineId })
        }
    }

    // Sensory Maps
    fun addSensoryPlace(
        name: String,
        category: String,
        loadLevel: SensoryLoadLevel,
        lightNote: String,
        soundNote: String,
        linkedProfileId: String
    ) {
        val cleanName = name.trim().ifEmpty { "Lugar guardado" }
        val place = SensoryMapPlace(
            id = "place_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            category = category.trim().ifEmpty { "Entorno" },
            loadLevel = loadLevel,
            lightNote = lightNote.trim(),
            soundNote = soundNote.trim(),
            linkedProfileId = linkedProfileId
        )
        updatePersisted(toast = "Zona guardada: $cleanName") {
            it.copy(places = it.places + place)
        }
    }

    fun deleteSensoryPlace(placeId: String) {
        updatePersisted(toast = "Zona eliminada") {
            it.copy(places = it.places.filterNot { p -> p.id == placeId })
        }
    }

    // Communication / AAC & Speech
    fun updateCustomMessageDraft(text: String) {
        _uiState.update { it.copy(customMessageDraft = text) }
    }

    fun appendDictatedText(text: String) {
        val current = _uiState.value.customMessageDraft
        val combined = if (current.isBlank()) text else "$current $text"
        _uiState.update { it.copy(customMessageDraft = combined) }
        hapticEngine.triggerClickPulse(35, _uiState.value.persisted.reducedMotion)
    }

    fun speakMessage(text: String) {
        if (text.isBlank()) return
        val spoken = speechEngine.speak(text)
        if (!spoken) {
            showToast("Síntesis de voz no disponible en este dispositivo")
        }
    }

    fun showFullScreenMessage(text: String?) {
        _uiState.update { it.copy(fullScreenMessageText = text) }
    }

    fun saveCustomCommunicationCard(text: String, category: String = "Propia") {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val newCard = CommunicationCard(
            id = "card_${UUID.randomUUID().toString().take(8)}",
            text = clean,
            category = category,
            isCustom = true
        )
        _uiState.update { it.copy(customMessageDraft = "") }
        updatePersisted(toast = "Tarjeta guardada") {
            it.copy(communicationCards = listOf(newCard) + it.communicationCards)
        }
    }

    fun deleteCommunicationCard(cardId: String) {
        updatePersisted(toast = "Tarjeta eliminada") {
            it.copy(communicationCards = it.communicationCards.filterNot { c -> c.id == cardId })
        }
    }

    // Settings, Autoprofile, JSON Export/Import & Onboarding
    fun setDarkTheme(isDark: Boolean) {
        updatePersisted(toast = if (isDark) "Tema oscuro de bajo estímulo" else "Tema claro cálido") {
            it.copy(isDarkTheme = isDark)
        }
    }

    fun setReducedMotion(reduced: Boolean) {
        updatePersisted(toast = if (reduced) "Movimiento reducido activado" else "Animaciones suaves activadas") {
            it.copy(reducedMotion = reduced)
        }
    }

    fun updateAutoprofile(autoprofile: SensoryAutoprofile, goToControl: Boolean = false) {
        updatePersisted(toast = "Datos y autoperfil guardados") {
            it.copy(
                autoprofile = autoprofile,
                hasCompletedOnboarding = true
            )
        }
        if (goToControl) {
            _uiState.update { it.copy(activeTab = NexoTab.CONTROL) }
        }
    }

    fun skipInitialSetupToControl() {
        updatePersisted { it.copy(hasCompletedOnboarding = true) }
        _uiState.update { it.copy(activeTab = NexoTab.CONTROL) }
    }

    fun setOnboardingVisible(visible: Boolean) {
        _uiState.update { it.copy(showOnboardingDialog = visible) }
        if (!visible && !_uiState.value.persisted.hasCompletedOnboarding) {
            updatePersisted { it.copy(hasCompletedOnboarding = true) }
        }
    }

    fun exportConfigJson(): String = repository.exportToJson(_uiState.value.persisted)

    fun importConfigJson(rawJson: String) {
        repository.importFromJson(rawJson)
            .onSuccess { imported ->
                updatePersisted(toast = "Configuración importada correctamente") {
                    imported.copy(hasCompletedOnboarding = true)
                }
            }
            .onFailure {
                showToast("El archivo JSON no tiene un formato válido")
            }
    }

    fun resetAllToDefaults() {
        stopAllAudio()
        stopBreathing()
        hapticEngine.cancel()
        val fresh = NexoPersistedState()
        _uiState.update {
            NexoUiState(
                persisted = fresh,
                activeTab = NexoTab.AJUSTES,
                isHardwareAccelerometerAvailable = stepCounterEngine.isHardwareSensorAvailable
            )
        }
        viewModelScope.launch {
            repository.saveState(fresh)
        }
        showToast("Datos restablecidos a los valores iniciales")
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
        hapticEngine.cancel()
        speechEngine.release()
        stepCounterEngine.stop()
    }
}
