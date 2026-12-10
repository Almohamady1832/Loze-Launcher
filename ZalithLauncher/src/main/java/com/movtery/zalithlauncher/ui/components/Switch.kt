/*
 * Loze Launcher
 * A fork of Zalith Launcher 2 (Copyright (C) 2025-2026 MovTery and contributors),
 * licensed under the GNU General Public License v3.0 or later.
 */

package com.movtery.zalithlauncher.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.ui.theme.SlabCyan
import com.movtery.zalithlauncher.ui.theme.SlabKeyShape
import com.movtery.zalithlauncher.ui.theme.SlabLine
import com.movtery.zalithlauncher.ui.theme.SlabMuted
import com.movtery.zalithlauncher.ui.theme.SlabOnCyan
import com.movtery.zalithlauncher.ui.theme.SlabPlate
import com.movtery.zalithlauncher.ui.theme.SlabRaised

/**
 * A slab switch: a cut-corner track with a square key that slides across it.
 *
 * The upstream switch was a Material pill with a round thumb and an X or a tick
 * inside it. Nothing in this app is round, so the shape is the same slab as every
 * other control, and the state reads from the colour: cyan means on.
 *
 * @param colors kept so existing callers compile; the palette comes from the theme
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun DefaultSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: SwitchColors = SwitchDefaults.colors(),
    interactionSource: MutableInteractionSource? = null
) {
    val travel by animateDpAsState(
        targetValue = if (checked) 26.dp else 0.dp,
        label = "slabSwitchTravel"
    )
    val track = when {
        !enabled -> SlabPlate
        checked -> SlabCyan
        else -> SlabRaised
    }
    // The key stays visible when the switch is disabled; a dark key on a dark
    // track read as a hole rather than a control.
    val key = if (checked) SlabOnCyan else SlabMuted
    val source = interactionSource ?: remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(width = 58.dp, height = 32.dp)
            .clip(SlabKeyShape)
            .background(track)
            .border(1.dp, SlabLine, SlabKeyShape)
            .clickable(
                interactionSource = source,
                indication = null,
                enabled = enabled,
                onClick = { onCheckedChange(!checked) }
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 4.dp)
                .offset(x = travel)
                .size(24.dp)
                .clip(SlabKeyShape)
                .background(key)
        )
    }
}
