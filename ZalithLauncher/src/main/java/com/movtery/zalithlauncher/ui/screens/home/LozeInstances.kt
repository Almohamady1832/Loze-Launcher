/*
 * Loze Launcher
 * A fork of Zalith Launcher 2 (Copyright (C) 2025-2026 MovTery and contributors),
 * licensed under the GNU General Public License v3.0 or later.
 */

package com.movtery.zalithlauncher.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.path.GamePath
import com.movtery.zalithlauncher.game.path.GamePathManager
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionIconImage
import com.movtery.zalithlauncher.ui.theme.LozeBody
import com.movtery.zalithlauncher.ui.theme.LozeDisplay
import com.movtery.zalithlauncher.ui.theme.LozeMonoLabel
import com.movtery.zalithlauncher.ui.theme.LozeMonoRow
import com.movtery.zalithlauncher.ui.theme.LozeTitle
import com.movtery.zalithlauncher.ui.theme.SlabCyan
import com.movtery.zalithlauncher.ui.theme.SlabChip
import com.movtery.zalithlauncher.ui.theme.SlabKey
import com.movtery.zalithlauncher.ui.theme.SlabMuted
import com.movtery.zalithlauncher.ui.theme.SlabPanel
import com.movtery.zalithlauncher.ui.theme.SlabPlate
import com.movtery.zalithlauncher.ui.theme.SlabPrimaryButton
import com.movtery.zalithlauncher.ui.theme.SlabRaised
import com.movtery.zalithlauncher.ui.theme.SlabText

/**
 * Instances.
 *
 * One list. The category is three chips, the game paths and install live in the
 * two keys in the header, and every row carries the two things you would do with
 * an instance: start it, or open it.
 */
@Composable
fun LozeInstancesScreen(
    modifier: Modifier = Modifier,
    onOpenInstance: (Version) -> Unit,
    onLaunch: (Version) -> Unit,
    onInstall: () -> Unit,
    onAddPath: () -> Unit
) {
    val versions by VersionsManager.versions.collectAsStateWithLifecycle()
    var filter by remember { mutableStateOf(LozeInstanceFilter.All) }
    var showPaths by remember { mutableStateOf(false) }

    val vanilla = versions.filter { version ->
        runCatching { version.getVersionInfo()?.primaryLoader == null }.getOrDefault(true)
    }
    val modded = versions.filter { version ->
        runCatching { version.getVersionInfo()?.primaryLoader != null }.getOrDefault(false)
    }

    val shown = when (filter) {
        LozeInstanceFilter.All -> versions
        LozeInstanceFilter.Vanilla -> vanilla
        LozeInstanceFilter.ModLoader -> modded
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = stringResource(R.string.loze_rail_instances),
                style = LozeDisplay,
                color = SlabText
            )

            SlabKey(
                onClick = { showPaths = true },
                size = 48.dp,
                painter = painterResource(R.drawable.ic_folder_filled),
                contentDescription = stringResource(R.string.loze_paths_title)
            )

            SlabKey(
                onClick = onInstall,
                size = 48.dp,
                painter = painterResource(R.drawable.ic_add),
                contentDescription = stringResource(R.string.versions_manage_install_new)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SlabChip(
                text = stringResource(R.string.loze_filter_all, versions.size),
                selected = filter == LozeInstanceFilter.All,
                onClick = { filter = LozeInstanceFilter.All }
            )
            SlabChip(
                text = stringResource(R.string.loze_filter_vanilla, vanilla.size),
                selected = filter == LozeInstanceFilter.Vanilla,
                onClick = { filter = LozeInstanceFilter.Vanilla }
            )
            SlabChip(
                text = stringResource(R.string.loze_filter_modloader, modded.size),
                selected = filter == LozeInstanceFilter.ModLoader,
                onClick = { filter = LozeInstanceFilter.ModLoader }
            )
        }

        if (shown.isEmpty()) {
            SlabPanel(
                modifier = Modifier.fillMaxWidth(),
                onClick = onInstall
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.loze_home_no_instance),
                        style = LozeTitle,
                        color = SlabText
                    )
                    Text(
                        text = stringResource(R.string.loze_home_no_instance_hint),
                        style = LozeBody,
                        color = SlabMuted
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(shown, key = { it.getVersionName() }) { version ->
                    InstanceRow(
                        version = version,
                        onOpen = { onOpenInstance(version) },
                        onLaunch = { onLaunch(version) }
                    )
                }
            }
        }
    }

    if (showPaths) {
        GamePathsDialog(
            onDismiss = { showPaths = false },
            onAddPath = {
                showPaths = false
                onAddPath()
            }
        )
    }
}

private enum class LozeInstanceFilter { All, Vanilla, ModLoader }

@Composable
private fun InstanceRow(
    version: Version,
    onOpen: () -> Unit,
    onLaunch: () -> Unit
) {
    SlabPanel(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        onClick = onOpen
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            VersionIconImage(
                modifier = Modifier.size(44.dp),
                version = version
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = version.getVersionName(),
                    style = LozeTitle,
                    color = SlabText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = runCatching { version.getVersionSummary() }.getOrNull()
                        ?: stringResource(R.string.loze_home_unknown_version),
                    style = LozeMonoRow,
                    color = SlabMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            SlabKey(
                onClick = onLaunch,
                size = 48.dp,
                painter = painterResource(R.drawable.ic_play_arrow_filled),
                contentDescription = stringResource(R.string.loze_home_launch),
                tint = SlabCyan
            )

            SlabKey(
                onClick = onOpen,
                size = 48.dp,
                contentDescription = stringResource(R.string.loze_instance_menu)
            ) {
                Text(text = "...", style = LozeTitle, color = SlabMuted)
            }
        }
    }
}

/**
 * Game paths. Which folder the launcher reads instances from, and which one it
 * uses right now. Adding a path goes through the same file selector as before.
 */
@Composable
private fun GamePathsDialog(
    onDismiss: () -> Unit,
    onAddPath: () -> Unit
) {
    val paths by GamePathManager.gamePathData.collectAsStateWithLifecycle()
    val current by GamePathManager.currentPath.collectAsStateWithLifecycle()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        SlabPanel(
            modifier = Modifier.width(520.dp),
            raised = true,
            contentPadding = PaddingValues(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.loze_paths_title),
                    style = LozeDisplay,
                    color = SlabText
                )

                paths.forEach { path: GamePath ->
                    val selected = current.startsWith(path.path)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .background(if (selected) SlabRaised else SlabPlate)
                            .clickable { GamePathManager.saveCurrentPath(path.id) }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = path.title,
                                style = LozeTitle,
                                color = if (selected) SlabCyan else SlabText,
                                maxLines = 1
                            )
                            Text(
                                text = path.path,
                                style = LozeMonoLabel,
                                color = SlabMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(28.dp)
                                    .background(SlabCyan)
                            )
                        }
                    }
                }

                SlabPrimaryButton(
                    text = stringResource(R.string.loze_paths_add),
                    onClick = onAddPath,
                    height = 56.dp
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(SlabRaised)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.loze_update_later),
                        style = LozeTitle,
                        color = SlabMuted
                    )
                }
            }
        }
    }
}
