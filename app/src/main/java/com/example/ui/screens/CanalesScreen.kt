package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.HapticPattern
import com.example.model.NoiseType
import com.example.model.SensoryProfile
import com.example.model.VisualPalette
import com.example.ui.components.kelvinToColor
import com.example.ui.theme.LocalNexoColors
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CanalesScreen(
    activeProfile: SensoryProfile,
    isNoisePlaying: Boolean,
    selectedPalette: VisualPalette,
    calmingImageUri: String?,
    onToggleNoisePlaying: () -> Unit,
    onUpdateChannel: (
        audioAttenuationDb: Int?,
        voiceFocus: Boolean?,
        noiseType: NoiseType?,
        noiseLevel: Int?,
        lightKelvin: Int?,
        lightBrightness: Int?,
        lensTintPercent: Int?,
        hapticIntensity: Int?,
        hapticPattern: HapticPattern?
    ) -> Unit,
    onTestHaptic: () -> Unit,
    onSelectPalette: (VisualPalette) -> Unit,
    onOpenFullScreenColor: () -> Unit,
    onPickCalmingImage: (Uri?) -> Unit,
    modifier: Modifier = Modifier
) {
    val nexo = LocalNexoColors.current
    val accent = activeProfile.accentColor

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> onPickCalmingImage(uri) }
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text(
                text = "Canales sensoriales",
                style = MaterialTheme.typography.headlineSmall,
                color = nexo.textPrimary
            )
            Text(
                text = "Ajusta en tiempo real los canales de «${activeProfile.name}»",
                style = MaterialTheme.typography.bodySmall,
                color = nexo.textSecondary
            )
        }

        // 1. AUDIO & RUIDO AMBIENTAL
        Surface(
            color = nexo.surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, nexo.borderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.GraphicEq, contentDescription = null, tint = accent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Audio y ruido ambiental", style = MaterialTheme.typography.titleMedium, color = nexo.textPrimary)
                    }
                    Button(
                        onClick = onToggleNoisePlaying,
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("toggle_noise_audio_button")
                    ) {
                        Icon(
                            imageVector = if (isNoisePlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isNoisePlaying) "Pausar" else "Sonar")
                    }
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NoiseType.entries.forEach { type ->
                        FilterChip(
                            selected = activeProfile.noiseType == type,
                            onClick = {
                                onUpdateChannel(null, null, type, if (type == NoiseType.NONE) 0 else activeProfile.noiseLevel.coerceAtLeast(25), null, null, null, null, null)
                            },
                            label = { Text(type.label) }
                        )
                    }
                }
                Text(
                    text = activeProfile.noiseType.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = nexo.textSecondary
                )

                Text(
                    text = "Nivel de ruido de fondo: ${activeProfile.noiseLevel}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = nexo.textPrimary
                )
                Slider(
                    value = activeProfile.noiseLevel.toFloat(),
                    onValueChange = { onUpdateChannel(null, null, null, it.roundToInt(), null, null, null, null, null) },
                    valueRange = 0f..100f,
                    enabled = activeProfile.noiseType != NoiseType.NONE,
                    colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent)
                )

                Text(
                    text = "Atenuación simulada: ${activeProfile.audioAttenuationDb} dB",
                    style = MaterialTheme.typography.labelLarge,
                    color = nexo.textPrimary
                )
                Slider(
                    value = activeProfile.audioAttenuationDb.toFloat(),
                    onValueChange = { onUpdateChannel(it.roundToInt(), null, null, null, null, null, null, null, null) },
                    valueRange = -40f..0f,
                    colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Priorizar voz cercana", style = MaterialTheme.typography.bodyMedium, color = nexo.textPrimary)
                        Text("Mantiene claridad del habla mientras atenúa el entorno", style = MaterialTheme.typography.bodySmall, color = nexo.textSecondary)
                    }
                    Switch(
                        checked = activeProfile.voiceFocus,
                        onCheckedChange = { onUpdateChannel(null, it, null, null, null, null, null, null, null) }
                    )
                }
            }
        }

        // 2. LUZ & FILTRO VISUAL
        Surface(
            color = nexo.surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, nexo.borderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = accent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Luz y filtro visual", style = MaterialTheme.typography.titleMedium, color = nexo.textPrimary)
                    }
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(kelvinToColor(activeProfile.lightKelvin))
                            .border(1.dp, nexo.borderSubtle, CircleShape)
                    )
                }

                Text(
                    text = "Temperatura de color (Beacon): ${activeProfile.lightKelvin}K",
                    style = MaterialTheme.typography.labelLarge,
                    color = nexo.textPrimary
                )
                Slider(
                    value = activeProfile.lightKelvin.toFloat(),
                    onValueChange = { onUpdateChannel(null, null, null, null, (it / 100f).roundToInt() * 100, null, null, null, null) },
                    valueRange = 2000f..6500f,
                    colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent)
                )

                Text(
                    text = "Brillo ambiental: ${activeProfile.lightBrightness}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = nexo.textPrimary
                )
                Slider(
                    value = activeProfile.lightBrightness.toFloat(),
                    onValueChange = { onUpdateChannel(null, null, null, null, null, it.roundToInt(), null, null, null) },
                    valueRange = 0f..100f,
                    colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent)
                )

                Text(
                    text = "Opacidad filtro Lens: ${activeProfile.lensTintPercent}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = nexo.textPrimary
                )
                Slider(
                    value = activeProfile.lensTintPercent.toFloat(),
                    onValueChange = { onUpdateChannel(null, null, null, null, null, null, it.roundToInt(), null, null) },
                    valueRange = 0f..85f,
                    colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent)
                )

                Text("Pantalla de color y paletas", style = MaterialTheme.typography.labelLarge, color = nexo.textSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VisualPalette.entries.forEach { palette ->
                        FilterChip(
                            selected = selectedPalette == palette,
                            onClick = { onSelectPalette(palette) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(Color(palette.glowColorHex))
                                )
                            },
                            label = { Text(palette.label) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenFullScreenColor,
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_color_screen_button")
                    ) {
                        Icon(Icons.Outlined.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pantalla calma")
                    }
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (calmingImageUri == null) "Foto calma" else "Cambiar foto")
                    }
                }
            }
        }

        // 3. TACTO & HÁPTICA (NEXO CORE)
        Surface(
            color = nexo.surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, nexo.borderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Vibration, contentDescription = null, tint = accent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Tacto y vibración (Core)", style = MaterialTheme.typography.titleMedium, color = nexo.textPrimary)
                    }
                    OutlinedButton(
                        onClick = onTestHaptic,
                        modifier = Modifier.testTag("test_haptic_button")
                    ) {
                        Text("Probar pulso")
                    }
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HapticPattern.entries.forEach { pattern ->
                        FilterChip(
                            selected = activeProfile.hapticPattern == pattern,
                            onClick = { onUpdateChannel(null, null, null, null, null, null, null, null, pattern) },
                            label = { Text(pattern.label) }
                        )
                    }
                }

                Text(
                    text = "Intensidad táctil: ${activeProfile.hapticIntensity}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = nexo.textPrimary
                )
                Slider(
                    value = activeProfile.hapticIntensity.toFloat(),
                    onValueChange = { onUpdateChannel(null, null, null, null, null, null, null, it.roundToInt(), null) },
                    valueRange = 0f..100f,
                    enabled = activeProfile.hapticPattern != HapticPattern.OFF,
                    colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}
