/*
 * Loze Launcher
 * A fork of Zalith Launcher 2 (Copyright (C) 2025-2026 MovTery and contributors),
 * licensed under the GNU General Public License v3.0 or later.
 */

package com.movtery.zalithlauncher.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.coroutine.Task
import com.movtery.zalithlauncher.coroutine.TaskSystem
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionIconImage
import com.movtery.zalithlauncher.ui.theme.LozeBody
import com.movtery.zalithlauncher.ui.theme.LozeDisplay
import com.movtery.zalithlauncher.ui.theme.LozeLabel
import com.movtery.zalithlauncher.ui.theme.LozeMonoLabel
import com.movtery.zalithlauncher.ui.theme.LozeMonoRow
import com.movtery.zalithlauncher.ui.theme.LozeTitle
import com.movtery.zalithlauncher.ui.theme.SlabCyan
import com.movtery.zalithlauncher.ui.theme.SlabGrass
import com.movtery.zalithlauncher.ui.theme.SlabKey
import com.movtery.zalithlauncher.ui.theme.SlabMuted
import com.movtery.zalithlauncher.ui.theme.SlabPanel
import com.movtery.zalithlauncher.ui.theme.SlabPrimaryButton
import com.movtery.zalithlauncher.ui.theme.SlabProgress
import com.movtery.zalithlauncher.ui.theme.SlabSectionLabel
import com.movtery.zalithlauncher.ui.theme.SlabText

/**
 * Home, launch focus.
 *
 * One thing to do: the instance that will start, and the button that starts it.
 * The instance tiles are the switch, the download row is the only live status on
 * the screen. Everything else the old home carried lives on the other stops.
 */
@Composable
fun LozeHomeScreen(
    modifier: Modifier = Modifier,
    onLaunch: (Version) -> Unit,
    onOpenInstances: () -> Unit,
    onOpenInstance: (Version) -> Unit
) {
    val versions by VersionsManager.versions.collectAsStateWithLifecycle()
    val current by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val tasks by TaskSystem.tasksFlow.collectAsStateWithLifecycle()

    val running = tasks.firstOrNull()
    val scroll = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        InstanceHeader(
            version = current,
            onMore = onOpenInstances
        )

        SlabPrimaryButton(
            text = stringResource(R.string.loze_home_launch),
            painter = painterResource(R.drawable.ic_play_arrow_filled),
            contentDescription = null,
            enabled = current?.isValid() == true,
            onClick = {
                val target = current
                if (target != null && target.isValid()) onLaunch(target) else onOpenInstances()
            }
        )

        if (running != null) {
            DownloadRow(task = running)
        }

        SlabSectionLabel(text = stringResource(R.string.loze_home_instances))

        if (versions.isEmpty()) {
            EmptyInstances(onOpenInstances = onOpenInstances)
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                versions.take(3).forEach { version ->
                    InstanceTile(
                        modifier = Modifier.weight(1f),
                        version = version,
                        selected = version.getVersionName() == current?.getVersionName(),
                        onClick = { onOpenInstance(version) }
                    )
                }
                repeat((3 - versions.take(3).size).coerceAtLeast(0)) {
                    Box(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun InstanceHeader(
    version: Version?,
    onMore: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SlabPanel(
            contentPadding = PaddingValues(8.dp)
        ) {
            VersionIconImage(
                modifier = Modifier.size(56.dp),
                version = version
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = version?.getVersionName() ?: stringResource(R.string.versions_manage_no_versions),
                style = LozeDisplay,
                color = SlabText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            val summary = version?.let {
                runCatching { it.getVersionSummary() }.getOrNull()
            }

            // With nothing installed the empty plate below already says so; the
            // header used to repeat it a second time, one line apart.
            if (version != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = summary.orEmpty(),
                        style = LozeMonoRow,
                        color = SlabMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (version.isValid()) {
                        Text(
                            text = stringResource(R.string.loze_home_ready),
                            style = LozeLabel,
                            color = SlabGrass,
                            modifier = Modifier
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        SlabKey(
            onClick = onMore,
            size = 56.dp,
            contentDescription = stringResource(R.string.loze_home_more)
        ) {
            Text(text = "...", style = LozeTitle, color = SlabMuted)
        }
    }
}

@Composable
private fun InstanceTile(
    version: Version,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SlabPanel(
        modifier = modifier,
        raised = selected,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            VersionIconImage(
                modifier = Modifier.size(38.dp),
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
                    style = LozeMonoLabel,
                    color = if (selected) SlabCyan else SlabMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun EmptyInstances(onOpenInstances: () -> Unit) {
    SlabPanel(
        modifier = Modifier.fillMaxWidth(),
        onClick = onOpenInstances
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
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
            Text(text = "+", style = LozeDisplay, color = SlabCyan)
        }
    }
}

@Composable
private fun DownloadRow(task: Task) {
    val progress by task.progress.collectAsStateWithLifecycle()
    val message by task.message.collectAsStateWithLifecycle()

    SlabPanel(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val text = message
                if (text != null) {
                    AndroidStringText(
                        modifier = Modifier.weight(1f),
                        text = text,
                        style = LozeBody
                    )
                } else {
                    Box(modifier = Modifier.weight(1f))
                }

                Text(
                    text = if (progress < 0f) "--" else "${(progress * 100).toInt()}%",
                    style = LozeMonoRow,
                    color = SlabCyan
                )
            }

            SlabProgress(progress = progress.coerceAtLeast(0f))
        }
    }
}
