package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppFolder
import com.example.model.AppItem
import com.example.ui.theme.CoralTint
import com.example.ui.theme.LocalGlassPalette

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OpenFolderOverlay(
    folder: AppFolder,
    apps: List<AppItem>,
    onRename: (String) -> Unit,
    onDeleteFolder: () -> Unit,
    onAppClick: (AppItem) -> Unit,
    onAppLongClick: (AppItem) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    var editableTitle by remember(folder.id, folder.title) { mutableStateOf(folder.title) }

    BackHandler {
        if (editableTitle.trim() != folder.title && editableTitle.isNotBlank()) {
            onRename(editableTitle)
        }
        onDismiss()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x99060912))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    if (editableTitle.trim() != folder.title && editableTitle.isNotBlank()) {
                        onRename(editableTitle)
                    }
                    onDismiss()
                },
            )
            .padding(24.dp)
            .testTag("open_folder_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .glassCard(RoundedCornerShape(34.dp), strong = true)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(onClick = onDeleteFolder) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = stringResource(R.string.folder_delete),
                        tint = CoralTint,
                    )
                }
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    BasicTextField(
                        value = editableTitle,
                        onValueChange = {
                            editableTitle = it
                            if (it.isNotBlank()) onRename(it)
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.headlineMedium.copy(
                            color = palette.onGlass,
                            textAlign = TextAlign.Center,
                        ),
                        cursorBrush = SolidColor(palette.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("folder_title_input"),
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = palette.onGlassMuted,
                    )
                }
            }

            if (apps.isEmpty()) {
                Text(
                    text = stringResource(R.string.folder_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.onGlassMuted,
                    modifier = Modifier.padding(vertical = 24.dp),
                )
            } else {
                val rows = apps.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    rows.forEach { rowApps ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            rowApps.forEach { app ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(18.dp))
                                        .combinedClickable(
                                            onClick = { onAppClick(app) },
                                            onLongClick = { onAppLongClick(app) },
                                        )
                                        .padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    AppIconImage(app = app, size = 62.dp)
                                    Text(
                                        text = app.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.onGlass,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                            repeat(3 - rowApps.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppContextMenuOverlay(
    app: AppItem,
    isPinnedToDock: Boolean,
    isHiddenFromHome: Boolean,
    inFolderId: String?,
    onOpen: () -> Unit,
    onTogglePinDock: () -> Unit,
    onAddToFolder: () -> Unit,
    onRemoveFromFolder: () -> Unit,
    onToggleHomeVisibility: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    BackHandler(onBack = onDismiss)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x88050912))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .padding(24.dp)
            .testTag("app_context_menu"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .fillMaxWidth()
                .glassCard(RoundedCornerShape(26.dp), strong = true)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(vertical = 10.dp),
        ) {
            // App header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AppIconImage(app = app, size = 44.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.onGlass,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(app.category.titleRes),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.onGlassMuted,
                        maxLines = 1,
                    )
                }
            }

            HorizontalDivider(color = palette.subtleBorder)

            ContextMenuItem(
                icon = Icons.AutoMirrored.Rounded.OpenInNew,
                label = stringResource(R.string.action_open),
                onClick = onOpen,
            )
            ContextMenuItem(
                icon = Icons.Rounded.PushPin,
                label = stringResource(if (isPinnedToDock) R.string.menu_unpin_dock else R.string.menu_pin_dock),
                onClick = onTogglePinDock,
            )
            if (inFolderId != null) {
                ContextMenuItem(
                    icon = Icons.Rounded.FolderOff,
                    label = stringResource(R.string.menu_remove_from_folder),
                    onClick = onRemoveFromFolder,
                )
            } else {
                ContextMenuItem(
                    icon = Icons.Rounded.DriveFileMove,
                    label = stringResource(R.string.menu_add_to_folder),
                    onClick = onAddToFolder,
                )
            }
            ContextMenuItem(
                icon = if (isHiddenFromHome) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                label = stringResource(if (isHiddenFromHome) R.string.menu_show_on_home else R.string.menu_hide_from_home),
                onClick = onToggleHomeVisibility,
            )
            ContextMenuItem(
                icon = Icons.Rounded.Info,
                label = stringResource(R.string.menu_app_info),
                onClick = onAppInfo,
            )
            if (!app.isSystemApp) {
                HorizontalDivider(color = palette.subtleBorder)
                ContextMenuItem(
                    icon = Icons.Rounded.Delete,
                    label = stringResource(R.string.menu_uninstall),
                    tint = CoralTint,
                    onClick = onUninstall,
                )
            }
        }
    }
}

@Composable
private fun ContextMenuItem(
    icon: ImageVector,
    label: String,
    tint: Color? = null,
    onClick: () -> Unit,
) {
    val palette = LocalGlassPalette.current
    val resolvedTint = tint ?: palette.onGlass
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = resolvedTint,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = resolvedTint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun FolderPickerOverlay(
    app: AppItem,
    folders: List<AppFolder>,
    onPickFolder: (String) -> Unit,
    onCreateNew: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalGlassPalette.current
    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x88050912))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .padding(24.dp)
            .testTag("folder_picker_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .glassCard(RoundedCornerShape(26.dp), strong = true)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.folder_pick_title),
                style = MaterialTheme.typography.titleLarge,
                color = palette.onGlass,
            )
            Text(
                text = app.label,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.onGlassMuted,
            )

            folders.forEach { folder ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.chipFill)
                        .clickable { onPickFolder(folder.id) }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Folder,
                        contentDescription = null,
                        tint = palette.accent,
                    )
                    Text(
                        text = folder.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.onGlass,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = folder.packages.size.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.onGlassMuted,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.activeChipFill.copy(alpha = 0.16f))
                    .clickable(onClick = onCreateNew)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CreateNewFolder,
                    contentDescription = null,
                    tint = palette.accent,
                )
                Text(
                    text = stringResource(R.string.home_add_folder),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.accent,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.action_cancel), color = palette.onGlassMuted)
                }
            }
        }
    }
}

@Composable
fun CreateFolderOverlay(
    seedApp: AppItem?,
    onCreate: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalGlassPalette.current
    val defaultName = seedApp?.let { stringResource(it.category.titleRes) }
        ?: stringResource(R.string.folder_default_name)
    var title by remember { mutableStateOf(defaultName) }
    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x88050912))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .padding(24.dp)
            .testTag("create_folder_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .glassCard(RoundedCornerShape(26.dp), strong = true)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(R.string.folder_create_title),
                style = MaterialTheme.typography.titleLarge,
                color = palette.onGlass,
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                singleLine = true,
                label = { Text(stringResource(R.string.folder_name_hint)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_folder_name_input"),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            ) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.action_cancel), color = palette.onGlassMuted)
                }
                Button(
                    onClick = { onCreate(title) },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                    modifier = Modifier.testTag("create_folder_confirm_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(stringResource(R.string.action_create))
                }
            }
        }
    }
}
