package com.example.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.RoutineItem
import com.example.model.SensoryProfile
import com.example.ui.theme.AccentDescompresion
import com.example.ui.theme.AccentEnfoque
import com.example.ui.theme.LocalNexoColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RutinasScreen(
    profiles: List<SensoryProfile>,
    activeProfile: SensoryProfile,
    routines: List<RoutineItem>,
    isStepCounterActive: Boolean,
    stepCount: Int,
    isAccelerometerAvailable: Boolean,
    selectedMusicName: String?,
    isMusicPlaying: Boolean,
    onOpenBreathing: () -> Unit,
    onToggleStepCounter: () -> Unit,
    onAddManualStep: () -> Unit,
    onResetSteps: () -> Unit,
    onPickMusic: (Uri, String) -> Unit,
    onToggleMusic: () -> Unit,
    onToggleRoutineStep: (routineId: String, stepId: String) -> Unit,
    onApplyProfile: (String) -> Unit,
    onAddRoutine: (title: String, schedule: String, profileId: String, steps: List<String>) -> Unit,
    onDeleteRoutine: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val nexo = LocalNexoColors.current
    val context = LocalContext.current
    var showAddRoutineDialog by remember { mutableStateOf(false) }
    var selectedMicroMovement by remember { mutableStateOf("Soltar hombros despacio (30s)") }

    val microMovements = listOf(
        "Soltar hombros despacio (30s)",
        "Balanceo suave de lado a lado",
        "Presión firme en palmas (10s)",
        "Caminar lento contando 10 pasos"
    )

    val musicPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            if (uri != null) {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
                var displayName = "Pista personal"
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIdx >= 0 && cursor.moveToFirst()) {
                        displayName = cursor.getString(nameIdx) ?: displayName
                    }
                }
                onPickMusic(uri, displayName)
            }
        }
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Rutinas y movimiento", style = MaterialTheme.typography.headlineSmall, color = nexo.textPrimary)
                Text("Apoyos opcionales a tu propio ritmo", style = MaterialTheme.typography.bodySmall, color = nexo.textSecondary)
            }
            Button(
                onClick = { showAddRoutineDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = activeProfile.accentColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("add_routine_button")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Nueva")
            }
        }

        // 1. Respiración guiada & Micromovimiento / Contador de pasos
        Surface(
            color = nexo.surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, nexo.borderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Outlined.DirectionsWalk, contentDescription = null, tint = activeProfile.accentColor)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Movimiento y pasos", style = MaterialTheme.typography.titleMedium, color = nexo.textPrimary)
                    }
                    Surface(
                        color = nexo.surfaceElevated,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "$stepCount pasos",
                            style = MaterialTheme.typography.titleSmall,
                            color = nexo.textPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Text(
                    text = if (isAccelerometerAvailable) {
                        "Filtro adaptativo con acelerómetro. Solo cuenta cuando activas el seguimiento."
                    } else {
                        "Acelerómetro no detectado en este dispositivo; puedes registrar pasos manualmente."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = nexo.textSecondary
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onToggleStepCounter,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isStepCounterActive) AccentDescompresion else activeProfile.accentColor
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("toggle_step_counter_button")
                    ) {
                        Icon(
                            imageVector = if (isStepCounterActive) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isStepCounterActive) "Pausar" else "Medir")
                    }
                    OutlinedButton(onClick = onAddManualStep) {
                        Text("+1 paso")
                    }
                    IconButton(onClick = onResetSteps) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Reiniciar pasos", tint = nexo.textSecondary)
                    }
                }

                Text("Ideas de micromovimiento", style = MaterialTheme.typography.labelLarge, color = nexo.textSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    microMovements.forEach { idea ->
                        FilterChip(
                            selected = selectedMicroMovement == idea,
                            onClick = { selectedMicroMovement = idea },
                            label = { Text(idea, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }

                OutlinedButton(
                    onClick = onOpenBreathing,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.Air, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Abrir ejercicio de respiración guiada")
                }
            }
        }

        // 2. Música personal
        Surface(
            color = nexo.surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, nexo.borderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LibraryMusic, contentDescription = null, tint = activeProfile.accentColor)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Música o pista personal", style = MaterialTheme.typography.titleMedium, color = nexo.textPrimary)
                }
                Text(
                    text = selectedMusicName ?: "Elige un audio de tu dispositivo para reproducirlo en bucle suave.",
                    style = MaterialTheme.typography.bodySmall,
                    color = nexo.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { musicPickerLauncher.launch(arrayOf("audio/*")) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (selectedMusicName == null) "Elegir audio" else "Cambiar audio")
                    }
                    if (selectedMusicName != null) {
                        Button(
                            onClick = onToggleMusic,
                            colors = ButtonDefaults.buttonColors(containerColor = activeProfile.accentColor),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (isMusicPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isMusicPlaying) "Pausar" else "Reproducir")
                        }
                    }
                }
            }
        }

        // 3. Listado de rutinas
        if (routines.isEmpty()) {
            Surface(
                color = nexo.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, nexo.borderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No tienes rutinas guardadas todavía. Pulsa «Nueva» para crear una secuencia sencilla.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = nexo.textSecondary,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            routines.forEach { routine ->
                val linkedProfile = profiles.find { it.id == routine.linkedProfileId }
                Surface(
                    color = nexo.surface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, nexo.borderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(routine.title, style = MaterialTheme.typography.titleMedium, color = nexo.textPrimary)
                                Text(routine.schedule, style = MaterialTheme.typography.bodySmall, color = nexo.textSecondary)
                            }
                            IconButton(onClick = { onDeleteRoutine(routine.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Eliminar rutina", tint = nexo.textMuted)
                            }
                        }

                        routine.steps.forEach { step ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleRoutineStep(routine.id, step.id) }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = step.done,
                                    onCheckedChange = { onToggleRoutineStep(routine.id, step.id) }
                                )
                                Text(
                                    text = step.text,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        textDecoration = if (step.done) TextDecoration.LineThrough else TextDecoration.None
                                    ),
                                    color = if (step.done) nexo.textMuted else nexo.textPrimary
                                )
                            }
                        }

                        if (linkedProfile != null) {
                            OutlinedButton(
                                onClick = { onApplyProfile(linkedProfile.id) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Aplicar ajuste: ${linkedProfile.name}")
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }

    if (showAddRoutineDialog) {
        AddRoutineDialog(
            profiles = profiles,
            onConfirm = { title, schedule, profileId, steps ->
                onAddRoutine(title, schedule, profileId, steps)
                showAddRoutineDialog = false
            },
            onDismiss = { showAddRoutineDialog = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddRoutineDialog(
    profiles: List<SensoryProfile>,
    onConfirm: (title: String, schedule: String, profileId: String, steps: List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val nexo = LocalNexoColors.current
    var title by remember { mutableStateOf("") }
    var schedule by remember { mutableStateOf("") }
    var stepsRaw by remember { mutableStateOf("") }
    var selectedProfileId by remember { mutableStateOf(profiles.first().id) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = nexo.surface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, nexo.borderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Nueva rutina", style = MaterialTheme.typography.titleLarge, color = nexo.textPrimary)
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título (ej. Regreso a casa)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = schedule,
                    onValueChange = { schedule = it },
                    label = { Text("Momento (ej. Tarde · 10 min)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = stepsRaw,
                    onValueChange = { stepsRaw = it },
                    label = { Text("Pasos (uno por línea)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Ajuste sensorial vinculado", style = MaterialTheme.typography.labelLarge, color = nexo.textSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    profiles.forEach { p ->
                        FilterChip(
                            selected = selectedProfileId == p.id,
                            onClick = { selectedProfileId = p.id },
                            label = { Text(p.name) }
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val steps = stepsRaw.lines().map { it.trim() }.filter { it.isNotEmpty() }
                            onConfirm(title, schedule, selectedProfileId, steps)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentEnfoque)
                    ) {
                        Text("Guardar")
                    }
                }
            }
        }
    }
}
