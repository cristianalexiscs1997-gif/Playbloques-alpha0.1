package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.UUID

const val WORLD_WIDTH = 1000f
const val WORLD_HEIGHT = 600f

enum class ShapeType(val labelEs: String) {
    SQUARE("Cuadrado"),
    CIRCLE("Círculo"),
    TRIANGLE("Triángulo"),
    PLATFORM("Plataforma"),
    STAR("Estrella");

    companion object {
        fun fromRaw(raw: String?): ShapeType =
            entries.firstOrNull { it.name == raw } ?: SQUARE
    }
}

enum class SpriteCategory(val labelEs: String) {
    CHARACTERS("Personajes"),
    COLLECTIBLES("Premios"),
    TERRAIN("Terreno"),
    HAZARDS_GOALS("Peligros y Meta")
}

enum class SpriteType(
    val labelEs: String,
    val category: SpriteCategory?,
    val defaultColorHex: String
) {
    NONE("Solo forma simple", null, "#FF5A36"),

    // Personajes
    HERO_BOT("Robot", SpriteCategory.CHARACTERS, "#FF5A36"),
    SLIME("Slime", SpriteCategory.CHARACTERS, "#8B5CF6"),
    ROCKET("Cohete", SpriteCategory.CHARACTERS, "#06B6D4"),
    KNIGHT("Aventurero", SpriteCategory.CHARACTERS, "#F97316"),

    // Premios / Coleccionables
    COIN("Moneda", SpriteCategory.COLLECTIBLES, "#F59E0B"),
    GEM("Gema", SpriteCategory.COLLECTIBLES, "#06B6D4"),
    HEART("Corazón", SpriteCategory.COLLECTIBLES, "#F43F5E"),
    POTION("Poción", SpriteCategory.COLLECTIBLES, "#8B5CF6"),

    // Terreno
    GRASS_BLOCK("Césped", SpriteCategory.TERRAIN, "#10B981"),
    BRICK_WALL("Ladrillos", SpriteCategory.TERRAIN, "#C2410C"),
    CRATE("Caja", SpriteCategory.TERRAIN, "#D97706"),
    CLOUD("Nube", SpriteCategory.TERRAIN, "#F8FAFC"),

    // Peligros y Meta
    SPIKES("Pinchos", SpriteCategory.HAZARDS_GOALS, "#F43F5E"),
    SAW("Sierra", SpriteCategory.HAZARDS_GOALS, "#EF4444"),
    FLAG("Bandera Meta", SpriteCategory.HAZARDS_GOALS, "#10B981"),
    PORTAL("Portal", SpriteCategory.HAZARDS_GOALS, "#8B5CF6");

    companion object {
        fun fromRaw(raw: String?): SpriteType =
            entries.firstOrNull { it.name == raw } ?: NONE

        fun byCategory(cat: SpriteCategory): List<SpriteType> =
            entries.filter { it.category == cat }
    }
}

enum class GameTag(val labelEs: String) {
    NONE("Sin etiqueta"),
    PLAYER("Jugador"),
    ENEMY("Enemigo"),
    COIN("Moneda"),
    HAZARD("Peligro"),
    GROUND("Suelo"),
    PROJECTILE("Proyectil"),
    GOAL("Meta");

    companion object {
        fun fromRaw(raw: String?): GameTag =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

enum class TriggerType(val labelEs: String, val subtitleEs: String) {
    ON_START("Al empezar", "Se ejecuta una vez al pulsar Jugar"),
    ON_BUTTON("Al tocar un botón", "Responde a los controles en pantalla"),
    ON_COLLIDE("Al chocar con", "Se activa al tocar un objeto o etiqueta"),
    ON_TIMER("Cada X segundos", "Repite la acción en bucle (Timer)"),
    ON_TAP_OBJECT("Al tocar este objeto", "Se activa al pulsar directo sobre él"),
    ON_HEALTH_ZERO("Si la vida llega a 0", "Se activa cuando se queda sin HP");

    companion object {
        fun fromRaw(raw: String?): TriggerType =
            entries.firstOrNull { it.name == raw } ?: ON_START
    }
}

enum class GameButton(val labelEs: String, val shortLabel: String) {
    LEFT("Izquierda ◀", "◀"),
    RIGHT("Derecha ▶", "▶"),
    JUMP("Botón A (Saltar)", "A"),
    ACTION("Botón B (Acción)", "B");

    companion object {
        fun fromRaw(raw: String?): GameButton =
            entries.firstOrNull { it.name == raw } ?: RIGHT
    }
}

enum class ActionType(val labelEs: String, val subtitleEs: String) {
    MOVE("Mover", "Desplaza el objeto en una dirección"),
    JUMP("Saltar", "Impulsa el objeto hacia arriba"),
    FOLLOW_TARGET("Perseguir objeto", "Sigue suavemente al objeto o etiqueta"),
    SPAWN_OBJECT("Disparar / Generar", "Clona un objeto desde esta posición"),
    SPAWN_PARTICLES("Partículas", "Lanza una ráfaga de partículas 2D"),
    CAMERA_SHAKE("Sacudir cámara", "Efecto de impacto en la cámara"),
    DAMAGE_TARGET("Quitar vida (-1 HP)", "Reduce puntos de vida al objetivo"),
    TELEPORT("Teletransportar", "Mueve al instante a otro punto"),
    TOGGLE_VISIBILITY("Mostrar / Ocultar", "Alterna visibilidad en la escena"),
    DESTROY("Destruir", "Elimina el objeto de la escena"),
    ADD_SCORE("Sumar puntos", "Cambia el marcador de puntos"),
    PLAY_SOUND("Reproducir sonido", "Suena un efecto o audio guardado"),
    WIN("Ganar", "Muestra la pantalla de victoria"),
    RESTART("Reiniciar", "Reinicia la escena desde el inicio");

    companion object {
        fun fromRaw(raw: String?): ActionType =
            entries.firstOrNull { it.name == raw } ?: MOVE
    }
}

enum class MoveDirection(val labelEs: String) {
    RIGHT("Derecha ▶"),
    LEFT("Izquierda ◀"),
    UP("Arriba ▲"),
    DOWN("Abajo ▼");

    companion object {
        fun fromRaw(raw: String?): MoveDirection =
            entries.firstOrNull { it.name == raw } ?: RIGHT
    }
}

enum class MoveSpeed(val labelEs: String, val speedUnitsPerSec: Float) {
    SLOW("Suave", 150f),
    NORMAL("Normal", 270f),
    FAST("Rápido", 410f);

    companion object {
        fun fromRaw(raw: String?): MoveSpeed =
            entries.firstOrNull { it.name == raw } ?: NORMAL
    }
}

enum class JumpPower(val labelEs: String, val impulse: Float) {
    LOW("Bajo", 460f),
    NORMAL("Medio", 600f),
    HIGH("Alto", 740f);

    companion object {
        fun fromRaw(raw: String?): JumpPower =
            entries.firstOrNull { it.name == raw } ?: HIGH
    }
}

enum class DestroyTarget(val labelEs: String) {
    SELF("Este objeto"),
    OTHER("El otro objeto");

    companion object {
        fun fromRaw(raw: String?): DestroyTarget =
            entries.firstOrNull { it.name == raw } ?: SELF
    }
}

enum class ParticlePreset(val labelEs: String, val hexColor: String) {
    SPARKS("Chispas", "#F59E0B"),
    EXPLOSION("Explosión", "#FF5A36"),
    CONFETTI("Confeti", "#10B981"),
    SMOKE("Humo", "#94A3B8");

    companion object {
        fun fromRaw(raw: String?): ParticlePreset =
            entries.firstOrNull { it.name == raw } ?: SPARKS
    }
}

enum class TeleportDestination(val labelEs: String) {
    START("Inicio del objeto"),
    CENTER("Centro de la escena"),
    RANDOM_TOP("Caída aleatoria");

    companion object {
        fun fromRaw(raw: String?): TeleportDestination =
            entries.firstOrNull { it.name == raw } ?: START
    }
}

data class PaletteColor(val nameEs: String, val hex: String)

val ObjectColorPalette = listOf(
    PaletteColor("Coral", "#FF5A36"),
    PaletteColor("Cian", "#06B6D4"),
    PaletteColor("Ámbar", "#F59E0B"),
    PaletteColor("Menta", "#10B981"),
    PaletteColor("Violeta", "#8B5CF6"),
    PaletteColor("Rosa", "#F43F5E"),
    PaletteColor("Pizarra", "#334155"),
    PaletteColor("Blanco", "#F8FAFC")
)

val SceneBackgroundPalette = listOf(
    PaletteColor("Noche Índigo", "#13152A"),
    PaletteColor("Cielo Profundo", "#0F2942"),
    PaletteColor("Bosque Oscuro", "#0D2B24"),
    PaletteColor("Crepúsculo", "#29183B")
)

data class BlockRule(
    val id: String = UUID.randomUUID().toString().take(8),
    val triggerType: TriggerType = TriggerType.ON_START,
    val triggerParam: String = "",
    val actionType: ActionType = ActionType.MOVE,
    val actionParam: String = "RIGHT:NORMAL"
) {
    fun parseMoveDirection(): MoveDirection {
        val parts = actionParam.split(":")
        return MoveDirection.fromRaw(parts.getOrNull(0))
    }

    fun parseMoveSpeed(): MoveSpeed {
        val parts = actionParam.split(":")
        return MoveSpeed.fromRaw(parts.getOrNull(1))
    }

    fun parseJumpPower(): JumpPower = JumpPower.fromRaw(actionParam)

    fun parseDestroyTarget(): DestroyTarget = DestroyTarget.fromRaw(actionParam)

    fun parseScoreDelta(): Int = actionParam.toIntOrNull() ?: 10

    fun parseTimerSeconds(): Float = triggerParam.toFloatOrNull()?.coerceIn(0.25f, 10f) ?: 1.5f

    fun parseSpawnDirection(): MoveDirection {
        val parts = actionParam.split(":")
        return MoveDirection.fromRaw(parts.getOrNull(0))
    }

    fun parseSpawnPresetKind(): String {
        val parts = actionParam.split(":")
        return parts.getOrNull(1)?.ifBlank { "FIREBALL" } ?: "FIREBALL"
    }

    fun parseFollowTargetId(): String = actionParam.ifBlank { "TAG:${GameTag.PLAYER.name}" }

    fun parseParticlePreset(): ParticlePreset = ParticlePreset.fromRaw(actionParam)

    fun parseTeleportDest(): TeleportDestination = TeleportDestination.fromRaw(actionParam)

    fun triggerDisplayEs(sceneObjects: List<GameObject>): String = when (triggerType) {
        TriggerType.ON_START -> "Al empezar"
        TriggerType.ON_BUTTON -> "Al tocar ${GameButton.fromRaw(triggerParam).labelEs}"
        TriggerType.ON_COLLIDE -> {
            when {
                triggerParam == "ANY" || triggerParam.isBlank() -> "Al chocar con cualquier objeto"
                triggerParam.startsWith("TAG:") -> {
                    val tag = GameTag.fromRaw(triggerParam.removePrefix("TAG:"))
                    "Al chocar con etiqueta «${tag.labelEs}»"
                }
                else -> {
                    val targetName = sceneObjects.firstOrNull { it.id == triggerParam }?.name ?: "Objeto"
                    "Al chocar con «$targetName»"
                }
            }
        }
        TriggerType.ON_TIMER -> "Cada ${parseTimerSeconds()} s"
        TriggerType.ON_TAP_OBJECT -> "Al tocar este objeto"
        TriggerType.ON_HEALTH_ZERO -> "Si su vida llega a 0"
    }

    fun actionDisplayEs(sceneObjects: List<GameObject> = emptyList()): String = when (actionType) {
        ActionType.MOVE -> "Mover ${parseMoveDirection().labelEs} (${parseMoveSpeed().labelEs})"
        ActionType.JUMP -> "Saltar (${parseJumpPower().labelEs})"
        ActionType.FOLLOW_TARGET -> {
            val target = parseFollowTargetId()
            val label = if (target.startsWith("TAG:")) {
                GameTag.fromRaw(target.removePrefix("TAG:")).labelEs
            } else {
                sceneObjects.firstOrNull { it.id == target }?.name ?: "Objetivo"
            }
            "Perseguir a «$label»"
        }
        ActionType.SPAWN_OBJECT -> {
            val dir = parseSpawnDirection().labelEs
            val kind = when (parseSpawnPresetKind()) {
                "COIN" -> "Moneda"
                "SLIME" -> "Enemigo"
                else -> "Proyectil"
            }
            "Generar $kind ($dir)"
        }
        ActionType.SPAWN_PARTICLES -> "Partículas: ${parseParticlePreset().labelEs}"
        ActionType.CAMERA_SHAKE -> "Sacudir cámara"
        ActionType.DAMAGE_TARGET -> "Quitar 1 HP (${parseDestroyTarget().labelEs})"
        ActionType.TELEPORT -> "Teletransportar (${parseTeleportDest().labelEs})"
        ActionType.TOGGLE_VISIBILITY -> "Mostrar / Ocultar objeto"
        ActionType.DESTROY -> "Destruir (${parseDestroyTarget().labelEs})"
        ActionType.ADD_SCORE -> {
            val delta = parseScoreDelta()
            val sign = if (delta >= 0) "+" else ""
            "Sumar puntos ($sign$delta)"
        }
        ActionType.PLAY_SOUND -> {
            val label = actionParam
                .substringAfter("__", actionParam)
                .substringBeforeLast('.')
                .replace('_', ' ')
                .ifBlank { "Sin elegir" }
            "Reproducir sonido ($label)"
        }
        ActionType.WIN -> "¡Ganar partida!"
        ActionType.RESTART -> "Reiniciar escena"
    }

    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "triggerType" to triggerType.name,
        "triggerParam" to triggerParam,
        "actionType" to actionType.name,
        "actionParam" to actionParam
    )

    companion object {
        fun defaultFor(trigger: TriggerType, action: ActionType, sceneObjects: List<GameObject>, selfId: String): BlockRule {
            val defaultTriggerParam = when (trigger) {
                TriggerType.ON_START -> ""
                TriggerType.ON_BUTTON -> GameButton.RIGHT.name
                TriggerType.ON_COLLIDE -> sceneObjects.firstOrNull { it.id != selfId }?.id ?: "ANY"
                TriggerType.ON_TIMER -> "1.5"
                TriggerType.ON_TAP_OBJECT -> ""
                TriggerType.ON_HEALTH_ZERO -> ""
            }
            val defaultActionParam = when (action) {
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
                ActionType.PLAY_SOUND -> ""
                ActionType.WIN -> ""
                ActionType.RESTART -> ""
            }
            return BlockRule(
                triggerType = trigger,
                triggerParam = defaultTriggerParam,
                actionType = action,
                actionParam = defaultActionParam
            )
        }

        fun fromMap(map: Map<*, *>): BlockRule = BlockRule(
            id = (map["id"] as? String).orEmpty().ifBlank { UUID.randomUUID().toString().take(8) },
            triggerType = TriggerType.fromRaw(map["triggerType"] as? String),
            triggerParam = (map["triggerParam"] as? String).orEmpty(),
            actionType = ActionType.fromRaw(map["actionType"] as? String),
            actionParam = (map["actionParam"] as? String).orEmpty()
        )
    }
}

data class GameObject(
    val id: String = UUID.randomUUID().toString().take(8),
    val name: String = "Objeto",
    val tag: GameTag = GameTag.NONE,
    val shape: ShapeType = ShapeType.SQUARE,
    val sprite: SpriteType = SpriteType.NONE,
    val customSpriteId: String = "",
    val colorHex: String = "#FF5A36",
    val x: Float = 200f,
    val y: Float = 250f,
    val width: Float = 56f,
    val height: Float = 56f,
    val rotationDeg: Float = 0f,
    val angularSpeed: Float = 0f,
    val flipX: Boolean = false,
    val opacity: Float = 1f,
    val zOrder: Int = 0,
    val visible: Boolean = true,
    val locked: Boolean = false,
    val useGravity: Boolean = true,
    val solid: Boolean = true,
    val bounciness: Float = 0f,
    val maxHealth: Int = 0,
    val isCameraTarget: Boolean = false,
    val rules: List<BlockRule> = emptyList()
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "name" to name,
        "tag" to tag.name,
        "shape" to shape.name,
        "sprite" to sprite.name,
        "customSpriteId" to customSpriteId,
        "colorHex" to colorHex,
        "x" to x.toDouble(),
        "y" to y.toDouble(),
        "width" to width.toDouble(),
        "height" to height.toDouble(),
        "rotationDeg" to rotationDeg.toDouble(),
        "angularSpeed" to angularSpeed.toDouble(),
        "flipX" to flipX,
        "opacity" to opacity.toDouble(),
        "zOrder" to zOrder,
        "visible" to visible,
        "locked" to locked,
        "useGravity" to useGravity,
        "solid" to solid,
        "bounciness" to bounciness.toDouble(),
        "maxHealth" to maxHealth,
        "isCameraTarget" to isCameraTarget,
        "rules" to rules.take(20).map { it.toMap() }
    )

    companion object {
        fun fromMap(map: Map<*, *>): GameObject {
            val rawRules = (map["rules"] as? List<*>) ?: emptyList<Any>()
            val parsedRules = rawRules.mapNotNull { entry ->
                (entry as? Map<*, *>)?.let { BlockRule.fromMap(it) }
            }
            return GameObject(
                id = (map["id"] as? String).orEmpty().ifBlank { UUID.randomUUID().toString().take(8) },
                name = (map["name"] as? String).orEmpty().ifBlank { "Objeto" },
                tag = GameTag.fromRaw(map["tag"] as? String),
                shape = ShapeType.fromRaw(map["shape"] as? String),
                sprite = SpriteType.fromRaw(map["sprite"] as? String),
                customSpriteId = (map["customSpriteId"] as? String).orEmpty(),
                colorHex = (map["colorHex"] as? String).orEmpty().ifBlank { "#FF5A36" },
                x = (map["x"] as? Number)?.toFloat() ?: 200f,
                y = (map["y"] as? Number)?.toFloat() ?: 250f,
                width = ((map["width"] as? Number)?.toFloat() ?: 56f).coerceIn(24f, 1000f),
                height = ((map["height"] as? Number)?.toFloat() ?: 56f).coerceIn(20f, 600f),
                rotationDeg = ((map["rotationDeg"] as? Number)?.toFloat() ?: 0f) % 360f,
                angularSpeed = ((map["angularSpeed"] as? Number)?.toFloat() ?: 0f).coerceIn(-360f, 360f),
                flipX = (map["flipX"] as? Boolean) ?: false,
                opacity = ((map["opacity"] as? Number)?.toFloat() ?: 1f).coerceIn(0.1f, 1f),
                zOrder = ((map["zOrder"] as? Number)?.toInt() ?: 0).coerceIn(-5, 5),
                visible = (map["visible"] as? Boolean) ?: true,
                locked = (map["locked"] as? Boolean) ?: false,
                useGravity = (map["useGravity"] as? Boolean) ?: false,
                solid = (map["solid"] as? Boolean) ?: true,
                bounciness = ((map["bounciness"] as? Number)?.toFloat() ?: 0f).coerceIn(0f, 1f),
                maxHealth = ((map["maxHealth"] as? Number)?.toInt() ?: 0).coerceIn(0, 10),
                isCameraTarget = (map["isCameraTarget"] as? Boolean) ?: false,
                rules = parsedRules
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class GameProject(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "Nuevo juego",
    val description: String = "",
    val backgroundColorHex: String = "#13152A",
    val gravityEnabled: Boolean = true,
    val gravityStrength: Double = 1.0,
    val exampleTemplate: Boolean = false,
    val objects: List<Map<String, Any>> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedObjects(): List<GameObject> = objects.map { GameObject.fromMap(it) }

    fun withObjects(newObjects: List<GameObject>): GameProject =
        copy(objects = newObjects.take(40).map { it.toMap() })
}
