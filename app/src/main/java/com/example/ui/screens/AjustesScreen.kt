package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.SensoryAutoprofile
import com.example.model.SensoryProfile
import com.example.ui.theme.LocalNexoColors
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AjustesScreen(
    activeProfile: SensoryProfile,
    isDarkTheme: Boolean,
    reducedMotion: Boolean,
    hasCompletedOnboarding: Boolean,
    autoprofile: SensoryAutoprofile,
    onToggleDarkTheme: (Boolean) -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit,
    onSaveAutoprofile: (SensoryAutoprofile, goToControl: Boolean) -> Unit,
    onSkipInitialSetup: () -> Unit,
    onOpenOnboarding: () -> Unit,
    onExportJsonRequested: () -> String,
    onImportJsonContent: (String) -> Unit,
    onResetDefaults: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val nexo = LocalNexoColors.current
    val context = LocalContext.current
    val accent = activeProfile.accentColor
    var showResetConfirmDialog by remember { mutableStateOf(false) }

    var displayName by remember(autoprofile) { mutableStateOf(autoprofile.displayName) }
    var schoolOrGroup by remember(autoprofile) { mutableStateOf(autoprofile.schoolOrGroup) }
    var referenceContact by remember(autoprofile) { mutableStateOf(autoprofile.referenceContact) }
    var preferredComm by remember(autoprofile) { mutableStateOf(autoprofile.preferredCommunication) }

    var auditory by remember(autoprofile) { mutableIntStateOf(autoprofile.auditorySensitivity) }
    var visual by remember(autoprofile) { mutableIntStateOf(autoprofile.visualSensitivity) }
    var tactile by remember(autoprofile) { mutableIntStateOf(autoprofile.tactileSensitivity) }
    var movement by remember(autoprofile) { mutableIntStateOf(autoprofile.movementPreference) }
    var notes by remember(autoprofile) { mutableStateOf(autoprofile.preferredNotes) }

    val commOptions = listOf("Mixto", "Voz y texto", "Pictogramas", "Signos LSE")

    fun buildCurrentProfile(): SensoryAutoprofile = SensoryAutoprofile(
        displayName = displayName.trim(),
        schoolOrGroup = schoolOrGroup.trim(),
        referenceContact = referenceContact.trim(),
        preferredCommunication = preferredComm,
        auditorySensitivity = auditory,
        visualSensitivity = visual,
        tactileSensitivity = tactile,
        movementPreference = movement,
        preferredNotes = notes.trim()
    )

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
        onResult = { uri: Uri? ->
            if (uri != null) {
                runCatching {
                    val json = onExportJsonRequested()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                    onShowToast("Configuración exportada en JSON")
                }.onFailure {
                    onShowToast("No se pudo guardar el archivo")
                }
            }
        }
    )

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri: Uri? ->
            if (uri != null) {
                runCatching {
                    val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    if (!text.isNullOrBlank()) {
                        onImportJsonContent(text)
                    }
                }.onFailure {
                    onShowToast("No se pudo leer el archivo JSON")
                }
            }
        }
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text("Ajustes y registro personal", style = MaterialTheme.typography.headlineSmall, color = nexo.textPrimary)
            Text("Registra tus datos, tu perfil sensorial y tus preferencias visuales", style = MaterialTheme.typography.bodySmall, color = nexo.textSecondary)
        }

        // Initial onboarding banner when user hasn't registered yet
        if (!hasCompletedOnboarding) {
            Surface(
                color = accent.copy(alpha = 0.14f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, accent.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("initial_registration_banner")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Primer paso: registra tus datos",
                        style = MaterialTheme.typography.titleMedium,
                        color = nexo.textPrimary
                    )
                    Text(
                        text = "Todo es opcional y se guarda solo en este dispositivo. Cuando termines, pulsa «Guardar y empezar» para pasar a Control.",
                        style = MaterialTheme.typography.bodySmall,
                        color = nexo.textSecondary
                    )
                    OutlinedButton(
                        onClick = onSkipInitialSetup,
                        modifier = Modifier.testTag("skip_initial_setup_button")
                    ) {
                        Text("Omitir e ir a Control")
                    }
                }
            }
        }

        // Mis datos personales y de apoyo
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
                    Icon(Icons.Outlined.PersonOutline, contentDescription = null, tint = accent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Mis datos personales y de apoyo", style = MaterialTheme.typography.titleMedium, color = nexo.textPrimary)
                }

                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Nombre o apodo") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("user_display_name_input")
                )

                OutlinedTextField(
                    value = schoolOrGroup,
                    onValueChange = { schoolOrGroup = it },
                    label = { Text("Centro, aula o grupo (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = referenceContact,
                    onValueChange = { referenceContact = it },
                    label = { Text("Docente o persona de referencia (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Comunicación preferida", style = MaterialTheme.typography.labelLarge, color = nexo.textSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    commOptions.forEach { opt ->
                        FilterChip(
                            selected = preferredComm == opt,
                            onClick = { preferredComm = opt },
                            label = { Text(opt) }
                        )
                    }
                }
            }
        }

        // Autoperfil sensorial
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
                Text("Mi autoperfil sensorial", style = MaterialTheme.typography.titleMedium, color = nexo.textPrimary)
                Text("Referencia personal para recordar tus preferencias (1 = baja, 5 = alta).", style = MaterialTheme.typography.bodySmall, color = nexo.textSecondary)

                SensitivitySliderRow("Sensibilidad auditiva", auditory, accent) { auditory = it }
                SensitivitySliderRow("Sensibilidad visual / luz", visual, accent) { visual = it }
                SensitivitySliderRow("Sensibilidad táctil", tactile, accent) { tactile = it }
                SensitivitySliderRow("Necesidad de movimiento", movement, accent) { movement = it }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas personales (qué te ayuda o incomoda)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        onSaveAutoprofile(buildCurrentProfile(), !hasCompletedOnboarding)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_autoprofile_button")
                ) {
                    Text(if (!hasCompletedOnboarding) "Guardar datos y empezar" else "Guardar datos y autoperfil")
                }
            }
        }

        // Apariencia & Accesibilidad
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
                Text("Apariencia y confort", style = MaterialTheme.typography.titleMedium, color = nexo.textPrimary)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Modo oscuro de bajo estímulo", style = MaterialTheme.typography.bodyMedium, color = nexo.textPrimary)
                        Text("Desactiva para usar el tema claro cálido", style = MaterialTheme.typography.bodySmall, color = nexo.textSecondary)
                    }
                    Switch(
                        checked = isDarkTheme,
                        onCheckedChange = onToggleDarkTheme,
                        modifier = Modifier.testTag("dark_theme_switch")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Movimiento reducido", style = MaterialTheme.typography.bodyMedium, color = nexo.textPrimary)
                        Text("Detiene animaciones de pulso y transiciones", style = MaterialTheme.typography.bodySmall, color = nexo.textSecondary)
                    }
                    Switch(
                        checked = reducedMotion,
                        onCheckedChange = onToggleReducedMotion,
                        modifier = Modifier.testTag("reduced_motion_switch")
                    )
                }

                OutlinedButton(
                    onClick = onOpenOnboarding,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Outlined.HelpOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ver guía de bienvenida")
                }
            }
        }

        // Exportar / Importar JSON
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
                Text("Respaldo local (JSON)", style = MaterialTheme.typography.titleMedium, color = nexo.textPrimary)
                Text("Exporta o importa tus datos, perfiles, rutinas, mapas y tarjetas.", style = MaterialTheme.typography.bodySmall, color = nexo.textSecondary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { exportLauncher.launch("nexo_sensorial_backup.json") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Exportar")
                    }
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Importar")
                    }
                }
            }
        }

        // Privacidad, aviso y restablecimiento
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
                    Icon(Icons.Outlined.PrivacyTip, contentDescription = null, tint = accent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Privacidad y aviso · v1.0", style = MaterialTheme.typography.titleMedium, color = nexo.textPrimary)
                }
                Text(
                    text = "Todos tus datos, rutinas, mapas y tarjetas se guardan únicamente en este dispositivo. NEXO Sensorial no requiere cuenta ni envía datos a servidores externos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = nexo.textSecondary
                )
                Text(
                    text = "Herramienta de apoyo sensorial y accesibilidad comunicativa. No sustituye evaluación ni orientación médica o terapéutica.",
                    style = MaterialTheme.typography.labelSmall,
                    color = nexo.textMuted
                )
                OutlinedButton(
                    onClick = { showResetConfirmDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reset_defaults_button")
                ) {
                    Icon(Icons.Outlined.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Restablecer valores iniciales")
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = { Text("Restablecer aplicación") },
            text = {
                Text("Se borrarán tus datos personales, ajustes propios, rutinas y zonas guardadas para volver al estado inicial. ¿Quieres continuar?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirmDialog = false
                        onResetDefaults()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC86D51))
                ) {
                    Text("Restablecer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun SensitivitySliderRow(
    label: String,
    value: Int,
    accent: Color,
    onValueChange: (Int) -> Unit
) {
    val nexo = LocalNexoColors.current
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = nexo.textPrimary)
            Text("$value / 5", style = MaterialTheme.typography.labelMedium, color = accent)
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.roundToInt().coerceIn(1, 5)) },
            valueRange = 1f..5f,
            steps = 3,
            colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent)
        )
    }
}
