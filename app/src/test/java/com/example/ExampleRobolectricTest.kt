package com.example

import android.content.Context
import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import com.example.data.ProjectExchange
import com.example.media.LocalAssetStore
import com.example.media.SynthPreset
import com.example.media.WavSoundSynthesizer
import com.example.model.ActionType
import com.example.model.BlockRule
import com.example.model.GameButton
import com.example.model.GameObject
import com.example.model.GameProject
import com.example.model.SampleProjects
import com.example.model.SpriteType
import com.example.model.TriggerType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("PlayBloques", appName)
  }

  @Test
  fun `export and import preserves sprites and rules`() {
    val sample = SampleProjects.createEditableExampleProject("user_test")
    val json = ProjectExchange.exportProjectToJson(sample)
    val imported = ProjectExchange.importProjectFromJson(json, "user_other").getOrThrow()

    assertEquals(sample.title, imported.title)
    assertEquals(sample.gravityEnabled, imported.gravityEnabled)

    val originalObjects = sample.parsedObjects()
    val importedObjects = imported.parsedObjects()
    assertEquals(originalObjects.size, importedObjects.size)

    val hero = importedObjects.first { it.id == "hero_cubo" }
    assertEquals(SpriteType.HERO_BOT, hero.sprite)
    assertTrue(hero.rules.isNotEmpty())
  }

  @Test
  fun `export and import preserves customSpriteId, PLAY_SOUND, and Unity 2D properties`() {
    val obj = GameObject(
      id = "o1",
      name = "TileHero",
      tag = com.example.model.GameTag.PLAYER,
      customSpriteId = "99aabb__Tile_1_1.png",
      rotationDeg = 45f,
      angularSpeed = 30f,
      flipX = true,
      opacity = 0.75f,
      zOrder = 3,
      visible = false,
      locked = true,
      bounciness = 0.8f,
      maxHealth = 5,
      isCameraTarget = true,
      rules = listOf(
        BlockRule(
          triggerType = TriggerType.ON_BUTTON,
          triggerParam = GameButton.ACTION.name,
          actionType = ActionType.PLAY_SOUND,
          actionParam = "effect.wav"
        )
      )
    )
    val project = GameProject(id = "p_ex", userId = "u1", title = "MediaRoundtrip")
      .withObjects(listOf(obj))

    val json = ProjectExchange.exportProjectToJson(project)
    val imported = ProjectExchange.importProjectFromJson(json, "u2").getOrThrow()
    val importedObj = imported.parsedObjects().first()

    assertEquals("99aabb__Tile_1_1.png", importedObj.customSpriteId)
    assertEquals(com.example.model.GameTag.PLAYER, importedObj.tag)
    assertEquals(45f, importedObj.rotationDeg, 0.01f)
    assertEquals(30f, importedObj.angularSpeed, 0.01f)
    assertTrue(importedObj.flipX)
    assertEquals(0.75f, importedObj.opacity, 0.01f)
    assertEquals(3, importedObj.zOrder)
    assertEquals(false, importedObj.visible)
    assertTrue(importedObj.locked)
    assertEquals(0.8f, importedObj.bounciness, 0.01f)
    assertEquals(5, importedObj.maxHealth)
    assertTrue(importedObj.isCameraTarget)
    assertEquals(ActionType.PLAY_SOUND, importedObj.rules.first().actionType)
    assertEquals("effect.wav", importedObj.rules.first().actionParam)
  }

  @Test
  fun `tileset slicing and custom sprite and wav storage work locally`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val sheet = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
    val tile = LocalAssetStore.sliceTileBitmap(sheet, cols = 4, rows = 4, colIndex = 1, rowIndex = 2)
    assertEquals(16, tile.width)
    assertEquals(16, tile.height)

    val spriteEntry = LocalAssetStore.saveBitmapAsSprite(context, tile, "Tile Prueba").getOrThrow()
    assertTrue(spriteEntry.file.exists())
    assertNotNull(LocalAssetStore.loadSpriteImageBitmap(context, spriteEntry.id))

    val samples = WavSoundSynthesizer.generateSamples(SynthPreset.COIN.params)
    val soundEntry = LocalAssetStore.saveSynthWavSound(context, samples, "Moneda SFX").getOrThrow()
    assertTrue(soundEntry.file.exists())
    assertTrue(LocalAssetStore.listCustomSounds(context).any { it.id == soundEntry.id })
  }
}
