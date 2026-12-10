/*
 * Loze Launcher
 * A fork of Zalith Launcher 2 (Copyright (C) 2025-2026 MovTery and contributors),
 * licensed under the GNU General Public License v3.0 or later.
 */

package com.movtery.zalithlauncher.ui.screens.content

import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.context.copyLocalFile
import com.movtery.zalithlauncher.contract.MediaPickerContract
import com.movtery.zalithlauncher.coroutine.Task
import com.movtery.zalithlauncher.coroutine.TaskSystem
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionFolders
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.components.LocalFileRevisions
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.components.SimpleEditDialog
import com.movtery.zalithlauncher.ui.components.SimpleTaskDialog
import com.movtery.zalithlauncher.ui.screens.content.elements.DeleteVersionDialog
import com.movtery.zalithlauncher.ui.screens.content.elements.RenameVersionDialog
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionIconImage
import com.movtery.zalithlauncher.ui.screens.content.home.version.VersionCardManager
import com.movtery.zalithlauncher.ui.theme.LozeBody
import com.movtery.zalithlauncher.ui.theme.LozeDisplay
import com.movtery.zalithlauncher.ui.theme.LozeMonoRow
import com.movtery.zalithlauncher.ui.theme.LozeTitle
import com.movtery.zalithlauncher.ui.theme.SlabCyan
import com.movtery.zalithlauncher.ui.theme.SlabKey
import com.movtery.zalithlauncher.ui.theme.SlabMuted
import com.movtery.zalithlauncher.ui.theme.SlabPanel
import com.movtery.zalithlauncher.ui.theme.SlabPrimaryButton
import com.movtery.zalithlauncher.ui.theme.SlabRed
import com.movtery.zalithlauncher.ui.theme.SlabText
import com.movtery.zalithlauncher.utils.file.ensureDirectory
import com.movtery.zalithlauncher.utils.image.isImageFile
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.utils.string.getMessageOrToString
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import kotlinx.coroutines.Dispatchers
import org.apache.commons.io.FileUtils
import java.io.File

private const val TAG = "LozeInstance"

/**
 * One instance.
 *
 * The name, what it is, and the one thing you do with it. Below that, three rows:
 * what is inside it, where its files are, and its settings. Everything the old
 * nine-pane manager offered is behind those rows or the menu, nothing is gone.
 */
@Composable
fun LozeInstanceScreen(
    version: Version,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onLaunch: () -> Unit,
    onOpen: (NormalNavKey.Versions) -> Unit,
    onSwitchVersion: (Version) -> Unit,
    onExport: () -> Unit,
    eventViewModel: EventViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    var contentOpen by remember { mutableStateOf(false) }
    var pickerOpen by remember { mutableStateOf(false) }
    var operation by remember { mutableStateOf<LozeInstanceOp>(LozeInstanceOp.None) }

    val unknown = stringResource(R.string.loze_home_unknown_version)
    val summary = runCatching { version.getVersionSummary() }.getOrDefault(unknown)

    LozeInstanceOperations(
        operation = operation,
        updateOperation = { operation = it },
        submitError = submitError,
        resetIcon = {
            val iconFile = version.getVersionIconFile()
            FileUtils.deleteQuietly(iconFile)
            LocalFileRevisions.notifyChanged(iconFile)
        },
        setVersionSummary = { value ->
            version.getVersionConfig().apply {
                this.versionSummary = value
                save()
            }
        }
    )

    val context = LocalContext.current
    val iconFile = remember(version) { version.getVersionIconFile() }
    val errorImportImage = stringResource(R.string.error_import_image)
    val iconLauncher = rememberLauncherForActivityResult(
        contract = MediaPickerContract(
            allowImages = true,
            allowVideos = false,
            allowMultiple = false
        )
    ) { uri ->
        uri?.get(0)?.let { result ->
            TaskSystem.submitTask(
                Task.runTask(
                    dispatcher = Dispatchers.IO,
                    task = {
                        context.copyLocalFile(result, iconFile)
                        if (!iconFile.isImageFile()) {
                            error("The selected file is not an image!")
                        }
                    },
                    onError = { e ->
                        Logger.error(TAG, "Failed to import icon!", e)
                        FileUtils.deleteQuietly(iconFile)
                        LocalFileRevisions.notifyChanged(iconFile)
                        submitError(
                            ErrorViewModel.ThrowableMessage(
                                title = androidText(errorImportImage),
                                message = androidText(e.getMessageOrToString())
                            )
                        )
                    }
                )
            )
        }
    }
    val counts = remember(version) {
        listOf(
            countEntries(File(version.getGameDir(), VersionFolders.MOD.folderName)),
            countEntries(File(version.getGameDir(), VersionFolders.RESOURCE_PACK.folderName)),
            countEntries(File(version.getGameDir(), VersionFolders.SAVES.folderName))
        )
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
            SlabKey(
                onClick = onBack,
                size = 48.dp,
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.loze_back)
            )

            SlabPanel(
                contentPadding = PaddingValues(6.dp)
            ) {
                VersionIconImage(
                    modifier = Modifier.width(44.dp).height(44.dp),
                    version = version
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = version.getVersionName(),
                    style = LozeDisplay,
                    color = SlabText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = summary,
                        style = LozeMonoRow,
                        color = SlabMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Text(
                        text = "v",
                        style = LozeMonoRow,
                        color = SlabCyan,
                        modifier = Modifier
                            .clickable { pickerOpen = true }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            SlabKey(
                onClick = { menuOpen = true },
                size = 48.dp,
                contentDescription = stringResource(R.string.loze_instance_menu)
            ) {
                Text(text = "...", style = LozeTitle, color = SlabMuted)
            }
        }

        SlabPrimaryButton(
            text = stringResource(R.string.loze_home_launch),
            painter = painterResource(R.drawable.ic_play_arrow_filled),
            contentDescription = null,
            enabled = version.isValid(),
            onClick = onLaunch
        )

        HubRow(
            title = stringResource(R.string.loze_instance_content),
            detail = stringResource(
                R.string.loze_instance_content_counts,
                counts[0], counts[1], counts[2]
            ),
            onClick = { contentOpen = true }
        )

        HubRow(
            title = stringResource(R.string.loze_instance_files),
            detail = null,
            onClick = { openFolder(version, "", eventViewModel, submitError) }
        )

        HubRow(
            title = stringResource(R.string.loze_instance_settings),
            detail = null,
            onClick = { onOpen(NormalNavKey.Versions.Config) }
        )
    }

    if (contentOpen) {
        ContentDialog(
            version = version,
            onDismiss = { contentOpen = false },
            onOpen = { key ->
                contentOpen = false
                onOpen(key)
            },
            eventViewModel = eventViewModel,
            submitError = submitError
        )
    }

    if (pickerOpen) {
        VersionPickerDialog(
            current = version,
            onDismiss = { pickerOpen = false },
            onPick = { picked ->
                pickerOpen = false
                if (picked.getVersionName() != version.getVersionName()) {
                    onSwitchVersion(picked)
                }
            }
        )
    }

    if (menuOpen) {
        InstanceMenu(
            onDismiss = { menuOpen = false },
            onAction = { action ->
                menuOpen = false
                when (action) {
                    InstanceAction.Launch -> onLaunch()
                    InstanceAction.SwitchVersion -> pickerOpen = true
                    InstanceAction.Settings -> onOpen(NormalNavKey.Versions.Config)
                    InstanceAction.Files -> openFolder(version, "", eventViewModel, submitError)
                    InstanceAction.Summary -> operation = LozeInstanceOp.EditSummary(version)
                    InstanceAction.Icon -> iconLauncher.launch(Unit)
                    InstanceAction.Rename -> operation = LozeInstanceOp.Rename(version)
                    InstanceAction.Export -> onExport()
                    InstanceAction.Delete -> operation = LozeInstanceOp.Delete(version)
                }
            }
        )
    }
}

private fun countEntries(folder: File): Int = runCatching {
    folder.listFiles()?.size ?: 0
}.getOrDefault(0)

private fun openFolder(
    version: Version,
    path: String,
    eventViewModel: EventViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    val folder = if (path.isEmpty()) version.getGameDir() else File(version.getGameDir(), path)
    runCatching {
        folder.ensureDirectory()
    }.onFailure { e ->
        submitError(
            ErrorViewModel.ThrowableMessage(
                title = androidText(R.string.error_create_dir, folder.absolutePath),
                message = androidText(e.getMessageOrToString())
            )
        )
        return
    }
    eventViewModel.sendEvent(
        EventViewModel.Event.OpenFileManager(
            rootPath = version.getGameHome(),
            currentPath = folder.absolutePath
        )
    )
}

@Composable
private fun HubRow(
    title: String,
    detail: String?,
    onClick: () -> Unit
) {
    SlabPanel(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = LozeTitle,
                color = SlabText,
                modifier = Modifier.weight(1f)
            )
            if (detail != null) {
                Text(
                    text = detail,
                    style = LozeMonoRow,
                    color = SlabMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(text = ">", style = LozeTitle, color = SlabMuted)
        }
    }
}

private enum class InstanceAction {
    Launch, SwitchVersion, Settings, Files, Summary, Icon, Rename, Export, Delete
}

private data class MenuEntry(
    val action: InstanceAction,
    val label: Int,
    val icon: Int,
    val danger: Boolean = false
)

private val menuEntries = listOf(
    MenuEntry(InstanceAction.Launch, R.string.loze_menu_launch, R.drawable.ic_play_arrow_filled),
    MenuEntry(InstanceAction.SwitchVersion, R.string.loze_menu_switch, R.drawable.ic_refresh),
    MenuEntry(InstanceAction.Settings, R.string.loze_instance_settings, R.drawable.ic_settings_filled),
    MenuEntry(InstanceAction.Files, R.string.loze_instance_files, R.drawable.ic_folder_filled),
    MenuEntry(InstanceAction.Summary, R.string.loze_menu_summary, R.drawable.ic_edit_outlined),
    MenuEntry(InstanceAction.Icon, R.string.loze_menu_icon, R.drawable.ic_image_outlined),
    MenuEntry(InstanceAction.Rename, R.string.loze_menu_rename, R.drawable.ic_edit_outlined),
    MenuEntry(InstanceAction.Export, R.string.loze_menu_export, R.drawable.ic_upload),
    MenuEntry(InstanceAction.Delete, R.string.loze_menu_delete, R.drawable.ic_delete_outlined, danger = true)
)

@Composable
private fun InstanceMenu(
    onDismiss: () -> Unit,
    onAction: (InstanceAction) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        SlabPanel(
            modifier = Modifier.width(620.dp),
            raised = true,
            contentPadding = PaddingValues(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                menuEntries.chunked(3).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { entry ->
                            Box(modifier = Modifier.weight(1f)) {
                                SlabPanel(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentPadding = PaddingValues(12.dp),
                                    onClick = { onAction(entry.action) }
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = stringResource(entry.label),
                                            style = LozeBody,
                                            color = if (entry.danger) SlabRed else SlabText,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                        repeat(3 - row.size) {
                            Box(modifier = Modifier.weight(1f))
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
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

private data class ContentEntry(val label: Int, val key: NormalNavKey.Versions)

private val contentEntries = listOf(
    ContentEntry(R.string.loze_content_mods, NormalNavKey.Versions.ModsManager),
    ContentEntry(R.string.loze_content_saves, NormalNavKey.Versions.SavesManager),
    ContentEntry(R.string.loze_content_packs, NormalNavKey.Versions.ResourcePackManager),
    ContentEntry(R.string.loze_content_shaders, NormalNavKey.Versions.ShadersManager),
    ContentEntry(R.string.loze_content_screenshots, NormalNavKey.Versions.ScreenshotsManager),
    ContentEntry(R.string.loze_content_servers, NormalNavKey.Versions.ServerList),
    ContentEntry(R.string.loze_content_modify, NormalNavKey.Versions.ModifyVersion)
)

@Composable
private fun ContentDialog(
    version: Version,
    onDismiss: () -> Unit,
    onOpen: (NormalNavKey.Versions) -> Unit,
    eventViewModel: EventViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        SlabPanel(
            modifier = Modifier.width(560.dp),
            raised = true,
            contentPadding = PaddingValues(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.loze_instance_content),
                    style = LozeDisplay,
                    color = SlabText
                )

                contentEntries.forEach { entry ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .background(com.movtery.zalithlauncher.ui.theme.SlabPlate)
                            .clickable { onOpen(entry.key) }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = stringResource(entry.label),
                            style = LozeTitle,
                            color = SlabText
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .background(com.movtery.zalithlauncher.ui.theme.SlabPlate)
                        .clickable {
                            openFolder(version, VersionFolders.SAVES.folderName, eventViewModel, submitError)
                            onDismiss()
                        }
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = stringResource(R.string.loze_content_saves_folder),
                        style = LozeTitle,
                        color = SlabMuted
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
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

@Composable
private fun VersionPickerDialog(
    current: Version,
    onDismiss: () -> Unit,
    onPick: (Version) -> Unit
) {
    val versions by VersionsManager.versions.collectAsStateWithLifecycle()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        SlabPanel(
            modifier = Modifier.width(520.dp),
            raised = true,
            contentPadding = PaddingValues(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.loze_menu_switch),
                    style = LozeDisplay,
                    color = SlabText
                )

                versions.forEach { version ->
                    val selected = version.getVersionName() == current.getVersionName()
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .background(
                                if (selected) com.movtery.zalithlauncher.ui.theme.SlabRaised
                                else com.movtery.zalithlauncher.ui.theme.SlabPlate
                            )
                            .clickable { onPick(version) }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            VersionIconImage(
                                modifier = Modifier.width(28.dp).height(28.dp),
                                version = version
                            )
                            Text(
                                text = version.getVersionName(),
                                style = LozeTitle,
                                color = if (selected) SlabCyan else SlabText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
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

/** What the menu asked for, and the dialog that carries it out. */
private sealed interface LozeInstanceOp {
    data object None : LozeInstanceOp
    data class Rename(val version: Version) : LozeInstanceOp
    data class Delete(val version: Version) : LozeInstanceOp
    data class EditSummary(val version: Version) : LozeInstanceOp
    data class RunTask(val title: Int, val task: suspend () -> Unit) : LozeInstanceOp
}

@Composable
private fun LozeInstanceOperations(
    operation: LozeInstanceOp,
    updateOperation: (LozeInstanceOp) -> Unit,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
    resetIcon: () -> Unit,
    setVersionSummary: (String) -> Unit
) {
    when (operation) {
        is LozeInstanceOp.None -> {}

        is LozeInstanceOp.Rename -> {
            RenameVersionDialog(
                version = operation.version,
                onDismissRequest = { updateOperation(LozeInstanceOp.None) },
                onConfirm = { newName ->
                    updateOperation(
                        LozeInstanceOp.RunTask(
                            title = R.string.loze_menu_rename,
                            task = {
                                VersionsManager.renameVersion(operation.version, newName)
                                VersionCardManager.onVersionRenamed(
                                    gameHome = operation.version.getGameHome(),
                                    oldName = operation.version.getVersionName(),
                                    newName = newName
                                )
                            }
                        )
                    )
                }
            )
        }

        is LozeInstanceOp.Delete -> {
            DeleteVersionDialog(
                version = operation.version,
                onDismissRequest = { updateOperation(LozeInstanceOp.None) },
                onConfirm = { title, task ->
                    updateOperation(LozeInstanceOp.RunTask(title = title, task = task))
                }
            )
        }

        is LozeInstanceOp.EditSummary -> {
            var value by remember {
                mutableStateOf(operation.version.getVersionConfig().versionSummary)
            }

            SimpleEditDialog(
                title = stringResource(R.string.loze_menu_summary),
                value = value,
                onValueChange = { value = it },
                label = {
                    Text(text = stringResource(R.string.loze_menu_summary))
                },
                singleLine = true,
                onDismissRequest = { updateOperation(LozeInstanceOp.None) },
                onConfirm = {
                    setVersionSummary(value)
                    updateOperation(LozeInstanceOp.None)
                }
            )
        }

        is LozeInstanceOp.RunTask -> {
            val errorMessage = stringResource(R.string.versions_manage_task_error)
            SimpleTaskDialog(
                title = stringResource(operation.title),
                task = operation.task,
                context = Dispatchers.IO,
                onDismiss = { updateOperation(LozeInstanceOp.None) },
                onError = { e ->
                    Logger.error(TAG, "Failed to run task.", e)
                    submitError(
                        ErrorViewModel.ThrowableMessage(
                            title = androidText(errorMessage),
                            message = androidText(e.getMessageOrToString())
                        )
                    )
                }
            )
        }
    }
}
