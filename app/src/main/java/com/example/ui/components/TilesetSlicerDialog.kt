package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.media.CustomAssetEntry
import com.example.media.LocalAssetStore

@Composable
fun TilesetSlicerDialog(
    sourceBitmap: Bitmap,
    onDismiss: () -> Unit,
    onSaved: (CustomAssetEntry) -> Unit
) {
    val context = LocalContext.current
    var cols by remember { mutableIntStateOf(4) }
    var rows by remember { mutableIntStateOf(4) }
    var selectedCol by remember { mutableIntStateOf(0) }
    var selectedRow by remember { mutableIntStateOf(0) }
    var tileName by remember { mutableStateOf("Tile_1_1") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val sourceImageBitmap = remember(sourceBitmap) { sourceBitmap.asImageBitmap() }
    val previewTileBitmap = remember(sourceBitmap, cols, rows, selectedCol, selectedRow) {
        LocalAssetStore.sliceTileBitmap(sourceBitmap, cols, rows, selectedCol, selectedRow)
    }
    val previewImageBitmap = remember(previewTileBitmap) { previewTileBitmap.asImageBitmap() }

    val aspect = (sourceBitmap.width.toFloat() / sourceBitmap.height.coerceAtLeast(1)).coerceIn(0.6f, 2.0f)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.GridOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                "Importar Tileset",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Toca un recuadro para recortar tu sprite",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar tileset")
                    }
                }

                // Grid quick presets
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(2 to 2, 4 to 4, 6 to 4, 8 to 8).forEach { (presetC, presetR) ->
                        FilterChip(
                            selected = cols == presetC && rows == presetR,
                            onClick = {
                                cols = presetC
                                rows = presetR
                                selectedCol = selectedCol.coerceIn(0, cols - 1)
                                selectedRow = selectedRow.coerceIn(0, rows - 1)
                                tileName = "Tile_${selectedCol + 1}_${selectedRow + 1}"
                            },
                            label = { Text("${presetC}×${presetR}") }
                        )
                    }
                }

                // Custom stepper controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GridCountStepper(
                        label = "Columnas",
                        value = cols,
                        onDecrease = {
                            if (cols > 1) {
                                cols--
                                selectedCol = selectedCol.coerceIn(0, cols - 1)
                            }
                        },
                        onIncrease = { if (cols < 16) cols++ },
                        modifier = Modifier.weight(1f)
                    )
                    GridCountStepper(
                        label = "Filas",
                        value = rows,
                        onDecrease = {
                            if (rows > 1) {
                                rows--
                                selectedRow = selectedRow.coerceIn(0, rows - 1)
                            }
                        },
                        onIncrease = { if (rows < 16) rows++ },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Interactive Tileset Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(aspect)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF13152A))
                        .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                ) {
                    Image(
                        bitmap = sourceImageBitmap,
                        contentDescription = "Tileset cargado",
                        contentScale = ContentScale.FillBounds,
                        filterQuality = FilterQuality.None,
                        modifier = Modifier.fillMaxSize()
                    )
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("tileset_grid_canvas")
                            .pointerInput(cols, rows) {
                                detectTapGestures { offset ->
                                    val c = ((offset.x / size.width) * cols).toInt().coerceIn(0, cols - 1)
                                    val r = ((offset.y / size.height) * rows).toInt().coerceIn(0, rows - 1)
                                    selectedCol = c
                                    selectedRow = r
                                    tileName = "Tile_${c + 1}_${r + 1}"
                                }
                            }
                    ) {
                        val cellW = size.width / cols
                        val cellH = size.height / rows

                        for (c in 1 until cols) {
                            drawLine(
                                color = Color.White.copy(alpha = 0.45f),
                                start = Offset(c * cellW, 0f),
                                end = Offset(c * cellW, size.height),
                                strokeWidth = 1.5f
                            )
                        }
                        for (r in 1 until rows) {
                            drawLine(
                                color = Color.White.copy(alpha = 0.45f),
                                start = Offset(0f, r * cellH),
                                end = Offset(size.width, r * cellH),
                                strokeWidth = 1.5f
                            )
                        }

                        // Highlight selected tile
                        drawRect(
                            color = Color(0xFFFF5A36).copy(alpha = 0.25f),
                            topLeft = Offset(selectedCol * cellW, selectedRow * cellH),
                            size = Size(cellW, cellH)
                        )
                        drawRect(
                            color = Color(0xFFFF5A36),
                            topLeft = Offset(selectedCol * cellW, selectedRow * cellH),
                            size = Size(cellW, cellH),
                            style = Stroke(width = 4f)
                        )
                    }
                }

                // Cropped tile preview + name
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF13152A))
                            .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = previewImageBitmap,
                            contentDescription = "Vista previa del tile",
                            contentScale = ContentScale.Fit,
                            filterQuality = FilterQuality.None,
                            modifier = Modifier.fillMaxSize().padding(4.dp)
                        )
                    }

                    OutlinedTextField(
                        value = tileName,
                        onValueChange = { if (it.length <= 24) tileName = it },
                        label = { Text("Nombre del recorte") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancelar")
                    }
                    Button(
                        onClick = {
                            LocalAssetStore.saveBitmapAsSprite(context, previewTileBitmap, tileName)
                                .onSuccess { entry -> onSaved(entry) }
                                .onFailure { err -> errorMessage = err.localizedMessage ?: "No se pudo guardar el tile." }
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("use_sliced_tile_button")
                    ) {
                        Icon(Icons.Default.Check, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Usar este tile", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun GridCountStepper(
    label: String,
    value: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDecrease, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Remove, contentDescription = "Menos $label", modifier = Modifier.size(16.dp))
                }
                Text("$value", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                IconButton(onClick = onIncrease, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Add, contentDescription = "Más $label", modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
