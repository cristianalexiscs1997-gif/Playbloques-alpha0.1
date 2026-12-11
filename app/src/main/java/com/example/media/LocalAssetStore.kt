package com.example.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

data class CustomAssetEntry(
    val id: String,
    val name: String,
    val file: File
)

object LocalAssetStore {
    private const val SPRITES_DIR = "custom_sprites"
    private const val SOUNDS_DIR = "custom_sounds"
    private const val MAX_IMAGE_DIM = 512

    private val bitmapCache = ConcurrentHashMap<String, ImageBitmap>()

    private fun spritesDir(context: Context): File =
        File(context.applicationContext.filesDir, SPRITES_DIR).apply { mkdirs() }

    private fun soundsDir(context: Context): File =
        File(context.applicationContext.filesDir, SOUNDS_DIR).apply { mkdirs() }

    fun listCustomSprites(context: Context): List<CustomAssetEntry> {
        return spritesDir(context)
            .listFiles { file -> file.isFile && file.extension.lowercase() == "png" }
            ?.sortedByDescending { it.lastModified() }
            ?.map { file ->
                val rawName = file.nameWithoutExtension
                val displayName = rawName.substringAfter("__", rawName).replace('_', ' ')
                CustomAssetEntry(id = file.name, name = displayName, file = file)
            } ?: emptyList()
    }

    fun listCustomSounds(context: Context): List<CustomAssetEntry> {
        return soundsDir(context)
            .listFiles { file -> file.isFile }
            ?.sortedByDescending { it.lastModified() }
            ?.map { file ->
                val rawName = file.nameWithoutExtension
                val displayName = rawName.substringAfter("__", rawName).replace('_', ' ')
                CustomAssetEntry(id = file.name, name = displayName, file = file)
            } ?: emptyList()
    }

    fun loadSpriteImageBitmap(context: Context, assetId: String): ImageBitmap? {
        if (assetId.isBlank()) return null
        bitmapCache[assetId]?.let { return it }
        val file = File(spritesDir(context), assetId)
        if (!file.exists()) return null
        val decoded = BitmapFactory.decodeFile(file.absolutePath) ?: return null
        val imageBitmap = decoded.asImageBitmap()
        bitmapCache[assetId] = imageBitmap
        return imageBitmap
    }

    fun saveBitmapAsSprite(
        context: Context,
        bitmap: Bitmap,
        label: String
    ): Result<CustomAssetEntry> {
        return try {
            val safeLabel = label.trim().ifBlank { "Sprite" }
                .replace(Regex("[^a-zA-Z0-9áéíóúñÁÉÍÓÚÑ]+"), "_")
                .trim('_')
                .take(24)
                .ifBlank { "Sprite" }
            val fileName = "${UUID.randomUUID().toString().take(6)}__${safeLabel}.png"
            val outFile = File(spritesDir(context), fileName)
            val scaled = downscaleIfNeeded(bitmap, MAX_IMAGE_DIM)
            FileOutputStream(outFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.PNG, 100, fos)
            }
            bitmapCache[fileName] = scaled.asImageBitmap()
            Result.success(CustomAssetEntry(id = fileName, name = safeLabel.replace('_', ' '), file = outFile))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun decodeImageFromUri(context: Context, uri: Uri): Result<Bitmap> {
        return try {
            val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return Result.failure(IllegalArgumentException("No se pudo decodificar la imagen."))
            Result.success(downscaleIfNeeded(raw, 1024))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun sliceTileBitmap(
        source: Bitmap,
        cols: Int,
        rows: Int,
        colIndex: Int,
        rowIndex: Int
    ): Bitmap {
        val safeCols = cols.coerceIn(1, 16)
        val safeRows = rows.coerceIn(1, 16)
        val tileW = (source.width / safeCols).coerceAtLeast(1)
        val tileH = (source.height / safeRows).coerceAtLeast(1)
        val startX = (colIndex.coerceIn(0, safeCols - 1) * tileW).coerceAtMost(source.width - 1)
        val startY = (rowIndex.coerceIn(0, safeRows - 1) * tileH).coerceAtMost(source.height - 1)
        val actualW = tileW.coerceAtMost(source.width - startX).coerceAtLeast(1)
        val actualH = tileH.coerceAtMost(source.height - startY).coerceAtLeast(1)
        return Bitmap.createBitmap(source, startX, startY, actualW, actualH)
    }

    fun importAudioFromUri(context: Context, uri: Uri): Result<CustomAssetEntry> {
        return try {
            val displayName = resolveDisplayName(context, uri) ?: "Sonido"
            val ext = displayName.substringAfterLast('.', "wav")
                .lowercase()
                .takeIf { it in listOf("wav", "mp3", "ogg", "m4a", "aac") } ?: "wav"
            val baseName = displayName.substringBeforeLast('.')
                .replace(Regex("[^a-zA-Z0-9áéíóúñÁÉÍÓÚÑ]+"), "_")
                .trim('_')
                .take(24)
                .ifBlank { "Sonido" }

            val fileName = "${UUID.randomUUID().toString().take(6)}__${baseName}.$ext"
            val outFile = File(soundsDir(context), fileName)

            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return Result.failure(IllegalArgumentException("No se pudo leer el archivo de audio."))

            Result.success(CustomAssetEntry(id = fileName, name = baseName.replace('_', ' '), file = outFile))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun saveSynthWavSound(
        context: Context,
        samples: ShortArray,
        label: String,
        sampleRate: Int = WavSoundSynthesizer.SAMPLE_RATE
    ): Result<CustomAssetEntry> {
        return try {
            val safeLabel = label.trim().ifBlank { "Efecto" }
                .replace(Regex("[^a-zA-Z0-9áéíóúñÁÉÍÓÚÑ]+"), "_")
                .trim('_')
                .take(24)
                .ifBlank { "Efecto" }
            val fileName = "${UUID.randomUUID().toString().take(6)}__${safeLabel}.wav"
            val outFile = File(soundsDir(context), fileName)
            WavSoundSynthesizer.writeWavFile(samples, sampleRate, outFile)
            Result.success(CustomAssetEntry(id = fileName, name = safeLabel.replace('_', ' '), file = outFile))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun playSound(context: Context, soundId: String) {
        if (soundId.isBlank()) return
        val file = File(soundsDir(context), soundId)
        if (!file.exists()) return
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(file.absolutePath)
                setOnPreparedListener { it.start() }
                setOnCompletionListener { it.release() }
                setOnErrorListener { mp, _, _ ->
                    mp.release()
                    true
                }
                prepareAsync()
            }
            // Keep lint happy if unused reference
            player.hashCode()
        } catch (_: Exception) {
        }
    }

    fun getSoundDisplayName(context: Context, soundId: String): String {
        if (soundId.isBlank()) return "Sin sonido"
        val found = listCustomSounds(context).firstOrNull { it.id == soundId }
        return found?.name ?: soundId.substringAfter("__", soundId).substringBeforeLast('.')
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }
        } catch (_: Exception) {
            null
        }
    }

    private fun downscaleIfNeeded(src: Bitmap, maxDim: Int): Bitmap {
        if (src.width <= maxDim && src.height <= maxDim) return src
        val ratio = minOf(maxDim.toFloat() / src.width, maxDim.toFloat() / src.height)
        val newW = (src.width * ratio).toInt().coerceAtLeast(1)
        val newH = (src.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, newW, newH, true)
    }
}
