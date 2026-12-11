package com.example.engine

import com.example.model.ActionType
import com.example.model.BlockRule
import com.example.model.DestroyTarget
import com.example.model.GameButton
import com.example.model.GameProject
import com.example.model.GameTag
import com.example.model.MoveDirection
import com.example.model.MoveSpeed
import com.example.model.ShapeType
import com.example.model.SpriteType
import com.example.model.TeleportDestination
import com.example.model.TriggerType
import com.example.model.WORLD_HEIGHT
import com.example.model.WORLD_WIDTH
import java.util.UUID
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

enum class GameStatus {
    RUNNING,
    WON
}

data class RuntimeParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val colorHex: String,
    val life: Float,
    val maxLife: Float
)

data class RuntimeObject(
    val id: String,
    val name: String,
    val tag: GameTag = GameTag.NONE,
    val shape: ShapeType,
    val sprite: SpriteType = SpriteType.NONE,
    val customSpriteId: String = "",
    val colorHex: String,
    val x: Float,
    val y: Float,
    val spawnX: Float = x,
    val spawnY: Float = y,
    val width: Float,
    val height: Float,
    val rotationDeg: Float = 0f,
    val angularSpeed: Float = 0f,
    val flipX: Boolean = false,
    val opacity: Float = 1f,
    val zOrder: Int = 0,
    val visible: Boolean = true,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val continuousVx: Float = 0f,
    val continuousVy: Float = 0f,
    val useGravity: Boolean,
    val solid: Boolean,
    val bounciness: Float = 0f,
    val health: Int = 0,
    val maxHealth: Int = 0,
    val isCameraTarget: Boolean = false,
    val hitFlashTimer: Float = 0f,
    val followTargetSpec: String? = null,
    val ruleTimers: Map<String, Float> = emptyMap(),
    val healthZeroTriggered: Boolean = false,
    val onGround: Boolean = false,
    val alive: Boolean = true,
    val rules: List<BlockRule> = emptyList()
)

data class GameRuntimeState(
    val projectTitle: String,
    val backgroundColorHex: String,
    val gravityEnabled: Boolean,
    val gravityStrength: Float,
    val objects: List<RuntimeObject>,
    val particles: List<RuntimeParticle> = emptyList(),
    val score: Int = 0,
    val status: GameStatus = GameStatus.RUNNING,
    val activeCollisions: Set<Pair<String, String>> = emptySet(),
    val soundEventsToPlay: List<String> = emptyList(),
    val cameraShakeTime: Float = 0f,
    val cameraShakeX: Float = 0f,
    val cameraShakeY: Float = 0f,
    val restartCount: Int = 0
)

class GameEngine(private var sourceProject: GameProject) {

    companion object {
        private const val BASE_GRAVITY = 1400f
        private const val COLLISION_TOLERANCE = 2.5f
        private const val MAX_RUNTIME_OBJECTS = 65
        private const val MAX_PARTICLES = 140
    }

    private val random = Random(1337)

    var state: GameRuntimeState = buildInitialState(sourceProject, restartCount = 0)
        private set

    fun reset(project: GameProject = sourceProject) {
        sourceProject = project
        state = buildInitialState(project, restartCount = state.restartCount + 1)
    }

    private fun buildInitialState(project: GameProject, restartCount: Int): GameRuntimeState {
        val initialObjects = project.parsedObjects().map { obj ->
            val sx = obj.x.coerceIn(0f, (WORLD_WIDTH - obj.width).coerceAtLeast(0f))
            val sy = obj.y.coerceIn(0f, (WORLD_HEIGHT - obj.height).coerceAtLeast(0f))
            RuntimeObject(
                id = obj.id,
                name = obj.name,
                tag = obj.tag,
                shape = obj.shape,
                sprite = obj.sprite,
                customSpriteId = obj.customSpriteId,
                colorHex = obj.colorHex,
                x = sx,
                y = sy,
                spawnX = sx,
                spawnY = sy,
                width = obj.width,
                height = obj.height,
                rotationDeg = obj.rotationDeg,
                angularSpeed = obj.angularSpeed,
                flipX = obj.flipX,
                opacity = obj.opacity,
                zOrder = obj.zOrder,
                visible = obj.visible,
                useGravity = obj.useGravity,
                solid = obj.solid,
                bounciness = obj.bounciness,
                health = obj.maxHealth,
                maxHealth = obj.maxHealth,
                isCameraTarget = obj.isCameraTarget,
                rules = obj.rules
            )
        }.toMutableList()

        var score = 0
        var status = GameStatus.RUNNING
        var shouldRestart = false
        var shakeTime = 0f
        val startSounds = mutableListOf<String>()
        val startParticles = mutableListOf<RuntimeParticle>()
        val spawnedObjects = mutableListOf<RuntimeObject>()

        for (i in initialObjects.indices) {
            val obj = initialObjects[i]
            if (!obj.alive) continue
            for (rule in obj.rules) {
                if (rule.triggerType == TriggerType.ON_START) {
                    val ctx = ActionExecutionContext(
                        objs = initialObjects,
                        spawned = spawnedObjects,
                        particles = startParticles,
                        sounds = startSounds,
                        score = score,
                        status = status,
                        shakeTime = shakeTime,
                        shouldRestart = shouldRestart
                    )
                    applyRuleAction(ownerIdx = i, otherIdx = null, rule = rule, ctx = ctx)
                    score = ctx.score
                    status = ctx.status
                    shakeTime = ctx.shakeTime
                    shouldRestart = ctx.shouldRestart
                }
            }
        }

        initialObjects.addAll(spawnedObjects)
        if (shouldRestart) {
            status = GameStatus.RUNNING
        }

        return GameRuntimeState(
            projectTitle = project.title,
            backgroundColorHex = project.backgroundColorHex,
            gravityEnabled = project.gravityEnabled,
            gravityStrength = project.gravityStrength.toFloat().coerceIn(0.2f, 2.5f),
            objects = initialObjects,
            particles = startParticles,
            score = score,
            status = status,
            activeCollisions = emptySet(),
            soundEventsToPlay = startSounds,
            cameraShakeTime = shakeTime,
            restartCount = restartCount
        )
    }

    fun step(
        dtSeconds: Float,
        pressedButtons: Set<GameButton>,
        justPressedButtons: Set<GameButton>,
        tappedObjectIds: Set<String> = emptySet()
    ): GameRuntimeState {
        if (state.status != GameStatus.RUNNING) return state

        val dt = dtSeconds.coerceIn(0f, 0.04f)
        if (dt <= 0f) return state

        val objs = state.objects.toMutableList()
        val particles = state.particles.toMutableList()
        val spawnedObjects = mutableListOf<RuntimeObject>()
        val frameSounds = mutableListOf<String>()

        val ctx = ActionExecutionContext(
            objs = objs,
            spawned = spawnedObjects,
            particles = particles,
            sounds = frameSounds,
            score = state.score,
            status = state.status,
            shakeTime = state.cameraShakeTime,
            shouldRestart = false
        )

        // 1. Evaluate ON_BUTTON, ON_TIMER, ON_TAP_OBJECT, and ON_HEALTH_ZERO
        for (i in objs.indices) {
            val obj = objs[i]
            if (!obj.alive) continue

            var buttonVx = 0f
            var buttonVy = 0f
            val updatedTimers = obj.ruleTimers.toMutableMap()

            for (rule in obj.rules) {
                when (rule.triggerType) {
                    TriggerType.ON_BUTTON -> {
                        val targetBtn = GameButton.fromRaw(rule.triggerParam)
                        val isHeld = targetBtn in pressedButtons
                        val isJustPressed = targetBtn in justPressedButtons

                        if (rule.actionType == ActionType.MOVE) {
                            if (isHeld) {
                                val speed = rule.parseMoveSpeed().speedUnitsPerSec
                                when (rule.parseMoveDirection()) {
                                    MoveDirection.RIGHT -> buttonVx += speed
                                    MoveDirection.LEFT -> buttonVx -= speed
                                    MoveDirection.UP -> buttonVy -= speed
                                    MoveDirection.DOWN -> buttonVy += speed
                                }
                            }
                        } else if (rule.actionType == ActionType.FOLLOW_TARGET) {
                            if (isHeld) {
                                val (fx, fy) = computeChaseVelocity(objs[i], rule.parseFollowTargetId(), objs)
                                buttonVx += fx
                                buttonVy += fy
                            }
                        } else if (isJustPressed) {
                            applyRuleAction(ownerIdx = i, otherIdx = null, rule = rule, ctx = ctx)
                        }
                    }

                    TriggerType.ON_TIMER -> {
                        val interval = rule.parseTimerSeconds()
                        val elapsed = (updatedTimers[rule.id] ?: 0f) + dt
                        if (elapsed >= interval) {
                            updatedTimers[rule.id] = elapsed - interval
                            applyRuleAction(ownerIdx = i, otherIdx = null, rule = rule, ctx = ctx)
                        } else {
                            updatedTimers[rule.id] = elapsed
                        }
                    }

                    TriggerType.ON_TAP_OBJECT -> {
                        if (obj.id in tappedObjectIds) {
                            applyRuleAction(ownerIdx = i, otherIdx = null, rule = rule, ctx = ctx)
                        }
                    }

                    TriggerType.ON_HEALTH_ZERO -> {
                        if (objs[i].maxHealth > 0 && objs[i].health <= 0 && !objs[i].healthZeroTriggered) {
                            objs[i] = objs[i].copy(healthZeroTriggered = true)
                            applyRuleAction(ownerIdx = i, otherIdx = null, rule = rule, ctx = ctx)
                        }
                    }

                    else -> Unit
                }
            }

            // Apply continuous AI chase if followTargetSpec was set via ON_START / ON_TIMER / ON_COLLIDE
            val curObj = objs[i]
            var chaseVx = 0f
            var chaseVy = 0f
            if (curObj.followTargetSpec != null && curObj.alive) {
                val (cx, cy) = computeChaseVelocity(curObj, curObj.followTargetSpec, objs)
                chaseVx = cx
                chaseVy = cy
            }

            objs[i] = curObj.copy(
                vx = buttonVx + chaseVx,
                vy = if (buttonVy != 0f || chaseVy != 0f) buttonVy + chaseVy else curObj.vy,
                ruleTimers = updatedTimers
            )
        }

        if (ctx.shouldRestart) {
            reset(sourceProject)
            return state
        }

        if (spawnedObjects.isNotEmpty()) {
            objs.addAll(spawnedObjects)
            spawnedObjects.clear()
        }

        // 2. Apply gravity, rotation, bounciness & integrate X/Y with solid AABB resolution
        val gravityAccel = if (state.gravityEnabled) BASE_GRAVITY * state.gravityStrength else 0f

        for (i in objs.indices) {
            val obj = objs[i]
            if (!obj.alive) continue

            val newRot = (obj.rotationDeg + obj.angularSpeed * dt) % 360f
            val newFlash = (obj.hitFlashTimer - dt).coerceAtLeast(0f)

            val newVy = if (obj.useGravity && state.gravityEnabled) {
                (obj.vy + gravityAccel * dt).coerceAtMost(1100f)
            } else {
                obj.vy
            }

            // Horizontal step
            val totalVx = obj.vx + obj.continuousVx
            var newX = obj.x + totalVx * dt
            var newContinuousVx = obj.continuousVx

            if (newX <= 0f) {
                newX = 0f
                if (newContinuousVx < 0f) newContinuousVx = -newContinuousVx
            } else if (newX + obj.width >= WORLD_WIDTH) {
                newX = (WORLD_WIDTH - obj.width).coerceAtLeast(0f)
                if (newContinuousVx > 0f) newContinuousVx = -newContinuousVx
            }

            if (obj.solid) {
                for (j in objs.indices) {
                    if (i == j) continue
                    val other = objs[j]
                    if (!other.alive || !other.solid) continue
                    if (overlaps(newX, obj.y, obj.width, obj.height, other.x, other.y, other.width, other.height)) {
                        if (totalVx > 0f) {
                            newX = other.x - obj.width
                            if (newContinuousVx > 0f) newContinuousVx = -newContinuousVx
                        } else if (totalVx < 0f) {
                            newX = other.x + other.width
                            if (newContinuousVx < 0f) newContinuousVx = -newContinuousVx
                        }
                    }
                }
            }

            // Vertical step
            val totalVy = newVy + obj.continuousVy
            var newY = obj.y + totalVy * dt
            var finalVy = newVy
            var newContinuousVy = obj.continuousVy
            var onGround = false

            if (newY <= 0f) {
                newY = 0f
                if (finalVy < 0f) finalVy = if (obj.bounciness > 0.05f) -finalVy * obj.bounciness else 0f
                if (newContinuousVy < 0f) newContinuousVy = -newContinuousVy
            } else if (newY + obj.height >= WORLD_HEIGHT) {
                newY = (WORLD_HEIGHT - obj.height).coerceAtLeast(0f)
                if (finalVy > 80f && obj.bounciness > 0.05f) {
                    finalVy = -finalVy * obj.bounciness
                } else {
                    if (finalVy > 0f) finalVy = 0f
                    onGround = true
                }
                if (newContinuousVy > 0f) newContinuousVy = -newContinuousVy
            }

            if (obj.solid) {
                for (j in objs.indices) {
                    if (i == j) continue
                    val other = objs[j]
                    if (!other.alive || !other.solid) continue
                    if (overlaps(newX, newY, obj.width, obj.height, other.x, other.y, other.width, other.height)) {
                        if (totalVy > 0f) {
                            newY = other.y - obj.height
                            if (finalVy > 80f && obj.bounciness > 0.05f) {
                                finalVy = -finalVy * obj.bounciness
                            } else {
                                finalVy = 0f
                                onGround = true
                            }
                            if (newContinuousVy > 0f) newContinuousVy = -newContinuousVy
                        } else if (totalVy < 0f) {
                            newY = other.y + other.height
                            finalVy = if (obj.bounciness > 0.05f) -finalVy * obj.bounciness else 0f
                            if (newContinuousVy < 0f) newContinuousVy = -newContinuousVy
                        }
                    }
                }
            }

            objs[i] = obj.copy(
                x = newX,
                y = newY,
                rotationDeg = newRot,
                hitFlashTimer = newFlash,
                vy = finalVy,
                continuousVx = newContinuousVx,
                continuousVy = newContinuousVy,
                onGround = onGround
            )
        }

        // 3. Detect overlaps
        val currentCollisions = mutableSetOf<Pair<String, String>>()
        val newlyEnteredPairs = mutableListOf<Pair<Int, Int>>()

        for (i in 0 until objs.size) {
            val a = objs[i]
            if (!a.alive) continue
            for (j in i + 1 until objs.size) {
                val b = objs[j]
                if (!b.alive) continue
                if (overlapsWithTolerance(a, b, COLLISION_TOLERANCE)) {
                    val key = if (a.id < b.id) a.id to b.id else b.id to a.id
                    currentCollisions.add(key)
                    if (key !in state.activeCollisions) {
                        newlyEnteredPairs.add(i to j)
                    }
                }
            }
        }

        // 4. Fire ON_COLLIDE rules (supporting Object ID, Tag, or ANY)
        val toDestroyIndices = mutableSetOf<Int>()
        for ((idxA, idxB) in newlyEnteredPairs) {
            val objA = objs[idxA]
            val objB = objs[idxB]

            val checkAndApply = { ownerIdx: Int, otherIdx: Int, owner: RuntimeObject, other: RuntimeObject ->
                for (rule in owner.rules) {
                    if (rule.triggerType != TriggerType.ON_COLLIDE) continue
                    val matchesTarget = when {
                        rule.triggerParam == "ANY" || rule.triggerParam.isBlank() -> true
                        rule.triggerParam.startsWith("TAG:") -> {
                            val reqTag = GameTag.fromRaw(rule.triggerParam.removePrefix("TAG:"))
                            other.tag == reqTag
                        }
                        else -> rule.triggerParam == other.id
                    }
                    if (!matchesTarget) continue

                    if (rule.actionType == ActionType.DESTROY) {
                        when (rule.parseDestroyTarget()) {
                            DestroyTarget.SELF -> toDestroyIndices.add(ownerIdx)
                            DestroyTarget.OTHER -> toDestroyIndices.add(otherIdx)
                        }
                    } else {
                        applyRuleAction(ownerIdx = ownerIdx, otherIdx = otherIdx, rule = rule, ctx = ctx)
                    }
                }
            }

            checkAndApply(idxA, idxB, objA, objB)
            checkAndApply(idxB, idxA, objB, objA)
        }

        if (ctx.shouldRestart) {
            reset(sourceProject)
            return state
        }

        for (idx in toDestroyIndices) {
            objs[idx] = objs[idx].copy(alive = false)
        }

        // Check ON_HEALTH_ZERO after collision damage
        for (i in objs.indices) {
            val obj = objs[i]
            if (!obj.alive) continue
            if (obj.maxHealth > 0 && obj.health <= 0 && !obj.healthZeroTriggered) {
                objs[i] = obj.copy(healthZeroTriggered = true)
                for (rule in obj.rules) {
                    if (rule.triggerType == TriggerType.ON_HEALTH_ZERO) {
                        applyRuleAction(ownerIdx = i, otherIdx = null, rule = rule, ctx = ctx)
                    }
                }
            }
        }

        if (ctx.shouldRestart) {
            reset(sourceProject)
            return state
        }

        if (spawnedObjects.isNotEmpty()) {
            objs.addAll(spawnedObjects)
        }

        // 5. Update particles
        val aliveParticles = mutableListOf<RuntimeParticle>()
        for (p in particles) {
            val nextLife = p.life - dt
            if (nextLife > 0f) {
                aliveParticles.add(
                    p.copy(
                        x = p.x + p.vx * dt,
                        y = p.y + p.vy * dt,
                        vy = p.vy + 320f * dt,
                        life = nextLife
                    )
                )
            }
        }

        // 6. Camera shake decay
        val nextShakeTime = (ctx.shakeTime - dt).coerceAtLeast(0f)
        val shakeMag = if (nextShakeTime > 0f) 10f * (nextShakeTime / 0.28f) else 0f
        val shakeX = if (shakeMag > 0f) random.nextFloat() * 2f * shakeMag - shakeMag else 0f
        val shakeY = if (shakeMag > 0f) random.nextFloat() * 2f * shakeMag - shakeMag else 0f

        state = state.copy(
            objects = objs,
            particles = aliveParticles.takeLast(MAX_PARTICLES),
            score = ctx.score,
            status = ctx.status,
            activeCollisions = currentCollisions,
            soundEventsToPlay = frameSounds,
            cameraShakeTime = nextShakeTime,
            cameraShakeX = shakeX,
            cameraShakeY = shakeY
        )
        return state
    }

    private data class ActionExecutionContext(
        val objs: MutableList<RuntimeObject>,
        val spawned: MutableList<RuntimeObject>,
        val particles: MutableList<RuntimeParticle>,
        val sounds: MutableList<String>,
        var score: Int,
        var status: GameStatus,
        var shakeTime: Float,
        var shouldRestart: Boolean
    )

    private fun applyRuleAction(
        ownerIdx: Int,
        otherIdx: Int?,
        rule: BlockRule,
        ctx: ActionExecutionContext
    ) {
        val owner = ctx.objs[ownerIdx]
        when (rule.actionType) {
            ActionType.MOVE -> {
                val speed = rule.parseMoveSpeed().speedUnitsPerSec
                val (cvx, cvy) = when (rule.parseMoveDirection()) {
                    MoveDirection.RIGHT -> speed to 0f
                    MoveDirection.LEFT -> -speed to 0f
                    MoveDirection.UP -> 0f to -speed
                    MoveDirection.DOWN -> 0f to speed
                }
                ctx.objs[ownerIdx] = owner.copy(continuousVx = cvx, continuousVy = cvy)
            }
            ActionType.JUMP -> {
                val canJump = if (rule.triggerType == TriggerType.ON_BUTTON && state.gravityEnabled && owner.useGravity) {
                    owner.onGround
                } else true
                if (canJump) {
                    ctx.objs[ownerIdx] = owner.copy(
                        vy = -rule.parseJumpPower().impulse,
                        onGround = false
                    )
                }
            }
            ActionType.FOLLOW_TARGET -> {
                ctx.objs[ownerIdx] = owner.copy(followTargetSpec = rule.parseFollowTargetId())
            }
            ActionType.SPAWN_OBJECT -> {
                if (ctx.objs.size + ctx.spawned.size < MAX_RUNTIME_OBJECTS) {
                    val dir = rule.parseSpawnDirection()
                    val kind = rule.parseSpawnPresetKind()
                    val speed = MoveSpeed.FAST.speedUnitsPerSec
                    val (svx, svy) = when (dir) {
                        MoveDirection.RIGHT -> speed to 0f
                        MoveDirection.LEFT -> -speed to 0f
                        MoveDirection.UP -> 0f to -speed
                        MoveDirection.DOWN -> 0f to speed
                    }
                    val (size, sprite, shape, color, tag) = when (kind) {
                        "COIN" -> SpawnTemplate(34f, SpriteType.COIN, ShapeType.STAR, "#F59E0B", GameTag.COIN)
                        "SLIME" -> SpawnTemplate(40f, SpriteType.SLIME, ShapeType.CIRCLE, "#8B5CF6", GameTag.ENEMY)
                        else -> SpawnTemplate(26f, SpriteType.ROCKET, ShapeType.CIRCLE, "#FF5A36", GameTag.PROJECTILE)
                    }
                    val sx = (owner.x + owner.width / 2f - size / 2f).coerceIn(0f, WORLD_WIDTH - size)
                    val sy = (owner.y + owner.height / 2f - size / 2f).coerceIn(0f, WORLD_HEIGHT - size)
                    ctx.spawned.add(
                        RuntimeObject(
                            id = "spawn_${UUID.randomUUID().toString().take(6)}",
                            name = kind,
                            tag = tag,
                            shape = shape,
                            sprite = sprite,
                            colorHex = color,
                            x = sx,
                            y = sy,
                            width = size,
                            height = size,
                            continuousVx = svx,
                            continuousVy = svy,
                            useGravity = false,
                            solid = false,
                            zOrder = 3
                        )
                    )
                }
            }
            ActionType.SPAWN_PARTICLES -> {
                val preset = rule.parseParticlePreset()
                val cx = owner.x + owner.width / 2f
                val cy = owner.y + owner.height / 2f
                val count = 14
                for (p in 0 until count) {
                    val angle = (p.toFloat() / count) * (Math.PI * 2.0) + random.nextDouble(-0.2, 0.2)
                    val speed = random.nextFloat() * 210f + 70f
                    val color = if (preset == com.example.model.ParticlePreset.CONFETTI) {
                        listOf("#FF5A36", "#06B6D4", "#F59E0B", "#10B981", "#8B5CF6")[p % 5]
                    } else {
                        preset.hexColor
                    }
                    ctx.particles.add(
                        RuntimeParticle(
                            x = cx,
                            y = cy,
                            vx = (cos(angle) * speed).toFloat(),
                            vy = (sin(angle) * speed).toFloat() - 60f,
                            radius = random.nextFloat() * 5f + 3f,
                            colorHex = color,
                            life = 0.55f,
                            maxLife = 0.55f
                        )
                    )
                }
            }
            ActionType.CAMERA_SHAKE -> {
                ctx.shakeTime = 0.28f
            }
            ActionType.DAMAGE_TARGET -> {
                val targetIdx = when (rule.parseDestroyTarget()) {
                    DestroyTarget.SELF -> ownerIdx
                    DestroyTarget.OTHER -> otherIdx
                }
                if (targetIdx != null && targetIdx in ctx.objs.indices) {
                    val target = ctx.objs[targetIdx]
                    if (target.maxHealth > 0 && target.alive) {
                        val nextHp = (target.health - 1).coerceAtLeast(0)
                        ctx.objs[targetIdx] = target.copy(
                            health = nextHp,
                            hitFlashTimer = 0.18f
                        )
                    } else if (target.alive) {
                        ctx.objs[targetIdx] = target.copy(hitFlashTimer = 0.18f)
                    }
                }
            }
            ActionType.TELEPORT -> {
                val dest = rule.parseTeleportDest()
                val (tx, ty) = when (dest) {
                    TeleportDestination.START -> owner.spawnX to owner.spawnY
                    TeleportDestination.CENTER -> ((WORLD_WIDTH - owner.width) / 2f) to ((WORLD_HEIGHT - owner.height) / 2f)
                    TeleportDestination.RANDOM_TOP -> (random.nextFloat() * (WORLD_WIDTH - owner.width).coerceAtLeast(1f)) to 20f
                }
                ctx.objs[ownerIdx] = owner.copy(x = tx, y = ty, vx = 0f, vy = 0f)
            }
            ActionType.TOGGLE_VISIBILITY -> {
                ctx.objs[ownerIdx] = owner.copy(visible = !owner.visible)
            }
            ActionType.DESTROY -> {
                ctx.objs[ownerIdx] = owner.copy(alive = false)
            }
            ActionType.ADD_SCORE -> {
                ctx.score += rule.parseScoreDelta()
            }
            ActionType.PLAY_SOUND -> {
                if (rule.actionParam.isNotBlank()) {
                    ctx.sounds.add(rule.actionParam)
                }
            }
            ActionType.WIN -> {
                ctx.status = GameStatus.WON
            }
            ActionType.RESTART -> {
                ctx.shouldRestart = true
            }
        }
    }

    private data class SpawnTemplate(
        val size: Float,
        val sprite: SpriteType,
        val shape: ShapeType,
        val color: String,
        val tag: GameTag
    )

    private fun computeChaseVelocity(
        chaser: RuntimeObject,
        targetSpec: String,
        objs: List<RuntimeObject>
    ): Pair<Float, Float> {
        val target = objs.firstOrNull { candidate ->
            candidate.alive && candidate.id != chaser.id && when {
                targetSpec.startsWith("TAG:") -> {
                    candidate.tag == GameTag.fromRaw(targetSpec.removePrefix("TAG:"))
                }
                else -> candidate.id == targetSpec
            }
        } ?: return 0f to 0f

        val dx = (target.x + target.width / 2f) - (chaser.x + chaser.width / 2f)
        val dy = (target.y + target.height / 2f) - (chaser.y + chaser.height / 2f)
        val dist = hypot(dx, dy)
        if (dist < 4f) return 0f to 0f
        val chaseSpeed = MoveSpeed.SLOW.speedUnitsPerSec
        val vx = (dx / dist) * chaseSpeed
        val vy = if (chaser.useGravity && state.gravityEnabled) 0f else (dy / dist) * chaseSpeed
        return vx to vy
    }

    private fun overlaps(
        ax: Float, ay: Float, aw: Float, ah: Float,
        bx: Float, by: Float, bw: Float, bh: Float
    ): Boolean {
        return ax < bx + bw &&
            ax + aw > bx &&
            ay < by + bh &&
            ay + ah > by
    }

    private fun overlapsWithTolerance(a: RuntimeObject, b: RuntimeObject, tol: Float): Boolean {
        return (a.x - tol) < (b.x + b.width) &&
            (a.x + a.width + tol) > b.x &&
            (a.y - tol) < (b.y + b.height) &&
            (a.y + a.height + tol) > b.y
    }
}
