package com.example.data.ai

import com.example.data.model.EditingTool
import kotlinx.coroutines.delay

/**
 * Placeholder implementation used while Firebase AI Logic is not enabled.
 * Always marks responses as sample output and preserves the original photo
 * rather than fabricating fake edited images.
 */
class PlaceholderPhotoEditRepository : PhotoEditRepository {

    override val requiresFirebaseSetup: Boolean = true

    override suspend fun processEdit(request: PhotoEditRequest): Result<PhotoEditResult> {
        delay(550L)

        val activeTool = request.tool
        val hasImage = !request.imagePath.isNullOrBlank()

        val planSummary = when {
            activeTool != null -> activeTool.pipelinePreview
            hasImage -> "Prompt analysis • Subject lock • Tone & detail synthesis"
            else -> "Conversational edit planner • Ready for gallery photo"
        }

        val sampleReply = when {
            activeTool != null && hasImage -> buildString {
                append("Sample response — Firebase AI Logic is required to run real cloud edits.\n\n")
                append("Queued tool: ${formatToolName(activeTool)}\n")
                append("Your prompt: \"${request.prompt.trim()}\"\n")
                append("Original photo preserved unchanged (no fake edit applied). Enable Firebase to process this image with Gemini.")
            }
            activeTool != null && !hasImage -> buildString {
                append("Sample response — Firebase AI Logic is required to run real cloud edits.\n\n")
                append("You selected ${formatToolName(activeTool)}. Attach a photo from your gallery so JONTI AI can prepare it for editing once Firebase is enabled.")
            }
            hasImage -> buildString {
                append("Sample response — Firebase AI Logic is required for live Gemini photo editing.\n\n")
                append("Received your photo with note: \"${request.prompt.trim()}\". Your original image is kept unchanged below so you can inspect, save, or share it anytime.")
            }
            else -> buildString {
                append("Sample response — live AI chat and photo editing require Firebase AI Logic.\n\n")
                append("You can upload photos from your gallery, pick studio tools like UHD Enhance, Remove BG, BG Blur, or Restore, and keep your chat threads saved locally on this device.")
            }
        }

        return Result.success(
            PhotoEditResult(
                message = sampleReply,
                returnedImagePath = request.imagePath,
                planSummary = planSummary,
                isPlaceholder = true
            )
        )
    }

    private fun formatToolName(tool: EditingTool): String = when (tool) {
        EditingTool.UHD_ENHANCE -> "UHD Enhance"
        EditingTool.HD_UPSCALE -> "HD Upscale"
        EditingTool.BG_REMOVE -> "Background Removal"
        EditingTool.BG_BLUR -> "Background Blur"
        EditingTool.FACE_EDIT -> "Face Editing"
        EditingTool.CINEMATIC -> "Cinematic Filter"
        EditingTool.COLOR_FX -> "Color Effects"
        EditingTool.RESTORE -> "Photo Restoration"
    }
}
