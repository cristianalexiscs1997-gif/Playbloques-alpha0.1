package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.engine.GameEngine
import com.example.engine.GameStatus
import com.example.media.LocalAssetStore
import com.example.model.GameButton
import com.example.model.GameProject
import com.example.model.WORLD_HEIGHT
import com.example.model.WORLD_WIDTH
import com.example.ui.components.drawGameShape
import com.example.ui.components.drawParticles
import com.example.ui.components.drawSceneGrid
import com.example.ui.theme.AmberStar
import com.example.ui.theme.CoralVibrant
import com.example.ui.theme.CyanBlock
import com.example.ui.theme.IndigoNight
import kotlin.math.roundToInt

@Composable
fun PlayGameScreen(
    project: GameProject,
    onBack: (openEditor: Boolean) -> Unit
) {
    BackHandler { onBack(false) }

    val context = LocalContext.current
    val engine = remember(project) { GameEngine(project) }
    var runtimeState by remember(engine) { mutableStateOf(engine.state) }

    // Multi-touch safe button state & direct object touch queue
    val pressedButtons = remember { mutableSetOf<GameButton>() }
    val justPressedQueue = remember { mutableSetOf<GameButton>() }
    val tappedObjectQueue = remember { mutableSetOf<String>() }
    var activePadButtons by remember { mutableStateOf(setOf<GameButton>()) }
    var canvasPx by remember { mutableStateOf(IntSize(1000, 600)) }
    var showStats by remember { mutableStateOf(false) }
    var currentFps by remember { mutableIntStateOf(60) }

    LaunchedEffect(engine) {
        engine.state.soundEventsToPlay.forEach { soundId ->
            LocalAssetStore.playSound(context, soundId)
        }
        var lastFrameNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos != 0L) {
                    val dt = ((frameNanos - lastFrameNanos) / 1_000_000_000.0).toFloat()
                    if (dt > 0.001f) {
                        currentFps = (1f / dt).roundToInt().coerceIn(1, 120)
                    }
                    val pressedCopy = pressedButtons.toSet()
                    val justCopy = justPressedQueue.toSet()
                    val tappedCopy = tappedObjectQueue.toSet()
                    justPressedQueue.clear()
                    tappedObjectQueue.clear()
                    val nextState = engine.step(dt, pressedCopy, justCopy, tappedCopy)
                    runtimeState = nextState
                    nextState.soundEventsToPlay.forEach { soundId ->
                        LocalAssetStore.playSound(context, soundId)
                    }
                }
                lastFrameNanos = frameNanos
            }
        }
    }

    val handlePadPress: (GameButton, Boolean) -> Unit = { button, isDown ->
        if (isDown) {
            if (pressedButtons.add(button)) {
                justPressedQueue.add(button)
            }
        } else {
            pressedButtons.remove(button)
        }
        activePadButtons = pressedButtons.toSet()
    }

    Scaffold(
        containerColor = IndigoNight,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 820.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top HUD
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = { onBack(false) },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                                .testTag("back_to_editor_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver",
                                tint = Color.White
                            )
                        }
                        Text(
                            text = runtimeState.projectTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = AmberStar.copy(alpha = 0.2f),
                            modifier = Modifier.border(
                                width = 1.dp,
                                color = AmberStar.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(14.dp)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = AmberStar,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Puntos: ${runtimeState.score}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    modifier = Modifier.testTag("score_hud_text")
                                )
                            }
                        }

                        IconButton(
                            onClick = { showStats = !showStats },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (showStats) CyanBlock.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.12f))
                                .testTag("toggle_stats_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.QueryStats,
                                contentDescription = "Estadísticas del motor",
                                tint = Color.White
                            )
                        }

                        IconButton(
                            onClick = {
                                pressedButtons.clear()
                                justPressedQueue.clear()
                                tappedObjectQueue.clear()
                                activePadButtons = emptySet()
                                engine.reset(project)
                                runtimeState = engine.state
                                runtimeState.soundEventsToPlay.forEach { soundId ->
                                    LocalAssetStore.playSound(context, soundId)
                                }
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                                .testTag("restart_game_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reiniciar partida",
                                tint = Color.White
                            )
                        }
                    }
                }

                // Live 2D Stage with Follow Camera, Shake, Particles & Direct Tap Input
                val camTarget = runtimeState.objects.firstOrNull { it.alive && it.isCameraTarget }
                val camZoom = if (camTarget != null) 1.12f else 1.0f

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(WORLD_WIDTH / WORLD_HEIGHT)
                            .clip(RoundedCornerShape(20.dp))
                            .border(
                                width = 2.dp,
                                color = Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .onSizeChanged { canvasPx = it }
                            .pointerInput(camZoom) {
                                detectTapGestures { offset ->
                                    val w = canvasPx.width.coerceAtLeast(1).toFloat()
                                    val h = canvasPx.height.coerceAtLeast(1).toFloat()
                                    val scaleX = w / WORLD_WIDTH
                                    val scaleY = h / WORLD_HEIGHT
                                    val target = runtimeState.objects.firstOrNull { it.alive && it.isCameraTarget }
                                    val (camShiftX, camShiftY) = if (target != null && camZoom > 1.0f) {
                                        val desiredTx = -(target.x + target.width / 2f) * scaleX * camZoom + w / 2f
                                        val desiredTy = -(target.y + target.height / 2f) * scaleY * camZoom + h / 2f
                                        desiredTx.coerceIn(w * (1f - camZoom), 0f) to desiredTy.coerceIn(h * (1f - camZoom), 0f)
                                    } else 0f to 0f

                                    val wx = ((offset.x - camShiftX) / (scaleX * camZoom))
                                    val wy = ((offset.y - camShiftY) / (scaleY * camZoom))
                                    val hit = runtimeState.objects
                                        .filter { it.alive && it.visible }
                                        .sortedByDescending { it.zOrder }
                                        .firstOrNull { obj ->
                                            wx >= obj.x - 10f && wx <= obj.x + obj.width + 10f &&
                                                wy >= obj.y - 10f && wy <= obj.y + obj.height + 10f
                                        }
                                    if (hit != null) {
                                        tappedObjectQueue.add(hit.id)
                                    }
                                }
                            }
                    ) {
                        val scaleX = size.width / WORLD_WIDTH
                        val scaleY = size.height / WORLD_HEIGHT
                        val (camShiftX, camShiftY) = if (camTarget != null && camZoom > 1.0f) {
                            val desiredTx = -(camTarget.x + camTarget.width / 2f) * scaleX * camZoom + size.width / 2f
                            val desiredTy = -(camTarget.y + camTarget.height / 2f) * scaleY * camZoom + size.height / 2f
                            desiredTx.coerceIn(size.width * (1f - camZoom), 0f) to desiredTy.coerceIn(size.height * (1f - camZoom), 0f)
                        } else 0f to 0f

                        val shakePxX = runtimeState.cameraShakeX * scaleX
                        val shakePxY = runtimeState.cameraShakeY * scaleY

                        withTransform({
                            translate(left = camShiftX + shakePxX, top = camShiftY + shakePxY)
                            if (camZoom != 1.0f) {
                                scale(scaleX = camZoom, scaleY = camZoom, pivot = androidx.compose.ui.geometry.Offset.Zero)
                            }
                        }) {
                            drawSceneGrid(runtimeState.backgroundColorHex)
                            runtimeState.objects
                                .filter { it.alive && it.visible }
                                .sortedBy { it.zOrder }
                                .forEach { obj ->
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
                                        isSelected = false,
                                        customImage = customImg,
                                        rotationDeg = obj.rotationDeg,
                                        flipX = obj.flipX,
                                        opacity = obj.opacity,
                                        isHitFlash = obj.hitFlashTimer > 0f,
                                        health = obj.health,
                                        maxHealth = obj.maxHealth
                                    )
                                }
                            drawParticles(runtimeState.particles)
                        }
                    }

                    if (showStats) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "FPS: $currentFps · Obj: ${runtimeState.objects.count { it.alive }} · Partículas: ${runtimeState.particles.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF06B6D4),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Victory Modal Overlay
                    androidx.compose.animation.AnimatedVisibility(
                        visible = runtimeState.status == GameStatus.WON,
                        enter = fadeIn() + scaleIn(initialScale = 0.85f)
                    ) {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                            modifier = Modifier
                                .widthIn(max = 340.dp)
                                .padding(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = AmberStar.copy(alpha = 0.2f),
                                    modifier = Modifier.size(64.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.EmojiEvents,
                                            contentDescription = "¡Victoria!",
                                            tint = AmberStar,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "¡Has ganado!",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "Puntuación final: ${runtimeState.score}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Spacer(Modifier.height(4.dp))

                                Button(
                                    onClick = {
                                        pressedButtons.clear()
                                        justPressedQueue.clear()
                                        activePadButtons = emptySet()
                                        engine.reset(project)
                                        runtimeState = engine.state
                                        runtimeState.soundEventsToPlay.forEach { soundId ->
                                            LocalAssetStore.playSound(context, soundId)
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("play_again_button"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Jugar de nuevo")
                                }

                                OutlinedButton(
                                    onClick = { onBack(true) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("win_edit_button"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Editar juego")
                                }
                            }
                        }
                    }
                }

                // Multi-touch Arcade Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left D-Pad (Left / Right)
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        ArcadePadButton(
                            button = GameButton.LEFT,
                            icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            label = "Izquierda",
                            accentColor = CyanBlock,
                            isPressed = GameButton.LEFT in activePadButtons,
                            onPressChange = { handlePadPress(GameButton.LEFT, it) },
                            modifier = Modifier.testTag("pad_left")
                        )
                        ArcadePadButton(
                            button = GameButton.RIGHT,
                            icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            label = "Derecha",
                            accentColor = CyanBlock,
                            isPressed = GameButton.RIGHT in activePadButtons,
                            onPressChange = { handlePadPress(GameButton.RIGHT, it) },
                            modifier = Modifier.testTag("pad_right")
                        )
                    }

                    // Right Action Buttons (B Action, A Jump)
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        ArcadePadButton(
                            button = GameButton.ACTION,
                            icon = Icons.Default.Star,
                            label = "B",
                            accentColor = AmberStar,
                            isPressed = GameButton.ACTION in activePadButtons,
                            onPressChange = { handlePadPress(GameButton.ACTION, it) },
                            modifier = Modifier.testTag("pad_action")
                        )
                        ArcadePadButton(
                            button = GameButton.JUMP,
                            icon = Icons.Default.ArrowUpward,
                            label = "Saltar A",
                            accentColor = CoralVibrant,
                            isPressed = GameButton.JUMP in activePadButtons,
                            onPressChange = { handlePadPress(GameButton.JUMP, it) },
                            modifier = Modifier.testTag("pad_jump")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ArcadePadButton(
    button: GameButton,
    icon: ImageVector,
    label: String,
    accentColor: Color,
    isPressed: Boolean,
    onPressChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (isPressed) accentColor else accentColor.copy(alpha = 0.24f)
    val border = if (isPressed) Color.White else accentColor.copy(alpha = 0.75f)

    Box(
        modifier = modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(bg)
            .border(width = 2.dp, color = border, shape = CircleShape)
            .pointerInput(button) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onPressChange(true)
                    waitForUpOrCancellation()
                    onPressChange(false)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
            Text(
                text = button.shortLabel,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.9f),
                fontWeight = FontWeight.Bold
            )
        }
    }
}
