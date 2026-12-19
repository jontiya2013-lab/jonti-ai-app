package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ai.PlaceholderPhotoEditRepository
import com.example.data.local.ChatHistoryRepository
import com.example.data.local.JontiDatabase
import com.example.data.media.PhotoStorageHelper
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.EditingToolsSheet
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.PhotoInspectorDialog
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.JontiAiTheme
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.JontiEffect
import com.example.ui.viewmodel.JontiViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        val db = JontiDatabase.getInstance(applicationContext)
        val chatRepository = ChatHistoryRepository(db.chatDao())
        val aiRepository = PlaceholderPhotoEditRepository()
        val storageHelper = PhotoStorageHelper(applicationContext)

        setContent {
            JontiAiTheme {
                val jontiViewModel: JontiViewModel = viewModel(
                    factory = JontiViewModel.Factory(
                        chatHistoryRepository = chatRepository,
                        photoEditRepository = aiRepository,
                        photoStorageHelper = storageHelper
                    )
                )
                JontiAiApp(viewModel = jontiViewModel)
            }
        }
    }
}

@Composable
private fun JontiAiApp(viewModel: JontiViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val chatPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.attachPickedPhoto(uri)
        }
    }

    val welcomePhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.startStudioWithPhoto(uri)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is JontiEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.text)
                is JontiEffect.LaunchShare -> {
                    val chooser = Intent.createChooser(effect.intent, "Share photo")
                    context.startActivity(chooser)
                }
            }
        }
    }

    // System back button support for secondary screens and overlays
    BackHandler(
        enabled = uiState.currentScreen != AppScreen.WELCOME ||
            uiState.isToolsSheetOpen ||
            uiState.inspectorPayload != null
    ) {
        viewModel.navigateBack()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(targetState = uiState.currentScreen, label = "jonti_screen") { screen ->
            when (screen) {
                AppScreen.WELCOME -> {
                    WelcomeScreen(
                        requiresFirebaseSetup = uiState.requiresFirebaseSetup,
                        onStartChat = { viewModel.enterStudio() },
                        onOpenGallery = {
                            welcomePhotoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                }

                AppScreen.CHAT -> {
                    ChatScreen(
                        uiState = uiState,
                        messages = messages,
                        onBack = { viewModel.navigateBack() },
                        onOpenHistory = { viewModel.openHistory() },
                        onNewChat = { viewModel.startNewSession() },
                        onPickPhoto = {
                            chatPhotoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onOpenTools = { viewModel.setToolsSheetOpen(true) },
                        onSelectTool = { tool -> viewModel.selectTool(tool) },
                        onClearTool = { viewModel.clearSelectedTool() },
                        onRemoveAttachment = { viewModel.clearPendingPhoto() },
                        onComposerChange = { viewModel.updateComposerText(it) },
                        onSend = { viewModel.sendCurrentMessage() },
                        onInspectMessage = { viewModel.openInspector(it) },
                        onSavePhoto = { path -> viewModel.savePhotoToGallery(path) },
                        onSharePhoto = { path -> viewModel.sharePhoto(path) },
                        onReusePhoto = { path -> viewModel.reusePhotoForEditing(path) },
                        onCopyText = { text ->
                            val clipboard =
                                context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("JONTI AI", text))
                            scope.launch { snackbarHostState.showSnackbar("Response copied") }
                        }
                    )
                }

                AppScreen.HISTORY -> {
                    HistoryScreen(
                        sessions = sessions,
                        activeSessionId = uiState.activeSessionId,
                        onBack = { viewModel.navigateBack() },
                        onSelectSession = { sessionId -> viewModel.selectSession(sessionId) },
                        onNewSession = { viewModel.startNewSession() },
                        onDeleteSession = { sessionId -> viewModel.deleteSession(sessionId) }
                    )
                }
            }
        }

        if (uiState.isToolsSheetOpen) {
            EditingToolsSheet(
                selectedTool = uiState.selectedTool,
                onSelectTool = { tool -> viewModel.selectTool(tool) },
                onDismiss = { viewModel.setToolsSheetOpen(false) }
            )
        }

        val inspector = uiState.inspectorPayload
        if (inspector != null) {
            PhotoInspectorDialog(
                payload = inspector,
                onDismiss = { viewModel.closeInspector() },
                onSave = { path -> viewModel.savePhotoToGallery(path) },
                onShare = { path -> viewModel.sharePhoto(path) },
                onEditAgain = { path -> viewModel.reusePhotoForEditing(path) }
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 84.dp, start = 16.dp, end = 16.dp)
        )
    }
}
