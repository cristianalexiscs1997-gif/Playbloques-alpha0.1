package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOut
import com.example.data.ProjectRepository
import com.example.ui.screens.PlayGameScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.SceneEditorScreen
import com.example.ui.theme.PlayBloquesTheme
import com.example.viewmodel.StudioScreen
import com.example.viewmodel.StudioViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PlayBloquesTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        val uid = user.uid
        key(uid) {
            AuthenticatedStudio(currentUserId = uid)
        }
    }
}

@Composable
private fun AuthenticatedStudio(currentUserId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val studioViewModel: StudioViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                StudioViewModel(
                    repository = ProjectRepository(db),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val projectsState by studioViewModel.projectsState.collectAsStateWithLifecycle()
    val screen by studioViewModel.screen.collectAsStateWithLifecycle()
    val activeProject by studioViewModel.activeProject.collectAsStateWithLifecycle()
    val selectedObjectId by studioViewModel.selectedObjectId.collectAsStateWithLifecycle()
    val hasUnsavedChanges by studioViewModel.hasUnsavedChanges.collectAsStateWithLifecycle()
    val isSaving by studioViewModel.isSaving.collectAsStateWithLifecycle()
    val snackbarMessage by studioViewModel.snackbarMessage.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = screen,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "studio_screen_transition"
    ) { targetScreen ->
        when (targetScreen) {
            StudioScreen.PROJECTS -> {
                ProjectsScreen(
                    projectsState = projectsState,
                    isSaving = isSaving,
                    snackbarMessage = snackbarMessage,
                    onClearSnackbar = studioViewModel::clearSnackbar,
                    onCreateBlankProject = studioViewModel::createBlankProject,
                    onCreateExampleProject = studioViewModel::createExampleProject,
                    onImportProjectJson = studioViewModel::importProjectFromJson,
                    onShowMessage = studioViewModel::showMessage,
                    onOpenProject = studioViewModel::openProjectInEditor,
                    onPlayProject = studioViewModel::playFromProjectCard,
                    onDeleteProject = studioViewModel::deleteProject,
                    onSignOut = {
                        signOut(credentialManager = credentialManager, scope = scope)
                    }
                )
            }

            StudioScreen.EDITOR -> {
                val project = activeProject
                if (project == null) {
                    studioViewModel.exitEditorToProjects()
                } else {
                    SceneEditorScreen(
                        project = project,
                        selectedObjectId = selectedObjectId,
                        hasUnsavedChanges = hasUnsavedChanges,
                        isSaving = isSaving,
                        snackbarMessage = snackbarMessage,
                        onClearSnackbar = studioViewModel::clearSnackbar,
                        onShowMessage = studioViewModel::showMessage,
                        onBack = studioViewModel::exitEditorToProjects,
                        onSave = studioViewModel::saveActiveProject,
                        onPlay = studioViewModel::enterPlayMode,
                        onSelectObject = studioViewModel::selectObject,
                        onAddPresetObject = studioViewModel::addObjectFromPreset,
                        onDuplicateObject = studioViewModel::duplicateObject,
                        onMoveObject = studioViewModel::updateObjectPosition,
                        onUpdateObject = studioViewModel::updateGameObject,
                        onDeleteObject = studioViewModel::deleteObject,
                        onAddRule = studioViewModel::addRuleToObject,
                        onUpdateRule = studioViewModel::updateRuleOnObject,
                        onDeleteRule = studioViewModel::deleteRuleFromObject,
                        onUpdateSceneSettings = studioViewModel::updateSceneSettings
                    )
                }
            }

            StudioScreen.PLAY -> {
                val project = activeProject
                if (project == null) {
                    studioViewModel.exitEditorToProjects()
                } else {
                    PlayGameScreen(
                        project = project,
                        onBack = { openEditor -> studioViewModel.exitPlayMode(toEditor = openEditor) }
                    )
                }
            }
        }
    }
}
