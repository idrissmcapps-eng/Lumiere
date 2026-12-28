package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppItem
import com.example.model.HomeGridEntry
import com.example.model.WallpaperOption
import com.example.ui.theme.AzureBlue
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.WallpaperLabelShadow
import java.io.File

val SquircleShape = RoundedCornerShape(percent = 24)

@Composable
fun WallpaperBackdrop(
    wallpaper: WallpaperOption,
    customWallpaperPath: String?,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    val fallbackRes = wallpaper.drawableRes ?: R.drawable.img_wallpaper_aurora
    val model: Any = if (wallpaper == WallpaperOption.CUSTOM && !customWallpaperPath.isNullOrBlank()) {
        val file = File(customWallpaperPath)
        if (file.exists()) file else fallbackRes
    } else {
        fallbackRes
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(fallbackRes)
    } else {
        null
    }

    Box(modifier = modifier.fillMaxSize()) {
        AsyncImage(
            model = model,
            contentDescription = stringResource(R.string.cd_wallpaper_background),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        // Subtle ambient vignette for crisp text & icon legibility over every wallpaper
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x38050914),
                            palette.overlayScrim.copy(alpha = if (palette.isDarkGlass) 0.24f else 0.12f),
                            Color(0x4D050914),
                        )
                    )
                )
        )
    }
}

@Composable
fun Modifier.glassCard(
    shape: Shape = RoundedCornerShape(26.dp),
    strong: Boolean = false,
): Modifier {
    val palette = LocalGlassPalette.current
    val bg = if (strong) palette.surfaceStrong else palette.widgetSurface
    return this
        .clip(shape)
        .background(
            Brush.linearGradient(
                colors = listOf(
                    bg,
                    bg.copy(alpha = (bg.alpha - 0.08f).coerceAtLeast(0.4f)),
                )
            )
        )
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    palette.border,
                    palette.subtleBorder,
                )
            ),
            shape = shape,
        )
}

@Composable
fun AppIconImage(
    app: AppItem,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 8.dp,
                shape = SquircleShape,
                ambientColor = Color.Black.copy(alpha = 0.28f),
                spotColor = Color.Black.copy(alpha = 0.32f),
            )
            .clip(SquircleShape)
            .background(Color.White.copy(alpha = 0.14f))
            .border(
                width = 0.75.dp,
                color = Color.White.copy(alpha = 0.26f),
                shape = SquircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (app.icon != null) {
            Image(
                bitmap = app.icon,
                contentDescription = stringResource(R.string.cd_app_icon, app.label),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(AzureBlue, Color(0xFF5E5CE6))
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = app.label.take(1).uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
fun FolderIconCluster(
    apps: List<AppItem>,
    size: Dp,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    val miniSize = (size - 14.dp) / 2f
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 6.dp,
                shape = SquircleShape,
                ambientColor = Color.Black.copy(alpha = 0.24f),
            )
            .clip(SquircleShape)
            .background(palette.iconFolderFill)
            .border(1.dp, Color.White.copy(alpha = 0.34f), SquircleShape)
            .padding(5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                MiniTile(apps.getOrNull(0), miniSize)
                MiniTile(apps.getOrNull(1), miniSize)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                MiniTile(apps.getOrNull(2), miniSize)
                MiniTile(apps.getOrNull(3), miniSize)
            }
        }
    }
}

@Composable
private fun MiniTile(app: AppItem?, size: Dp) {
    val miniShape = RoundedCornerShape(percent = 28)
    if (app?.icon != null) {
        Image(
            bitmap = app.icon,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(miniShape),
        )
    } else if (app != null) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(miniShape)
                .background(AzureBlue.copy(alpha = 0.72f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = app.label.take(1).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
            )
        }
    } else {
        Spacer(modifier = Modifier.size(size))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeEntryTile(
    entry: HomeGridEntry,
    iconSize: Dp,
    showLabel: Boolean,
    isEditMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onHideOrRemove: () -> Unit,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.91f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 420f),
        label = "icon_press_scale",
    )

    val jiggleAngle = if (isEditMode) {
        val infinite = rememberInfiniteTransition(label = "jiggle")
        val phaseOffset = remember(entry.entryKey) { (entry.entryKey.hashCode() and 1) == 0 }
        val angle by infinite.animateFloat(
            initialValue = if (phaseOffset) -1.6f else 1.6f,
            targetValue = if (phaseOffset) 1.6f else -1.6f,
            animationSpec = infiniteRepeatable(
                animation = tween(140, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "jiggle_angle",
        )
        angle
    } else {
        0f
    }

    val label = when (entry) {
        is HomeGridEntry.App -> entry.item.label
        is HomeGridEntry.Folder -> entry.folder.title
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                rotationZ = jiggleAngle
            }
            .testTag("home_entry_${entry.entryKey}"),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                    onLongClick = onLongClick,
                )
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(contentAlignment = Alignment.Center) {
                when (entry) {
                    is HomeGridEntry.App -> AppIconImage(app = entry.item, size = iconSize)
                    is HomeGridEntry.Folder -> FolderIconCluster(
                        apps = entry.resolvedApps,
                        size = iconSize,
                        contentDescription = stringResource(R.string.cd_folder_icon, entry.folder.title),
                    )
                }
            }
            if (showLabel) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Medium,
                        shadow = Shadow(
                            color = WallpaperLabelShadow,
                            offset = Offset(0f, 1.5f),
                            blurRadius = 6f,
                        ),
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(iconSize + 24.dp),
                )
            }
        }

        if (isEditMode) {
            // Subtle dismiss/remove badge in top-left with comfortable touch padding
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = (-2).dp, y = (-6).dp)
                    .size(48.dp)
                    .combinedClickable(onClick = onHideOrRemove)
                    .testTag("edit_remove_${entry.entryKey}"),
                contentAlignment = Alignment.TopStart,
            ) {
                Box(
                    modifier = Modifier
                        .padding(4.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(0xE6FFFFFF))
                        .border(0.5.dp, Color.Black.copy(alpha = 0.14f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.menu_hide_from_home),
                        tint = Color(0xFF1A1F2C),
                        modifier = Modifier.size(14.dp),
                    )
                }
            }

            // Reorder arrows row beneath icon when in edit mode
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = if (showLabel) 14.dp else 10.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .combinedClickable(onClick = onMoveLeft)
                        .testTag("move_left_${entry.entryKey}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(0xCC111827)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = stringResource(R.string.menu_move_left),
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .combinedClickable(onClick = onMoveRight)
                        .testTag("move_right_${entry.entryKey}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(0xCC111827)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = stringResource(R.string.menu_move_right),
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppLibraryDockBadge(
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 420f),
        label = "library_badge_scale",
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .size(size)
            .shadow(8.dp, SquircleShape, ambientColor = Color.Black.copy(alpha = 0.28f))
            .clip(SquircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF2C3E6B), Color(0xFF1A223A))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.34f), SquircleShape)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .testTag("dock_app_library_button"),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Apps,
            contentDescription = stringResource(R.string.cd_open_app_library),
            tint = Color.White,
            modifier = Modifier.size(size * 0.56f),
        )
    }
}

@Composable
fun GlassDividerVertical(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .width(1.dp)
            .height(34.dp)
            .background(Color.White.copy(alpha = 0.26f)),
    )
}
