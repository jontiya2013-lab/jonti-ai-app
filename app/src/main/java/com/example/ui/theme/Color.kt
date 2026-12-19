package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Obsidian Dark Base
val ObsidianBg = Color(0xFF070912)
val MidnightCanvas = Color(0xFF0B0F1D)
val DeepSlateSurface = Color(0xFF121728)
val ElevatedSlate = Color(0xFF182036)
val GlassBorder = Color(0xFF283458)
val SubtleDivider = Color(0xFF1E2742)

// Electric Blue & Violet Purple Accents
val ElectricBlue = Color(0xFF3B82F6)
val LuminousCyan = Color(0xFF38BDF8)
val VividPurple = Color(0xFF8B5CF6)
val NeonViolet = Color(0xFFA855F7)
val DeepIndigo = Color(0xFF2563EB)
val DeepViolet = Color(0xFF7C3AED)

// Neutral Text & Icons
val TextPrimary = Color(0xFFF3F6FF)
val TextSecondary = Color(0xFFA6B2D1)
val TextMuted = Color(0xFF6E7BA0)

// Status & Notice Accents
val NoticeAmberBg = Color(0xFF221C14)
val NoticeAmberBorder = Color(0xFF5D4623)
val NoticeAmberText = Color(0xFFFCD34D)
val SuccessMint = Color(0xFF34D399)
val ErrorRose = Color(0xFFFB7185)

// Brand Gradients
val JontiPrimaryGradient = Brush.linearGradient(
    colors = listOf(ElectricBlue, VividPurple, NeonViolet)
)

val JontiBubbleGradient = Brush.linearGradient(
    colors = listOf(DeepIndigo, DeepViolet)
)

val JontiCyanPurpleGradient = Brush.linearGradient(
    colors = listOf(LuminousCyan, ElectricBlue, VividPurple)
)

val JontiCardRimGradient = Brush.linearGradient(
    colors = listOf(
        LuminousCyan.copy(alpha = 0.45f),
        VividPurple.copy(alpha = 0.35f),
        Color.Transparent
    )
)
