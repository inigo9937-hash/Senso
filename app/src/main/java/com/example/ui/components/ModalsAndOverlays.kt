package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.model.BreathingPattern
import com.example.model.HapticPattern
import com.example.model.NoiseType
import com.example.model.VisualPalette
import com.example.ui.theme.AccentActivacion
import com.example.ui.theme.AccentDescompresion
import com.example.ui.theme.AccentEnfoque
import com.example.ui.theme.AccentLavanda
import com.example.ui.theme.AccentTierra
import com.example.ui.theme.AccentTransito
import com.example.ui.theme.LocalNexoColors
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BreathingExerciseDialog(
    isRunning: Boolean,
    pattern: BreathingPattern,
    phaseLabel: String,
    secondsLeft: Int,
    scaleTarget: Float,
    cyclesCompleted: Int,
    reducedMotion: Boolean,
    onSelectPattern: (BreathingPattern) -> Unit,
    onToggleRunning: () -> Unit,
    onDismiss: () -> Unit
) {
    val nexo = LocalNexoColors.current
    val animatedScale by animateFloatAsState(
        targetValue = if (reducedMotion) 1f else scaleTarget,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "breathingOrb"
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = nexo.surface,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, nexo.borderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Respiración guiada",
                        style = MaterialTheme.typography.titleLarge,
                        color = nexo.textPrimary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Cerrar ejercicio",
                            tint = nexo.textSecondary
                        )
                    }
                }
                Text(
                    text = "Opcional y sin presión. Tú decides cuándo empezar o parar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = nexo.textSecondary,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BreathingPattern.entries.forEach { item ->
                        FilterChip(
                            selected = item == pattern,
                            onClick = { onSelectPattern(item) },
                            label = { Text(item.label, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))
                Box(
                    modifier = Modifier.size(164.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(144.dp)
                            .scale(animatedScale)
                            .clip(CircleShape)
                            .background(AccentDescompresion.copy(alpha = 0.25f))
                    )
                    Box(
                        modifier = Modifier
                            .size(108.dp)
                            .scale(animatedScale)
                            .clip(CircleShape)
                            .background(AccentDescompresion),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isRunning && secondsLeft > 0) "${secondsLeft}s" else "•",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = phaseLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = nexo.textPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Ciclos completados: $cyclesCompleted",
                    style = MaterialTheme.typography.bodySmall,
                    color = nexo.textSecondary
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onToggleRunning,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentDescompresion),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("breathing_toggle_button")
                ) {
                    Text(if (isRunning) "Detener" else "Comenzar ahora")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateProfileDialog(
    onCreate: (name: String, accentHex: Long, noiseType: NoiseType, lensTint: Int, hapticPattern: HapticPattern) -> Unit,
    onDismiss: () -> Unit
) {
    val nexo = LocalNexoColors.current
    var name by remember { mutableStateOf("") }
    var selectedHex by remember { mutableLongStateOf(0xFF5C8D76) }
    var noiseType by remember { mutableStateOf(NoiseType.PINK) }
    var lensTint by remember { mutableIntStateOf(35) }
    var hapticPattern by remember { mutableStateOf(HapticPattern.SOFT) }

    val colorOptions = listOf(
        0xFF5C8D76L to AccentEnfoque,
        0xFFD49A42L to AccentTransito,
        0xFFC86D51L to AccentActivacion,
        0xFF4E7FA6L to AccentDescompresion,
        0xFF7E6B9EL to AccentLavanda,
        0xFF8D6E5CL to AccentTierra
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = nexo.surface,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, nexo.borderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Crear ajuste propio",
                    style = MaterialTheme.typography.titleLarge,
                    color = nexo.textPrimary
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre (ej. Metro, Lectura, Siesta)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_profile_name_input")
                )

                Text("Color identificador", style = MaterialTheme.typography.labelLarge, color = nexo.textSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    colorOptions.forEach { (hex, color) ->
                        val selected = selectedHex == hex
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(color)
                                .then(
                                    if (selected) Modifier.border(3.dp, nexo.textPrimary, CircleShape)
                                    else Modifier
                                )
                                .clickable { selectedHex = hex }
                        )
                    }
                }

                Text("Audio ambiental inicial", style = MaterialTheme.typography.labelLarge, color = nexo.textSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NoiseType.entries.forEach { type ->
                        FilterChip(
                            selected = noiseType == type,
                            onClick = { noiseType = type },
                            label = { Text(type.label) }
                        )
                    }
                }

                Text("Filtro visual Lens: $lensTint%", style = MaterialTheme.typography.labelLarge, color = nexo.textSecondary)
                Slider(
                    value = lensTint.toFloat(),
                    onValueChange = { lensTint = it.roundToInt() },
                    valueRange = 0f..85f
                )

                Text("Pulso táctil Core", style = MaterialTheme.typography.labelLarge, color = nexo.textSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HapticPattern.entries.forEach { pattern ->
                        FilterChip(
                            selected = hapticPattern == pattern,
                            onClick = { hapticPattern = pattern },
                            label = { Text(pattern.label) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancelar")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onCreate(name, selectedHex, noiseType, lensTint, hapticPattern) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(selectedHex)),
                        modifier = Modifier.testTag("confirm_create_profile_button")
                    ) {
                        Text("Guardar ajuste")
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingDialog(
    onDismiss: () -> Unit
) {
    val nexo = LocalNexoColors.current
    var step by remember { mutableIntStateOf(0) }

    val pages = listOf(
        Triple(
            "Bienvenido a NEXO Sensorial",
            "Un espacio tranquilo para organizar sonido, luz, tacto y comunicación según cada momento del día.",
            "Sin sensores invasivos: tú eliges qué activar y cuándo."
        ),
        Triple(
            "Plantillas y botón de pausa",
            "Empieza desde una plantilla como Concentración o Menos estímulo, o crea las tuyas. Mantén 1 segundo el botón de pausa cuando necesites calma rápida.",
            "Funciona 100% en local y puedes exportar tu perfil en JSON."
        ),
        Triple(
            "Canales, rutinas, mapas y voz",
            "Ajusta ruido ambiental real, prueba pulsos táctiles, anota la carga de tus lugares frecuentes y muestra tarjetas de comunicación sin hablar.",
            "Todo es editable y opcional."
        )
    )

    val (title, body, footnote) = pages[step]

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = nexo.surface,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, nexo.borderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Paso ${step + 1} de ${pages.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = AccentEnfoque
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = nexo.textPrimary
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = nexo.textSecondary
                )
                Surface(
                    color = nexo.surfaceElevated,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = footnote,
                        style = MaterialTheme.typography.bodySmall,
                        color = nexo.textPrimary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Saltar")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (step > 0) {
                            OutlinedButton(onClick = { step-- }) {
                                Text("Atrás")
                            }
                        }
                        Button(
                            onClick = {
                                if (step < pages.lastIndex) step++ else onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentEnfoque)
                        ) {
                            Text(if (step < pages.lastIndex) "Siguiente" else "Empezar")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FullScreenColorOverlay(
    palette: VisualPalette,
    calmingImageUri: String?,
    lensTintPercent: Int,
    onClose: () -> Unit
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val bg = Color(palette.bgColorHex)
        val glow = Color(palette.glowColorHex)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bg)
                .clickable(onClick = onClose)
        ) {
            if (calmingImageUri != null) {
                AsyncImage(
                    model = calmingImageUri,
                    contentDescription = "Imagen de calma seleccionada",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(bg.copy(alpha = (lensTintPercent / 100f).coerceIn(0.25f, 0.85f)))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(260.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(glow.copy(alpha = 0.22f))
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .safeDrawingPadding()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = palette.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Toca la pantalla o pulsa Cerrar para volver",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.78f)
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onClose,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) {
                    Text("Cerrar pantalla de calma")
                }
            }
        }
    }
}

@Composable
fun FullScreenMessageOverlay(
    text: String,
    onSpeak: (String) -> Unit,
    onClose: () -> Unit
) {
    val nexo = LocalNexoColors.current
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(nexo.background)
                .safeDrawingPadding()
                .padding(24.dp)
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Cerrar pantalla completa",
                    tint = nexo.textPrimary
                )
            }

            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.displaySmall,
                    color = nexo.textPrimary,
                    textAlign = TextAlign.Center
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { onSpeak(text) },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentEnfoque)
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.VolumeUp, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Leer en voz alta")
                    }
                    OutlinedButton(onClick = onClose) {
                        Text("Volver")
                    }
                }
            }
        }
    }
}
