package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.media.CustomAssetEntry
import com.example.media.LocalAssetStore
import com.example.media.SynthParams
import com.example.media.SynthPreset
import com.example.media.SynthWaveform
import com.example.media.WavSoundSynthesizer
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoundStudioSheet(
    selectedSoundId: String = "",
    onSelectSound: ((CustomAssetEntry) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeTab by remember { mutableIntStateOf(0) }
    var sounds by remember { mutableStateOf(LocalAssetStore.listCustomSounds(context)) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }

    // Synth state
    var synthParams by remember { mutableStateOf(SynthPreset.JUMP.params) }
    var soundName by remember { mutableStateOf("Salto_SFX") }
    val previewSamples = remember(synthParams) { WavSoundSynthesizer.generateSamples(synthParams) }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            LocalAssetStore.importAudioFromUri(context, uri)
                .onSuccess { entry ->
                    sounds = LocalAssetStore.listCustomSounds(context)
                    feedbackMessage = "Audio «${entry.name}» importado."
                    if (onSelectSound != null) {
                        onSelectSound(entry)
                    }
                }
                .onFailure { err ->
                    feedbackMessage = err.localizedMessage ?: "No se pudo importar el audio."
                }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        if (onSelectSound != null) "Elegir o Crear Sonido" else "Estudio de Sonido",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Importa audios (WAV, MP3, OGG) o sintetiza efectos WAV",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            PrimaryTabRow(selectedTabIndex = activeTab) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("Mis sonidos (${sounds.size})") },
                    icon = { Icon(Icons.Default.LibraryMusic, null, Modifier.size(18.dp)) }
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text("Editor SFX") },
                    icon = { Icon(Icons.Default.GraphicEq, null, Modifier.size(18.dp)) }
                )
            }

            feedbackMessage?.let { msg ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            if (activeTab == 0) {
                Button(
                    onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("import_audio_button")
                ) {
                    Icon(Icons.Default.UploadFile, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Importar sonido (WAV, MP3, OGG)")
                }

                if (sounds.isEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                "Aún no tienes sonidos guardados",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Importa un archivo de audio de tu dispositivo o crea un efecto retro en la pestaña «Editor SFX».",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(onClick = { activeTab = 1 }) {
                                Icon(Icons.Default.GraphicEq, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Abrir Editor SFX")
                            }
                        }
                    }
                } else {
                    sounds.forEach { sound ->
                        val isChosen = sound.id == selectedSoundId
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            border = if (isChosen) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                            colors = CardDefaults.cardColors(
                                containerColor = if (isChosen) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.AudioFile,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        sound.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        sound.file.extension.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { LocalAssetStore.playSound(context, sound.id) }
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Reproducir ${sound.name}")
                                }
                                if (onSelectSound != null) {
                                    Button(
                                        onClick = { onSelectSound(sound) },
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        if (isChosen) {
                                            Icon(Icons.Default.Check, null, Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                        }
                                        Text("Usar")
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // SFX Synthesizer / Waveform Editor Tab
                Text("Plantillas rápidas", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SynthPreset.entries.forEach { preset ->
                        FilterChip(
                            selected = synthParams == preset.params,
                            onClick = {
                                synthParams = preset.params
                                soundName = "${preset.labelEs}_SFX"
                                WavSoundSynthesizer.playPreviewSamples(
                                    WavSoundSynthesizer.generateSamples(preset.params)
                                )
                            },
                            label = { Text(preset.labelEs) }
                        )
                    }
                }

                // Live Waveform Visualization
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF13152A))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxWidth().height(68.dp)) {
                        val midY = size.height / 2f
                        drawLine(
                            color = Color.White.copy(alpha = 0.14f),
                            start = Offset(0f, midY),
                            end = Offset(size.width, midY),
                            strokeWidth = 1.2f
                        )
                        if (previewSamples.isNotEmpty()) {
                            val step = (previewSamples.size / 140).coerceAtLeast(1)
                            val path = Path()
                            var first = true
                            var idx = 0
                            while (idx < previewSamples.size) {
                                val x = (idx.toFloat() / previewSamples.size) * size.width
                                val norm = previewSamples[idx] / Short.MAX_VALUE.toFloat()
                                val y = midY - norm * (size.height * 0.44f)
                                if (first) {
                                    path.moveTo(x, y)
                                    first = false
                                } else {
                                    path.lineTo(x, y)
                                }
                                idx += step
                            }
                            drawPath(
                                path = path,
                                color = Color(0xFF06B6D4),
                                style = Stroke(width = 3f)
                            )
                        }
                    }
                }

                Text("Forma de onda", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SynthWaveform.entries.forEach { wf ->
                        FilterChip(
                            selected = synthParams.waveform == wf,
                            onClick = { synthParams = synthParams.copy(waveform = wf) },
                            label = { Text(wf.labelEs) }
                        )
                    }
                }

                // Frequency & Duration sliders
                SynthSliderRow(
                    label = "Frecuencia inicial: ${synthParams.startFreqHz.roundToInt()} Hz",
                    value = synthParams.startFreqHz,
                    valueRange = 80f..1600f,
                    onValueChange = { synthParams = synthParams.copy(startFreqHz = it) }
                )
                SynthSliderRow(
                    label = "Frecuencia final: ${synthParams.endFreqHz.roundToInt()} Hz",
                    value = synthParams.endFreqHz,
                    valueRange = 80f..1600f,
                    onValueChange = { synthParams = synthParams.copy(endFreqHz = it) }
                )
                SynthSliderRow(
                    label = "Duración: ${synthParams.durationMs} ms",
                    value = synthParams.durationMs.toFloat(),
                    valueRange = 80f..1000f,
                    onValueChange = { synthParams = synthParams.copy(durationMs = it.roundToInt()) }
                )
                SynthSliderRow(
                    label = "Volumen: ${(synthParams.volume * 100).roundToInt()}%",
                    value = synthParams.volume,
                    valueRange = 0.2f..1.0f,
                    onValueChange = { synthParams = synthParams.copy(volume = it) }
                )

                OutlinedTextField(
                    value = soundName,
                    onValueChange = { if (it.length <= 24) soundName = it },
                    label = { Text("Nombre del sonido (.wav)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { WavSoundSynthesizer.playPreviewSamples(previewSamples) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("preview_synth_sound_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Probar")
                    }
                    Button(
                        onClick = {
                            LocalAssetStore.saveSynthWavSound(context, previewSamples, soundName)
                                .onSuccess { entry ->
                                    sounds = LocalAssetStore.listCustomSounds(context)
                                    feedbackMessage = "Sonido «${entry.name}» guardado en formato WAV."
                                    if (onSelectSound != null) {
                                        onSelectSound(entry)
                                    } else {
                                        activeTab = 0
                                    }
                                }
                                .onFailure { err ->
                                    feedbackMessage = err.localizedMessage ?: "No se pudo guardar el WAV."
                                }
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("save_synth_sound_button")
                    ) {
                        Icon(Icons.Default.Save, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Guardar WAV", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SynthSliderRow(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange
        )
    }
}
