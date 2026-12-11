package com.example

import com.example.engine.GameEngine
import com.example.engine.GameStatus
import com.example.media.SynthPreset
import com.example.media.WavSoundSynthesizer
import com.example.model.ActionType
import com.example.model.BlockRule
import com.example.model.DestroyTarget
import com.example.model.GameButton
import com.example.model.GameObject
import com.example.model.GameProject
import com.example.model.GameTag
import com.example.model.MoveDirection
import com.example.model.MoveSpeed
import com.example.model.ParticlePreset
import com.example.model.SampleProjects
import com.example.model.ShapeType
import com.example.model.TriggerType
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTest {

    @Test
    fun exampleGameInitializesAndPatrolMovesOnStart() {
        val project = SampleProjects.createEditableExampleProject("user_1")
        val engine = GameEngine(project)

        val orbBefore = engine.state.objects.first { it.id == "orb_patrol" }
        engine.step(0.03f, emptySet(), emptySet())
        val orbAfter = engine.state.objects.first { it.id == "orb_patrol" }

        assertTrue("Orb should move left on start", orbAfter.x < orbBefore.x)
        assertEquals(GameStatus.RUNNING, engine.state.status)
    }

    @Test
    fun gravityLandsHeroOnFloorAndJumpWorks() {
        val project = SampleProjects.createEditableExampleProject("user_1")
        val engine = GameEngine(project)

        // Step 1 second so hero falls onto ground_floor (y = 540, hero height = 56 -> y = 484)
        repeat(40) {
            engine.step(0.025f, emptySet(), emptySet())
        }
        val heroOnFloor = engine.state.objects.first { it.id == "hero_cubo" }
        assertTrue("Hero should land on ground floor", heroOnFloor.onGround)
        assertEquals(484f, heroOnFloor.y, 1f)

        // Press Jump button
        engine.step(0.02f, setOf(GameButton.JUMP), setOf(GameButton.JUMP))
        engine.step(0.02f, setOf(GameButton.JUMP), emptySet())
        val heroJumping = engine.state.objects.first { it.id == "hero_cubo" }
        assertTrue("Hero should move upward after jump", heroJumping.y < 484f)
    }

    @Test
    fun collisionTriggersScoreDestroyWinAndRestart() {
        val coin = GameObject(
            id = "coin",
            name = "Moneda",
            shape = ShapeType.STAR,
            x = 120f,
            y = 100f,
            width = 40f,
            height = 40f,
            useGravity = false,
            solid = false,
            rules = listOf(
                BlockRule(
                    triggerType = TriggerType.ON_COLLIDE,
                    triggerParam = "hero",
                    actionType = ActionType.DESTROY,
                    actionParam = DestroyTarget.SELF.name
                )
            )
        )
        val goal = GameObject(
            id = "goal",
            name = "Meta",
            shape = ShapeType.STAR,
            x = 200f,
            y = 100f,
            width = 40f,
            height = 40f,
            useGravity = false,
            solid = false
        )
        val hero = GameObject(
            id = "hero",
            name = "Héroe",
            shape = ShapeType.SQUARE,
            x = 100f,
            y = 100f,
            width = 40f,
            height = 40f,
            useGravity = false,
            solid = true,
            rules = listOf(
                BlockRule(
                    triggerType = TriggerType.ON_BUTTON,
                    triggerParam = GameButton.RIGHT.name,
                    actionType = ActionType.MOVE,
                    actionParam = "${MoveDirection.RIGHT.name}:${MoveSpeed.FAST.name}"
                ),
                BlockRule(
                    triggerType = TriggerType.ON_COLLIDE,
                    triggerParam = "coin",
                    actionType = ActionType.ADD_SCORE,
                    actionParam = "10"
                ),
                BlockRule(
                    triggerType = TriggerType.ON_COLLIDE,
                    triggerParam = "goal",
                    actionType = ActionType.WIN,
                    actionParam = ""
                )
            )
        )

        val project = GameProject(
            id = "p1",
            userId = "u1",
            title = "Test",
            gravityEnabled = false
        ).withObjects(listOf(coin, goal, hero))

        val engine = GameEngine(project)
        // Step right so hero touches coin (already overlapping at x=100..140 vs 120..160)
        engine.step(0.02f, setOf(GameButton.RIGHT), setOf(GameButton.RIGHT))
        assertEquals(10, engine.state.score)
        assertFalse(engine.state.objects.first { it.id == "coin" }.alive)

        // Move further right until touching goal
        repeat(20) {
            engine.step(0.025f, setOf(GameButton.RIGHT), emptySet())
        }
        assertEquals(GameStatus.WON, engine.state.status)

        // Test restart action
        val restartProject = project.withObjects(
            listOf(
                hero.copy(
                    rules = listOf(
                        BlockRule(
                            triggerType = TriggerType.ON_BUTTON,
                            triggerParam = GameButton.ACTION.name,
                            actionType = ActionType.RESTART,
                            actionParam = ""
                        )
                    )
                )
            )
        )
        val engine2 = GameEngine(restartProject)
        engine2.step(0.02f, setOf(GameButton.ACTION), setOf(GameButton.ACTION))
        assertEquals(1, engine2.state.restartCount)
    }

    @Test
    fun playSoundActionTriggersOnStartAndButtonPressOnlyOnce() {
        val hero = GameObject(
            id = "hero_audio",
            name = "Héroe",
            customSpriteId = "abc123__Mi_Sprite.png",
            rules = listOf(
                BlockRule(
                    triggerType = TriggerType.ON_START,
                    actionType = ActionType.PLAY_SOUND,
                    actionParam = "intro.wav"
                ),
                BlockRule(
                    triggerType = TriggerType.ON_BUTTON,
                    triggerParam = GameButton.JUMP.name,
                    actionType = ActionType.PLAY_SOUND,
                    actionParam = "salto.wav"
                )
            )
        )
        val project = GameProject(id = "p_audio", userId = "u1", title = "AudioTest")
            .withObjects(listOf(hero))

        val engine = GameEngine(project)
        assertEquals(listOf("intro.wav"), engine.state.soundEventsToPlay)
        assertEquals("abc123__Mi_Sprite.png", engine.state.objects.first().customSpriteId)

        // Frame without justPressed clears start sound
        engine.step(0.02f, emptySet(), emptySet())
        assertTrue(engine.state.soundEventsToPlay.isEmpty())

        // Frame with JUMP justPressed triggers salto.wav once
        engine.step(0.02f, setOf(GameButton.JUMP), setOf(GameButton.JUMP))
        assertEquals(listOf("salto.wav"), engine.state.soundEventsToPlay)

        // Holding JUMP next frame does not re-trigger
        engine.step(0.02f, setOf(GameButton.JUMP), emptySet())
        assertTrue(engine.state.soundEventsToPlay.isEmpty())
    }

    @Test
    fun wavSynthesizerGeneratesValidPcmAndWavFile() {
        val samples = WavSoundSynthesizer.generateSamples(SynthPreset.JUMP.params)
        assertTrue("Expected generated audio samples", samples.size > 1000)

        val tempWav = File.createTempFile("playbloques_test_", ".wav")
        try {
            WavSoundSynthesizer.writeWavFile(samples, WavSoundSynthesizer.SAMPLE_RATE, tempWav)
            val bytes = tempWav.readBytes()
            assertEquals("RIFF", String(bytes.copyOfRange(0, 4), Charsets.US_ASCII))
            assertEquals("WAVE", String(bytes.copyOfRange(8, 12), Charsets.US_ASCII))
            assertEquals(44 + samples.size * 2, bytes.size)
        } finally {
            tempWav.delete()
        }
    }

    @Test
    fun timerSpawnsObjectsTapTriggersParticlesAndSpinRotates() {
        val turret = GameObject(
            id = "turret",
            name = "Torreta",
            x = 400f,
            y = 300f,
            angularSpeed = 90f,
            useGravity = false,
            rules = listOf(
                BlockRule(
                    triggerType = TriggerType.ON_TIMER,
                    triggerParam = "0.5",
                    actionType = ActionType.SPAWN_OBJECT,
                    actionParam = "${MoveDirection.LEFT.name}:FIREBALL"
                )
            )
        )
        val btn = GameObject(
            id = "touch_btn",
            name = "Botón",
            x = 100f,
            y = 100f,
            useGravity = false,
            rules = listOf(
                BlockRule(
                    triggerType = TriggerType.ON_TAP_OBJECT,
                    actionType = ActionType.ADD_SCORE,
                    actionParam = "25"
                ),
                BlockRule(
                    triggerType = TriggerType.ON_TAP_OBJECT,
                    actionType = ActionType.SPAWN_PARTICLES,
                    actionParam = ParticlePreset.CONFETTI.name
                )
            )
        )

        val project = GameProject(id = "p_unity", userId = "u1", title = "Unity2D", gravityEnabled = false)
            .withObjects(listOf(turret, btn))
        val engine = GameEngine(project)

        // Tap button
        engine.step(0.02f, emptySet(), emptySet(), tappedObjectIds = setOf("touch_btn"))
        assertEquals(25, engine.state.score)
        assertTrue("Expected particles from tap", engine.state.particles.isNotEmpty())

        // Advance time past 0.5s in 0.04s steps (15 * 0.04 = 0.6s)
        repeat(15) {
            engine.step(0.04f, emptySet(), emptySet())
        }
        assertTrue("Turret should have spawned projectile", engine.state.objects.size > 2)
        val rotatedTurret = engine.state.objects.first { it.id == "turret" }
        assertTrue("Turret should rotate via angularSpeed", rotatedTurret.rotationDeg > 40f)
    }

    @Test
    fun tagCollisionDamagesHealthAndTriggersHealthZeroAndBounciness() {
        val enemy = GameObject(
            id = "enemy_1",
            name = "Enemigo",
            tag = GameTag.ENEMY,
            x = 120f,
            y = 100f,
            width = 50f,
            height = 50f,
            useGravity = false,
            solid = false
        )
        val hero = GameObject(
            id = "hero_hp",
            name = "Héroe",
            tag = GameTag.PLAYER,
            x = 120f,
            y = 100f,
            width = 50f,
            height = 50f,
            maxHealth = 1,
            useGravity = false,
            solid = false,
            rules = listOf(
                BlockRule(
                    triggerType = TriggerType.ON_COLLIDE,
                    triggerParam = "TAG:${GameTag.ENEMY.name}",
                    actionType = ActionType.DAMAGE_TARGET,
                    actionParam = DestroyTarget.SELF.name
                ),
                BlockRule(
                    triggerType = TriggerType.ON_HEALTH_ZERO,
                    actionType = ActionType.DESTROY,
                    actionParam = DestroyTarget.SELF.name
                )
            )
        )

        val project = GameProject(id = "p_hp", userId = "u1", title = "HPTest", gravityEnabled = false)
            .withObjects(listOf(enemy, hero))
        val engine = GameEngine(project)
        engine.step(0.02f, emptySet(), emptySet())

        val heroState = engine.state.objects.first { it.id == "hero_hp" }
        assertEquals(0, heroState.health)
        assertFalse("Hero should be destroyed on ON_HEALTH_ZERO", heroState.alive)
    }
}
