package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.model.ActionType
import com.example.model.BlockRule
import com.example.model.GameObject
import com.example.model.GameProject
import com.example.model.GameTag
import com.example.model.ShapeType
import com.example.model.SpriteType
import com.example.model.TriggerType
import java.io.File
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject

object ProjectExchange {

    fun exportProjectToJson(project: GameProject): String {
        val root = JSONObject().apply {
            put("format", "playbloques-2d")
            put("version", 1)
            put("title", project.title.take(60))
            put("description", project.description.take(200))
            put("backgroundColorHex", project.backgroundColorHex)
            put("gravityEnabled", project.gravityEnabled)
            put("gravityStrength", project.gravityStrength)

            val objectsArr = JSONArray()
            project.parsedObjects().take(40).forEach { obj ->
                val objJson = JSONObject().apply {
                    put("id", obj.id)
                    put("name", obj.name)
                    put("tag", obj.tag.name)
                    put("shape", obj.shape.name)
                    put("sprite", obj.sprite.name)
                    put("customSpriteId", obj.customSpriteId)
                    put("colorHex", obj.colorHex)
                    put("x", obj.x.toDouble())
                    put("y", obj.y.toDouble())
                    put("width", obj.width.toDouble())
                    put("height", obj.height.toDouble())
                    put("rotationDeg", obj.rotationDeg.toDouble())
                    put("angularSpeed", obj.angularSpeed.toDouble())
                    put("flipX", obj.flipX)
                    put("opacity", obj.opacity.toDouble())
                    put("zOrder", obj.zOrder)
                    put("visible", obj.visible)
                    put("locked", obj.locked)
                    put("useGravity", obj.useGravity)
                    put("solid", obj.solid)
                    put("bounciness", obj.bounciness.toDouble())
                    put("maxHealth", obj.maxHealth)
                    put("isCameraTarget", obj.isCameraTarget)

                    val rulesArr = JSONArray()
                    obj.rules.take(20).forEach { rule ->
                        rulesArr.put(
                            JSONObject().apply {
                                put("id", rule.id)
                                put("triggerType", rule.triggerType.name)
                                put("triggerParam", rule.triggerParam)
                                put("actionType", rule.actionType.name)
                                put("actionParam", rule.actionParam)
                            }
                        )
                    }
                    put("rules", rulesArr)
                }
                objectsArr.put(objJson)
            }
            put("objects", objectsArr)
        }
        return root.toString(2)
    }

    fun importProjectFromJson(jsonText: String, userId: String): Result<GameProject> {
        return try {
            val root = JSONObject(jsonText)
            val format = root.optString("format", "")
            if (format.isNotBlank() && format != "playbloques-2d") {
                return Result.failure(IllegalArgumentException("Formato de archivo no compatible."))
            }

            val title = root.optString("title", "Juego importado").trim().ifBlank { "Juego importado" }.take(60)
            val description = root.optString("description", "Proyecto importado en PlayBloques").take(200)
            val bg = root.optString("backgroundColorHex", "#13152A").ifBlank { "#13152A" }.take(9)
            val gravityEnabled = root.optBoolean("gravityEnabled", true)
            val gravityStrength = root.optDouble("gravityStrength", 1.0).coerceIn(0.2, 2.5)

            val objectsArr = root.optJSONArray("objects") ?: JSONArray()
            val parsedObjects = mutableListOf<GameObject>()
            val limit = minOf(objectsArr.length(), 40)

            for (i in 0 until limit) {
                val objJson = objectsArr.optJSONObject(i) ?: continue
                val rulesArr = objJson.optJSONArray("rules") ?: JSONArray()
                val parsedRules = mutableListOf<BlockRule>()
                val ruleLimit = minOf(rulesArr.length(), 20)

                for (r in 0 until ruleLimit) {
                    val rJson = rulesArr.optJSONObject(r) ?: continue
                    parsedRules.add(
                        BlockRule(
                            id = rJson.optString("id", "").ifBlank { UUID.randomUUID().toString().take(8) },
                            triggerType = TriggerType.fromRaw(rJson.optString("triggerType")),
                            triggerParam = rJson.optString("triggerParam", ""),
                            actionType = ActionType.fromRaw(rJson.optString("actionType")),
                            actionParam = rJson.optString("actionParam", "")
                        )
                    )
                }

                parsedObjects.add(
                    GameObject(
                        id = objJson.optString("id", "").ifBlank { UUID.randomUUID().toString().take(8) },
                        name = objJson.optString("name", "Objeto").ifBlank { "Objeto" }.take(28),
                        tag = GameTag.fromRaw(objJson.optString("tag")),
                        shape = ShapeType.fromRaw(objJson.optString("shape")),
                        sprite = SpriteType.fromRaw(objJson.optString("sprite")),
                        customSpriteId = objJson.optString("customSpriteId", ""),
                        colorHex = objJson.optString("colorHex", "#FF5A36").ifBlank { "#FF5A36" },
                        x = objJson.optDouble("x", 200.0).toFloat(),
                        y = objJson.optDouble("y", 250.0).toFloat(),
                        width = objJson.optDouble("width", 56.0).toFloat().coerceIn(24f, 1000f),
                        height = objJson.optDouble("height", 56.0).toFloat().coerceIn(20f, 600f),
                        rotationDeg = objJson.optDouble("rotationDeg", 0.0).toFloat() % 360f,
                        angularSpeed = objJson.optDouble("angularSpeed", 0.0).toFloat().coerceIn(-360f, 360f),
                        flipX = objJson.optBoolean("flipX", false),
                        opacity = objJson.optDouble("opacity", 1.0).toFloat().coerceIn(0.1f, 1f),
                        zOrder = objJson.optInt("zOrder", 0).coerceIn(-5, 5),
                        visible = objJson.optBoolean("visible", true),
                        locked = objJson.optBoolean("locked", false),
                        useGravity = objJson.optBoolean("useGravity", false),
                        solid = objJson.optBoolean("solid", true),
                        bounciness = objJson.optDouble("bounciness", 0.0).toFloat().coerceIn(0f, 1f),
                        maxHealth = objJson.optInt("maxHealth", 0).coerceIn(0, 10),
                        isCameraTarget = objJson.optBoolean("isCameraTarget", false),
                        rules = parsedRules
                    )
                )
            }

            val project = GameProject(
                userId = userId,
                title = title,
                description = description,
                backgroundColorHex = bg,
                gravityEnabled = gravityEnabled,
                gravityStrength = gravityStrength,
                exampleTemplate = false
            ).withObjects(parsedObjects)

            Result.success(project)
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("No se pudo leer el archivo del proyecto.", e))
        }
    }

    fun suggestedFileName(project: GameProject): String {
        val slug = project.title.lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifBlank { "mi_juego" }
        return "$slug.playbloques.json"
    }

    fun shareProjectFile(context: Context, project: GameProject): Result<Unit> {
        return try {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, suggestedFileName(project))
            file.writeText(exportProjectToJson(project), Charsets.UTF_8)

            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Juego PlayBloques: ${project.title}")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Te comparto mi juego 2D «${project.title}» creado en PlayBloques. Ábrelo desde «Importar proyecto» en la app."
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(sendIntent, "Compartir proyecto 2D")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
