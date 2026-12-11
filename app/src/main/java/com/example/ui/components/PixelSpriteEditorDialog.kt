package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.Save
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.media.CustomAssetEntry
import com.example.media.LocalAssetStore
import java.util.ArrayDeque

private enum class PixelTool(val labelEs: String) {
    PENCIL("Lápiz"),
    ERASER("Borrar"),
    FILL("Rellenar")
}

private val PixelPaletteColors = listOf(
    Color(0xFFFF5A36), // Coral
    Color(0xFF06B6D4), // Cian
    Color(0xFFF59E0B), // Ámbar
    Color(0xFF10B981), // Menta
    Color(0xFF8B5CF6), // Violeta
    Color(0xFFF43F5E), // Rosa
    Color(0xFFF8FAFC), // Blanco
    Color(0xFF1E293B), // Negro pizarra
    Color(0xFF94A3B8), // Gris
    Color(0xFF92400E), // Café
    Color(0xFF3B82F6), // Azul
    Color(0xFFFDE047)  // Amarillo
)

@Composable
fun PixelSpriteEditorDialog(
    initialName: String = "Mi Sprite",
    onDismiss: () -> Unit,
    onSaved: (CustomAssetEntry) -> Unit
) {
    val context = LocalContext.current
    val gridSize = 16
    val pixels = remember {
        mutableStateListOf<Int>().apply {
            repeat(gridSize * gridSize) { add(AndroidColor.TRANSPARENT) }
        }
    }

    var selectedTool by remember { mutableStateOf(PixelTool.PENCIL) }
    var selectedColor by remember { mutableStateOf(PixelPaletteColors.first()) }
    var mirrorX by remember { mutableStateOf(false) }
    var spriteName by remember { mutableStateOf(initialName) }
    var revision by remember { mutableIntStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun applyAtCell(col: Int, row: Int) {
        if (col !in 0 until gridSize || row !in 0 until gridSize) return
        val paintArgb = if (selectedTool == PixelTool.ERASER) {
            AndroidColor.TRANSPARENT
        } else {
            selectedColor.toArgb()
        }

        if (selectedTool == PixelTool.FILL) {
            val targetColor = pixels[row * gridSize + col]
            if (targetColor == paintArgb) return
            val queue = ArrayDeque<Pair<Int, Int>>()
            val visited = BooleanArray(gridSize * gridSize)
            queue.add(col to row)
            while (queue.isNotEmpty()) {
                val (cx, cy) = queue.removeFirst()
                val idx = cy * gridSize + cx
                if (cx !in 0 until gridSize || cy !in 0 until gridSize || visited[idx]) continue
                if (pixels[idx] != targetColor) continue
                visited[idx] = true
                pixels[idx] = paintArgb
                queue.add(cx + 1 to cy)
                queue.add(cx - 1 to cy)
                queue.add(cx to cy + 1)
                queue.add(cx to cy - 1)
            }
            revision++
            return
        }

        pixels[row * gridSize + col] = paintArgb
        if (mirrorX) {
            val mirrorCol = gridSize - 1 - col
            pixels[row * gridSize + mirrorCol] = paintArgb
        }
        revision++
    }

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
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.AutoFixHigh,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                "Editor de Sprites 2D",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Lienzo pixel-art 16×16",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Live 16x16 miniature preview
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF13152A))
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                @Suppress("UNUSED_EXPRESSION")
                                revision
                                val cellW = size.width / gridSize
                                val cellH = size.height / gridSize
                                for (r in 0 until gridSize) {
                                    for (c in 0 until gridSize) {
                                        val argb = pixels[r * gridSize + c]
                                        if (argb != AndroidColor.TRANSPARENT) {
                                            drawRect(
                                                color = Color(argb),
                                                topLeft = Offset(c * cellW, r * cellH),
                                                size = Size(cellW + 0.5f, cellH + 0.5f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_pixel_editor_button")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar editor")
                        }
                    }
                }

                // Pixel Grid Canvas
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF1A1E36))
                        .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("pixel_editor_canvas")
                            .pointerInput(selectedTool, selectedColor, mirrorX) {
                                detectTapGestures { offset ->
                                    val cellW = size.width.toFloat() / gridSize
                                    val cellH = size.height.toFloat() / gridSize
                                    val col = (offset.x / cellW).toInt().coerceIn(0, gridSize - 1)
                                    val row = (offset.y / cellH).toInt().coerceIn(0, gridSize - 1)
                                    applyAtCell(col, row)
                                }
                            }
                            .pointerInput(selectedTool, selectedColor, mirrorX) {
                                detectDragGestures { change, _ ->
                                    change.consume()
                                    if (selectedTool == PixelTool.FILL) return@detectDragGestures
                                    val cellW = size.width.toFloat() / gridSize
                                    val cellH = size.height.toFloat() / gridSize
                                    val col = (change.position.x / cellW).toInt().coerceIn(0, gridSize - 1)
                                    val row = (change.position.y / cellH).toInt().coerceIn(0, gridSize - 1)
                                    applyAtCell(col, row)
                                }
                            }
                    ) {
                        @Suppress("UNUSED_EXPRESSION")
                        revision
                        val cellW = size.width / gridSize
                        val cellH = size.height / gridSize

                        // Checkerboard background + pixels
                        for (r in 0 until gridSize) {
                            for (c in 0 until gridSize) {
                                val checker = if ((r + c) % 2 == 0) Color(0xFF212642) else Color(0xFF191D34)
                                drawRect(
                                    color = checker,
                                    topLeft = Offset(c * cellW, r * cellH),
                                    size = Size(cellW, cellH)
                                )
                                val argb = pixels[r * gridSize + c]
                                if (argb != AndroidColor.TRANSPARENT) {
                                    drawRect(
                                        color = Color(argb),
                                        topLeft = Offset(c * cellW, r * cellH),
                                        size = Size(cellW, cellH)
                                    )
                                }
                            }
                        }

                        // Grid lines
                        val lineColor = Color.White.copy(alpha = 0.08f)
                        for (i in 1 until gridSize) {
                            val x = i * cellW
                            drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                            val y = i * cellH
                            drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                        }

                        // Mirror axis guide
                        if (mirrorX) {
                            drawLine(
                                color = Color(0xFF06B6D4).copy(alpha = 0.7f),
                                start = Offset(size.width / 2f, 0f),
                                end = Offset(size.width / 2f, size.height),
                                strokeWidth = 2.5f
                            )
                        }
                    }
                }

                // Tool bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = selectedTool == PixelTool.PENCIL,
                        onClick = { selectedTool = PixelTool.PENCIL },
                        label = { Text("Lápiz") },
                        leadingIcon = { Icon(Icons.Default.Brush, null, Modifier.size(16.dp)) }
                    )
                    FilterChip(
                        selected = selectedTool == PixelTool.FILL,
                        onClick = { selectedTool = PixelTool.FILL },
                        label = { Text("Relleno") },
                        leadingIcon = { Icon(Icons.Default.FormatColorFill, null, Modifier.size(16.dp)) }
                    )
                    FilterChip(
                        selected = selectedTool == PixelTool.ERASER,
                        onClick = { selectedTool = PixelTool.ERASER },
                        label = { Text("Borrador") },
                        leadingIcon = { Icon(Icons.Default.DeleteSweep, null, Modifier.size(16.dp)) }
                    )
                    FilterChip(
                        selected = mirrorX,
                        onClick = { mirrorX = !mirrorX },
                        label = { Text("Espejo X") },
                        leadingIcon = { Icon(Icons.Default.Flip, null, Modifier.size(16.dp)) }
                    )
                    OutlinedButton(
                        onClick = {
                            for (i in pixels.indices) pixels[i] = AndroidColor.TRANSPARENT
                            revision++
                        }
                    ) {
                        Text("Limpiar")
                    }
                }

                // Color swatches
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PixelPaletteColors.forEach { swatch ->
                        val isChosen = selectedTool != PixelTool.ERASER && selectedColor == swatch
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(swatch)
                                .border(
                                    width = if (isChosen) 3.dp else 1.dp,
                                    color = if (isChosen) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.25f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    selectedColor = swatch
                                    if (selectedTool == PixelTool.ERASER) {
                                        selectedTool = PixelTool.PENCIL
                                    }
                                }
                        )
                    }
                }

                OutlinedTextField(
                    value = spriteName,
                    onValueChange = { if (it.length <= 24) spriteName = it },
                    label = { Text("Nombre del sprite") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancelar")
                    }
                    Button(
                        onClick = {
                            val hasContent = pixels.any { it != AndroidColor.TRANSPARENT }
                            if (!hasContent) {
                                errorMessage = "Dibuja al menos un píxel antes de guardar."
                                return@Button
                            }
                            val bmp = Bitmap.createBitmap(gridSize, gridSize, Bitmap.Config.ARGB_8888)
                            bmp.setPixels(pixels.toIntArray(), 0, gridSize, 0, 0, gridSize, gridSize)
                            LocalAssetStore.saveBitmapAsSprite(context, bmp, spriteName)
                                .onSuccess { entry -> onSaved(entry) }
                                .onFailure { err -> errorMessage = err.localizedMessage ?: "No se pudo guardar." }
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("save_pixel_sprite_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Save, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Guardar sprite", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
