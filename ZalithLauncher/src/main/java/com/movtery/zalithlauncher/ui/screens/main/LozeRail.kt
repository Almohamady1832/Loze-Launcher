/*
 * Loze Launcher
 * A fork of Zalith Launcher 2 (Copyright (C) 2025-2026 MovTery and contributors),
 * licensed under the GNU General Public License v3.0 or later.
 */

package com.movtery.zalithlauncher.ui.screens.main

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.ui.screens.content.elements.PlayerFace
import com.movtery.zalithlauncher.ui.theme.SlabInk
import com.movtery.zalithlauncher.ui.theme.LozeTitle
import com.movtery.zalithlauncher.ui.theme.SlabKey
import com.movtery.zalithlauncher.ui.theme.SlabKeyShape
import com.movtery.zalithlauncher.ui.theme.SlabLine
import com.movtery.zalithlauncher.ui.theme.SlabMuted
import com.movtery.zalithlauncher.ui.theme.SlabRailStop
import com.movtery.zalithlauncher.ui.theme.SlabRaised

/** The five stops in the rail, in the order they sit on screen. */
enum class LozeStop(
    val painter: Int,
    val label: Int
) {
    Home(R.drawable.ic_home_filled, R.string.loze_rail_home),
    Instances(R.drawable.ic_box, R.string.loze_rail_instances),
    Download(R.drawable.ic_download_2_filled, R.string.loze_rail_download),
    Players(R.drawable.ic_group_filled, R.string.loze_rail_players),
    Settings(R.drawable.ic_settings_filled, R.string.loze_rail_settings)
}

/**
 * The rail: the only navigation the app has. Five stops, the mark at the top,
 * the current account at the bottom.
 */
@Composable
fun LozeRail(
    selected: LozeStop,
    onSelect: (LozeStop) -> Unit,
    modifier: Modifier = Modifier,
    footer: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier
            .width(78.dp)
            .fillMaxHeight()
            .background(SlabInk),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                modifier = Modifier.size(28.dp),
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = null
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            LozeStop.entries.forEach { stop ->
                SlabRailStop(
                    label = stringResource(stop.label),
                    painter = painterResource(stop.painter),
                    selected = stop == selected,
                    onClick = { onSelect(stop) }
                )
            }
        }

        if (footer != null) {
            Column(
                modifier = Modifier.padding(bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                footer()
            }
        }
    }
}

/** The account face at the foot of the rail; opens the account screen. */
@Composable
fun LozeRailAccount(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val current = account

    Box(
        modifier = modifier
            .size(42.dp)
            .clip(SlabKeyShape)
            .background(SlabRaised)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (current != null) {
            PlayerFace(
                account = current,
                avatarSize = 42.dp
            )
        } else {
            // Nothing signed in: a quiet person mark instead of a blank block.
            Icon(
                modifier = Modifier.size(20.dp),
                painter = painterResource(R.drawable.ic_person_outlined),
                contentDescription = null,
                tint = SlabMuted
            )
        }
    }
}

/**
 * The header the shell draws above a screen that has not been rebuilt yet: back,
 * and the screen's name. Screens that carry their own header do not get this one.
 */
@Composable
fun LozeShellHeader(
    title: AndroidStringText?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SlabKey(
            onClick = onBack,
            size = 48.dp,
            painter = painterResource(R.drawable.ic_arrow_back),
            contentDescription = stringResource(R.string.generic_back)
        )
        if (title != null) {
            AndroidStringText(
                modifier = Modifier.weight(1f),
                text = title,
                style = LozeTitle
            )
        }
    }
}

/** The hairline the rail draws down its right edge. */
@Composable
fun LozeRailDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .width(1.dp)
            .fillMaxHeight()
            .background(SlabLine)
    )
}
