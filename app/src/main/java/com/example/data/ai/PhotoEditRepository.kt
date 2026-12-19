package com.example.data.ai

import com.example.data.model.EditingTool

data class PhotoEditRequest(
    val prompt: String,
    val imagePath: String?,
    val tool: EditingTool?
)

data class PhotoEditResult(
    val message: String,
    val returnedImagePath: String?,
    val planSummary: String,
    val isPlaceholder: Boolean
)

/**
 * Single seam for all AI photo editing and chat calls.
 * When Firebase AI Logic is enabled, replace [PlaceholderPhotoEditRepository]
 * with a Firebase.ai-backed implementation without touching ViewModels or UI.
 */
interface PhotoEditRepository {
    val requiresFirebaseSetup: Boolean
    suspend fun processEdit(request: PhotoEditRequest): Result<PhotoEditResult>
}
