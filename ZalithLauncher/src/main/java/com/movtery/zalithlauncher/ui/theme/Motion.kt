/*
 * Loze Launcher
 * A fork of Zalith Launcher 2 (Copyright (C) 2025-2026 MovTery and contributors),
 * licensed under the GNU General Public License v3.0 or later.
 */

package com.movtery.zalithlauncher.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

/**
 * Loze motion tokens.
 *
 * Quick for state changes the user is waiting on, base for navigation and
 * reveals, slow for larger surfaces, hero for the one-off loading mark.
 */
object LozeMotion {
    const val QUICK = 120
    const val BASE = 200
    const val SLOW = 260
    const val HERO = 700

    /** Decelerating curve for anything entering the screen. */
    val Emphasized: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    /** Accelerating curve for anything leaving the screen. */
    val Exit: Easing = CubicBezierEasing(0.4f, 0f, 1f, 1f)

    fun <T> enter(durationMillis: Int = BASE): FiniteAnimationSpec<T> =
        tween(durationMillis = durationMillis, easing = Emphasized)

    fun <T> leave(durationMillis: Int = QUICK): FiniteAnimationSpec<T> =
        tween(durationMillis = durationMillis, easing = Exit)

    /** Slight overshoot, for lifted or dragged elements. */
    fun <T> lift(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow)
}
