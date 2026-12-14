package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HapticPattern
import com.example.model.SensoryProfile
import com.example.ui.theme.LocalNexoColors
import com.example.ui.theme.StatusOnline

@Composable
fun HardwareSimulatorHeader(
    activeProfile: SensoryProfile,
    showSimulator: Boolean,
    reducedMotion: Boolean,
    isAudioPlaying: Boolean,
    toastMessage: String?,
    onToggleSimulator: () -> Unit,
    onStopAllAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nexo = LocalNexoColors.current
    val accent = activeProfile.accentColor

    Column(modifier = modifier.fillMaxWidth()) {
        // Top minimal status bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "NEXO Sensorial",
                style = MaterialTheme.typography.labelLarge,
                color = nexo.textSecondary
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isAudioPlaying) {
                    Surface(
                        color = accent.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onStopAllAudio)
                            .testTag("quick_mute_audio_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.VolumeOff,
                                contentDescription = "Silenciar audio",
                                tint = nexo.textPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Silenciar",
                                style = MaterialTheme.typography.labelSmall,
                                color = nexo.textPrimary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(StatusOnline)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isAudioPlaying) "Audio activo" else "Modo local",
                    style = MaterialTheme.typography.bodySmall,
                    color = nexo.textSecondary
                )
            }
        }

        // Hardware Simulator Card
        Surface(
            color = nexo.surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, nexo.borderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(accent)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Core · Beacon · Lens",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = nexo.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    FilledTonalButton(
                        onClick = onToggleSimulator,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = nexo.surfaceElevated,
                            contentColor = nexo.textPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("toggle_simulator_button")
                    ) {
                        Text(
                            text = if (showSimulator) "Ocultar" else "Simulador",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                AnimatedVisibility(visible = showSimulator) {
                    Column {
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = nexo.borderSubtle)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // 1. NEXO Core
                            SimModuleBox(
                                modifier = Modifier.weight(1f),
                                title = "NEXO Core",
                                subtitle = activeProfile.hapticPattern.simLabel
                            ) {
                                CorePulseVisual(
                                    accent = accent,
                                    pattern = activeProfile.hapticPattern,
                                    reducedMotion = reducedMotion
                                )
                            }

                            // 2. Beacon LED
                            val kelvinColor = kelvinToColor(activeProfile.lightKelvin)
                            SimModuleBox(
                                modifier = Modifier.weight(1f),
                                title = "Beacon LED",
                                subtitle = "${activeProfile.lightKelvin}K · ${activeProfile.lightBrightness}%"
                            ) {
                                Box(
                                    modifier = Modifier.size(36.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .shadow(
                                                elevation = (activeProfile.lightBrightness / 8).dp,
                                                shape = CircleShape,
                                                ambientColor = kelvinColor,
                                                spotColor = kelvinColor
                                            )
                                            .clip(CircleShape)
                                            .background(
                                                kelvinColor.copy(
                                                    alpha = (0.35f + activeProfile.lightBrightness / 150f).coerceIn(0.3f, 1f)
                                                )
                                            )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Lightbulb,
                                            contentDescription = "Luz Beacon LED",
                                            tint = Color(0xFF1A1C20),
                                            modifier = Modifier
                                                .size(16.dp)
                                                .align(Alignment.Center)
                                        )
                                    }
                                }
                            }

                            // 3. Lens / Audio
                            val audioText = buildString {
                                append("${activeProfile.audioAttenuationDb} dB")
                                if (activeProfile.voiceFocus) append(" · Voz")
                            }
                            SimModuleBox(
                                modifier = Modifier.weight(1f),
                                title = "Lens / Audio",
                                subtitle = audioText
                            ) {
                                Box(
                                    modifier = Modifier.size(36.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(34.dp)
                                            .height(22.dp)
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(
                                                accent.copy(
                                                    alpha = (activeProfile.lensTintPercent / 100f).coerceIn(0.15f, 0.85f)
                                                )
                                            )
                                            .border(1.dp, nexo.textSecondary, RoundedCornerShape(7.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Outlined.GraphicEq,
                                                contentDescription = null,
                                                tint = nexo.textPrimary,
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Text(
                                                text = "${activeProfile.lensTintPercent}%",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = nexo.textPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Toast Banner
        AnimatedVisibility(
            visible = toastMessage != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Surface(
                color = nexo.surfaceElevated,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = toastMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = nexo.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Guardado",
                        style = MaterialTheme.typography.labelSmall,
                        color = nexo.textMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun SimModuleBox(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    iconContent: @Composable () -> Unit
) {
    val nexo = LocalNexoColors.current
    Surface(
        color = nexo.surfaceElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, nexo.borderSubtle),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            iconContent()
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = nexo.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Normal),
                color = nexo.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CorePulseVisual(
    accent: Color,
    pattern: HapticPattern,
    reducedMotion: Boolean
) {
    val nexo = LocalNexoColors.current
    val scale = if (reducedMotion || pattern == HapticPattern.OFF) {
        1f
    } else {
        val duration = when (pattern) {
            HapticPattern.DYNAMIC -> 900
            HapticPattern.HEARTBEAT -> 1300
            HapticPattern.BREATHE -> 3200
            HapticPattern.SOFT -> 2200
            HapticPattern.OFF -> 2200
        }
        val infinite = rememberInfiniteTransition(label = "corePulse")
        val animatedScale by infinite.animateFloat(
            initialValue = 0.88f,
            targetValue = 1.15f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = duration, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "coreScale"
        )
        animatedScale
    }

    Box(
        modifier = Modifier.size(36.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(accent.copy(alpha = if (pattern == HapticPattern.OFF) 0.1f else 0.30f))
        )
        Icon(
            imageVector = Icons.Outlined.Vibration,
            contentDescription = "Pulso táctil Core",
            tint = nexo.textPrimary,
            modifier = Modifier.size(18.dp)
        )
    }
}

fun kelvinToColor(kelvin: Int): Color {
    return when {
        kelvin <= 2400 -> Color(0xFFFFC178)
        kelvin <= 3000 -> Color(0xFFF5DEB3)
        kelvin <= 4000 -> Color(0xFFFFF0D4)
        kelvin <= 5200 -> Color(0xFFF7FAFC)
        else -> Color(0xFFDCEEFF)
    }
}
