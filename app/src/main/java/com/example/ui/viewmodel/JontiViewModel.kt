package com.example.ui.viewmodel

import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.PhotoEditRepository
import com.example.data.ai.PhotoEditRequest
import com.example.data.local.ChatHistoryRepository
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatSessionEntity
import com.example.data.media.PhotoStorageHelper
import com.example.data.media.StoredPhoto
import com.example.data.model.EditingTool
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen {
    WELCOME,
    CHAT,
    HISTORY
}

data class InspectorPayload(
    val imagePath: String,
    val toolId: String?,
    val isPlaceholder: Boolean,
    val planSummary: String?
)

data class JontiUiState(
    val currentScreen: AppScreen = AppScreen.WELCOME,
    val activeSessionId: Long? = null,
    val composerText: String = "",
    val pendingPhoto: StoredPhoto? = null,
    val selectedTool: EditingTool? = null,
    val isProcessing: Boolean = false,
    val isToolsSheetOpen: Boolean = false,
    val inspectorPayload: InspectorPayload? = null,
    val errorMessage: String? = null,
    val requiresFirebaseSetup: Boolean = true
)

sealed interface JontiEffect {
    data class ShowMessage(val text: String) : JontiEffect
    data class LaunchShare(val intent: Intent) : JontiEffect
}

@OptIn(ExperimentalCoroutinesApi::class)
class JontiViewModel(
    private val chatHistoryRepository: ChatHistoryRepository,
    private val photoEditRepository: PhotoEditRepository,
    private val photoStorageHelper: PhotoStorageHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        JontiUiState(requiresFirebaseSetup = photoEditRepository.requiresFirebaseSetup)
    )
    val uiState: StateFlow<JontiUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<JontiEffect>()
    val effects: SharedFlow<JontiEffect> = _effects.asSharedFlow()

    val sessions: StateFlow<List<ChatSessionEntity>> = chatHistoryRepository.sessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    private val activeSessionIdFlow = MutableStateFlow<Long?>(null)

    val messages: StateFlow<List<ChatMessageEntity>> = activeSessionIdFlow
        .flatMapLatest { sessionId ->
            if (sessionId == null) flowOf(emptyList())
            else chatHistoryRepository.observeMessages(sessionId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    fun enterStudio() {
        viewModelScope.launch {
            val sessionId = ensureActiveSession()
            _uiState.update {
                it.copy(
                    currentScreen = AppScreen.CHAT,
                    activeSessionId = sessionId,
                    errorMessage = null
                )
            }
        }
    }

    fun startStudioWithPhoto(uri: Uri) {
        viewModelScope.launch {
            val sessionId = ensureActiveSession()
            _uiState.update {
                it.copy(
                    currentScreen = AppScreen.CHAT,
                    activeSessionId = sessionId,
                    errorMessage = null
                )
            }
            attachPickedPhoto(uri)
        }
    }

    fun openHistory() {
        _uiState.update { it.copy(currentScreen = AppScreen.HISTORY) }
    }

    fun navigateBack() {
        _uiState.update { state ->
            when {
                state.inspectorPayload != null -> state.copy(inspectorPayload = null)
                state.isToolsSheetOpen -> state.copy(isToolsSheetOpen = false)
                state.currentScreen == AppScreen.HISTORY -> state.copy(currentScreen = AppScreen.CHAT)
                state.currentScreen == AppScreen.CHAT -> state.copy(currentScreen = AppScreen.WELCOME)
                else -> state
            }
        }
    }

    fun selectSession(sessionId: Long) {
        activeSessionIdFlow.value = sessionId
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.CHAT,
                activeSessionId = sessionId,
                pendingPhoto = null,
                selectedTool = null,
                errorMessage = null
            )
        }
    }

    fun startNewSession() {
        viewModelScope.launch {
            val id = chatHistoryRepository.createSession("New Edit Chat")
            activeSessionIdFlow.value = id
            _uiState.update {
                it.copy(
                    currentScreen = AppScreen.CHAT,
                    activeSessionId = id,
                    composerText = "",
                    pendingPhoto = null,
                    selectedTool = null,
                    errorMessage = null
                )
            }
        }
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            chatHistoryRepository.deleteSession(sessionId)
            if (activeSessionIdFlow.value == sessionId) {
                val next = chatHistoryRepository.getMostRecentSession()?.id
                activeSessionIdFlow.value = next
                _uiState.update { it.copy(activeSessionId = next) }
            }
        }
    }

    fun updateComposerText(value: String) {
        _uiState.update { it.copy(composerText = value, errorMessage = null) }
    }

    fun setToolsSheetOpen(open: Boolean) {
        _uiState.update { it.copy(isToolsSheetOpen = open) }
    }

    fun selectTool(tool: EditingTool, populatePrompt: Boolean = true) {
        _uiState.update { state ->
            val nextText = if (populatePrompt && state.composerText.isBlank()) {
                tool.promptTemplate
            } else {
                state.composerText
            }
            state.copy(
                selectedTool = tool,
                composerText = nextText,
                isToolsSheetOpen = false,
                errorMessage = null
            )
        }
    }

    fun clearSelectedTool() {
        _uiState.update { it.copy(selectedTool = null) }
    }

    fun attachPickedPhoto(uri: Uri) {
        viewModelScope.launch {
            photoStorageHelper.persistPickedPhoto(uri)
                .onSuccess { stored ->
                    _uiState.update { it.copy(pendingPhoto = stored, errorMessage = null) }
                }
                .onFailure { error ->
                    _effects.emit(
                        JontiEffect.ShowMessage(error.localizedMessage ?: "Failed to load photo.")
                    )
                }
        }
    }

    fun clearPendingPhoto() {
        _uiState.update { it.copy(pendingPhoto = null) }
    }

    fun reusePhotoForEditing(imagePath: String) {
        val (w, h) = photoStorageHelper.readDimensions(imagePath)
        _uiState.update {
            it.copy(
                pendingPhoto = StoredPhoto(imagePath, w, h),
                inspectorPayload = null,
                errorMessage = null
            )
        }
    }

    fun openInspector(message: ChatMessageEntity) {
        val path = message.imagePath ?: return
        _uiState.update {
            it.copy(
                inspectorPayload = InspectorPayload(
                    imagePath = path,
                    toolId = message.toolId,
                    isPlaceholder = message.isPlaceholderResponse,
                    planSummary = message.planSummary
                )
            )
        }
    }

    fun closeInspector() {
        _uiState.update { it.copy(inspectorPayload = null) }
    }

    fun sendCurrentMessage() {
        val snapshot = _uiState.value
        val trimmed = snapshot.composerText.trim()
        val tool = snapshot.selectedTool
        val attachedPhoto = snapshot.pendingPhoto

        if (snapshot.isProcessing) return
        if (trimmed.isEmpty() && attachedPhoto == null && tool == null) return

        val effectivePrompt = when {
            trimmed.isNotEmpty() -> trimmed
            tool != null -> tool.promptTemplate
            else -> "Enhance this photo in crisp UHD quality."
        }

        viewModelScope.launch {
            val sessionId = ensureActiveSession()
            _uiState.update {
                it.copy(
                    isProcessing = true,
                    composerText = "",
                    pendingPhoto = null,
                    selectedTool = null,
                    errorMessage = null
                )
            }

            chatHistoryRepository.addMessage(
                sessionId = sessionId,
                isUser = true,
                text = effectivePrompt,
                imagePath = attachedPhoto?.filePath,
                toolId = tool?.id,
                isPlaceholderResponse = false
            )

            val result = photoEditRepository.processEdit(
                PhotoEditRequest(
                    prompt = effectivePrompt,
                    imagePath = attachedPhoto?.filePath,
                    tool = tool
                )
            )

            result.onSuccess { response ->
                chatHistoryRepository.addMessage(
                    sessionId = sessionId,
                    isUser = false,
                    text = response.message,
                    imagePath = response.returnedImagePath,
                    toolId = tool?.id,
                    isPlaceholderResponse = response.isPlaceholder,
                    planSummary = response.planSummary
                )
                _uiState.update { it.copy(isProcessing = false) }
            }.onFailure { error ->
                val message = error.localizedMessage ?: "Edit request failed."
                _uiState.update {
                    it.copy(isProcessing = false, errorMessage = message)
                }
                _effects.emit(JontiEffect.ShowMessage(message))
            }
        }
    }

    fun savePhotoToGallery(filePath: String) {
        viewModelScope.launch {
            photoStorageHelper.saveToGallery(filePath)
                .onSuccess {
                    _effects.emit(JontiEffect.ShowMessage("Photo saved to Pictures/JONTI AI"))
                }
                .onFailure { error ->
                    _effects.emit(
                        JontiEffect.ShowMessage(
                            error.localizedMessage ?: "Could not save photo to gallery."
                        )
                    )
                }
        }
    }

    fun sharePhoto(filePath: String) {
        viewModelScope.launch {
            photoStorageHelper.buildShareIntent(filePath)
                .onSuccess { intent ->
                    _effects.emit(JontiEffect.LaunchShare(intent))
                }
                .onFailure { error ->
                    _effects.emit(
                        JontiEffect.ShowMessage(
                            error.localizedMessage ?: "Could not share this photo."
                        )
                    )
                }
        }
    }

    private suspend fun ensureActiveSession(): Long {
        val current = activeSessionIdFlow.value
        if (current != null) return current
        val latest = chatHistoryRepository.getMostRecentSession()?.id
        val resolved = latest ?: chatHistoryRepository.createSession("JONTI Studio")
        activeSessionIdFlow.value = resolved
        return resolved
    }

    class Factory(
        private val chatHistoryRepository: ChatHistoryRepository,
        private val photoEditRepository: PhotoEditRepository,
        private val photoStorageHelper: PhotoStorageHelper
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return JontiViewModel(
                chatHistoryRepository = chatHistoryRepository,
                photoEditRepository = photoEditRepository,
                photoStorageHelper = photoStorageHelper
            ) as T
        }
    }
}
