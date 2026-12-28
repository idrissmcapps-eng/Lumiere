package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppCategory
import com.example.model.AppItem
import com.example.ui.LauncherUiState
import com.example.ui.theme.LocalGlassPalette

@Composable
fun AppLibraryOverlay(
    state: LauncherUiState,
    onQueryChange: (String) -> Unit,
    onToggleViewMode: () -> Unit,
    onExpandCategory: (AppCategory?) -> Unit,
    onAppClick: (AppItem) -> Unit,
    onAppLongClick: (AppItem) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    val expanded = state.expandedLibraryCategory

    BackHandler {
        if (expanded != null) {
            onExpandCategory(null)
        } else {
            onDismiss()
        }
    }

    val filteredApps = remember(state.allApps, state.libraryQuery) {
        val q = state.libraryQuery.trim()
        if (q.isEmpty()) state.allApps
        else state.allApps.filter {
            it.label.contains(q, ignoreCase = true) ||
                it.packageName.contains(q, ignoreCase = true)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xA6070B14))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    if (expanded != null) onExpandCategory(null) else onDismiss()
                },
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("app_library_overlay"),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1040.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header with title, view mode toggle & close
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (expanded != null) {
                        IconButton(
                            onClick = { onExpandCategory(null) },
                            modifier = Modifier.testTag("library_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.action_close),
                                tint = Color.White,
                            )
                        }
                    }
                    Text(
                        text = if (expanded != null) {
                            stringResource(expanded.titleRes)
                        } else {
                            stringResource(R.string.library_title)
                        },
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (expanded == null && state.libraryQuery.isBlank()) {
                        Row(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onToggleViewMode)
                                .padding(vertical = 6.dp)
                                .clip(CircleShape)
                                .background(palette.surface)
                                .border(1.dp, palette.border, CircleShape)
                                .padding(horizontal = 14.dp)
                                .testTag("library_view_toggle"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = if (state.libraryListView) Icons.Rounded.GridView else Icons.AutoMirrored.Rounded.ViewList,
                                contentDescription = null,
                                tint = palette.onGlass,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(
                                    if (state.libraryListView) R.string.library_view_categories else R.string.library_view_list
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.onGlass,
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .testTag("library_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.action_close),
                            tint = Color.White,
                        )
                    }
                }
            }

            // Frosted search bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
                    .align(Alignment.CenterHorizontally)
                    .height(50.dp)
                    .glassCard(RoundedCornerShape(18.dp), strong = true)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = palette.onGlassMuted,
                    modifier = Modifier.size(20.dp),
                )
                Box(modifier = Modifier.weight(1f)) {
                    BasicTextField(
                        value = state.libraryQuery,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.onGlass),
                        cursorBrush = SolidColor(palette.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("library_search_input"),
                    )
                    if (state.libraryQuery.isEmpty()) {
                        Text(
                            text = stringResource(R.string.library_search_hint),
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.onGlassMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (state.libraryQuery.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.action_close),
                            tint = palette.onGlassMuted,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            // Body content
            AnimatedContent(
                targetState = Triple(expanded, state.libraryQuery.isNotBlank(), state.libraryListView),
                label = "library_body",
                modifier = Modifier.weight(1f),
            ) { (expCat, hasQuery, listView) ->
                when {
                    expCat != null -> {
                        val apps = state.categorizedApps[expCat].orEmpty()
                        AppGridSection(
                            apps = apps,
                            onAppClick = onAppClick,
                            onAppLongClick = onAppLongClick,
                        )
                    }
                    hasQuery || listView -> {
                        AlphabeticalAppList(
                            apps = filteredApps,
                            query = state.libraryQuery,
                            hiddenPackages = state.prefs.hiddenPackages,
                            onAppClick = onAppClick,
                            onAppLongClick = onAppLongClick,
                        )
                    }
                    else -> {
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val cols = when {
                                maxWidth >= 820.dp -> 4
                                maxWidth >= 560.dp -> 3
                                else -> 2
                            }
                            val entries = state.categorizedApps.entries.toList()
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(cols),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                contentPadding = PaddingValues(bottom = 24.dp),
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                items(entries, key = { it.key.name }) { (category, apps) ->
                                    CategoryFolderTile(
                                        category = category,
                                        apps = apps,
                                        onAppClick = onAppClick,
                                        onAppLongClick = onAppLongClick,
                                        onExpand = { onExpandCategory(category) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CategoryFolderTile(
    category: AppCategory,
    apps: List<AppItem>,
    onAppClick: (AppItem) -> Unit,
    onAppLongClick: (AppItem) -> Unit,
    onExpand: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .glassCard(RoundedCornerShape(28.dp))
                .clickable(onClick = onExpand)
                .padding(14.dp)
                .testTag("library_category_${category.name}"),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    LibraryTileIcon(apps.getOrNull(0), onAppClick, onAppLongClick, Modifier.weight(1f))
                    LibraryTileIcon(apps.getOrNull(1), onAppClick, onAppLongClick, Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LibraryTileIcon(apps.getOrNull(2), onAppClick, onAppLongClick, Modifier.weight(1f))
                    if (apps.size > 4) {
                        // 2x2 mini cluster to expand the category
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(58.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(onClick = onExpand),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    MiniClusterDot(apps.getOrNull(3))
                                    MiniClusterDot(apps.getOrNull(4))
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    MiniClusterDot(apps.getOrNull(5))
                                    MiniClusterDot(apps.getOrNull(6))
                                }
                            }
                        }
                    } else {
                        LibraryTileIcon(apps.getOrNull(3), onAppClick, onAppLongClick, Modifier.weight(1f))
                    }
                }
            }
        }
        Text(
            text = stringResource(category.titleRes),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LibraryTileIcon(
    app: AppItem?,
    onAppClick: (AppItem) -> Unit,
    onAppLongClick: (AppItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.height(58.dp), contentAlignment = Alignment.Center) {
        if (app != null) {
            Box(
                modifier = Modifier
                    .clip(SquircleShape)
                    .combinedClickable(
                        onClick = { onAppClick(app) },
                        onLongClick = { onAppLongClick(app) },
                    ),
            ) {
                AppIconImage(app = app, size = 56.dp)
            }
        }
    }
}

@Composable
private fun MiniClusterDot(app: AppItem?) {
    if (app?.icon != null) {
        Image(
            bitmap = app.icon,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(percent = 28)),
        )
    } else if (app != null) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(percent = 28))
                .background(Color.White.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = app.label.take(1).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
            )
        }
    } else {
        Spacer(modifier = Modifier.size(24.dp))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppGridSection(
    apps: List<AppItem>,
    onAppClick: (AppItem) -> Unit,
    onAppLongClick: (AppItem) -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val cols = when {
            maxWidth >= 820.dp -> 6
            maxWidth >= 560.dp -> 5
            else -> 4
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(cols),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(apps, key = { it.packageName }) { app ->
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .combinedClickable(
                            onClick = { onAppClick(app) },
                            onLongClick = { onAppLongClick(app) },
                        )
                        .padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    AppIconImage(app = app, size = 60.dp)
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AlphabeticalAppList(
    apps: List<AppItem>,
    query: String,
    hiddenPackages: Set<String>,
    onAppClick: (AppItem) -> Unit,
    onAppLongClick: (AppItem) -> Unit,
) {
    val palette = LocalGlassPalette.current
    if (apps.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.spotlight_no_results, query),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.85f),
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp)
            .glassCard(RoundedCornerShape(26.dp), strong = true),
        contentPadding = PaddingValues(vertical = 8.dp),
    ) {
        items(apps, key = { it.packageName }) { app ->
            val isHidden = app.packageName in hiddenPackages
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = { onAppClick(app) },
                        onLongClick = { onAppLongClick(app) },
                    )
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                AppIconImage(app = app, size = 46.dp)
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
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.onGlassMuted,
                        maxLines = 1,
                    )
                }
                if (isHidden) {
                    Text(
                        text = "Masquée",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accent,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.accent.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}
