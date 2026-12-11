package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.SensoryLoadLevel
import com.example.model.SensoryMapPlace
import com.example.model.SensoryProfile
import com.example.ui.theme.AccentEnfoque
import com.example.ui.theme.LocalNexoColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MapasScreen(
    profiles: List<SensoryProfile>,
    activeProfile: SensoryProfile,
    places: List<SensoryMapPlace>,
    onApplyProfile: (String) -> Unit,
    onAddPlace: (
        name: String,
        category: String,
        loadLevel: SensoryLoadLevel,
        lightNote: String,
        soundNote: String,
        linkedProfileId: String
    ) -> Unit,
    onDeletePlace: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val nexo = LocalNexoColors.current
    var filterLevel by remember { mutableStateOf<SensoryLoadLevel?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val visiblePlaces = if (filterLevel == null) places else places.filter { it.loadLevel == filterLevel }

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
                Text("Mapas sensoriales", style = MaterialTheme.typography.headlineSmall, color = nexo.textPrimary)
                Text("Anota luz, ruido y el ajuste que mejor te va en cada lugar", style = MaterialTheme.typography.bodySmall, color = nexo.textSecondary)
            }
            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = activeProfile.accentColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("add_map_place_button")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Zona")
            }
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(
                selected = filterLevel == null,
                onClick = { filterLevel = null },
                label = { Text("Todos") }
            )
            SensoryLoadLevel.entries.forEach { level ->
                FilterChip(
                    selected = filterLevel == level,
                    onClick = { filterLevel = if (filterLevel == level) null else level },
                    label = { Text(level.label) }
                )
            }
        }

        if (visiblePlaces.isEmpty()) {
            Surface(
                color = nexo.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, nexo.borderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No hay zonas guardadas en este filtro. Añade tus espacios frecuentes para tener a mano qué ajuste te ayuda ahí.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = nexo.textSecondary,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            visiblePlaces.forEach { place ->
                val linked = profiles.find { it.id == place.linkedProfileId }
                val loadColor = Color(place.loadLevel.colorHex)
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.Place, contentDescription = null, tint = loadColor)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(place.name, style = MaterialTheme.typography.titleMedium, color = nexo.textPrimary)
                                    Text(place.category, style = MaterialTheme.typography.bodySmall, color = nexo.textSecondary)
                                }
                            }
                            Surface(
                                color = loadColor.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = place.loadLevel.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = loadColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            IconButton(onClick = { onDeletePlace(place.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Eliminar zona", tint = nexo.textMuted)
                            }
                        }

                        if (place.lightNote.isNotBlank()) {
                            Text("Luz: ${place.lightNote}", style = MaterialTheme.typography.bodySmall, color = nexo.textSecondary)
                        }
                        if (place.soundNote.isNotBlank()) {
                            Text("Sonido: ${place.soundNote}", style = MaterialTheme.typography.bodySmall, color = nexo.textSecondary)
                        }

                        if (linked != null) {
                            OutlinedButton(
                                onClick = { onApplyProfile(linked.id) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Aplicar ajuste: ${linked.name}")
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }

    if (showAddDialog) {
        AddPlaceDialog(
            profiles = profiles,
            onConfirm = { name, category, load, light, sound, profileId ->
                onAddPlace(name, category, load, light, sound, profileId)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddPlaceDialog(
    profiles: List<SensoryProfile>,
    onConfirm: (String, String, SensoryLoadLevel, String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val nexo = LocalNexoColors.current
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Entorno") }
    var loadLevel by remember { mutableStateOf(SensoryLoadLevel.MEDIUM) }
    var lightNote by remember { mutableStateOf("") }
    var soundNote by remember { mutableStateOf("") }
    var linkedProfileId by remember { mutableStateOf(profiles.first().id) }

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
                Text("Guardar zona sensorial", style = MaterialTheme.typography.titleLarge, color = nexo.textPrimary)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre (ej. Supermercado, Aula 3)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Categoría (ej. Trayecto, Trabajo, Ocio)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Nivel de carga habitual", style = MaterialTheme.typography.labelLarge, color = nexo.textSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SensoryLoadLevel.entries.forEach { lvl ->
                        FilterChip(
                            selected = loadLevel == lvl,
                            onClick = { loadLevel = lvl },
                            label = { Text(lvl.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = lightNote,
                    onValueChange = { lightNote = it },
                    label = { Text("Notas de iluminación") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = soundNote,
                    onValueChange = { soundNote = it },
                    label = { Text("Notas de sonido") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Ajuste recomendado", style = MaterialTheme.typography.labelLarge, color = nexo.textSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    profiles.forEach { p ->
                        FilterChip(
                            selected = linkedProfileId == p.id,
                            onClick = { linkedProfileId = p.id },
                            label = { Text(p.name) }
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm(name, category, loadLevel, lightNote, soundNote, linkedProfileId) },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentEnfoque)
                    ) {
                        Text("Guardar zona")
                    }
                }
            }
        }
    }
}
