/*
 * Loze Launcher
 * A fork of Zalith Launcher 2 (Copyright (C) 2025-2026 MovTery and contributors),
 * licensed under the GNU General Public License v3.0 or later.
 */

package com.movtery.zalithlauncher.ui.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.Shapes
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * Slab shape: a rectangle with the bottom-left corner cut off, matching the cut
 * corner of the block in the mark. Nothing in the app is rounded and nothing is
 * pill-shaped, so every Material shape slot points at this.
 *
 * It is a CornerBasedShape rather than a plain Shape because that is what the
 * Material shape slots accept. The cut travels in as the bottom-start corner
 * size, which the framework turns into pixels for us.
 */
class SlabCornerShape(private val cut: Dp = 16.dp) : CornerBasedShape(
    topStart = CornerSize(0.dp),
    topEnd = CornerSize(0.dp),
    bottomEnd = CornerSize(0.dp),
    bottomStart = CornerSize(cut)
) {
    override fun createOutline(
        size: Size,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
        layoutDirection: LayoutDirection
    ): Outline {
        val c = bottomStart.coerceAtMost(minOf(size.width, size.height))
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, size.height)
            lineTo(c, size.height)
            lineTo(0f, size.height - c)
            close()
        }
        return Outline.Generic(path)
    }

    override fun copy(
        topStart: CornerSize,
        topEnd: CornerSize,
        bottomEnd: CornerSize,
        bottomStart: CornerSize
    ): CornerBasedShape = SlabCornerShape(cut)

    override fun toString(): String = "SlabCornerShape(cut=$cut)"
}

/** Panels and cards: 16dp cut. */
val SlabPanelShape = SlabCornerShape(16.dp)

/** Keys, chips and rows: 11dp cut. */
val SlabKeyShape = SlabCornerShape(11.dp)

/** Tags and small labels: a 6dp cut, so the corner does not eat the text. */
val SlabTagShape = SlabCornerShape(6.dp)

val AppShapes = Shapes(
    extraSmall = SlabKeyShape,
    small = SlabKeyShape,
    medium = SlabKeyShape,
    large = SlabPanelShape,
    extraLarge = SlabPanelShape
)
