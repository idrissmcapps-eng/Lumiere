package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppItem
import com.example.model.HomeGridEntry
import com.example.ui.LauncherUiState
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.WallpaperLabelShadow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    state: LauncherUiState,
    onAppClick: (AppItem) -> Unit,
    onAppLongClick: (AppItem) -> Unit,
    onFolderClick: (String) -> Unit,
    onToggleEditMode: (Boolean) -> Unit,
    onOpenSpotlight: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenAppLibrary: () -> Unit,
    onToggleClockStyle: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onQuickNoteChange: (String) -> Unit,
    onHideEntry: (HomeGridEntry) -> Unit,
    onMoveEntry: (String, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val emptyTapInteraction = remember { MutableInteractionSource() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .combinedClickable(
                interactionSource = emptyTapInteraction,
                indication = null,
                onClick = {
                    if (state.isEditMode) onToggleEditMode(false)
                },
                onLongClick = { onToggleEditMode(!state.isEditMode) },
            ),
    ) {
        val availableWidth = maxWidth
        val isWideTablet = availableWidth >= 700.dp
        val isCompactPhone = availableWidth < 460.dp

        val gridCols = when {
            availableWidth >= 960.dp -> 5
            isWideTablet -> 4
            availableWidth >= 560.dp -> 5
            else -> 4
        }
        val gridRows = if (isWideTablet) 4 else 3
        val pageSize = (gridCols * gridRows).coerceAtLeast(8)

        val baseIconDp = when {
            isWideTablet -> 66.dp
            isCompactPhone -> 54.dp
            else -> 60.dp
        }
        val homeIconSize = (baseIconDp.value * state.prefs.iconSize.sizeFactor).dp
        val dockIconSize = if (isCompactPhone) 48.dp else 56.dp

        val pages = remember(state.homeEntries, pageSize) {
            if (state.homeEntries.isEmpty()) listOf(emptyList())
            else state.homeEntries.chunked(pageSize)
        }
        val pagerState = rememberPagerState(pageCount = { pages.size })

        Column(modifier = Modifier.fillMaxSize()) {
            // Minimal airy top status bar
            HomeStatusBar(
                state = state,
                onDoneEdit = { onToggleEditMode(false) },
                onOpenControlCenter = onOpenControlCenter,
            )

            // Main adaptive workspace
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                if (state.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color.White)
                    }
                } else if (isWideTablet) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                    ) {
                        // Left Today View Widget Column (iPadOS tablet aesthetic)
                        TodayWidgetColumn(
                            state = state,
                            onToggleClockStyle = onToggleClockStyle,
                            onOpenSystemSettings = onOpenSystemSettings,
                            onQuickNoteChange = onQuickNoteChange,
                            modifier = Modifier
                                .width(if (availableWidth >= 960.dp) 292.dp else 256.dp)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                        )

                        // Right Paged App Grid
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        ) {
                            HomeGridPager(
                                pages = pages,
                                pagerState = pagerState,
                                columns = gridCols,
                                iconSize = homeIconSize,
                                showLabels = state.prefs.showLabels,
                                isEditMode = state.isEditMode,
                                onAppClick = onAppClick,
                                onAppLongClick = onAppLongClick,
                                onFolderClick = onFolderClick,
                                onHideEntry = onHideEntry,
                                onMoveEntry = onMoveEntry,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // Compact horizontal scrollable widget strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ClockDateWidget(
                                timeMillis = state.telemetry.currentTimeMillis,
                                useAnalog = state.prefs.useAnalogClock,
                                onToggleClockStyle = onToggleClockStyle,
                                modifier = Modifier.width(if (state.prefs.useAnalogClock) 256.dp else 196.dp),
                            )
                            BatteryMemoryWidget(
                                telemetry = state.telemetry,
                                onOpenSettings = onOpenSystemSettings,
                                modifier = Modifier.width(196.dp),
                            )
                            QuickNotesWidget(
                                note = state.prefs.quickNote,
                                onNoteChange = onQuickNoteChange,
                                modifier = Modifier.width(220.dp),
                            )
                        }

                        HomeGridPager(
                            pages = pages,
                            pagerState = pagerState,
                            columns = gridCols,
                            iconSize = homeIconSize,
                            showLabels = state.prefs.showLabels,
                            isEditMode = state.isEditMode,
                            onAppClick = onAppClick,
                            onAppLongClick = onAppLongClick,
                            onFolderClick = onFolderClick,
                            onHideEntry = onHideEntry,
                            onMoveEntry = onMoveEntry,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Floating page dots + Spotlight search pill above Dock
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (pages.size > 1) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.24f))
                            .border(0.75.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(pages.size) { index ->
                            val selected = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .size(if (selected) 8.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) Color.White else Color.White.copy(alpha = 0.45f))
                                    .clickable {
                                        scope.launch { pagerState.animateScrollToPage(index) }
                                    },
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                }

                // Iconic iPadOS "Rechercher" floating pill
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenSpotlight)
                        .padding(vertical = 8.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f))
                        .border(0.75.dp, Color.White.copy(alpha = 0.34f), CircleShape)
                        .padding(horizontal = 16.dp)
                        .testTag("home_spotlight_pill"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = stringResource(R.string.cd_open_spotlight),
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.action_search),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                    )
                }
            }

            // Iconic Floating Glass Dock
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                FloatingGlassDock(
                    pinnedApps = state.dockPinnedApps,
                    recentApps = state.dockRecentApps,
                    iconSize = dockIconSize,
                    compact = isCompactPhone,
                    onAppClick = onAppClick,
                    onAppLongClick = onAppLongClick,
                    onOpenLibrary = onOpenAppLibrary,
                )
            }
        }
    }
}

@Composable
private fun HomeStatusBar(
    state: LauncherUiState,
    onDoneEdit: () -> Unit,
    onOpenControlCenter: () -> Unit,
) {
    val palette = LocalGlassPalette.current
    val date = remember(state.telemetry.currentTimeMillis / 60_000L) {
        Date(state.telemetry.currentTimeMillis)
    }
    val timeText = remember(date) { SimpleDateFormat("HH:mm", Locale.FRANCE).format(date) }
    val shortDate = remember(date) {
        SimpleDateFormat("EEE d MMM", Locale.FRANCE).format(date).replaceFirstChar { it.uppercase() }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = timeText,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    shadow = Shadow(WallpaperLabelShadow, Offset(0f, 1f), 4f),
                ),
                color = palette.statusBarContent,
            )
            Text(
                text = shortDate,
                style = MaterialTheme.typography.labelLarge.copy(
                    shadow = Shadow(WallpaperLabelShadow, Offset(0f, 1f), 4f),
                ),
                color = palette.statusBarContent.copy(alpha = 0.88f),
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (state.isEditMode) {
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDoneEdit)
                        .padding(vertical = 8.dp)
                        .clip(CircleShape)
                        .background(palette.activeChipFill)
                        .padding(horizontal = 16.dp)
                        .testTag("edit_mode_done_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.action_done),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                    )
                }
            }

            // Control Center trigger pill
            Row(
                modifier = Modifier
                    .height(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenControlCenter)
                    .padding(vertical = 8.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.28f))
                    .border(0.75.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                    .padding(horizontal = 12.dp)
                    .testTag("control_center_trigger"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = if (state.telemetry.isWifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "${state.telemetry.batteryPercent}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                    )
                    Icon(
                        imageVector = if (state.telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = stringResource(R.string.cd_open_control_center),
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun TodayWidgetColumn(
    state: LauncherUiState,
    onToggleClockStyle: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onQuickNoteChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ClockDateWidget(
            timeMillis = state.telemetry.currentTimeMillis,
            useAnalog = state.prefs.useAnalogClock,
            onToggleClockStyle = onToggleClockStyle,
            modifier = Modifier.fillMaxWidth(),
        )
        BatteryMemoryWidget(
            telemetry = state.telemetry,
            onOpenSettings = onOpenSystemSettings,
            modifier = Modifier.fillMaxWidth(),
        )
        CalendarMonthWidget(
            timeMillis = state.telemetry.currentTimeMillis,
            modifier = Modifier.fillMaxWidth(),
        )
        StorageBarWidget(
            telemetry = state.telemetry,
            onClick = onOpenSystemSettings,
            modifier = Modifier.fillMaxWidth(),
        )
        QuickNotesWidget(
            note = state.prefs.quickNote,
            onNoteChange = onQuickNoteChange,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun HomeGridPager(
    pages: List<List<HomeGridEntry>>,
    pagerState: androidx.compose.foundation.pager.PagerState,
    columns: Int,
    iconSize: Dp,
    showLabels: Boolean,
    isEditMode: Boolean,
    onAppClick: (AppItem) -> Unit,
    onAppLongClick: (AppItem) -> Unit,
    onFolderClick: (String) -> Unit,
    onHideEntry: (HomeGridEntry) -> Unit,
    onMoveEntry: (String, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    HorizontalPager(
        state = pagerState,
        modifier = modifier.fillMaxWidth(),
    ) { pageIndex ->
        val entries = pages[pageIndex]
        if (entries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .glassCard(RoundedCornerShape(28.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(40.dp),
                    )
                    Text(
                        text = stringResource(R.string.home_empty_apps_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(R.string.home_empty_apps_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            val rows = entries.chunked(columns)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(if (isEditMode) 28.dp else 18.dp),
            ) {
                rows.forEach { rowEntries ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Top,
                    ) {
                        rowEntries.forEach { entry ->
                            HomeEntryTile(
                                entry = entry,
                                iconSize = iconSize,
                                showLabel = showLabels,
                                isEditMode = isEditMode,
                                onClick = {
                                    when (entry) {
                                        is HomeGridEntry.App -> onAppClick(entry.item)
                                        is HomeGridEntry.Folder -> onFolderClick(entry.folder.id)
                                    }
                                },
                                onLongClick = {
                                    when (entry) {
                                        is HomeGridEntry.App -> onAppLongClick(entry.item)
                                        is HomeGridEntry.Folder -> onFolderClick(entry.folder.id)
                                    }
                                },
                                onHideOrRemove = { onHideEntry(entry) },
                                onMoveLeft = { onMoveEntry(entry.entryKey, -1) },
                                onMoveRight = { onMoveEntry(entry.entryKey, 1) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(columns - rowEntries.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
