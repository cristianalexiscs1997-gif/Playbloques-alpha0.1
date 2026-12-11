package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ProjectExchange
import com.example.data.ProjectRepository
import com.example.model.ActionType
import com.example.model.BlockRule
import com.example.model.DestroyTarget
import com.example.model.GameButton
import com.example.model.GameObject
import com.example.model.GameProject
import com.example.model.GameTag
import com.example.model.JumpPower
import com.example.model.MoveDirection
import com.example.model.MoveSpeed
import com.example.model.ParticlePreset
import com.example.model.SampleProjects
import com.example.model.ShapeType
import com.example.model.SpriteType
import com.example.model.TriggerType
import com.example.model.WORLD_HEIGHT
import com.example.model.WORLD_WIDTH
import com.google.firebase.firestore.FirebaseFirestoreException
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class StudioScreen {
    PROJECTS,
    EDITOR,
    PLAY
}

enum class ObjectPreset(
    val labelEs: String,
    val defaultName: String,
    val tag: GameTag,
    val shape: ShapeType,
    val sprite: SpriteType,
    val colorHex: String,
    val width: Float,
    val height: Float,
    val useGravity: Boolean,
    val solid: Boolean,
    val bounciness: Float = 0f,
    val angularSpeed: Float = 0f,
    val maxHealth: Int = 0,
    val isCameraTarget: Boolean = false
) {
    HERO("Héroe Robot", "Héroe", GameTag.PLAYER, ShapeType.SQUARE, SpriteType.HERO_BOT, "#FF5A36", 56f, 56f, true, true, maxHealth = 3, isCameraTarget = true),
    PLATFORM("Plataforma", "Plataforma", GameTag.GROUND, ShapeType.PLATFORM, SpriteType.BRICK_WALL, "#06B6D4", 200f, 28f, false, true),
    COIN("Moneda", "Moneda", GameTag.COIN, ShapeType.STAR, SpriteType.COIN, "#F59E0B", 44f, 44f, false, false, angularSpeed = 45f),
    HAZARD("Pinchos", "Pincho", GameTag.HAZARD, ShapeType.TRIANGLE, SpriteType.SPIKES, "#F43F5E", 48f, 48f, false, false),
    GOAL("Bandera Meta", "Meta", GameTag.GOAL, ShapeType.STAR, SpriteType.FLAG, "#10B981", 58f, 58f, false, false),
    ENEMY("Slime Patrulla", "Slime", GameTag.ENEMY, ShapeType.CIRCLE, SpriteType.SLIME, "#8B5CF6", 46f, 46f, false, false),
    CHASER("Perseguidor AI", "Cazador", GameTag.ENEMY, ShapeType.CIRCLE, SpriteType.KNIGHT, "#F97316", 48f, 48f, false, false, maxHealth = 2),
    TURRET("Torreta / Cañón", "Torreta", GameTag.HAZARD, ShapeType.SQUARE, SpriteType.ROCKET, "#EF4444", 50f, 50f, false, true),
    BOUNCY_BALL("Bola Rebotadora", "Bola", GameTag.NONE, ShapeType.CIRCLE, SpriteType.GEM, "#06B6D4", 48f, 48f, true, true, bounciness = 0.85f),
    TOUCH_BTN("Botón Táctil", "Botón", GameTag.NONE, ShapeType.SQUARE, SpriteType.PORTAL, "#8B5CF6", 56f, 56f, false, false),
    SQUARE("Cuadrado", "Cubo", GameTag.NONE, ShapeType.SQUARE, SpriteType.NONE, "#06B6D4", 56f, 56f, true, true),
    CIRCLE("Círculo", "Esfera", GameTag.NONE, ShapeType.CIRCLE, SpriteType.NONE, "#F59E0B", 52f, 52f, true, true)
}

class StudioViewModel(
    private val repository: ProjectRepository,
    private val currentUserId: String
) : ViewModel() {

    private var didAutoSeedExample = false

    val projectsState: StateFlow<UiState<List<GameProject>>> = repository
        .observeProjects(currentUserId)
        .onEach { list ->
            if (list.isEmpty() && !didAutoSeedExample) {
                didAutoSeedExample = true
                repository.createExampleProjectForUser()
            }
        }
        .map<List<GameProject>, UiState<List<GameProject>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing projects", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Error al cargar los proyectos"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    private val _screen = MutableStateFlow(StudioScreen.PROJECTS)
    val screen: StateFlow<StudioScreen> = _screen.asStateFlow()

    private val _activeProject = MutableStateFlow<GameProject?>(null)
    val activeProject: StateFlow<GameProject?> = _activeProject.asStateFlow()

    private val _selectedObjectId = MutableStateFlow<String?>(null)
    val selectedObjectId: StateFlow<String?> = _selectedObjectId.asStateFlow()

    private val _hasUnsavedChanges = MutableStateFlow(false)
    val hasUnsavedChanges: StateFlow<Boolean> = _hasUnsavedChanges.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private var returnFromPlayTo: StudioScreen = StudioScreen.EDITOR

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun openProjectInEditor(project: GameProject) {
        _activeProject.value = project
        _selectedObjectId.value = project.parsedObjects().lastOrNull()?.id
        _hasUnsavedChanges.value = false
        _screen.value = StudioScreen.EDITOR
    }

    fun playFromProjectCard(project: GameProject) {
        _activeProject.value = project
        _selectedObjectId.value = project.parsedObjects().lastOrNull()?.id
        _hasUnsavedChanges.value = false
        returnFromPlayTo = StudioScreen.PROJECTS
        _screen.value = StudioScreen.PLAY
    }

    fun enterPlayMode() {
        if (_activeProject.value == null) return
        returnFromPlayTo = StudioScreen.EDITOR
        _screen.value = StudioScreen.PLAY
    }

    fun exitPlayMode(toEditor: Boolean = false) {
        _screen.value = if (toEditor) StudioScreen.EDITOR else returnFromPlayTo
    }

    fun exitEditorToProjects() {
        _screen.value = StudioScreen.PROJECTS
    }

    fun createBlankProject(title: String) {
        viewModelScope.launch {
            _isSaving.value = true
            val draft = SampleProjects.createBlankProject(currentUserId, title)
            val result = repository.createProject(draft)
            _isSaving.value = false
            result.onSuccess { newId ->
                val created = draft.copy(id = newId)
                openProjectInEditor(created)
                _snackbarMessage.value = "Proyecto creado"
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "No se pudo crear el proyecto"
            }
        }
    }

    fun createExampleProject() {
        viewModelScope.launch {
            _isSaving.value = true
            val draft = SampleProjects.createEditableExampleProject(currentUserId)
            val result = repository.createProject(draft)
            _isSaving.value = false
            result.onSuccess { newId ->
                val created = draft.copy(id = newId)
                openProjectInEditor(created)
                _snackbarMessage.value = "Juego de ejemplo listo para editar"
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "No se pudo crear el juego de ejemplo"
            }
        }
    }

    fun importProjectFromJson(jsonText: String) {
        viewModelScope.launch {
            val parsed = ProjectExchange.importProjectFromJson(jsonText, currentUserId)
            parsed.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Archivo de proyecto inválido"
            }.onSuccess { imported ->
                _isSaving.value = true
                val result = repository.createProject(imported)
                _isSaving.value = false
                result.onSuccess { newId ->
                    openProjectInEditor(imported.copy(id = newId))
                    _snackbarMessage.value = "Proyecto importado correctamente"
                }.onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: "No se pudo guardar el proyecto importado"
                }
            }
        }
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            val result = repository.deleteProject(projectId)
            result.onSuccess {
                if (_activeProject.value?.id == projectId) {
                    _activeProject.value = null
                    _screen.value = StudioScreen.PROJECTS
                }
                _snackbarMessage.value = "Proyecto eliminado"
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "No se pudo eliminar"
            }
        }
    }

    fun saveActiveProject(onSaved: () -> Unit = {}) {
        val current = _activeProject.value ?: return
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.saveProject(current)
            _isSaving.value = false
            result.onSuccess {
                _hasUnsavedChanges.value = false
                _snackbarMessage.value = "Proyecto guardado"
                onSaved()
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Error al guardar el proyecto"
            }
        }
    }

    fun selectObject(objectId: String?) {
        _selectedObjectId.value = objectId
    }

    fun addObjectFromPreset(preset: ObjectPreset) {
        val current = _activeProject.value ?: return
        val existingObjects = current.parsedObjects()
        if (existingObjects.size >= 40) {
            _snackbarMessage.value = "Máximo 40 objetos en la escena"
            return
        }
        val countSame = existingObjects.count { it.name.startsWith(preset.defaultName) }
        val finalName = if (countSame == 0) preset.defaultName else "${preset.defaultName} ${countSame + 1}"
        val newId = "obj_${UUID.randomUUID().toString().take(6)}"

        val offsetStep = (existingObjects.size % 5) * 35f
        val spawnX = ((WORLD_WIDTH - preset.width) / 2f - 70f + offsetStep)
            .coerceIn(0f, (WORLD_WIDTH - preset.width).coerceAtLeast(0f))
        val spawnY = ((WORLD_HEIGHT - preset.height) / 2f - 40f + offsetStep)
            .coerceIn(0f, (WORLD_HEIGHT - preset.height).coerceAtLeast(0f))

        val initialRules = when (preset) {
            ObjectPreset.COIN -> listOf(
                BlockRule(
                    triggerType = TriggerType.ON_COLLIDE,
                    triggerParam = "TAG:${GameTag.PLAYER.name}",
                    actionType = ActionType.DESTROY,
                    actionParam = DestroyTarget.SELF.name
                ),
                BlockRule(
                    triggerType = TriggerType.ON_COLLIDE,
                    triggerParam = "TAG:${GameTag.PLAYER.name}",
                    actionType = ActionType.SPAWN_PARTICLES,
                    actionParam = ParticlePreset.SPARKS.name
                )
            )
            ObjectPreset.ENEMY -> listOf(
                BlockRule(
                    triggerType = TriggerType.ON_START,
                    triggerParam = "",
                    actionType = ActionType.MOVE,
                    actionParam = "${MoveDirection.LEFT.name}:${MoveSpeed.SLOW.name}"
                )
            )
            ObjectPreset.CHASER -> listOf(
                BlockRule(
                    triggerType = TriggerType.ON_START,
                    triggerParam = "",
                    actionType = ActionType.FOLLOW_TARGET,
                    actionParam = "TAG:${GameTag.PLAYER.name}"
                )
            )
            ObjectPreset.TURRET -> listOf(
                BlockRule(
                    triggerType = TriggerType.ON_TIMER,
                    triggerParam = "2.0",
                    actionType = ActionType.SPAWN_OBJECT,
                    actionParam = "${MoveDirection.LEFT.name}:FIREBALL"
                )
            )
            ObjectPreset.TOUCH_BTN -> listOf(
                BlockRule(
                    triggerType = TriggerType.ON_TAP_OBJECT,
                    triggerParam = "",
                    actionType = ActionType.ADD_SCORE,
                    actionParam = "10"
                ),
                BlockRule(
                    triggerType = TriggerType.ON_TAP_OBJECT,
                    triggerParam = "",
                    actionType = ActionType.SPAWN_PARTICLES,
                    actionParam = ParticlePreset.CONFETTI.name
                )
            )
            ObjectPreset.HERO -> listOf(
                BlockRule(
                    triggerType = TriggerType.ON_BUTTON,
                    triggerParam = GameButton.RIGHT.name,
                    actionType = ActionType.MOVE,
                    actionParam = "${MoveDirection.RIGHT.name}:${MoveSpeed.NORMAL.name}"
                ),
                BlockRule(
                    triggerType = TriggerType.ON_BUTTON,
                    triggerParam = GameButton.LEFT.name,
                    actionType = ActionType.MOVE,
                    actionParam = "${MoveDirection.LEFT.name}:${MoveSpeed.NORMAL.name}"
                ),
                BlockRule(
                    triggerType = TriggerType.ON_BUTTON,
                    triggerParam = GameButton.JUMP.name,
                    actionType = ActionType.JUMP,
                    actionParam = JumpPower.HIGH.name
                )
            )
            else -> emptyList()
        }

        val newObj = GameObject(
            id = newId,
            name = finalName,
            tag = preset.tag,
            shape = preset.shape,
            sprite = preset.sprite,
            colorHex = preset.colorHex,
            x = spawnX,
            y = spawnY,
            width = preset.width,
            height = preset.height,
            angularSpeed = preset.angularSpeed,
            useGravity = preset.useGravity,
            solid = preset.solid,
            bounciness = preset.bounciness,
            maxHealth = preset.maxHealth,
            isCameraTarget = preset.isCameraTarget,
            rules = initialRules
        )

        updateActiveObjects(existingObjects + newObj)
        _selectedObjectId.value = newId
    }

    fun duplicateObject(objectId: String) {
        val current = _activeProject.value ?: return
        val existingObjects = current.parsedObjects()
        if (existingObjects.size >= 40) {
            _snackbarMessage.value = "Máximo 40 objetos en la escena"
            return
        }
        val source = existingObjects.firstOrNull { it.id == objectId } ?: return
        val newId = "obj_${UUID.randomUUID().toString().take(6)}"
        val clone = source.copy(
            id = newId,
            name = "${source.name} (Copia)".take(28),
            x = (source.x + 28f).coerceIn(0f, (WORLD_WIDTH - source.width).coerceAtLeast(0f)),
            y = (source.y + 28f).coerceIn(0f, (WORLD_HEIGHT - source.height).coerceAtLeast(0f)),
            locked = false,
            rules = source.rules.map { it.copy(id = UUID.randomUUID().toString().take(8)) }
        )
        updateActiveObjects(existingObjects + clone)
        _selectedObjectId.value = newId
        _snackbarMessage.value = "Prefab duplicado"
    }

    fun updateObjectPosition(objectId: String, newX: Float, newY: Float) {
        val current = _activeProject.value ?: return
        val updated = current.parsedObjects().map { obj ->
            if (obj.id == objectId && !obj.locked) {
                obj.copy(
                    x = newX.coerceIn(0f, (WORLD_WIDTH - obj.width).coerceAtLeast(0f)),
                    y = newY.coerceIn(0f, (WORLD_HEIGHT - obj.height).coerceAtLeast(0f))
                )
            } else {
                obj
            }
        }
        updateActiveObjects(updated)
    }

    fun updateGameObject(updatedObj: GameObject) {
        val current = _activeProject.value ?: return
        val updated = current.parsedObjects().map { obj ->
            if (obj.id == updatedObj.id) {
                val safeW = updatedObj.width.coerceIn(24f, 1000f)
                val safeH = updatedObj.height.coerceIn(20f, 600f)
                updatedObj.copy(
                    name = updatedObj.name.trim().ifBlank { obj.name }.take(28),
                    width = safeW,
                    height = safeH,
                    x = updatedObj.x.coerceIn(0f, (WORLD_WIDTH - safeW).coerceAtLeast(0f)),
                    y = updatedObj.y.coerceIn(0f, (WORLD_HEIGHT - safeH).coerceAtLeast(0f)),
                    rotationDeg = updatedObj.rotationDeg % 360f,
                    angularSpeed = updatedObj.angularSpeed.coerceIn(-360f, 360f),
                    opacity = updatedObj.opacity.coerceIn(0.1f, 1f),
                    zOrder = updatedObj.zOrder.coerceIn(-5, 5),
                    bounciness = updatedObj.bounciness.coerceIn(0f, 1f),
                    maxHealth = updatedObj.maxHealth.coerceIn(0, 10)
                )
            } else {
                obj
            }
        }
        updateActiveObjects(updated)
    }

    fun deleteObject(objectId: String) {
        val current = _activeProject.value ?: return
        val remaining = current.parsedObjects().filterNot { it.id == objectId }
        updateActiveObjects(remaining)
        if (_selectedObjectId.value == objectId) {
            _selectedObjectId.value = remaining.lastOrNull()?.id
        }
    }

    fun addRuleToObject(objectId: String, rule: BlockRule) {
        val current = _activeProject.value ?: return
        val updated = current.parsedObjects().map { obj ->
            if (obj.id == objectId) {
                if (obj.rules.size >= 20) {
                    _snackbarMessage.value = "Máximo 20 bloques por objeto"
                    obj
                } else {
                    obj.copy(rules = obj.rules + rule)
                }
            } else {
                obj
            }
        }
        updateActiveObjects(updated)
    }

    fun updateRuleOnObject(objectId: String, updatedRule: BlockRule) {
        val current = _activeProject.value ?: return
        val updated = current.parsedObjects().map { obj ->
            if (obj.id == objectId) {
                obj.copy(
                    rules = obj.rules.map { if (it.id == updatedRule.id) updatedRule else it }
                )
            } else {
                obj
            }
        }
        updateActiveObjects(updated)
    }

    fun deleteRuleFromObject(objectId: String, ruleId: String) {
        val current = _activeProject.value ?: return
        val updated = current.parsedObjects().map { obj ->
            if (obj.id == objectId) {
                obj.copy(rules = obj.rules.filterNot { it.id == ruleId })
            } else {
                obj
            }
        }
        updateActiveObjects(updated)
    }

    fun updateSceneSettings(
        title: String? = null,
        backgroundColorHex: String? = null,
        gravityEnabled: Boolean? = null,
        gravityStrength: Double? = null
    ) {
        val current = _activeProject.value ?: return
        _activeProject.value = current.copy(
            title = title?.trim()?.ifBlank { current.title }?.take(60) ?: current.title,
            backgroundColorHex = backgroundColorHex ?: current.backgroundColorHex,
            gravityEnabled = gravityEnabled ?: current.gravityEnabled,
            gravityStrength = gravityStrength?.coerceIn(0.2, 2.5) ?: current.gravityStrength
        )
        _hasUnsavedChanges.value = true
    }

    private fun updateActiveObjects(objects: List<GameObject>) {
        val current = _activeProject.value ?: return
        _activeProject.value = current.withObjects(objects)
        _hasUnsavedChanges.value = true
    }

    private companion object {
        const val TAG = "StudioVM"
    }
}
