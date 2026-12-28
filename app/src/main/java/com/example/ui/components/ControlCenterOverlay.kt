package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GlassMode
import com.example.model.IconSizeOption
import com.example.model.WallpaperOption
import com.example.ui.LauncherUiState
import com.example.ui.theme.AmberTint
import com.example.ui.theme.AzureBlue
import com.example.ui.theme.EmeraldTint
import com.example.ui.theme.IndigoTint
import com.example.ui.theme.LocalGlassPalette

@Composable
fun ControlCenterOverlay(
    state: LauncherUiState,
    onWifiClick: () -> Unit,
    onBluetoothClick: () -> Unit,
    onAirplaneClick: () -> Unit,
    onMobileDataClick: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Int) -> Unit,
    onSelectWallpaper: (WallpaperOption) -> Unit,
    onPickCustomWallpaper: (Uri) -> Unit,
    onSelectGlassMode: (GlassMode) -> Unit,
    onSelectIconSize: (IconSizeOption) -> Unit,
    onToggleLabels: (Boolean) -> Unit,
    onToggleAnalogClock: (Boolean) -> Unit,
    onStartEditMode: () -> Unit,
    onRestoreHidden: () -> Unit,
    onSetDefaultHome: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> if (uri != null) onPickCustomWallpaper(uri) },
    )

    BackHandler(onBack = onDismiss)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x88060A14))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
            .testTag("control_center_overlay"),
        contentAlignment = Alignment.TopEnd,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .glassCard(RoundedCornerShape(30.dp), strong = true)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.cc_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.onGlass,
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("cc_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = palette.onGlass,
                    )
                }
            }

            // Connectivity 2x2 grid
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(palette.chipFill)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ConnectivityTile(
                        icon = if (state.telemetry.isWifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                        title = stringResource(R.string.cc_wifi),
                        subtitle = stringResource(
                            if (state.telemetry.isWifiConnected) R.string.cc_wifi_connected else R.string.cc_wifi_offline
                        ),
                        active = state.telemetry.isWifiConnected,
                        activeColor = AzureBlue,
                        onClick = onWifiClick,
                        modifier = Modifier.weight(1f),
                    )
                    ConnectivityTile(
                        icon = Icons.Rounded.Bluetooth,
                        title = stringResource(R.string.cc_bluetooth),
                        subtitle = stringResource(R.string.cc_system_settings),
                        active = false,
                        activeColor = IndigoTint,
                        onClick = onBluetoothClick,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ConnectivityTile(
                        icon = Icons.Rounded.AirplanemodeActive,
                        title = stringResource(R.string.cc_airplane),
                        subtitle = stringResource(R.string.cc_system_settings),
                        active = false,
                        activeColor = AmberTint,
                        onClick = onAirplaneClick,
                        modifier = Modifier.weight(1f),
                    )
                    ConnectivityTile(
                        icon = Icons.Rounded.SignalCellularAlt,
                        title = stringResource(R.string.cc_mobile_data),
                        subtitle = stringResource(R.string.cc_system_settings),
                        active = state.telemetry.isOnline && !state.telemetry.isWifiConnected,
                        activeColor = EmeraldTint,
                        onClick = onMobileDataClick,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Brightness & Volume Sliders
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(palette.chipFill)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ControlSliderRow(
                    icon = Icons.Rounded.BrightnessHigh,
                    label = stringResource(R.string.cc_brightness),
                    value = state.windowBrightness,
                    valueRange = 0.08f..1f,
                    valueLabel = "${(state.windowBrightness * 100).toInt()}%",
                    onValueChange = onBrightnessChange,
                )
                val maxVol = state.telemetry.mediaMaxVolume.toFloat().coerceAtLeast(1f)
                ControlSliderRow(
                    icon = Icons.Rounded.VolumeUp,
                    label = stringResource(R.string.cc_volume),
                    value = state.telemetry.mediaVolume.toFloat().coerceIn(0f, maxVol),
                    valueRange = 0f..maxVol,
                    valueLabel = "${((state.telemetry.mediaVolume / maxVol) * 100).toInt()}%",
                    onValueChange = { onVolumeChange(it.toInt()) },
                )
            }

            // Wallpaper selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.cc_wallpaper),
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.onGlassMuted,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        WallpaperOption.AURORA,
                        WallpaperOption.DUNE,
                        WallpaperOption.ABYSS,
                    ).forEach { wp ->
                        val selected = state.prefs.wallpaper == wp
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectWallpaper(wp) }
                                .testTag("wallpaper_option_${wp.id}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.45f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) palette.accent else palette.border,
                                        shape = RoundedCornerShape(14.dp),
                                    ),
                            ) {
                                wp.drawableRes?.let { res ->
                                    Image(
                                        painter = painterResource(res),
                                        contentDescription = stringResource(wp.labelRes),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            }
                            Text(
                                text = stringResource(wp.labelRes),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) palette.accent else palette.onGlassMuted,
                                maxLines = 1,
                            )
                        }
                    }

                    // Zero-permission Photo Picker tile
                    val isCustom = state.prefs.wallpaper == WallpaperOption.CUSTOM
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("wallpaper_option_gallery"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.45f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.chipFill)
                                .border(
                                    width = if (isCustom) 2.5.dp else 1.dp,
                                    color = if (isCustom) palette.accent else palette.border,
                                    shape = RoundedCornerShape(14.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = stringResource(R.string.cc_wallpaper_gallery),
                                tint = palette.onGlass,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Text(
                            text = stringResource(R.string.cc_wallpaper_gallery),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isCustom) palette.accent else palette.onGlassMuted,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Glass Appearance selector
            SegmentedChoiceRow(
                label = stringResource(R.string.cc_appearance),
                options = GlassMode.entries.map { it to stringResource(it.labelRes) },
                selected = state.prefs.glassMode,
                onSelect = onSelectGlassMode,
            )

            // Icon size selector
            SegmentedChoiceRow(
                label = stringResource(R.string.cc_icon_size),
                options = IconSizeOption.entries.map { it to stringResource(it.labelRes) },
                selected = state.prefs.iconSize,
                onSelect = onSelectIconSize,
            )

            // Toggles
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.chipFill)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                ToggleRow(
                    label = stringResource(R.string.cc_show_labels),
                    checked = state.prefs.showLabels,
                    onCheckedChange = onToggleLabels,
                )
                ToggleRow(
                    label = stringResource(R.string.cc_clock_style),
                    checked = state.prefs.useAnalogClock,
                    onCheckedChange = onToggleAnalogClock,
                )
            }

            // Action chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ActionPill(
                    icon = Icons.Rounded.Edit,
                    label = stringResource(R.string.cc_edit_home),
                    onClick = onStartEditMode,
                    modifier = Modifier.weight(1f),
                )
                ActionPill(
                    icon = Icons.Rounded.Home,
                    label = stringResource(R.string.cc_set_default_launcher),
                    onClick = onSetDefaultHome,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (state.prefs.hiddenPackages.isNotEmpty()) {
                    ActionPill(
                        icon = Icons.Rounded.Restore,
                        label = stringResource(R.string.cc_hidden_apps, state.prefs.hiddenPackages.size),
                        onClick = onRestoreHidden,
                        modifier = Modifier.weight(1f),
                    )
                }
                ActionPill(
                    icon = Icons.Rounded.Settings,
                    label = stringResource(R.string.cc_system_settings),
                    onClick = onOpenSystemSettings,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ConnectivityTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    Row(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (active) activeColor else palette.surfaceStrong.copy(alpha = 0.45f))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(if (active) Color.White.copy(alpha = 0.24f) else palette.chipFill),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) Color.White else palette.onGlass,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) Color.White else palette.onGlass,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) Color.White.copy(alpha = 0.85f) else palette.onGlassMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ControlSliderRow(
    icon: ImageVector,
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    valueLabel: String,
    onValueChange: (Float) -> Unit,
) {
    val palette = LocalGlassPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = palette.onGlass,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.onGlass,
                )
            }
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelMedium,
                color = palette.onGlassMuted,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = palette.accent,
                inactiveTrackColor = palette.onGlassMuted.copy(alpha = 0.28f),
            ),
        )
    }
}

@Composable
private fun <T> SegmentedChoiceRow(
    label: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
) {
    val palette = LocalGlassPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = palette.onGlassMuted,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.chipFill)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            options.forEach { (value, text) ->
                val isSelected = value == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) palette.activeChipFill else Color.Transparent)
                        .clickable { onSelect(value) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = if (isSelected) palette.activeChipContent else palette.onGlass,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val palette = LocalGlassPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = palette.onGlass,
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = palette.accent,
            ),
        )
    }
}

@Composable
private fun ActionPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(palette.chipFill)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.onGlass,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.size(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = palette.onGlass,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
