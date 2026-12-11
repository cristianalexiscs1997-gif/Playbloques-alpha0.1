package com.example.ui.components

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.media.LocalAssetStore
import com.example.model.SpriteCategory
import com.example.model.SpriteType
import com.example.ui.theme.IndigoNight

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SpriteLibrarySheet(
    currentSprite: SpriteType,
    currentCustomSpriteId: String = "",
    currentColorHex: String,
    onSelectSprite: (sprite: SpriteType, suggestedColorHex: String?) -> Unit,
    onSelectCustomSprite: (customSpriteId: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCategory by remember {
        mutableStateOf(currentSprite.category ?: SpriteCategory.CHARACTERS)
    }
    var customSprites by remember { mutableStateOf(LocalAssetStore.listCustomSprites(context)) }
    var showPixelEditor by remember { mutableStateOf(false) }
    var tilesetBitmapForSlice by remember { mutableStateOf<Bitmap?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val importPngJpgLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            LocalAssetStore.decodeImageFromUri(context, uri)
                .onSuccess { bmp ->
                    LocalAssetStore.saveBitmapAsSprite(context, bmp, "Imagen_2D")
                        .onSuccess { entry ->
                            customSprites = LocalAssetStore.listCustomSprites(context)
                            onSelectCustomSprite(entry.id)
                        }
                        .onFailure { err ->
                            statusMessage = err.localizedMessage ?: "No se pudo guardar la imagen."
                        }
                }
                .onFailure { err ->
                    statusMessage = err.localizedMessage ?: "No se pudo cargar el PNG o JPG."
                }
        }
    }

    val importTilesetLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            LocalAssetStore.decodeImageFromUri(context, uri)
                .onSuccess { bmp -> tilesetBitmapForSlice = bmp }
                .onFailure { err ->
                    statusMessage = err.localizedMessage ?: "No se pudo abrir el tileset."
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Biblioteca y Editor 2D",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Elige un sprite, dibuja pixel-art o importa PNG, JPG o tilesets.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar")
                }
            }

            // Custom creation & import tools
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = { showPixelEditor = true },
                    modifier = Modifier.testTag("open_pixel_sprite_editor_button")
                ) {
                    Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Dibujar Sprite 2D")
                }
                FilledTonalButton(
                    onClick = {
                        importPngJpgLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.testTag("import_png_jpg_button")
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Importar PNG / JPG")
                }
                FilledTonalButton(
                    onClick = {
                        importTilesetLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.testTag("import_tileset_button")
                ) {
                    Icon(Icons.Default.GridOn, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Importar Tileset")
                }
            }

            statusMessage?.let { msg ->
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (customSprites.isNotEmpty()) {
                Text(
                    text = "Mis sprites e imágenes (${customSprites.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    customSprites.forEach { entry ->
                        val isSelected = currentCustomSpriteId == entry.id
                        val imgBitmap = remember(entry.id) {
                            LocalAssetStore.loadSpriteImageBitmap(context, entry.id)
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            },
                            modifier = Modifier
                                .width(104.dp)
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                    },
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { onSelectCustomSprite(entry.id) }
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(IndigoNight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (imgBitmap != null) {
                                        Image(
                                            bitmap = imgBitmap,
                                            contentDescription = entry.name,
                                            contentScale = ContentScale.Fit,
                                            filterQuality = FilterQuality.None,
                                            modifier = Modifier.fillMaxSize().padding(4.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = entry.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                HorizontalDivider()
            }

            Text(
                text = "Sprites incluidos",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            // Category Filter Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SpriteCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.labelEs) }
                    )
                }
            }

            val categorySprites = remember(selectedCategory) {
                SpriteType.byCategory(selectedCategory)
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                categorySprites.forEach { spriteOption ->
                    val isSelected = currentCustomSpriteId.isBlank() && currentSprite == spriteOption
                    val previewTint = if (isSelected) currentColorHex else spriteOption.defaultColorHex
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        },
                        modifier = Modifier
                            .width(104.dp)
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                },
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable {
                                onSelectSprite(spriteOption, spriteOption.defaultColorHex)
                            }
                            .testTag("sprite_item_${spriteOption.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(IndigoNight),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(38.dp)) {
                                    drawSpriteGraphic(
                                        sprite = spriteOption,
                                        colorHex = previewTint,
                                        left = 0f,
                                        top = 0f,
                                        w = size.width,
                                        h = size.height
                                    )
                                }
                            }
                            Text(
                                text = spriteOption.labelEs,
                                style = MaterialTheme.typography.labelMedium,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(2.dp))

            OutlinedButton(
                onClick = { onSelectSprite(SpriteType.NONE, null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("clear_sprite_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Category, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Usar solo forma geométrica simple")
            }
        }
    }

    if (showPixelEditor) {
        PixelSpriteEditorDialog(
            onDismiss = { showPixelEditor = false },
            onSaved = { entry ->
                showPixelEditor = false
                customSprites = LocalAssetStore.listCustomSprites(context)
                onSelectCustomSprite(entry.id)
            }
        )
    }

    tilesetBitmapForSlice?.let { bmp ->
        TilesetSlicerDialog(
            sourceBitmap = bmp,
            onDismiss = { tilesetBitmapForSlice = null },
            onSaved = { entry ->
                tilesetBitmapForSlice = null
                customSprites = LocalAssetStore.listCustomSprites(context)
                onSelectCustomSprite(entry.id)
            }
        )
    }
}
