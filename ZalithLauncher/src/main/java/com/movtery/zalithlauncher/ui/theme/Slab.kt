/*
 * Loze Launcher
 * A fork of Zalith Launcher 2 (Copyright (C) 2025-2026 MovTery and contributors),
 * licensed under the GNU General Public License v3.0 or later.
 */

package com.movtery.zalithlauncher.ui.theme

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The Slab design language, in one place.
 *
 * Ink is the page, plate is a panel, raised is a panel on top of a panel. Cyan
 * means state or the primary action and nothing else. Grass means ready or
 * online. Red means destructive. Everything is a rectangle with one cut corner
 * and a 3dp extruded edge, and pressing collapses that edge by 2dp.
 */
val SlabInk = Color(0xFF0A0E11)
val SlabPlate = Color(0xFF10161A)
val SlabRaised = Color(0xFF161E24)
val SlabLine = Color(0x14FFFFFF)
val SlabEdge = Color(0xFF04070A)
val SlabCyan = Color(0xFF12DCF2)
val SlabGrass = Color(0xFF7ED957)
val SlabRed = Color(0xFFFF6B6B)
val SlabText = Color(0xFFE9F1F4)
val SlabMuted = Color(0xFF8B9AA3)
val SlabOnCyan = Color(0xFF04222A)

/** Extrusion depth on raised elements. */
private val EdgeDepth = 3.dp

/** How far the edge collapses while a key is held. */
private val PressedDepth = 1.dp

/**
 * A panel: plate fill, hairline edge, extruded bottom-right corner.
 */
@Composable
fun SlabPanel(
    modifier: Modifier = Modifier,
    raised: Boolean = false,
    shape: Shape = SlabPanelShape,
    color: Color = if (raised) SlabRaised else SlabPlate,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val depth by animateDpAsState(if (pressed) PressedDepth else EdgeDepth)

    Box(
        modifier = modifier
            .then(if (onClick != null) {
                Modifier.clickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onClick
                )
            } else Modifier)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = depth, y = depth)
                .clip(shape)
                .background(SlabEdge)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(shape)
                .background(color)
                .border(1.dp, SlabLine, shape)
        )
        Box(modifier = Modifier.padding(contentPadding), content = content)
    }
}

/**
 * A key: the square tap target the design uses for secondary actions. 48dp is
 * the floor, so callers only ever make it bigger.
 */
@Composable
fun SlabKey(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    enabled: Boolean = true,
    painter: Painter? = null,
    contentDescription: String? = null,
    tint: Color = SlabText,
    content: (@Composable BoxScope.() -> Unit)? = null
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val depth by animateDpAsState(if (pressed) PressedDepth else EdgeDepth)

    Box(
        modifier = modifier
            .size(size)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = depth, y = depth)
                .clip(SlabKeyShape)
                .background(SlabEdge)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(SlabKeyShape)
                .background(SlabRaised)
                .border(1.dp, SlabLine, SlabKeyShape),
            contentAlignment = Alignment.Center
        ) {
            if (painter != null) {
                Icon(
                    modifier = Modifier.size(size * 0.5f),
                    painter = painter,
                    contentDescription = contentDescription,
                    tint = if (enabled) tint else SlabMuted
                )
            } else {
                content?.invoke(this)
            }
        }
    }
}

/**
 * A chip: the category filter. Selected chips are cyan with dark text, the rest
 * are plate with muted text, both with the 11dp cut.
 */
@Composable
fun SlabChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 44.dp
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val depth by animateDpAsState(if (pressed) PressedDepth else EdgeDepth)
    val face = if (selected) SlabCyan else SlabPlate
    val ink = if (selected) SlabOnCyan else SlabText

    // One row that wraps its label, so the chip has a real width. It used to be a
    // Box whose only children were matchParentSize boxes, which measure to zero
    // width: the chip took up height on the screen and drew nothing.
    Row(
        modifier = modifier
            .height(height)
            .clip(SlabKeyShape)
            .background(face)
            .then(if (selected) Modifier else Modifier.border(1.dp, SlabLine, SlabKeyShape))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = text, style = LozeTitle, color = ink, maxLines = 1)
    }
}

/**
 * The primary action: the one cyan slab on a screen.
 */
@Composable
fun SlabPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 64.dp,
    enabled: Boolean = true,
    painter: Painter? = null,
    contentDescription: String? = null
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val depth by animateDpAsState(if (pressed) PressedDepth else EdgeDepth)
    val face = if (enabled) SlabCyan else SlabRaised
    val ink = if (enabled) SlabOnCyan else SlabMuted

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = depth, y = depth)
                .clip(SlabPanelShape)
                .background(SlabEdge)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(SlabPanelShape)
                .background(face),
            contentAlignment = Alignment.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (painter != null) {
                    Icon(
                        modifier = Modifier.size(26.dp),
                        painter = painter,
                        contentDescription = contentDescription,
                        tint = ink
                    )
                }
                Text(
                    text = text,
                    style = LozeDisplay,
                    color = ink,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * A rail stop: icon over label, cyan when it is the current screen.
 */
@Composable
fun SlabRailStop(
    label: String,
    painter: Painter,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (selected) SlabCyan else SlabMuted
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(if (selected) SlabPlate else Color.Transparent)
            .clickable(onClick = onClick)
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(SlabCyan)
            )
        }
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                modifier = Modifier.size(22.dp),
                painter = painter,
                contentDescription = label,
                tint = tint
            )
            Text(
                text = label,
                style = LozeLabel,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** The uppercase section label above a group of rows. */
@Composable
fun SlabSectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        modifier = modifier,
        text = text.uppercase(),
        style = LozeLabel,
        color = SlabMuted,
        maxLines = 1
    )
}

/** A 15-cell segmented progress bar, the only progress shape in the app. */
@Composable
fun SlabProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    cells: Int = 15,
    height: Dp = 6.dp,
    color: Color = SlabCyan
) {
    val filled = (progress.coerceIn(0f, 1f) * cells).toInt()
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        repeat(cells) { index ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(height)
                    .background(if (index < filled) color else SlabRaised)
            )
        }
    }
}

/** A dot used for state words such as ready or online. */
@Composable
fun SlabDot(color: Color, size: Dp = 8.dp) {
    Box(modifier = Modifier.size(size).clip(CircleShape).background(color))
}

/** Row scope helper for the right-hand end of a header. */
@Composable
fun RowScope.SlabHeaderActions(content: @Composable RowScope.() -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

/**
 * One key in a row of tabs: the selected key is the cyan slab, the rest sit on a
 * plate. Labels ellipsize rather than clip, which is what the upstream tab strip
 * did to its third label.
 */
@Composable
fun SlabTabKey(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val face = if (selected) SlabCyan else SlabPlate
    val ink = if (selected) SlabOnCyan else SlabMuted
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(SlabKeyShape)
            .background(face)
            .then(if (selected) Modifier else Modifier.border(1.dp, SlabLine, SlabKeyShape))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = LozeLabel,
            color = ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
