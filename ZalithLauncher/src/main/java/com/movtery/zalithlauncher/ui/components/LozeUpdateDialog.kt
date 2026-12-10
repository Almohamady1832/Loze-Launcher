/*
 * Loze Launcher
 * A fork of Zalith Launcher 2 (Copyright (C) 2025-2026 MovTery and contributors),
 * licensed under the GNU General Public License v3.0 or later.
 */

package com.movtery.zalithlauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.theme.LozeBody
import com.movtery.zalithlauncher.ui.theme.LozeDisplay
import com.movtery.zalithlauncher.ui.theme.LozeMonoRow
import com.movtery.zalithlauncher.ui.theme.LozeTitle
import com.movtery.zalithlauncher.ui.theme.SlabCyan
import com.movtery.zalithlauncher.ui.theme.SlabKeyShape
import com.movtery.zalithlauncher.ui.theme.SlabMuted
import com.movtery.zalithlauncher.ui.theme.SlabPanel
import com.movtery.zalithlauncher.ui.theme.SlabPrimaryButton
import com.movtery.zalithlauncher.ui.theme.SlabRaised
import com.movtery.zalithlauncher.ui.theme.SlabText
import com.movtery.zalithlauncher.utils.update.LozeRelease

/**
 * The one thing an update check is allowed to do: say a newer version exists, and
 * open its download. It never downloads or installs anything by itself.
 */
@Composable
fun LozeUpdateDialog(
    release: LozeRelease,
    onDismiss: () -> Unit,
    onDownload: (String) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        SlabPanel(
            modifier = Modifier.width(460.dp),
            raised = true,
            contentPadding = PaddingValues(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = stringResource(R.string.loze_update_title),
                    style = LozeDisplay,
                    color = SlabText
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = release.versionName,
                        style = LozeMonoRow,
                        color = SlabCyan
                    )
                    Text(
                        text = stringResource(R.string.loze_update_available),
                        style = LozeBody,
                        color = SlabMuted
                    )
                }

                if (release.notes.isNotBlank()) {
                    Text(
                        text = release.notes,
                        style = LozeBody,
                        color = SlabText
                    )
                }

                SlabPrimaryButton(
                    text = stringResource(R.string.loze_update_download),
                    onClick = { onDownload(release.apkUrl) },
                    height = 56.dp
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(SlabRaised, SlabKeyShape)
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
