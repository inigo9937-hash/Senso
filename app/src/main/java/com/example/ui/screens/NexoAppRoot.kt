package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.NexoTab
import com.example.model.VisualPalette
import com.example.ui.components.BreathingExerciseDialog
import com.example.ui.components.CreateProfileDialog
import com.example.ui.components.FullScreenColorOverlay
import com.example.ui.components.FullScreenMessageOverlay
import com.example.ui.components.HardwareSimulatorHeader
import com.example.ui.components.OnboardingDialog
import com.example.ui.theme.LocalNexoColors
import com.example.ui.theme.NexoTheme
import com.example.viewmodel.NexoViewModel

@Composable
fun NexoAppRoot(viewModel: NexoViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val activeProfile = state.activeProfile

    BackHandler(enabled = state.activeTab != NexoTab.CONTROL) {
        viewModel.selectTab(NexoTab.CONTROL)
    }

    NexoTheme(
        darkTheme = state.persisted.isDarkTheme,
        accentColor = activeProfile.accentColor
    ) {
        val nexo = LocalNexoColors.current
        val paletteBg = if (state.persisted.visualPalette == VisualPalette.DEFAULT) {
            nexo.background
        } else {
            Color(state.persisted.visualPalette.bgColorHex)
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(paletteBg)
        ) {
            val useRail = maxWidth >= 680.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail) {
                    NavigationRail(
                        containerColor = nexo.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        NexoTab.entries.forEach { tab ->
                            val selected = state.activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = activeProfile.accentColor,
                                    selectedTextColor = nexo.textPrimary,
                                    indicatorColor = activeProfile.accentColor.copy(alpha = 0.16f),
                                    unselectedIconColor = nexo.textSecondary,
                                    unselectedTextColor = nexo.textSecondary
                                ),
                                modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = nexo.surface,
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                NexoTab.entries.forEach { tab ->
                                    val selected = state.activeTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(tab) },
                                        icon = {
                                            Icon(
                                                imageVector = tabIcon(tab, selected),
                                                contentDescription = tab.label,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.label,
                                                fontSize = 10.sp,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Clip
                                            )
                                        },
                                        alwaysShowLabel = true,
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = activeProfile.accentColor,
                                            selectedTextColor = nexo.textPrimary,
                                            indicatorColor = activeProfile.accentColor.copy(alpha = 0.18f),
                                            unselectedIconColor = nexo.textSecondary,
                                            unselectedTextColor = nexo.textSecondary
                                        ),
                                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .windowInsetsPadding(WindowInsets.statusBars),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 720.dp)
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            HardwareSimulatorHeader(
                                activeProfile = activeProfile,
                                showSimulator = state.persisted.showSimulator,
                                reducedMotion = state.persisted.reducedMotion,
                                isAudioPlaying = state.isNoiseAudioActive || state.isMusicPlaying,
                                toastMessage = state.toastMessage,
                                onToggleSimulator = viewModel::toggleSimulator,
                                onStopAllAudio = viewModel::stopAllAudio,
                                modifier = Modifier.padding(bottom = 10.dp)
                            )

                            val animDuration = if (state.persisted.reducedMotion) 0 else 180
                            Crossfade(
                                targetState = state.activeTab,
                                animationSpec = tween(durationMillis = animDuration),
                                label = "tabCrossfade",
                                modifier = Modifier.weight(1f)
                            ) { tab ->
                                when (tab) {
                                    NexoTab.CONTROL -> ControlScreen(
                                        profiles = state.persisted.profiles,
                                        activeProfile = activeProfile,
                                        pauseProfile = state.pauseProfile,
                                        userName = state.persisted.autoprofile.displayName,
                                        selectedNeed = state.selectedNeed,
                                        showSuggestions = state.showSupportSuggestions,
                                        onSelectNeed = viewModel::setSupportNeed,
                                        onShowSuggestions = viewModel::revealSupportSuggestions,
                                        onSelectProfile = viewModel::selectProfile,
                                        onDeleteCustomProfile = viewModel::deleteCustomProfile,
                                        onOpenCreateProfile = { viewModel.setCreateProfileDialogVisible(true) },
                                        onOpenBreathing = { viewModel.setBreathingDialogVisible(true) },
                                        onOpenFullScreenColor = { viewModel.setFullScreenColorActive(true) },
                                        onTestHaptic = viewModel::testHapticPulse,
                                        onSelectPauseProfile = viewModel::selectPauseProfile,
                                        onActivatePause = viewModel::activatePauseButton,
                                        onNavigateTab = viewModel::selectTab
                                    )

                                    NexoTab.CANALES -> CanalesScreen(
                                        activeProfile = activeProfile,
                                        isNoisePlaying = state.isNoiseAudioActive,
                                        selectedPalette = state.persisted.visualPalette,
                                        calmingImageUri = state.calmingImageUri,
                                        onToggleNoisePlaying = viewModel::toggleNoiseAudioPlayback,
                                        onUpdateChannel = viewModel::updateActiveProfileChannel,
                                        onTestHaptic = viewModel::testHapticPulse,
                                        onSelectPalette = viewModel::selectVisualPalette,
                                        onOpenFullScreenColor = { viewModel.setFullScreenColorActive(true) },
                                        onPickCalmingImage = viewModel::setCalmingImageUri
                                    )

                                    NexoTab.RUTINAS -> RutinasScreen(
                                        profiles = state.persisted.profiles,
                                        activeProfile = activeProfile,
                                        routines = state.persisted.routines,
                                        isStepCounterActive = state.isStepCounterActive,
                                        stepCount = state.stepCount,
                                        isAccelerometerAvailable = state.isHardwareAccelerometerAvailable,
                                        selectedMusicName = state.selectedMusicName,
                                        isMusicPlaying = state.isMusicPlaying,
                                        onOpenBreathing = { viewModel.setBreathingDialogVisible(true) },
                                        onToggleStepCounter = viewModel::toggleStepCounter,
                                        onAddManualStep = viewModel::addManualStep,
                                        onResetSteps = viewModel::resetStepCount,
                                        onPickMusic = viewModel::setPersonalMusic,
                                        onToggleMusic = viewModel::togglePersonalMusic,
                                        onToggleRoutineStep = viewModel::toggleRoutineStep,
                                        onApplyProfile = viewModel::selectProfile,
                                        onAddRoutine = viewModel::addRoutine,
                                        onDeleteRoutine = viewModel::deleteRoutine
                                    )

                                    NexoTab.MAPAS -> MapasScreen(
                                        profiles = state.persisted.profiles,
                                        activeProfile = activeProfile,
                                        places = state.persisted.places,
                                        onApplyProfile = viewModel::selectProfile,
                                        onAddPlace = viewModel::addSensoryPlace,
                                        onDeletePlace = viewModel::deleteSensoryPlace
                                    )

                                    NexoTab.MENSAJES -> MensajesScreen(
                                        activeProfile = activeProfile,
                                        cards = state.persisted.communicationCards,
                                        draftText = state.customMessageDraft,
                                        onDraftChange = viewModel::updateCustomMessageDraft,
                                        onAppendDictation = viewModel::appendDictatedText,
                                        onSpeak = viewModel::speakMessage,
                                        onShowFullScreen = viewModel::showFullScreenMessage,
                                        onSaveCard = viewModel::saveCustomCommunicationCard,
                                        onDeleteCard = viewModel::deleteCommunicationCard,
                                        onShowToast = viewModel::showToast
                                    )

                                    NexoTab.AJUSTES -> AjustesScreen(
                                        activeProfile = activeProfile,
                                        isDarkTheme = state.persisted.isDarkTheme,
                                        reducedMotion = state.persisted.reducedMotion,
                                        hasCompletedOnboarding = state.persisted.hasCompletedOnboarding,
                                        autoprofile = state.persisted.autoprofile,
                                        onToggleDarkTheme = viewModel::setDarkTheme,
                                        onToggleReducedMotion = viewModel::setReducedMotion,
                                        onSaveAutoprofile = viewModel::updateAutoprofile,
                                        onSkipInitialSetup = viewModel::skipInitialSetupToControl,
                                        onOpenOnboarding = { viewModel.setOnboardingVisible(true) },
                                        onExportJsonRequested = viewModel::exportConfigJson,
                                        onImportJsonContent = viewModel::importConfigJson,
                                        onResetDefaults = viewModel::resetAllToDefaults,
                                        onShowToast = viewModel::showToast
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Modals & Overlays
            if (state.showBreathingDialog) {
                BreathingExerciseDialog(
                    isRunning = state.isBreathingRunning,
                    pattern = state.breathingPattern,
                    phaseLabel = state.breathingPhaseLabel,
                    secondsLeft = state.breathingPhaseSecondsLeft,
                    scaleTarget = state.breathingScaleTarget,
                    cyclesCompleted = state.breathingCyclesCompleted,
                    reducedMotion = state.persisted.reducedMotion,
                    onSelectPattern = viewModel::selectBreathingPattern,
                    onToggleRunning = viewModel::toggleBreathing,
                    onDismiss = { viewModel.setBreathingDialogVisible(false) }
                )
            }

            if (state.showCreateProfileDialog) {
                CreateProfileDialog(
                    onCreate = viewModel::createCustomProfile,
                    onDismiss = { viewModel.setCreateProfileDialogVisible(false) }
                )
            }

            if (state.showOnboardingDialog) {
                OnboardingDialog(
                    onDismiss = { viewModel.setOnboardingVisible(false) }
                )
            }

            if (state.isFullScreenColorActive) {
                FullScreenColorOverlay(
                    palette = state.persisted.visualPalette,
                    calmingImageUri = state.calmingImageUri,
                    lensTintPercent = activeProfile.lensTintPercent,
                    onClose = { viewModel.setFullScreenColorActive(false) }
                )
            }

            val fullScreenText = state.fullScreenMessageText
            if (!fullScreenText.isNullOrBlank()) {
                FullScreenMessageOverlay(
                    text = fullScreenText,
                    onSpeak = viewModel::speakMessage,
                    onClose = { viewModel.showFullScreenMessage(null) }
                )
            }
        }
    }
}

private fun tabIcon(tab: NexoTab, selected: Boolean): ImageVector {
    return when (tab) {
        NexoTab.CONTROL -> if (selected) Icons.Filled.GridView else Icons.Outlined.GridView
        NexoTab.CANALES -> if (selected) Icons.Filled.Tune else Icons.Outlined.Tune
        NexoTab.RUTINAS -> if (selected) Icons.Filled.Schedule else Icons.Outlined.Schedule
        NexoTab.MAPAS -> if (selected) Icons.Filled.Map else Icons.Outlined.Map
        NexoTab.MENSAJES -> if (selected) Icons.Filled.ChatBubble else Icons.Outlined.ChatBubbleOutline
        NexoTab.AJUSTES -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
    }
}
