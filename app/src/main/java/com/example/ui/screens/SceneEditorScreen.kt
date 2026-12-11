package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ProjectExchange
import com.example.media.LocalAssetStore
import com.example.model.BlockRule
import com.example.model.GameObject
import com.example.model.GameProject
import com.example.model.GameTag
import com.example.model.ObjectColorPalette
import com.example.model.SceneBackgroundPalette
import com.example.model.ShapeType
import com.example.model.SpriteType
import com.example.model.WORLD_HEIGHT
import com.example.model.WORLD_WIDTH
import com.example.ui.components.BlockProgrammingPanel
import com.example.ui.components.SoundStudioSheet
import com.example.ui.components.SpriteLibrarySheet
import com.example.ui.components.UnityHierarchyPanel
import com.example.ui.components.drawGameShape
import com.example.ui.components.drawSceneGrid
import com.example.ui.components.parseColorHex
import com.example.ui.theme.IndigoNight
import com.example.viewmodel.ObjectPreset
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SceneEditorScreen(
    project: GameProject,
    selectedObjectId: String?,
    hasUnsavedChanges: Boolean,
    isSaving: Boolean,
    snackbarMessage: String?,
    onClearSnackbar: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    onSave: (onSaved: () -> Unit) -> Unit,
    onPlay: () -> Unit,
    onSelectObject: (String?) -> Unit,
    onAddPresetObject: (ObjectPreset) -> Unit,
    onDuplicateObject: (String) -> Unit,
    onMoveObject: (String, Float, Float) -> Unit,
    onUpdateObject: (GameObject) -> Unit,
    onDeleteObject: (String) -> Unit,
    onAddRule: (String, BlockRule) -> Unit,
    onUpdateRule: (String, BlockRule) -> Unit,
    onDeleteRule: (String, String) -> Unit,
    onUpdateSceneSettings: (
        title: String?,
        backgroundColorHex: String?,
        gravityEnabled: Boolean?,
        gravityStrength: Double?
    ) -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val objects = remember(project.objects) { project.parsedObjects() }
    val selectedObject = remember(objects, selectedObjectId) {
        objects.firstOrNull { it.id == selectedObjectId }
    }

    var showAddObjectSheet by remember { mutableStateOf(false) }
    var showSceneSettingsSheet by remember { mutableStateOf(false) }
    var showSoundStudioSheet by remember { mutableStateOf(false) }
    var showExportSheet by remember { mutableStateOf(false) }
    var showUnsavedExitDialog by remember { mutableStateOf(false) }
    var snapToGrid by remember { mutableStateOf(false) }
    var showGizmos by remember { mutableStateOf(true) }
    var inspectorTab by remember { mutableIntStateOf(0) } // 0 = Bloques, 1 = Inspector, 2 = Jerarquía

    val saveFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { writer ->
                    writer.write(ProjectExchange.exportProjectToJson(project))
                }
                onShowMessage("Archivo del proyecto guardado.")
            } catch (_: Exception) {
                onShowMessage("No se pudo guardar el archivo.")
            }
        }
    }

    val handleExitRequest = {
        if (hasUnsavedChanges) {
            showUnsavedExitDialog = true
        } else {
            onBack()
        }
    }

    BackHandler(onBack = handleExitRequest)

    LaunchedEffect(snackbarMessage) {
        if (snackbarMessage != null) {
            snackbarHostState.showSnackbar(snackbarMessage)
            onClearSnackbar()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    IconButton(
                        onClick = handleExitRequest,
                        modifier = Modifier.testTag("editor_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                title = {
                    Column(
                        modifier = Modifier.clickable { showSceneSettingsSheet = true }
                    ) {
                        Text(
                            text = project.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (project.gravityEnabled) "Escena 2D · Gravedad activa" else "Escena 2D · Sin gravedad",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showSoundStudioSheet = true },
                        modifier = Modifier.testTag("sound_studio_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = "Estudio de sonido e importación de audio"
                        )
                    }

                    IconButton(
                        onClick = { showExportSheet = true },
                        modifier = Modifier.testTag("share_project_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Compartir o exportar proyecto"
                        )
                    }

                    IconButton(
                        onClick = { showSceneSettingsSheet = true },
                        modifier = Modifier.testTag("scene_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Ajustes de escena y gravedad"
                        )
                    }

                    IconButton(
                        onClick = { onSave {} },
                        enabled = !isSaving,
                        modifier = Modifier.testTag("save_project_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (hasUnsavedChanges) {
                                    Badge(containerColor = MaterialTheme.colorScheme.primary)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = stringResource(R.string.save_button)
                            )
                        }
                    }

                    Spacer(Modifier.width(4.dp))

                    Button(
                        onClick = onPlay,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .height(42.dp)
                            .testTag("play_game_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.play_button),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isWide = maxWidth >= 760.dp

            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.15f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SceneCanvasArea(
                            project = project,
                            objects = objects,
                            selectedObjectId = selectedObjectId,
                            snapToGrid = snapToGrid,
                            showGizmos = showGizmos,
                            onToggleSnap = { snapToGrid = !snapToGrid },
                            onToggleGizmos = { showGizmos = !showGizmos },
                            onSelectObject = onSelectObject,
                            onMoveObject = onMoveObject,
                            onAddObjectClick = { showAddObjectSheet = true },
                            onDuplicateSelected = { selectedObjectId?.let(onDuplicateObject) }
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.85f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        InspectorSection(
                            selectedObject = selectedObject,
                            allObjects = objects,
                            inspectorTab = inspectorTab,
                            onTabChange = { inspectorTab = it },
                            onSelectObject = onSelectObject,
                            onUpdateObject = onUpdateObject,
                            onDuplicateObject = onDuplicateObject,
                            onDeleteObject = onDeleteObject,
                            onAddRule = onAddRule,
                            onUpdateRule = onUpdateRule,
                            onDeleteRule = onDeleteRule
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp)
                        .padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SceneCanvasArea(
                        project = project,
                        objects = objects,
                        selectedObjectId = selectedObjectId,
                        snapToGrid = snapToGrid,
                        showGizmos = showGizmos,
                        onToggleSnap = { snapToGrid = !snapToGrid },
                        onToggleGizmos = { showGizmos = !showGizmos },
                        onSelectObject = onSelectObject,
                        onMoveObject = onMoveObject,
                        onAddObjectClick = { showAddObjectSheet = true },
                        onDuplicateSelected = { selectedObjectId?.let(onDuplicateObject) }
                    )

                    InspectorSection(
                        selectedObject = selectedObject,
                        allObjects = objects,
                        inspectorTab = inspectorTab,
                        onTabChange = { inspectorTab = it },
                        onSelectObject = onSelectObject,
                        onUpdateObject = onUpdateObject,
                        onDuplicateObject = onDuplicateObject,
                        onDeleteObject = onDeleteObject,
                        onAddRule = onAddRule,
                        onUpdateRule = onUpdateRule,
                        onDeleteRule = onDeleteRule
                    )
                }
            }
        }
    }

    if (showAddObjectSheet) {
        AddObjectPresetSheet(
            onDismiss = { showAddObjectSheet = false },
            onPickPreset = { preset ->
                onAddPresetObject(preset)
                showAddObjectSheet = false
            }
        )
    }

    if (showSoundStudioSheet) {
        SoundStudioSheet(
            onDismiss = { showSoundStudioSheet = false }
        )
    }

    if (showSceneSettingsSheet) {
        SceneSettingsSheet(
            project = project,
            onDismiss = { showSceneSettingsSheet = false },
            onApply = { title, bg, gravEnabled, gravStrength ->
                onUpdateSceneSettings(title, bg, gravEnabled, gravStrength)
                showSceneSettingsSheet = false
            }
        )
    }

    if (showExportSheet) {
        ExportProjectSheet(
            project = project,
            onDismiss = { showExportSheet = false },
            onShareFile = {
                showExportSheet = false
                ProjectExchange.shareProjectFile(context, project).onFailure {
                    onShowMessage("No se pudo abrir el menú de compartir.")
                }
            },
            onSaveFile = {
                showExportSheet = false
                saveFileLauncher.launch(ProjectExchange.suggestedFileName(project))
            }
        )
    }

    if (showUnsavedExitDialog) {
        AlertDialog(
            onDismissRequest = { showUnsavedExitDialog = false },
            title = { Text("¿Guardar cambios antes de salir?") },
            text = { Text("Has modificado la escena o los bloques de «${project.title}».") },
            confirmButton = {
                Button(
                    onClick = {
                        showUnsavedExitDialog = false
                        onSave { onBack() }
                    }
                ) {
                    Text("Guardar y salir")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showUnsavedExitDialog = false
                        onBack()
                    }
                ) {
                    Text("Salir sin guardar")
                }
            }
        )
    }
}

@Composable
private fun SceneCanvasArea(
    project: GameProject,
    objects: List<GameObject>,
    selectedObjectId: String?,
    snapToGrid: Boolean,
    showGizmos: Boolean,
    onToggleSnap: () -> Unit,
    onToggleGizmos: () -> Unit,
    onSelectObject: (String?) -> Unit,
    onMoveObject: (String, Float, Float) -> Unit,
    onAddObjectClick: () -> Unit,
    onDuplicateSelected: () -> Unit
) {
    val currentObjects by rememberUpdatedState(objects)
    val currentSnap by rememberUpdatedState(snapToGrid)
    var canvasPx by remember { mutableStateOf(IntSize(1000, 600)) }
    var draggingObjectId by remember { mutableStateOf<String?>(null) }
    var dragRawX by remember { mutableStateOf(0f) }
    var dragRawY by remember { mutableStateOf(0f) }

    val sortedForRender = remember(objects) { objects.sortedBy { it.zOrder } }

    Surface(
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 4.dp,
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.5.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(WORLD_WIDTH / WORLD_HEIGHT)
                .clip(RoundedCornerShape(18.dp))
                .onSizeChanged { canvasPx = it }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val wx = (offset.x / canvasPx.width.coerceAtLeast(1)) * WORLD_WIDTH
                        val wy = (offset.y / canvasPx.height.coerceAtLeast(1)) * WORLD_HEIGHT
                        val hit = currentObjects.sortedByDescending { it.zOrder }.firstOrNull { obj ->
                            wx >= obj.x - 10f && wx <= obj.x + obj.width + 10f &&
                                wy >= obj.y - 10f && wy <= obj.y + obj.height + 10f
                        }
                        onSelectObject(hit?.id)
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            val wx = (offset.x / canvasPx.width.coerceAtLeast(1)) * WORLD_WIDTH
                            val wy = (offset.y / canvasPx.height.coerceAtLeast(1)) * WORLD_HEIGHT
                            val hit = currentObjects.sortedByDescending { it.zOrder }.firstOrNull { obj ->
                                wx >= obj.x - 14f && wx <= obj.x + obj.width + 14f &&
                                    wy >= obj.y - 14f && wy <= obj.y + obj.height + 14f
                            }
                            draggingObjectId = hit?.takeIf { !it.locked }?.id
                            if (hit != null) {
                                onSelectObject(hit.id)
                                dragRawX = hit.x
                                dragRawY = hit.y
                            }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val targetId = draggingObjectId ?: return@detectDragGestures
                            val dxWorld = (dragAmount.x / canvasPx.width.coerceAtLeast(1)) * WORLD_WIDTH
                            val dyWorld = (dragAmount.y / canvasPx.height.coerceAtLeast(1)) * WORLD_HEIGHT
                            dragRawX += dxWorld
                            dragRawY += dyWorld
                            val outX = if (currentSnap) ((dragRawX / 20f).roundToInt() * 20f) else dragRawX
                            val outY = if (currentSnap) ((dragRawY / 20f).roundToInt() * 20f) else dragRawY
                            onMoveObject(targetId, outX, outY)
                        },
                        onDragEnd = { draggingObjectId = null },
                        onDragCancel = { draggingObjectId = null }
                    )
                }
        ) {
            val context = LocalContext.current
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawSceneGrid(project.backgroundColorHex)
                sortedForRender.forEach { obj ->
                    val customImg = if (obj.customSpriteId.isNotBlank()) {
                        LocalAssetStore.loadSpriteImageBitmap(context, obj.customSpriteId)
                    } else null
                    drawGameShape(
                        shape = obj.shape,
                        sprite = obj.sprite,
                        colorHex = obj.colorHex,
                        worldX = obj.x,
                        worldY = obj.y,
                        worldW = obj.width,
                        worldH = obj.height,
                        isSelected = obj.id == selectedObjectId,
                        customImage = customImg,
                        rotationDeg = obj.rotationDeg,
                        flipX = obj.flipX,
                        opacity = if (obj.visible) obj.opacity else 0.22f,
                        health = obj.maxHealth,
                        maxHealth = obj.maxHealth,
                        isCameraTarget = obj.isCameraTarget,
                        isSolid = obj.solid,
                        showEditorGizmos = showGizmos
                    )
                }
            }

            Surface(
                color = Color.Black.copy(alpha = 0.45f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = if (snapToGrid) "Imán 20px activo" else "Arrastra objetos en escena",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }

    // Unity Scene Toolbar (Snap, Gizmos, Duplicate)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilterChip(
            selected = snapToGrid,
            onClick = onToggleSnap,
            leadingIcon = { Icon(Icons.Default.GridOn, null, Modifier.size(16.dp)) },
            label = { Text("Imán") },
            modifier = Modifier.testTag("snap_grid_chip")
        )
        FilterChip(
            selected = showGizmos,
            onClick = onToggleGizmos,
            leadingIcon = { Icon(Icons.Default.Visibility, null, Modifier.size(16.dp)) },
            label = { Text("Gizmos") },
            modifier = Modifier.testTag("gizmos_toggle_chip")
        )
        if (selectedObjectId != null) {
            FilledTonalButton(
                onClick = onDuplicateSelected,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier
                    .height(34.dp)
                    .testTag("duplicate_object_button")
            ) {
                Icon(Icons.Default.ContentCopy, null, Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Clonar Prefab", style = MaterialTheme.typography.labelMedium)
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilledTonalButton(
            onClick = onAddObjectClick,
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            modifier = Modifier
                .height(48.dp)
                .testTag("add_object_button")
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Objeto")
        }

        LazyRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(objects, key = { it.id }) { obj ->
                val isSelected = obj.id == selectedObjectId
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    modifier = Modifier
                        .height(48.dp)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                            },
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelectObject(obj.id) }
                        .testTag("object_chip_${obj.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(parseColorHex(obj.colorHex))
                        )
                        Text(
                            text = obj.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                        if (obj.rules.isNotEmpty()) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = "${obj.rules.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InspectorSection(
    selectedObject: GameObject?,
    allObjects: List<GameObject>,
    inspectorTab: Int,
    onTabChange: (Int) -> Unit,
    onSelectObject: (String?) -> Unit,
    onUpdateObject: (GameObject) -> Unit,
    onDuplicateObject: (String) -> Unit,
    onDeleteObject: (String) -> Unit,
    onAddRule: (String, BlockRule) -> Unit,
    onUpdateRule: (String, BlockRule) -> Unit,
    onDeleteRule: (String, String) -> Unit
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(
            selected = inspectorTab == 0,
            onClick = { onTabChange(0) },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
            modifier = Modifier.testTag("tab_blocks"),
            icon = { Icon(Icons.Default.Extension, contentDescription = null, modifier = Modifier.size(16.dp)) }
        ) {
            Text("Bloques (${selectedObject?.rules?.size ?: 0})", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        SegmentedButton(
            selected = inspectorTab == 1,
            onClick = { onTabChange(1) },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
            modifier = Modifier.testTag("tab_properties"),
            icon = { Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp)) }
        ) {
            Text("Inspector", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        SegmentedButton(
            selected = inspectorTab == 2,
            onClick = { onTabChange(2) },
            shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
            modifier = Modifier.testTag("tab_hierarchy"),
            icon = { Icon(Icons.Default.AccountTree, contentDescription = null, modifier = Modifier.size(16.dp)) }
        ) {
            Text("Jerarquía (${allObjects.size})", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }

    if (inspectorTab == 2) {
        UnityHierarchyPanel(
            objects = allObjects,
            selectedObjectId = selectedObject?.id,
            onSelectObject = { onSelectObject(it) },
            onUpdateObject = onUpdateObject,
            onDuplicateObject = onDuplicateObject
        )
        return
    }

    if (selectedObject == null) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Extension,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(34.dp)
                )
                Text(
                    text = "Selecciona o añade un objeto",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Toca cualquier objeto en la escena o en Jerarquía para editar sus componentes y bloques.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    if (inspectorTab == 0) {
        BlockProgrammingPanel(
            selectedObject = selectedObject,
            allObjects = allObjects,
            onAddRule = { rule -> onAddRule(selectedObject.id, rule) },
            onUpdateRule = { rule -> onUpdateRule(selectedObject.id, rule) },
            onDeleteRule = { ruleId -> onDeleteRule(selectedObject.id, ruleId) }
        )
    } else {
        ObjectInspectorPanel(
            obj = selectedObject,
            onUpdate = onUpdateObject,
            onDuplicate = { onDuplicateObject(selectedObject.id) },
            onDelete = { onDeleteObject(selectedObject.id) }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ObjectInspectorPanel(
    obj: GameObject,
    onUpdate: (GameObject) -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    var showRenameDialog by remember { mutableStateOf(false) }
    var showSpriteLibrary by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Header + Tag Component
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(obj.name, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Pos (${obj.x.roundToInt()}, ${obj.y.roundToInt()}) · ${obj.width.roundToInt()}×${obj.height.roundToInt()} · ${obj.rotationDeg.roundToInt()}°",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = { showRenameDialog = true }) {
                        Text("Renombrar")
                    }
                }

                Text("Etiqueta (Tag)", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GameTag.entries.forEach { tagOption ->
                        FilterChip(
                            selected = obj.tag == tagOption,
                            onClick = { onUpdate(obj.copy(tag = tagOption)) },
                            label = { Text(tagOption.labelEs) }
                        )
                    }
                }
            }
        }

        // SpriteRenderer Component
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("SpriteRenderer 2D", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { showSpriteLibrary = true }
                        .testTag("open_sprite_library_button")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(IndigoNight),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(34.dp)) {
                                val customImg = if (obj.customSpriteId.isNotBlank()) {
                                    LocalAssetStore.loadSpriteImageBitmap(context, obj.customSpriteId)
                                } else null
                                drawGameShape(
                                    shape = obj.shape,
                                    sprite = obj.sprite,
                                    colorHex = obj.colorHex,
                                    worldX = 120f,
                                    worldY = 120f,
                                    worldW = 760f,
                                    worldH = 360f,
                                    customImage = customImg,
                                    flipX = obj.flipX
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    obj.customSpriteId.isNotBlank() -> {
                                        val label = obj.customSpriteId.substringAfter("__", obj.customSpriteId)
                                            .substringBeforeLast('.')
                                            .replace('_', ' ')
                                        "Imagen / Sprite: $label"
                                    }
                                    obj.sprite != SpriteType.NONE -> "Sprite: ${obj.sprite.labelEs}"
                                    else -> "Forma: ${obj.shape.labelEs}"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Biblioteca, PNG/JPG, Tileset y Editor 2D",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShapeType.entries.forEach { shapeOption ->
                        FilterChip(
                            selected = obj.customSpriteId.isBlank() && obj.sprite == SpriteType.NONE && obj.shape == shapeOption,
                            onClick = { onUpdate(obj.copy(shape = shapeOption, sprite = SpriteType.NONE, customSpriteId = "")) },
                            label = { Text(shapeOption.labelEs) }
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ObjectColorPalette.forEach { swatch ->
                        val isPicked = obj.colorHex.equals(swatch.hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(parseColorHex(swatch.hex))
                                .border(
                                    width = if (isPicked) 3.dp else 1.dp,
                                    color = if (isPicked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                                    shape = CircleShape
                                )
                                .clickable { onUpdate(obj.copy(colorHex = swatch.hex)) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isPicked) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = swatch.nameEs,
                                    tint = if (swatch.hex == "#F8FAFC") Color.Black else Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Voltear horizontal (Flip X)", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = obj.flipX, onCheckedChange = { onUpdate(obj.copy(flipX = it)) })
                }

                Text("Orden de capa (Sorting Layer): ${obj.zOrder}", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { onUpdate(obj.copy(zOrder = (obj.zOrder - 1).coerceAtLeast(-5))) }) {
                        Icon(Icons.Default.Remove, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Atrás")
                    }
                    OutlinedButton(onClick = { onUpdate(obj.copy(zOrder = (obj.zOrder + 1).coerceAtMost(5))) }) {
                        Icon(Icons.Default.Add, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Adelante")
                    }
                }
            }
        }

        // Transform Component
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Transform", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = obj.width <= 46f && obj.height <= 46f,
                        onClick = { onUpdate(obj.copy(width = 42f, height = 42f)) },
                        label = { Text("Pequeño") }
                    )
                    FilterChip(
                        selected = obj.width in 48f..70f && obj.height in 48f..70f,
                        onClick = { onUpdate(obj.copy(width = 58f, height = 58f)) },
                        label = { Text("Mediano") }
                    )
                    FilterChip(
                        selected = obj.width >= 160f && obj.height <= 40f,
                        onClick = { onUpdate(obj.copy(width = 210f, height = 28f)) },
                        label = { Text("Plataforma") }
                    )
                    FilterChip(
                        selected = obj.width >= 900f,
                        onClick = { onUpdate(obj.copy(width = 1000f, height = 56f)) },
                        label = { Text("Suelo") }
                    )
                }

                Text("Ancho: ${obj.width.roundToInt()}", style = MaterialTheme.typography.labelMedium)
                Slider(value = obj.width, onValueChange = { onUpdate(obj.copy(width = it)) }, valueRange = 28f..1000f)

                Text("Alto: ${obj.height.roundToInt()}", style = MaterialTheme.typography.labelMedium)
                Slider(value = obj.height, onValueChange = { onUpdate(obj.copy(height = it)) }, valueRange = 22f..220f)

                Text("Rotación: ${obj.rotationDeg.roundToInt()}°", style = MaterialTheme.typography.labelMedium)
                Slider(value = obj.rotationDeg, onValueChange = { onUpdate(obj.copy(rotationDeg = it)) }, valueRange = 0f..360f)

                Text("Opacidad: ${(obj.opacity * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
                Slider(value = obj.opacity, onValueChange = { onUpdate(obj.copy(opacity = it)) }, valueRange = 0.1f..1f)
            }
        }

        // Physics 2D, Camera & Gameplay Component
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Rigidbody2D, Collider y Cámara", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Gravedad (Rigidbody2D)", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Cae hasta chocar con un colisionador sólido.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = obj.useGravity, onCheckedChange = { onUpdate(obj.copy(useGravity = it)) })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Colisionador sólido (Collider2D)", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Si está apagado, funciona como Trigger atravesable.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = obj.solid, onCheckedChange = { onUpdate(obj.copy(solid = it)) })
                }

                Text("Rebote (Bounciness): ${(obj.bounciness * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
                Slider(value = obj.bounciness, onValueChange = { onUpdate(obj.copy(bounciness = it)) }, valueRange = 0f..1f)

                Text("Giro continuo (Torque): ${obj.angularSpeed.roundToInt()}°/s", style = MaterialTheme.typography.labelMedium)
                Slider(value = obj.angularSpeed, onValueChange = { onUpdate(obj.copy(angularSpeed = it)) }, valueRange = -180f..180f)

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Cámara sigue a este objeto", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Enfoque suave tipo Cinemachine al jugar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = obj.isCameraTarget, onCheckedChange = { onUpdate(obj.copy(isCameraTarget = it)) })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Vida máxima (HP): ${if (obj.maxHealth == 0) "Desactivada" else "${obj.maxHealth} HP"}", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Muestra una barra de vida flotante al jugar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onUpdate(obj.copy(maxHealth = (obj.maxHealth - 1).coerceAtLeast(0))) }) {
                            Icon(Icons.Default.Remove, contentDescription = "Menos vida")
                        }
                        Text("${obj.maxHealth}", fontWeight = FontWeight.Bold)
                        IconButton(onClick = { onUpdate(obj.copy(maxHealth = (obj.maxHealth + 1).coerceAtMost(10))) }) {
                            Icon(Icons.Default.Add, contentDescription = "Más vida")
                        }
                    }
                }
            }
        }

        // Prefab Actions (Clone & Delete)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onDuplicate,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Clonar")
            }

            OutlinedButton(
                onClick = onDelete,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("delete_object_button"),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Eliminar")
            }
        }
    }

    if (showSpriteLibrary) {
        SpriteLibrarySheet(
            currentSprite = obj.sprite,
            currentCustomSpriteId = obj.customSpriteId,
            currentColorHex = obj.colorHex,
            onSelectSprite = { pickedSprite, suggestedColor ->
                onUpdate(
                    obj.copy(
                        sprite = pickedSprite,
                        customSpriteId = "",
                        colorHex = suggestedColor ?: obj.colorHex
                    )
                )
                showSpriteLibrary = false
            },
            onSelectCustomSprite = { customId ->
                onUpdate(obj.copy(sprite = SpriteType.NONE, customSpriteId = customId))
                showSpriteLibrary = false
            },
            onDismiss = { showSpriteLibrary = false }
        )
    }

    if (showRenameDialog) {
        var nameInput by remember(obj.id) { mutableStateOf(obj.name) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Nombre del objeto") },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { if (it.length <= 28) nameInput = it },
                    singleLine = true,
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdate(obj.copy(name = nameInput))
                        showRenameDialog = false
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddObjectPresetSheet(
    onDismiss: () -> Unit,
    onPickPreset: (ObjectPreset) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Añadir Prefab u Objeto 2D", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Elige un prefab con lógica lista (como Torreta, Bola rebotadora o Perseguidor AI) o una forma básica.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ObjectPreset.entries.forEach { preset ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier
                            .width(106.dp)
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onPickPreset(preset) }
                            .testTag("preset_${preset.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(IndigoNight),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(34.dp)) {
                                    val w = if (preset.shape == ShapeType.PLATFORM) WORLD_WIDTH else WORLD_WIDTH * 0.72f
                                    val h = if (preset.shape == ShapeType.PLATFORM) WORLD_HEIGHT * 0.44f else WORLD_HEIGHT * 0.72f
                                    drawGameShape(
                                        shape = preset.shape,
                                        sprite = preset.sprite,
                                        colorHex = preset.colorHex,
                                        worldX = (WORLD_WIDTH - w) / 2f,
                                        worldY = (WORLD_HEIGHT - h) / 2f,
                                        worldW = w,
                                        worldH = h
                                    )
                                }
                            }
                            Text(
                                text = preset.labelEs,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun SceneSettingsSheet(
    project: GameProject,
    onDismiss: () -> Unit,
    onApply: (title: String, bgHex: String, gravityEnabled: Boolean, gravityStrength: Double) -> Unit
) {
    var title by remember(project.id) { mutableStateOf(project.title) }
    var bgHex by remember(project.id) { mutableStateOf(project.backgroundColorHex) }
    var gravityEnabled by remember(project.id) { mutableStateOf(project.gravityEnabled) }
    var gravityStrength by remember(project.id) { mutableStateOf(project.gravityStrength) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Ajustes de la escena", style = MaterialTheme.typography.headlineSmall)

            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 60) title = it },
                label = { Text("Nombre del proyecto") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Fondo del escenario", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SceneBackgroundPalette.forEach { bg ->
                    val selected = bgHex.equals(bg.hex, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { bgHex = bg.hex },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(parseColorHex(bg.hex))
                            )
                        },
                        label = { Text(bg.nameEs) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Gravedad global", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Hace caer los objetos que tengan gravedad activada.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = gravityEnabled, onCheckedChange = { gravityEnabled = it })
            }

            if (gravityEnabled) {
                Text("Fuerza de gravedad", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Suave" to 0.6, "Normal" to 1.0, "Fuerte" to 1.5).forEach { (label, valDouble) ->
                        FilterChip(
                            selected = kotlin.math.abs(gravityStrength - valDouble) < 0.15,
                            onClick = { gravityStrength = valDouble },
                            label = { Text(label) }
                        )
                    }
                }
            }

            Button(
                onClick = { onApply(title, bgHex, gravityEnabled, gravityStrength) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Aplicar ajustes")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExportProjectSheet(
    project: GameProject,
    onDismiss: () -> Unit,
    onShareFile: () -> Unit,
    onSaveFile: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Exportar y compartir proyecto", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Comparte «${project.title}» como archivo portátil para que otras personas lo abran y jueguen en PlayBloques.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = onShareFile,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("export_share_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Compartir archivo de proyecto")
            }

            OutlinedButton(
                onClick = onSaveFile,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("export_save_file_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Download, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Guardar archivo (.playbloques.json)")
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Nota: Compilar un archivo .apk independiente requiere herramientas de compilación Android SDK fuera del dispositivo, por lo que PlayBloques exporta el archivo editable del juego para importarlo fácilmente.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
