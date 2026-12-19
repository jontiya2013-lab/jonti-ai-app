package com.example.data.model

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.Hd
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

enum class EditingTool(
    val id: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
    val accentColor: Color,
    val promptTemplate: String,
    val shortDescription: String,
    val pipelinePreview: String
) {
    UHD_ENHANCE(
        id = "uhd_enhance",
        labelRes = R.string.tool_uhd_enhance,
        icon = Icons.Rounded.HighQuality,
        accentColor = Color(0xFF38BDF8),
        promptTemplate = "Enhance this photo to crisp UHD 4K clarity with balanced lighting and natural detail.",
        shortDescription = "Ultra-sharp detail, lighting & micro-contrast",
        pipelinePreview = "Super-resolution pass • Dynamic range balance • Edge sharpening"
    ),
    HD_UPSCALE(
        id = "hd_upscale",
        labelRes = R.string.tool_hd_upscale,
        icon = Icons.Rounded.Hd,
        accentColor = Color(0xFF60A5FA),
        promptTemplate = "Upscale this photo to HD quality, reducing grain and compression artifacts.",
        shortDescription = "Clean upscale with noise reduction",
        pipelinePreview = "2× detail recovery • Denoise filter • Artifact cleanup"
    ),
    BG_REMOVE(
        id = "bg_remove",
        labelRes = R.string.tool_bg_remove,
        icon = Icons.Rounded.ContentCut,
        accentColor = Color(0xFFA78BFA),
        promptTemplate = "Remove the background cleanly and isolate the main subject on a studio backdrop.",
        shortDescription = "Isolate subject with crisp edge cutout",
        pipelinePreview = "Subject segmentation • Hairline matting • Backdrop removal"
    ),
    BG_BLUR(
        id = "bg_blur",
        labelRes = R.string.tool_bg_blur,
        icon = Icons.Rounded.BlurOn,
        accentColor = Color(0xFF818CF8),
        promptTemplate = "Apply a creamy DSLR portrait background blur while keeping the subject tack sharp.",
        shortDescription = "Natural bokeh depth-of-field effect",
        pipelinePreview = "Depth map estimation • f/1.8 aperture bokeh • Subject edge lock"
    ),
    FACE_EDIT(
        id = "face_edit",
        labelRes = R.string.tool_face_edit,
        icon = Icons.Rounded.FaceRetouchingNatural,
        accentColor = Color(0xFFC084FC),
        promptTemplate = "Apply subtle natural face retouching: even skin tone, clear eyes, and soft studio light.",
        shortDescription = "Subtle skin, lighting & portrait polish",
        pipelinePreview = "Texture-safe smoothing • Catchlight boost • Tone evening"
    ),
    CINEMATIC(
        id = "cinematic",
        labelRes = R.string.tool_cinematic,
        icon = Icons.Rounded.MovieFilter,
        accentColor = Color(0xFF3B82F6),
        promptTemplate = "Give this photo a moody cinematic color grade with rich shadows and filmic highlights.",
        shortDescription = "Teal-amber film look & dramatic tone",
        pipelinePreview = "3D film LUT • Halation roll-off • Shadow depth curve"
    ),
    COLOR_FX(
        id = "color_fx",
        labelRes = R.string.tool_color_fx,
        icon = Icons.Rounded.Palette,
        accentColor = Color(0xFFE879F9),
        promptTemplate = "Apply vibrant neon-blue and violet color effects with balanced skin tones.",
        shortDescription = "Expressive color shifts & vibrant glow",
        pipelinePreview = "HSL selective grading • Split-toning • Saturation guard"
    ),
    RESTORE(
        id = "restore",
        labelRes = R.string.tool_restore,
        icon = Icons.Rounded.AutoFixHigh,
        accentColor = Color(0xFF34D399),
        promptTemplate = "Restore this old or damaged photo by fixing scratches, fading, and blurry details.",
        shortDescription = "Repair scratches, fade & old film grain",
        pipelinePreview = "Scratch inpainting • Fade recovery • Face detail rebuild"
    );

    companion object {
        fun fromId(id: String?): EditingTool? = entries.firstOrNull { it.id == id }
    }
}
