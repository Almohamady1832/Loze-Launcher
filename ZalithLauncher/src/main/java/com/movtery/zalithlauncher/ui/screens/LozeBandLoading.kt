/*
 * Loze Launcher
 * A fork of Zalith Launcher 2 (Copyright (C) 2025-2026 MovTery and contributors),
 * licensed under the GNU General Public License v3.0 or later.
 *
 * Kept for reference only. The shipping loading screen is the upstream wave
 * (see EmptyLoadingScreen.kt). To bring the travelling band back, call
 * LozeBandLoading() from EmptyLoadingScreen instead of the upstream content.
 */

package com.movtery.zalithlauncher.ui.screens

import android.animation.ValueAnimator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import kotlinx.coroutines.delay
import kotlin.math.floor

/** How long the mark sits still before it starts travelling. */
private const val HOLD_MS = 400L

/**
 * One full lap of the letter round the block, as four quarter turns: the letter
 * rests as a clean L at each corner, then slides quickly to the next one. Sliding
 * it continuously would leave one arm shorter than the band's own thickness as an
 * end passes a corner, which reads as a jog in the arm.
 */
private const val LAP_MS = 2480

/** The share of each quarter turn spent resting before the slide. */
private const val REST_SHARE = 0.62f

/**
 * The mark is drawn on the same 240 unit canvas as the icon assets, so the block
 * numbers below are delivered vector coordinates, not guesses.
 */
private const val CANVAS = 240f

private const val BLOCK_X = 117.695f
private const val BLOCK_Y = 128.42f
private const val BLOCK_HALF = 20.715f
private const val GRASS_LIP = 8.29f
private const val GRASS_BIT_TOP = 8.29f
private const val GRASS_BIT_BOTTOM = 16.16f
private const val GRASS_BIT_WIDTH = 4.77f
private val GRASS_BIT_OFFSETS = floatArrayOf(2.9f, 12.01f, 21.54f, 30.66f)

/** The letter: the delivered arm thickness, held the delivered 5 units off the block. */
private const val ARM = 26.73f
private const val GAP = 5f

/** Half the side of the square the letter's centreline travels round. */
private const val TRACK = BLOCK_HALF + GAP + ARM / 2f

/** How much of that track the letter covers: its length, in canvas units. */
private const val BAND_LENGTH = 130f

/** Where the letter starts: wrapped round the block's bottom left corner. */
private const val BAND_START = 4f * TRACK

private val ACCENT = Color(0xFF12DCF2)
private val GRASS = Color(0xFF5DAF3C)
private val DIRT = Color(0xFF8B5E33)

/**
 * Startup loading screen.
 *
 * The letter does not spin on the spot. Its body is a band that travels round the
 * block's outline: as it goes, the two arms either side of its bend stretch and
 * shrink, so the letter keeps reshaping itself around the block instead of turning
 * into an arrow at the diagonals. Its inner edge stays the delivered 5 units off
 * the block the whole way round, so it hugs the block and can never cover it.
 *
 * One Animatable read inside the draw scope means a frame costs a path rebuild,
 * never a recomposition. The animation lives in this composable's effect scope, so
 * it stops as soon as loading ends and the screen leaves the composition. With
 * system animations off, the screen shows the still mark.
 */
@Composable
fun LozeBandLoading(
    modifier: Modifier = Modifier,
) {
    val animatorsEnabled = remember { ValueAnimator.areAnimatorsEnabled() }

    val lap = remember { Animatable(0f) }
    LaunchedEffect(animatorsEnabled) {
        if (animatorsEnabled) {
            delay(HOLD_MS)
            lap.animateTo(
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = LAP_MS, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                )
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Canvas(modifier = Modifier.size(132.dp)) {
                val scale = size.minDimension / CANVAS
                val trackLength = 8f * TRACK
                val travelled = BAND_START + quarterTurnOffset(lap.value, trackLength)
                drawLozeMark(scale = scale, start = travelled % trackLength)
            }

            LinearProgressIndicator(
                modifier = Modifier
                    .padding(top = 32.dp)
                    .width(132.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            )
            Text(
                text = stringResource(R.string.generic_loading),
                modifier = Modifier.padding(top = 16.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        Text(
            text = stringResource(R.string.loze_unofficial_notice),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
    }
}

/**
 * Where the band sits along the track at [phase], in canvas units. Each quarter of
 * the lap rests, then slides: the slide is eased so the letter arrives at the next
 * corner rather than snapping into it.
 */
private fun quarterTurnOffset(phase: Float, trackLength: Float): Float {
    val quarter = phase * 4f
    val index = floor(quarter).toInt().coerceIn(0, 3)
    val within = (quarter - index).coerceIn(0f, 1f)
    val slide = if (within <= REST_SHARE) {
        0f
    } else {
        val t = (within - REST_SHARE) / (1f - REST_SHARE)
        t * t * (3f - 2f * t)
    }
    return (index + slide) / 4f * trackLength
}

/**
 * Draws the block, then the letter as a band along the track that runs round it.
 * The track is the square the letter's centreline follows, [GAP] outside the block
 * plus half the arm, so the band's inner edge sits exactly [GAP] off the block.
 */
private fun DrawScope.drawLozeMark(scale: Float, start: Float) {
    val left = (BLOCK_X - BLOCK_HALF) * scale
    val top = (BLOCK_Y - BLOCK_HALF) * scale
    val side = BLOCK_HALF * 2f * scale

    drawRect(color = DIRT, topLeft = Offset(left, top), size = Size(side, side))
    drawRect(color = GRASS, topLeft = Offset(left, top), size = Size(side, GRASS_LIP * scale))
    GRASS_BIT_OFFSETS.forEach { dx ->
        drawRect(
            color = GRASS,
            topLeft = Offset(left + dx * scale, top + GRASS_BIT_TOP * scale),
            size = Size(GRASS_BIT_WIDTH * scale, (GRASS_BIT_BOTTOM - GRASS_BIT_TOP) * scale)
        )
    }

    drawPath(
        path = bandPath(start = start, length = BAND_LENGTH, scale = scale),
        color = ACCENT,
        style = Stroke(
            width = ARM * scale,
            cap = StrokeCap.Butt,
            join = StrokeJoin.Miter
        )
    )
}

/**
 * The stretch of the square track that starts [start] units clockwise from its top
 * left corner and runs for [length] units, as a path the stroke thickens into the
 * letter. Clockwise on screen, so the band travels the way a loading indicator reads.
 */
private fun bandPath(start: Float, length: Float, scale: Float): Path {
    val cx = BLOCK_X * scale
    val cy = BLOCK_Y * scale
    val half = TRACK * scale
    val corners = arrayOf(
        Offset(cx - half, cy - half),
        Offset(cx + half, cy - half),
        Offset(cx + half, cy + half),
        Offset(cx - half, cy + half)
    )
    val perimeter = 8f * half
    val segment = 2f * half

    var travelled = (start * scale) % perimeter
    var remaining = length * scale
    var started = false

    val path = Path()
    var guard = 0
    while (remaining > 0.001f && guard < 8) {
        guard++
        var edgeStart = 0f
        for (i in 0 until 4) {
            val a = corners[i]
            val b = corners[(i + 1) % 4]
            if (travelled >= edgeStart && travelled < edgeStart + segment - 0.001f) {
                val t = (travelled - edgeStart) / segment
                val from = Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
                if (!started) {
                    path.moveTo(from.x, from.y)
                    started = true
                } else {
                    path.lineTo(from.x, from.y)
                }
                val toCorner = segment - (travelled - edgeStart)
                if (toCorner <= remaining) {
                    path.lineTo(b.x, b.y)
                    travelled += toCorner
                    remaining -= toCorner
                } else {
                    val t2 = (travelled - edgeStart + remaining) / segment
                    path.lineTo(a.x + (b.x - a.x) * t2, a.y + (b.y - a.y) * t2)
                    remaining = 0f
                }
                break
            }
            edgeStart += segment
        }
        travelled %= perimeter
    }
    return path
}
