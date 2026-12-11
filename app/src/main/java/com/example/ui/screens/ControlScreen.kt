package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Hexagon
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.NexoTab
import com.example.model.SensoryProfile
import com.example.model.SupportNeed
import com.example.ui.theme.AccentDescompresion
import com.example.ui.theme.AccentEnfoque
import com.example.ui.theme.LocalNexoColors
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ControlScreen(
    profiles: List<SensoryProfile>,
    activeProfile: SensoryProfile,
    pauseProfile: SensoryProfile,
    userName: String,
    selectedNeed: SupportNeed,
    showSuggestions: Boolean,
    onSelectNeed: (SupportNeed) -> Unit,
    onShowSuggestions: () -> Unit,
    onSelectProfile: (String) -> Unit,
    onDeleteCustomProfile: (String) -> Unit,
    onOpenCreateProfile: () -> Unit,
    onOpenBreathing: () -> Unit,
    onOpenFullScreenColor: () -> Unit,
    onTestHaptic: () -> Unit,
    onSelectPauseProfile: (String) -> Unit,
    onActivatePause: () -> Unit,
    onNavigateTab: (NexoTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val nexo = LocalNexoColors.current
    var needMenuExpanded by remember { mutableStateOf(false) }
    var pauseMenuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header: Ajustes rápidos + active profile badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (userName.isNotBlank()) "Hola, $userName" else "Ajustes rápidos",
                    style = MaterialTheme.typography.headlineSmall,
                    color = nexo.textPrimary
                )
                Text(
                    text = "Elige una plantilla o guarda una combinación propia",
                    style = MaterialTheme.typography.bodySmall,
                    color = nexo.textSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Herramienta de apoyo personal: no sustituye consejo profesional.",
                    style = MaterialTheme.typography.labelSmall,
                    color = nexo.textMuted
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                color = activeProfile.accentColor,
                shape = CircleShape
            ) {
                Text(
                    text = activeProfile.name,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // "¿Qué te vendría bien ahora?" card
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
                Text(
                    text = "¿Qué te vendría bien ahora?",
                    style = MaterialTheme.typography.titleMedium,
                    color = nexo.textPrimary
                )
                Text(
                    text = "Elige según este momento, no según una etiqueta. NEXO no detecta tu estado ni iniciará ejercicios sin que los abras.",
                    style = MaterialTheme.typography.bodySmall,
                    color = nexo.textSecondary
                )
                Text(
                    text = "Ahora me vendría bien…",
                    style = MaterialTheme.typography.labelMedium,
                    color = nexo.textSecondary
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        color = nexo.surfaceElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, nexo.borderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { needMenuExpanded = true }
                            .testTag("support_need_selector")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedNeed.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = nexo.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Outlined.ExpandMore,
                                contentDescription = "Abrir opciones",
                                tint = nexo.textSecondary
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = needMenuExpanded,
                        onDismissRequest = { needMenuExpanded = false }
                    ) {
                        SupportNeed.entries.forEach { need ->
                            DropdownMenuItem(
                                text = { Text(need.label) },
                                onClick = {
                                    onSelectNeed(need)
                                    needMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                if (!showSuggestions) {
                    FilledTonalButton(
                        onClick = onShowSuggestions,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = nexo.surfaceElevated,
                            contentColor = nexo.textPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("show_support_options_button")
                    ) {
                        Text("Ver opciones")
                    }
                    Text(
                        text = "No hay nada activo. Puedes dejarlo así.",
                        style = MaterialTheme.typography.bodySmall,
                        color = nexo.textSecondary
                    )
                } else {
                    SupportSuggestionsContent(
                        need = selectedNeed,
                        onApplyProfile = onSelectProfile,
                        onOpenBreathing = onOpenBreathing,
                        onOpenFullScreenColor = onOpenFullScreenColor,
                        onTestHaptic = onTestHaptic,
                        onNavigateTab = onNavigateTab
                    )
                }
            }
        }

        // 2x2 Grid of Sensory Profiles (+ any custom ones in rows of 2)
        val rows = profiles.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            rows.forEach { rowProfiles ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowProfiles.forEach { profile ->
                        ProfileCardItem(
                            profile = profile,
                            isSelected = profile.id == activeProfile.id,
                            onSelect = { onSelectProfile(profile.id) },
                            onDelete = if (profile.isCustom) {
                                { onDeleteCustomProfile(profile.id) }
                            } else null,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowProfiles.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Create custom profile CTA card
        Surface(
            color = nexo.surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, nexo.borderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Las plantillas son solo puntos de partida. Puedes crear combinaciones para lugares o momentos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = nexo.textSecondary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Button(
                    onClick = onOpenCreateProfile,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentEnfoque),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("create_profile_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Crear", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Contextual action card shown ONLY when user chose a specific support action
        if (selectedNeed == SupportNeed.BREATH) {
            Surface(
                color = nexo.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, AccentDescompresion.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(AccentDescompresion.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(AccentDescompresion),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Air,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Respiración guiada (opcional)",
                                style = MaterialTheme.typography.titleSmall,
                                color = nexo.textPrimary
                            )
                            Text(
                                text = "No se inicia hasta que tú lo elijas.",
                                style = MaterialTheme.typography.bodySmall,
                                color = nexo.textSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    FilledTonalButton(
                        onClick = onOpenBreathing,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = nexo.surfaceElevated,
                            contentColor = nexo.textPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("open_breathing_button")
                    ) {
                        Text("Abrir")
                    }
                }
            }
        }

        // Pause Button section (Hold 1s)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Mi botón de pausa aplica este ajuste:",
                style = MaterialTheme.typography.bodySmall,
                color = nexo.textSecondary
            )

            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    color = nexo.surfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, nexo.borderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { pauseMenuExpanded = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = pauseProfile.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = nexo.textPrimary
                        )
                        Icon(
                            imageVector = Icons.Outlined.ExpandMore,
                            contentDescription = "Elegir ajuste de pausa",
                            tint = nexo.textSecondary
                        )
                    }
                }
                DropdownMenu(
                    expanded = pauseMenuExpanded,
                    onDismissRequest = { pauseMenuExpanded = false }
                ) {
                    profiles.forEach { prof ->
                        DropdownMenuItem(
                            text = { Text(prof.name) },
                            onClick = {
                                onSelectPauseProfile(prof.id)
                                pauseMenuExpanded = false
                            }
                        )
                    }
                }
            }

            HoldToPauseButton(
                pauseProfileName = pauseProfile.name,
                onActivatePause = onActivatePause
            )

            Text(
                text = "Puedes elegir una combinación distinta en cualquier momento.",
                style = MaterialTheme.typography.labelSmall,
                color = nexo.textMuted
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SupportSuggestionsContent(
    need: SupportNeed,
    onApplyProfile: (String) -> Unit,
    onOpenBreathing: () -> Unit,
    onOpenFullScreenColor: () -> Unit,
    onTestHaptic: () -> Unit,
    onNavigateTab: (NexoTab) -> Unit
) {
    val nexo = LocalNexoColors.current
    Surface(
        color = nexo.surfaceElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, nexo.borderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("support_suggestions_box")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (need) {
                SupportNeed.NONE -> {
                    Text(
                        text = "Elige arriba cómo te sientes ahora o abre directamente una herramienta:",
                        style = MaterialTheme.typography.bodySmall,
                        color = nexo.textPrimary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(onClick = { onNavigateTab(NexoTab.CANALES) }) {
                            Text("Canales")
                        }
                        OutlinedButton(onClick = { onNavigateTab(NexoTab.RUTINAS) }) {
                            Text("Rutinas")
                        }
                        OutlinedButton(onClick = { onNavigateTab(NexoTab.MENSAJES) }) {
                            Text("Mensajes")
                        }
                    }
                }
                SupportNeed.CALM -> {
                    Text(
                        text = "Todo tranquilo. No hace falta cambiar nada ni abrir ningún ejercicio.",
                        style = MaterialTheme.typography.bodySmall,
                        color = nexo.textPrimary
                    )
                }
                SupportNeed.DOWN -> {
                    Text(
                        text = "Acciones rápidas para bajar estímulos:",
                        style = MaterialTheme.typography.labelLarge,
                        color = nexo.textPrimary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onApplyProfile("descompresion") },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentDescompresion),
                            modifier = Modifier.testTag("btn_support_down_profile")
                        ) {
                            Icon(Icons.Outlined.Waves, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Aplicar Menos estímulo")
                        }
                        OutlinedButton(
                            onClick = onOpenFullScreenColor,
                            modifier = Modifier.testTag("btn_support_down_color")
                        ) {
                            Icon(Icons.Outlined.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pantalla calma")
                        }
                        OutlinedButton(onClick = { onNavigateTab(NexoTab.CANALES) }) {
                            Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ajustar canales")
                        }
                    }
                }
                SupportNeed.UP -> {
                    Text(
                        text = "Acciones rápidas para activarte con claridad:",
                        style = MaterialTheme.typography.labelLarge,
                        color = nexo.textPrimary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onApplyProfile("activacion") },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentEnfoque),
                            modifier = Modifier.testTag("btn_support_up_profile")
                        ) {
                            Icon(Icons.Outlined.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Aplicar Más estímulo")
                        }
                        OutlinedButton(onClick = { onApplyProfile("enfoque") }) {
                            Icon(Icons.Outlined.CenterFocusStrong, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Concentración")
                        }
                        OutlinedButton(onClick = onTestHaptic) {
                            Icon(Icons.Outlined.Vibration, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pulso táctil")
                        }
                    }
                }
                SupportNeed.MOVE -> {
                    Text(
                        text = "Explora movimiento suave y contador de pasos sin presión:",
                        style = MaterialTheme.typography.labelLarge,
                        color = nexo.textPrimary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onNavigateTab(NexoTab.RUTINAS) },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentEnfoque),
                            modifier = Modifier.testTag("btn_support_move_routines")
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.DirectionsWalk, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Abrir pasos y movimiento")
                        }
                        OutlinedButton(onClick = onTestHaptic) {
                            Icon(Icons.Outlined.Vibration, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pulso rítmico")
                        }
                    }
                }
                SupportNeed.BREATH -> {
                    Text(
                        text = "Abre el ejercicio visual de respiración cuando te apetezca:",
                        style = MaterialTheme.typography.labelLarge,
                        color = nexo.textPrimary
                    )
                    Button(
                        onClick = onOpenBreathing,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentDescompresion),
                        modifier = Modifier.testTag("btn_support_open_breathing")
                    ) {
                        Icon(Icons.Outlined.Air, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Abrir respiración guiada")
                    }
                }
                SupportNeed.UNSURE -> {
                    Text(
                        text = "Puedes explorar con calma los canales, mapas o tarjetas de mensajes:",
                        style = MaterialTheme.typography.bodySmall,
                        color = nexo.textPrimary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(onClick = { onNavigateTab(NexoTab.CANALES) }) {
                            Text("Ver Canales")
                        }
                        OutlinedButton(onClick = { onNavigateTab(NexoTab.MENSAJES) }) {
                            Text("Ver Mensajes")
                        }
                        OutlinedButton(onClick = { onNavigateTab(NexoTab.MAPAS) }) {
                            Text("Ver Mapas")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileCardItem(
    profile: SensoryProfile,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDelete: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val nexo = LocalNexoColors.current
    val accent = profile.accentColor

    Surface(
        color = nexo.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) accent else nexo.borderSubtle
        ),
        modifier = modifier
            .height(152.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onSelect)
            .testTag("profile_card_${profile.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = profileIcon(profile.id),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onDelete != null) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Eliminar ajuste ${profile.name}",
                                tint = nexo.textMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) accent else Color.Transparent)
                            .border(
                                1.5.dp,
                                if (isSelected) accent else nexo.borderSubtle,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = "Seleccionado",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            Column {
                Text(
                    text = profile.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = nexo.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = profile.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = nexo.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun profileIcon(id: String): ImageVector {
    return when (id) {
        "enfoque" -> Icons.Outlined.CenterFocusStrong
        "transito" -> Icons.Outlined.Hexagon
        "activacion" -> Icons.Outlined.Bolt
        "descompresion" -> Icons.Outlined.Waves
        else -> Icons.Outlined.CenterFocusStrong
    }
}

@Composable
private fun HoldToPauseButton(
    pauseProfileName: String,
    onActivatePause: () -> Unit
) {
    val nexo = LocalNexoColors.current
    var isHolding by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isHolding) {
        if (isHolding) {
            progress = 0f
            val steps = 20
            val stepDelay = 50L
            for (i in 1..steps) {
                if (!isHolding) break
                delay(stepDelay)
                progress = i / steps.toFloat()
            }
            if (isHolding) {
                onActivatePause()
                isHolding = false
                progress = 0f
            }
        } else {
            progress = 0f
        }
    }

    Surface(
        color = nexo.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, AccentDescompresion.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(18.dp))
            .pointerInput(pauseProfileName) {
                detectTapGestures(
                    onPress = {
                        isHolding = true
                        tryAwaitRelease()
                        isHolding = false
                    }
                )
            }
            .testTag("pause_hold_button")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress)
                    .background(AccentDescompresion.copy(alpha = 0.42f))
            )
            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = AccentDescompresion,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (isHolding) "Manteniendo… ($pauseProfileName)" else "Mantén 1s para activar mi pausa",
                    style = MaterialTheme.typography.labelLarge,
                    color = nexo.textPrimary
                )
            }
        }
    }
}
