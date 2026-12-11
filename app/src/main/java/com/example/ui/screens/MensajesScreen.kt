package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.HearingDisabled
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.SignLanguage
import androidx.compose.material.icons.outlined.ViewModule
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.model.CommunicationCard
import com.example.model.EasyPictogram
import com.example.model.PictogramCategory
import com.example.model.PictogramSignCatalog
import com.example.model.SensoryProfile
import com.example.model.SignTranslationToken
import com.example.ui.components.DactylLetterVisualCard
import com.example.ui.components.FullScreenPictogramOverlay
import com.example.ui.components.SignGestureArtwork
import com.example.ui.theme.LocalNexoColors
import kotlinx.coroutines.delay

private enum class MensajesSubMode(val label: String) {
    TARJETAS("Tarjetas"),
    PICTOGRAMAS("Pictogramas"),
    SIGNOS("Signos LSE")
}

@Composable
fun MensajesScreen(
    activeProfile: SensoryProfile,
    cards: List<CommunicationCard>,
    draftText: String,
    onDraftChange: (String) -> Unit,
    onAppendDictation: (String) -> Unit,
    onSpeak: (String) -> Unit,
    onShowFullScreen: (String) -> Unit,
    onSaveCard: (String) -> Unit,
    onDeleteCard: (String) -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val nexo = LocalNexoColors.current
    val context = LocalContext.current
    val accent = activeProfile.accentColor

    var subMode by remember { mutableStateOf(MensajesSubMode.TARJETAS) }
    var fullScreenPictograms by remember { mutableStateOf<List<EasyPictogram>?>(null) }

    // Voice recognition shared launcher
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                val spoken = matches?.firstOrNull()
                if (!spoken.isNullOrBlank()) {
                    onAppendDictation(spoken)
                }
            }
        }
    )

    fun launchSpeechRecognizer() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-ES")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Habla despacio para transcribir y traducir")
        }
        runCatching {
            speechLauncher.launch(intent)
        }.onFailure {
            onShowToast("Dictado por voz no disponible en este dispositivo")
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted) {
                launchSpeechRecognizer()
            } else {
                onShowToast("Permiso de micrófono denegado; puedes escribir manualmente")
            }
        }
    )

    fun requestVoiceInput() {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            launchSpeechRecognizer()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text("Mensajes y accesibilidad", style = MaterialTheme.typography.headlineSmall, color = nexo.textPrimary)
            Text("Tarjetas, lectura fácil con pictogramas y apoyo visual en signos LSE", style = MaterialTheme.typography.bodySmall, color = nexo.textSecondary)
        }

        // 3-Mode Segmented Switcher
        Surface(
            color = nexo.surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, nexo.borderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MensajesSubMode.entries.forEach { mode ->
                    val selected = subMode == mode
                    Surface(
                        color = if (selected) accent else Color.Transparent,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { subMode = mode }
                            .testTag("mensajes_mode_${mode.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when (mode) {
                                    MensajesSubMode.TARJETAS -> Icons.AutoMirrored.Outlined.VolumeUp
                                    MensajesSubMode.PICTOGRAMAS -> Icons.Outlined.ViewModule
                                    MensajesSubMode.SIGNOS -> Icons.Outlined.SignLanguage
                                },
                                contentDescription = null,
                                tint = if (selected) Color.White else nexo.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else nexo.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        when (subMode) {
            MensajesSubMode.TARJETAS -> CardsAndSpeechSection(
                accent = accent,
                cards = cards,
                draftText = draftText,
                onDraftChange = onDraftChange,
                onRequestDictation = ::requestVoiceInput,
                onSpeak = onSpeak,
                onShowFullScreen = onShowFullScreen,
                onSaveCard = onSaveCard,
                onDeleteCard = onDeleteCard
            )

            MensajesSubMode.PICTOGRAMAS -> PictogramsSection(
                accent = accent,
                draftText = draftText,
                onDraftChange = onDraftChange,
                onRequestDictation = ::requestVoiceInput,
                onSpeak = onSpeak,
                onOpenFullScreenPictograms = { list -> fullScreenPictograms = list }
            )

            MensajesSubMode.SIGNOS -> SignLanguageTranslatorSection(
                accent = accent,
                draftText = draftText,
                onDraftChange = onDraftChange,
                onRequestDictation = ::requestVoiceInput
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }

    val fsPics = fullScreenPictograms
    if (!fsPics.isNullOrEmpty()) {
        FullScreenPictogramOverlay(
            pictograms = fsPics,
            onSpeakPhrase = onSpeak,
            onClose = { fullScreenPictograms = null }
        )
    }
}

@Composable
private fun CardsAndSpeechSection(
    accent: Color,
    cards: List<CommunicationCard>,
    draftText: String,
    onDraftChange: (String) -> Unit,
    onRequestDictation: () -> Unit,
    onSpeak: (String) -> Unit,
    onShowFullScreen: (String) -> Unit,
    onSaveCard: (String) -> Unit,
    onDeleteCard: (String) -> Unit
) {
    val nexo = LocalNexoColors.current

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
            OutlinedTextField(
                value = draftText,
                onValueChange = onDraftChange,
                label = { Text("Escribe o dicta un mensaje…") },
                minLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("message_composer_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onRequestDictation,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dictate_voice_button")
                ) {
                    Icon(Icons.Outlined.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Dictar")
                }
                Button(
                    onClick = { onSpeak(draftText) },
                    enabled = draftText.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("speak_draft_button")
                ) {
                    Icon(Icons.AutoMirrored.Outlined.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Leer")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onShowFullScreen(draftText) },
                    enabled = draftText.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.Fullscreen, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Pantalla grande")
                }
                OutlinedButton(
                    onClick = { onSaveCard(draftText) },
                    enabled = draftText.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Guardar tarjeta")
                }
            }
        }
    }

    Text("Tarjetas rápidas", style = MaterialTheme.typography.titleMedium, color = nexo.textPrimary)

    cards.forEach { card ->
        Surface(
            color = nexo.surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, nexo.borderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = nexo.surfaceElevated,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = card.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    if (card.isCustom) {
                        IconButton(
                            onClick = { onDeleteCard(card.id) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Eliminar tarjeta",
                                tint = nexo.textMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Text(
                    text = card.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = nexo.textPrimary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onSpeak(card.text) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Voz")
                    }
                    Button(
                        onClick = { onShowFullScreen(card.text) },
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.Fullscreen, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Mostrar")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PictogramsSection(
    accent: Color,
    draftText: String,
    onDraftChange: (String) -> Unit,
    onRequestDictation: () -> Unit,
    onSpeak: (String) -> Unit,
    onOpenFullScreenPictograms: (List<EasyPictogram>) -> Unit
) {
    val nexo = LocalNexoColors.current
    var selectedCategory by remember { mutableStateOf(PictogramCategory.ALL) }
    val tappedPhrase = remember { mutableStateListOf<EasyPictogram>() }

    val voiceMatchedPictograms = remember(draftText) {
        PictogramSignCatalog.translateToPictograms(draftText)
    }

    val activeDisplayList = if (tappedPhrase.isNotEmpty()) tappedPhrase.toList() else voiceMatchedPictograms
    val activePhraseText = activeDisplayList.joinToString(" ") { it.label }

    // Voice / text -> Pictograms converter card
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
                Icon(Icons.Outlined.HearingDisabled, contentDescription = null, tint = accent)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Voz o texto a pictogramas", style = MaterialTheme.typography.titleMedium, color = nexo.textPrimary)
            }
            Text(
                text = "Quien habla puede pulsar «Escuchar» para que quien no oye vea el mensaje al instante en lectura fácil.",
                style = MaterialTheme.typography.bodySmall,
                color = nexo.textSecondary
            )

            OutlinedTextField(
                value = draftText,
                onValueChange = onDraftChange,
                label = { Text("Escribe o dicta (ej. Hola, necesito agua y una pausa)") },
                minLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pictogram_text_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onRequestDictation,
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("listen_to_pictograms_button")
                ) {
                    Icon(Icons.Outlined.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Escuchar voz")
                }
                if (draftText.isNotBlank()) {
                    OutlinedButton(onClick = { onDraftChange("") }) {
                        Text("Limpiar texto")
                    }
                }
            }
        }
    }

    // Active Visual Phrase Strip
    Surface(
        color = nexo.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_pictogram_strip")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (tappedPhrase.isNotEmpty()) "Tu frase con pictogramas" else "Resultado en lectura fácil",
                    style = MaterialTheme.typography.titleSmall,
                    color = nexo.textPrimary
                )
                if (tappedPhrase.isNotEmpty()) {
                    Row {
                        IconButton(
                            onClick = { tappedPhrase.removeAt(tappedPhrase.lastIndex) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Outlined.Backspace, contentDescription = "Quitar último", tint = nexo.textSecondary, modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = { tappedPhrase.clear() },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Limpiar frase", tint = nexo.textMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            if (activeDisplayList.isEmpty()) {
                Text(
                    text = "Toca pictogramas abajo o dicta una frase arriba para construir tu mensaje visual.",
                    style = MaterialTheme.typography.bodySmall,
                    color = nexo.textSecondary
                )
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(activeDisplayList) { pic ->
                        Surface(
                            color = nexo.surfaceElevated,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, pic.accentColor)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = pic.icon,
                                    contentDescription = pic.label,
                                    tint = pic.accentColor,
                                    modifier = Modifier.size(30.dp)
                                )
                                Text(
                                    text = pic.label.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = nexo.textPrimary
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onOpenFullScreenPictograms(activeDisplayList) },
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fullscreen_pictograms_button")
                    ) {
                        Icon(Icons.Outlined.Fullscreen, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Pantalla grande")
                    }
                    OutlinedButton(
                        onClick = { onSpeak(activePhraseText) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Voz")
                    }
                }
            }
        }
    }

    // Category filter & 2-column grid of easy-read pictograms
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        PictogramCategory.entries.forEach { cat ->
            FilterChip(
                selected = selectedCategory == cat,
                onClick = { selectedCategory = cat },
                label = { Text(cat.label) }
            )
        }
    }

    val filtered = if (selectedCategory == PictogramCategory.ALL) {
        PictogramSignCatalog.pictograms
    } else {
        PictogramSignCatalog.pictograms.filter { it.category == selectedCategory }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        filtered.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { pic ->
                    Surface(
                        color = nexo.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, nexo.borderSubtle),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { tappedPhrase.add(pic) }
                            .testTag("pic_tile_${pic.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(pic.accentColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = pic.icon,
                                    contentDescription = pic.label,
                                    tint = pic.accentColor,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Text(
                                text = pic.label.uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = nexo.textPrimary,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SignLanguageTranslatorSection(
    accent: Color,
    draftText: String,
    onDraftChange: (String) -> Unit,
    onRequestDictation: () -> Unit
) {
    val nexo = LocalNexoColors.current
    val tokens = remember(draftText) {
        PictogramSignCatalog.translateToSignSequence(draftText)
    }

    var isPlayingSequence by remember { mutableStateOf(false) }
    var activeTokenIndex by remember { mutableIntStateOf(0) }
    var activeDactylIndex by remember { mutableIntStateOf(0) }
    var slowMode by remember { mutableStateOf(true) }
    var showAlphabetReference by remember { mutableStateOf(false) }

    val quickSamplePhrases = listOf(
        "Hola por favor",
        "Necesito ayuda",
        "Más despacio",
        "Hay mucho ruido",
        "No entiendo",
        "Pausa y agua"
    )

    // Sequence player coroutine
    LaunchedEffect(isPlayingSequence, tokens, slowMode) {
        if (!isPlayingSequence || tokens.isEmpty()) return@LaunchedEffect
        val stepMs = if (slowMode) 1900L else 1150L
        val letterMs = if (slowMode) 1200L else 750L

        for (tIdx in tokens.indices) {
            if (!isPlayingSequence) break
            activeTokenIndex = tIdx
            val token = tokens[tIdx]
            when (token) {
                is SignTranslationToken.WordSign -> {
                    activeDactylIndex = 0
                    delay(stepMs)
                }
                is SignTranslationToken.DactylSpelling -> {
                    for (lIdx in token.letters.indices) {
                        if (!isPlayingSequence) break
                        activeDactylIndex = lIdx
                        delay(letterMs)
                    }
                }
            }
        }
        isPlayingSequence = false
    }

    // Input & Speech-to-Sign card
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
                Icon(Icons.Outlined.SignLanguage, contentDescription = null, tint = accent)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Traductor visual a Signos (LSE)", style = MaterialTheme.typography.titleMedium, color = nexo.textPrimary)
            }
            Text(
                text = "Convierte voz o texto en signos clave de Lengua de Signos Española y deletreo dactilológico para cualquier palabra.",
                style = MaterialTheme.typography.bodySmall,
                color = nexo.textSecondary
            )

            OutlinedTextField(
                value = draftText,
                onValueChange = {
                    isPlayingSequence = false
                    onDraftChange(it)
                },
                label = { Text("Frase para traducir a signos…") },
                minLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sign_translator_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        isPlayingSequence = false
                        onRequestDictation()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("listen_to_signs_button")
                ) {
                    Icon(Icons.Outlined.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Escuchar voz → Signos")
                }
                if (draftText.isNotBlank()) {
                    OutlinedButton(onClick = {
                        isPlayingSequence = false
                        onDraftChange("")
                    }) {
                        Text("Limpiar")
                    }
                }
            }

            Text("Frases rápidas de ejemplo:", style = MaterialTheme.typography.labelMedium, color = nexo.textSecondary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                quickSamplePhrases.forEach { sample ->
                    FilterChip(
                        selected = draftText.equals(sample, ignoreCase = true),
                        onClick = {
                            isPlayingSequence = false
                            onDraftChange(sample)
                        },
                        label = { Text(sample, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }
    }

    // Visual Translation Sequence & Player
    Surface(
        color = nexo.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, nexo.borderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sign_sequence_container")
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
                Text("Secuencia de signos", style = MaterialTheme.typography.titleMedium, color = nexo.textPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(
                        selected = slowMode,
                        onClick = { slowMode = !slowMode },
                        label = { Text(if (slowMode) "Ritmo lento" else "Ritmo normal", style = MaterialTheme.typography.labelSmall) }
                    )
                    Button(
                        onClick = {
                            if (tokens.isNotEmpty()) {
                                isPlayingSequence = !isPlayingSequence
                            }
                        },
                        enabled = tokens.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        modifier = Modifier.testTag("play_sign_sequence_button")
                    ) {
                        Icon(
                            imageVector = if (isPlayingSequence) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isPlayingSequence) "Pausar" else "Reproducir")
                    }
                }
            }

            if (tokens.isEmpty()) {
                Text(
                    text = "Escribe o dicta una frase arriba (o elige un ejemplo) para ver cada signo paso a paso.",
                    style = MaterialTheme.typography.bodySmall,
                    color = nexo.textSecondary
                )
            } else {
                tokens.forEachIndexed { idx, token ->
                    val isCurrent = isPlayingSequence && idx == activeTokenIndex
                    when (token) {
                        is SignTranslationToken.WordSign -> {
                            Surface(
                                color = if (isCurrent) token.pictogram.accentColor.copy(alpha = 0.14f) else nexo.surfaceElevated,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    width = if (isCurrent) 2.dp else 1.dp,
                                    color = if (isCurrent) token.pictogram.accentColor else nexo.borderSubtle
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        activeTokenIndex = idx
                                        isPlayingSequence = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    SignGestureArtwork(
                                        pose = token.pictogram.signPose,
                                        accentColor = token.pictogram.accentColor,
                                        modifier = Modifier.size(76.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(
                                                imageVector = token.pictogram.icon,
                                                contentDescription = null,
                                                tint = token.pictogram.accentColor,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = token.displayTitle.uppercase(),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = nexo.textPrimary
                                            )
                                        }
                                        Text(
                                            text = token.pictogram.lseExecutionHint,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = nexo.textSecondary
                                        )
                                    }
                                }
                            }
                        }

                        is SignTranslationToken.DactylSpelling -> {
                            Surface(
                                color = if (isCurrent) accent.copy(alpha = 0.1f) else nexo.surfaceElevated,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    width = if (isCurrent) 2.dp else 1.dp,
                                    color = if (isCurrent) accent else nexo.borderSubtle
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Deletreo dactilológico: «${token.displayTitle}»",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = accent
                                    )
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(token.letters.size) { lIdx ->
                                            val letter = token.letters[lIdx]
                                            val highlightLetter = isCurrent && lIdx == activeDactylIndex
                                            DactylLetterVisualCard(
                                                letter = letter,
                                                isHighlighted = highlightLetter,
                                                accentColor = accent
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
    }

    // Expandable Dactylology A-Z reference
    Surface(
        color = nexo.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, nexo.borderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showAlphabetReference = !showAlphabetReference },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Abecedario dactilológico (A–Z, Ñ)", style = MaterialTheme.typography.titleSmall, color = nexo.textPrimary)
                    Text("Guía rápida para deletrear nombres propios", style = MaterialTheme.typography.bodySmall, color = nexo.textSecondary)
                }
                Icon(
                    imageVector = if (showAlphabetReference) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = "Mostrar abecedario",
                    tint = nexo.textSecondary
                )
            }

            AnimatedVisibility(visible = showAlphabetReference) {
                val alphabet = (('A'..'N').toList() + 'Ñ' + ('O'..'Z').toList())
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 12.dp)
                ) {
                    alphabet.forEach { ch ->
                        DactylLetterVisualCard(
                            letter = ch,
                            isHighlighted = false,
                            accentColor = accent
                        )
                    }
                }
            }
        }
    }
}
