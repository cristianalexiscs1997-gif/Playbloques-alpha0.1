package com.example.data

import android.content.Context
import com.example.R
import com.example.model.GameProject
import com.example.model.SampleProjects
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ProjectRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Debes iniciar sesión con Google para guardar proyectos.")
    }

    fun observeProjects(userId: String): Flow<List<GameProject>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "El usuario autenticado no coincide." }
        val path = "users/$uid/projects"
        emitAll(
            db.collection("users").document(uid).collection("projects")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        GameProject::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createProject(project: GameProject): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/projects"
        return try {
            val uid = requireUserId()
            val safeTitle = project.title.trim().ifBlank { "Mi juego 2D" }.take(60)
            val safeDescription = project.description.trim().take(200)
            val safeBg = project.backgroundColorHex.ifBlank { "#13152A" }.take(9)
            val safeGravity = project.gravityStrength.coerceIn(0.0, 3.0)
            val safeObjects = project.objects.take(40)

            val docRef = db.collection("users").document(uid).collection("projects").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "title" to safeTitle,
                "description" to safeDescription,
                "backgroundColorHex" to safeBg,
                "gravityEnabled" to project.gravityEnabled,
                "gravityStrength" to safeGravity,
                "exampleTemplate" to project.exampleTemplate,
                "objects" to safeObjects,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveProject(project: GameProject): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/projects/${project.id}"
        return try {
            val uid = requireUserId()
            require(project.id.isNotBlank()) { "El ID del proyecto no puede estar vacío." }
            val safeTitle = project.title.trim().ifBlank { "Mi juego 2D" }.take(60)
            val safeDescription = project.description.trim().take(200)
            val safeBg = project.backgroundColorHex.ifBlank { "#13152A" }.take(9)
            val safeGravity = project.gravityStrength.coerceIn(0.0, 3.0)
            val safeObjects = project.objects.take(40)

            val docRef = db.collection("users").document(uid)
                .collection("projects").document(project.id)
            docPath = docRef.path

            docRef.update(
                mapOf(
                    "title" to safeTitle,
                    "description" to safeDescription,
                    "backgroundColorHex" to safeBg,
                    "gravityEnabled" to project.gravityEnabled,
                    "gravityStrength" to safeGravity,
                    "exampleTemplate" to project.exampleTemplate,
                    "objects" to safeObjects,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteProject(projectId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/projects/$projectId"
        return try {
            val uid = requireUserId()
            require(projectId.isNotBlank()) { "El ID del proyecto no puede estar vacío." }
            val docRef = db.collection("users").document(uid)
                .collection("projects").document(projectId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createExampleProjectForUser(): Result<String> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Usuario no autenticado."))
        return createProject(SampleProjects.createEditableExampleProject(uid))
    }
}
