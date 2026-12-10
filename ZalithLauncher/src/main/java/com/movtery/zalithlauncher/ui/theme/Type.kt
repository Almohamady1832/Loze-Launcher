/*
 * Loze Launcher
 * A fork of Zalith Launcher 2 (Copyright (C) 2025-2026 MovTery and contributors),
 * licensed under the GNU General Public License v3.0 or later.
 */

package com.movtery.zalithlauncher.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.R

/**
 * Loze type scale.
 *
 * Two bundled families: Space Grotesk for words, JetBrains Mono for anything
 * technical (versions, sizes, paths, logs, numbers). Both ship with the app, so
 * the scale does not change shape from one phone to another.
 *
 * Four sizes only, as the design sheet says: 26 display, 17 title and row text,
 * 15 body, 12 label. 12sp is the floor. The Material slots are filled from those
 * four sizes so every existing screen inherits the new type without being
 * touched one by one.
 */
val LozeGrotesk = FontFamily(
    Font(R.font.space_grotesk_regular, FontWeight.Normal),
    Font(R.font.space_grotesk_medium, FontWeight.Medium),
    Font(R.font.space_grotesk_bold, FontWeight.Bold)
)

/** Technical and numeric strings: versions, logs, paths, sizes. */
val LozeMono = FontFamily(
    Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
    Font(R.font.jetbrains_mono_regular, FontWeight.Medium),
    Font(R.font.jetbrains_mono_bold, FontWeight.Bold)
)

private fun grotesk(size: Int, weight: FontWeight, tracking: Double = 0.0) = TextStyle(
    fontFamily = LozeGrotesk,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = (size + 5).sp,
    letterSpacing = tracking.sp
)

private fun mono(size: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = LozeMono,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = (size + 5).sp,
    letterSpacing = 0.sp
)

/** Display: screen titles and the launch label. */
val LozeDisplay = grotesk(26, FontWeight.Bold, -0.4)

/** Title and row text. */
val LozeTitle = grotesk(17, FontWeight.Medium, -0.1)

/** Body. */
val LozeBody = grotesk(15, FontWeight.Normal)

/** Label, the floor. */
val LozeLabel = grotesk(12, FontWeight.Medium, 0.2)

/** Numbers in mono at row size. */
val LozeMonoRow = mono(15)

/** Numbers in mono at label size. */
val LozeMonoLabel = mono(12)

val AppTypography = Typography(
    displayLarge = LozeDisplay,
    displayMedium = LozeDisplay,
    displaySmall = LozeDisplay,
    headlineLarge = LozeDisplay,
    headlineMedium = LozeDisplay,
    headlineSmall = grotesk(22, FontWeight.Bold, -0.3),
    titleLarge = LozeTitle,
    titleMedium = LozeTitle,
    titleSmall = grotesk(15, FontWeight.Medium),
    bodyLarge = LozeBody,
    bodyMedium = LozeBody,
    bodySmall = LozeLabel,
    labelLarge = LozeLabel,
    labelMedium = LozeLabel,
    labelSmall = LozeLabel
)
