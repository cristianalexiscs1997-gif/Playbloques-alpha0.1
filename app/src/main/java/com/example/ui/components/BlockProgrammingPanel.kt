package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ControlCamera
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.media.LocalAssetStore
import com.example.model.ActionType
import com.example.model.BlockRule
import com.example.model.DestroyTarget
import com.example.model.GameButton
import com.example.model.GameObject
import com.example.model.GameTag
import com.example.model.JumpPower
import com.example.model.MoveDirection
import com.example.model.MoveSpeed
import com.example.model.ParticlePreset
import com.example.model.TeleportDestination
import com.example.model.TriggerType
import com.example.ui.theme.CyanBlock
import com.example.ui.theme.EmeraldAction
import java.util.UUID

@Composable
fun BlockProgrammingPanel(
    selectedObject: GameObject,
    allObjects: List<GameObject>,
    onAddRule: (BlockRule) -> Unit,
    onUpdateRule: (BlockRule) -> Unit,
    onDeleteRule: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingRule by remember { mutableStateOf<BlockRule?>(null) }
    var isCreatingNew by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Button(
            onClick = {
                isCreatingNew = true
                editingRule = BlockRule.defaultFor(
                    trigger = TriggerType.ON_BUTTON,
                    action = ActionType.MOVE,
                    sceneObjects = allObjects,
                    selfId = selectedObject.id
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("add_block_button"),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Añadir bloque «Cuando… entonces…»")
        }

        if (selectedObject.rules.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "«${selectedObject.name}» aún no tiene bloques",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Pulsa el botón de arriba para programar movimientos, temporizadores, partículas, disparos, salud y más.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            selectedObject.rules.forEach { rule ->
                BlockRuleCard(
                    rule = rule,
                    sceneObjects = allObjects,
                    onTapConfigure = {
                        isCreatingNew = false
                        editingRule = rule
                    },
                    onDelete = { onDeleteRule(rule.id) }
                )
            }
        }
    }

    editingRule?.let { currentRule ->
        BlockConfigSheet(
            initialRule = currentRule,
            isNew = isCreatingNew,
            selfObject = selectedObject,
            sceneObjects = allObjects,
            onDismiss = { editingRule = null },
            onSave = { savedRule ->
                if (isCreatingNew) {
                    onAddRule(savedRule.copy(id = UUID.randomUUID().toString().take(8)))
                } else {
                    onUpdateRule(savedRule)
                }
                editingRule = null
            }
        )
    }
}

@Composable
private fun BlockRuleCard(
    rule: BlockRule,
    sceneObjects: List<GameObject>,
    onTapConfigure: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onTapConfigure)
            .testTag("rule_card_${rule.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CyanBlock.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "CUANDO",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = CyanBlock
                    )
                    Text(
                        text = rule.triggerDisplayEs(sceneObjects),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(EmeraldAction.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "ENTONCES",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldAction
                    )
                    Text(
                        text = rule.actionDisplayEs(sceneObjects),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_rule_${rule.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Quitar bloque",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun BlockConfigSheet(
    initialRule: BlockRule,
    isNew: Boolean,
    selfObject: GameObject,
    sceneObjects: List<GameObject>,
    onDismiss: () -> Unit,
    onSave: (BlockRule) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var triggerType by remember(initialRule) { mutableStateOf(initialRule.triggerType) }
    var triggerParam by remember(initialRule) { mutableStateOf(initialRule.triggerParam) }
    var actionType by remember(initialRule) { mutableStateOf(initialRule.actionType) }
    var actionParam by remember(initialRule) { mutableStateOf(initialRule.actionParam) }
    var showSoundPicker by remember { mutableStateOf(false) }

    val otherObjects = remember(sceneObjects, selfObject.id) {
        sceneObjects.filter { it.id != selfObject.id }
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isNew) "Nuevo bloque visual" else "Configurar bloque",
                    style = MaterialTheme.typography.headlineSmall
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar")
                }
            }

            // 1. EVENTO (CUANDO...)
            Text(
                text = "1. Elige el evento (CUANDO…)",
                style = MaterialTheme.typography.titleMedium,
                color = CyanBlock
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TriggerType.entries.forEach { option ->
                    val selected = triggerType == option
                    val icon = when (option) {
                        TriggerType.ON_START -> Icons.Default.PlayCircleOutline
                        TriggerType.ON_BUTTON -> Icons.Default.Gamepad
                        TriggerType.ON_COLLIDE -> Icons.Default.TouchApp
                        TriggerType.ON_TIMER -> Icons.Default.Timer
                        TriggerType.ON_TAP_OBJECT -> Icons.Default.MyLocation
                        TriggerType.ON_HEALTH_ZERO -> Icons.Default.FavoriteBorder
                    }
                    SelectableOptionRow(
                        icon = icon,
                        title = option.labelEs,
                        subtitle = option.subtitleEs,
                        selected = selected,
                        accentColor = CyanBlock,
                        onClick = {
                            triggerType = option
                            triggerParam = when (option) {
                                TriggerType.ON_START, TriggerType.ON_TAP_OBJECT, TriggerType.ON_HEALTH_ZERO -> ""
                                TriggerType.ON_BUTTON -> GameButton.fromRaw(triggerParam).name
                                TriggerType.ON_COLLIDE -> {
                                    if (triggerParam.startsWith("TAG:") || otherObjects.any { it.id == triggerParam }) {
                                        triggerParam
                                    } else {
                                        otherObjects.firstOrNull()?.id ?: "ANY"
                                    }
                                }
                                TriggerType.ON_TIMER -> triggerParam.toFloatOrNull()?.toString() ?: "1.5"
                            }
                        }
                    )
                }
            }

            when (triggerType) {
                TriggerType.ON_BUTTON -> {
                    Text("¿Qué botón?", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GameButton.entries.forEach { btn ->
                            FilterChip(
                                selected = GameButton.fromRaw(triggerParam) == btn,
                                onClick = { triggerParam = btn.name },
                                label = { Text(btn.labelEs) }
                            )
                        }
                    }
                }

                TriggerType.ON_COLLIDE -> {
                    Text("¿Con qué objeto o etiqueta choca?", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = triggerParam == "ANY" || triggerParam.isBlank(),
                            onClick = { triggerParam = "ANY" },
                            label = { Text("Cualquier objeto") }
                        )
                        GameTag.entries.filter { it != GameTag.NONE }.forEach { tag ->
                            val tagKey = "TAG:${tag.name}"
                            FilterChip(
                                selected = triggerParam == tagKey,
                                onClick = { triggerParam = tagKey },
                                label = { Text("Etiqueta: ${tag.labelEs}") }
                            )
                        }
                        otherObjects.forEach { obj ->
                            FilterChip(
                                selected = triggerParam == obj.id,
                                onClick = { triggerParam = obj.id },
                                label = { Text(obj.name) }
                            )
                        }
                    }
                }

                TriggerType.ON_TIMER -> {
                    val curSec = triggerParam.toFloatOrNull() ?: 1.5f
                    Text("Intervalo de repetición:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(0.5f, 1.0f, 1.5f, 2.0f, 3.0f, 5.0f).forEach { sec ->
                            FilterChip(
                                selected = kotlin.math.abs(curSec - sec) < 0.05f,
                                onClick = { triggerParam = sec.toString() },
                                label = { Text("${sec}s") }
                            )
                        }
                    }
                }

                TriggerType.ON_START, TriggerType.ON_TAP_OBJECT, TriggerType.ON_HEALTH_ZERO -> Unit
            }

            HorizontalDivider()

            // 2. ACCIÓN (ENTONCES...)
            Text(
                text = "2. Elige la acción (ENTONCES…)",
                style = MaterialTheme.typography.titleMedium,
                color = EmeraldAction
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionType.entries.forEach { option ->
                    val selected = actionType == option
                    val icon = when (option) {
                        ActionType.MOVE -> Icons.Default.ArrowDownward
                        ActionType.JUMP -> Icons.Default.Bolt
                        ActionType.FOLLOW_TARGET -> Icons.Default.MyLocation
                        ActionType.SPAWN_OBJECT -> Icons.Default.RocketLaunch
                        ActionType.SPAWN_PARTICLES -> Icons.Default.AutoAwesome
                        ActionType.CAMERA_SHAKE -> Icons.Default.Vibration
                        ActionType.DAMAGE_TARGET -> Icons.Default.FavoriteBorder
                        ActionType.TELEPORT -> Icons.Default.ControlCamera
                        ActionType.TOGGLE_VISIBILITY -> Icons.Default.Visibility
                        ActionType.DESTROY -> Icons.Default.DeleteOutline
                        ActionType.ADD_SCORE -> Icons.Default.Add
                        ActionType.PLAY_SOUND -> Icons.Default.VolumeUp
                        ActionType.WIN -> Icons.Default.EmojiEvents
                        ActionType.RESTART -> Icons.Default.Refresh
                    }
                    SelectableOptionRow(
                        icon = icon,
                        title = option.labelEs,
                        subtitle = option.subtitleEs,
                        selected = selected,
                        accentColor = EmeraldAction,
                        onClick = {
                            actionType = option
                            actionParam = when (option) {
                                ActionType.MOVE -> "${MoveDirection.RIGHT.name}:${MoveSpeed.NORMAL.name}"
                                ActionType.JUMP -> JumpPower.HIGH.name
                                ActionType.FOLLOW_TARGET -> "TAG:${GameTag.PLAYER.name}"
                                ActionType.SPAWN_OBJECT -> "${MoveDirection.RIGHT.name}:FIREBALL"
                                ActionType.SPAWN_PARTICLES -> ParticlePreset.SPARKS.name
                                ActionType.CAMERA_SHAKE -> ""
                                ActionType.DAMAGE_TARGET -> DestroyTarget.OTHER.name
                                ActionType.TELEPORT -> TeleportDestination.START.name
                                ActionType.TOGGLE_VISIBILITY -> ""
                                ActionType.DESTROY -> DestroyTarget.SELF.name
                                ActionType.ADD_SCORE -> "10"
                                ActionType.PLAY_SOUND -> {
                                    LocalAssetStore.listCustomSounds(context).firstOrNull()?.id.orEmpty()
                                }
                                ActionType.WIN -> ""
                                ActionType.RESTART -> ""
                            }
                        }
                    )
                }
            }

            when (actionType) {
                ActionType.MOVE -> {
                    val tempRule = BlockRule(actionType = actionType, actionParam = actionParam)
                    val curDir = tempRule.parseMoveDirection()
                    val curSpeed = tempRule.parseMoveSpeed()

                    Text("Dirección:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MoveDirection.entries.forEach { dir ->
                            FilterChip(
                                selected = curDir == dir,
                                onClick = { actionParam = "${dir.name}:${curSpeed.name}" },
                                label = { Text(dir.labelEs) }
                            )
                        }
                    }

                    Text("Velocidad:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MoveSpeed.entries.forEach { spd ->
                            FilterChip(
                                selected = curSpeed == spd,
                                onClick = { actionParam = "${curDir.name}:${spd.name}" },
                                label = { Text(spd.labelEs) }
                            )
                        }
                    }
                }

                ActionType.JUMP -> {
                    val curPower = JumpPower.fromRaw(actionParam)
                    Text("Altura del salto:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        JumpPower.entries.forEach { power ->
                            FilterChip(
                                selected = curPower == power,
                                onClick = { actionParam = power.name },
                                label = { Text(power.labelEs) }
                            )
                        }
                    }
                }

                ActionType.FOLLOW_TARGET -> {
                    Text("¿A quién perseguir?", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(GameTag.PLAYER, GameTag.COIN, GameTag.GOAL).forEach { tag ->
                            val key = "TAG:${tag.name}"
                            FilterChip(
                                selected = actionParam == key,
                                onClick = { actionParam = key },
                                label = { Text("Etiqueta: ${tag.labelEs}") }
                            )
                        }
                        otherObjects.forEach { obj ->
                            FilterChip(
                                selected = actionParam == obj.id,
                                onClick = { actionParam = obj.id },
                                label = { Text(obj.name) }
                            )
                        }
                    }
                }

                ActionType.SPAWN_OBJECT -> {
                    val tempRule = BlockRule(actionType = actionType, actionParam = actionParam)
                    val curDir = tempRule.parseSpawnDirection()
                    val curKind = tempRule.parseSpawnPresetKind()
                    Text("¿Qué generar?", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("FIREBALL" to "Proyectil", "COIN" to "Moneda", "SLIME" to "Enemigo").forEach { (k, label) ->
                            FilterChip(
                                selected = curKind == k,
                                onClick = { actionParam = "${curDir.name}:$k" },
                                label = { Text(label) }
                            )
                        }
                    }
                    Text("Dirección de disparo:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MoveDirection.entries.forEach { dir ->
                            FilterChip(
                                selected = curDir == dir,
                                onClick = { actionParam = "${dir.name}:$curKind" },
                                label = { Text(dir.labelEs) }
                            )
                        }
                    }
                }

                ActionType.SPAWN_PARTICLES -> {
                    val curPreset = ParticlePreset.fromRaw(actionParam)
                    Text("Estilo de partículas:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ParticlePreset.entries.forEach { preset ->
                            FilterChip(
                                selected = curPreset == preset,
                                onClick = { actionParam = preset.name },
                                label = { Text(preset.labelEs) }
                            )
                        }
                    }
                }

                ActionType.TELEPORT -> {
                    val curDest = TeleportDestination.fromRaw(actionParam)
                    Text("Destino del teletransporte:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TeleportDestination.entries.forEach { dest ->
                            FilterChip(
                                selected = curDest == dest,
                                onClick = { actionParam = dest.name },
                                label = { Text(dest.labelEs) }
                            )
                        }
                    }
                }

                ActionType.DESTROY, ActionType.DAMAGE_TARGET -> {
                    val curTarget = DestroyTarget.fromRaw(actionParam)
                    Text(
                        if (actionType == ActionType.DESTROY) "¿Qué objeto destruir?" else "¿A quién quitar 1 HP?",
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DestroyTarget.entries.forEach { target ->
                            FilterChip(
                                selected = curTarget == target,
                                onClick = { actionParam = target.name },
                                label = { Text(target.labelEs) }
                            )
                        }
                    }
                }

                ActionType.ADD_SCORE -> {
                    val curDelta = actionParam.toIntOrNull() ?: 10
                    Text("Puntos a sumar:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1, 5, 10, 25, -5).forEach { pts ->
                            val sign = if (pts >= 0) "+" else ""
                            FilterChip(
                                selected = curDelta == pts,
                                onClick = { actionParam = pts.toString() },
                                label = { Text("$sign$pts pts") }
                            )
                        }
                    }
                }

                ActionType.PLAY_SOUND -> {
                    val availableSounds = remember(showSoundPicker) {
                        LocalAssetStore.listCustomSounds(context)
                    }
                    Text("Sonido a reproducir:", style = MaterialTheme.typography.labelLarge)
                    if (availableSounds.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            availableSounds.forEach { sound ->
                                FilterChip(
                                    selected = actionParam == sound.id,
                                    onClick = {
                                        actionParam = sound.id
                                        LocalAssetStore.playSound(context, sound.id)
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                    },
                                    label = { Text(sound.name) }
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Aún no hay sonidos guardados. Importa un audio o crea un efecto en el Estudio de Sonido.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(
                        onClick = { showSoundPicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Importar o crear sonido")
                    }
                }

                ActionType.CAMERA_SHAKE, ActionType.TOGGLE_VISIBILITY, ActionType.WIN, ActionType.RESTART -> Unit
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = {
                    onSave(
                        initialRule.copy(
                            triggerType = triggerType,
                            triggerParam = triggerParam,
                            actionType = actionType,
                            actionParam = actionParam
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_block_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(if (isNew) "Añadir bloque" else "Guardar cambios")
            }
        }
    }

    if (showSoundPicker) {
        SoundStudioSheet(
            selectedSoundId = actionParam,
            onSelectSound = { entry ->
                actionParam = entry.id
                showSoundPicker = false
            },
            onDismiss = { showSoundPicker = false }
        )
    }
}

@Composable
private fun SelectableOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accentColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
