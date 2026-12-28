package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppItem
import com.example.model.SystemShortcut
import com.example.ui.LauncherUiState
import com.example.ui.theme.AmberTint
import com.example.ui.theme.AzureBlue
import com.example.ui.theme.EmeraldTint
import com.example.ui.theme.IndigoTint
import com.example.ui.theme.LocalGlassPalette

@Composable
fun SpotlightOverlay(
    state: LauncherUiState,
    shortcuts: List<SystemShortcut>,
    onQueryChange: (String) -> Unit,
    onAppClick: (AppItem) -> Unit,
    onShortcutClick: (SystemShortcut) -> Unit,
    onWebSearch: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    val focusRequester = remember { FocusRequester() }

    BackHandler(onBack = onDismiss)

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    val matchingShortcuts = remember(shortcuts, state.spotlightQuery) {
        val q = state.spotlightQuery.trim()
        if (q.isEmpty()) shortcuts.take(4)
        else shortcuts.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.subtitle.contains(q, ignoreCase = true)
        }
    }

    val calcResult = state.spotlightCalculation
    val matchingApps = state.spotlightApps

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x99060912))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp)
            .testTag("spotlight_overlay"),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Search input capsule
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .glassCard(RoundedCornerShape(22.dp), strong = true)
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(24.dp),
                )
                Box(modifier = Modifier.weight(1f)) {
                    BasicTextField(
                        value = state.spotlightQuery,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.titleLarge.copy(color = palette.onGlass),
                        cursorBrush = SolidColor(palette.accent),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                if (matchingApps.isNotEmpty()) {
                                    onAppClick(matchingApps.first())
                                } else if (state.spotlightQuery.isNotBlank()) {
                                    onWebSearch(state.spotlightQuery)
                                }
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                            .testTag("spotlight_input"),
                    )
                    if (state.spotlightQuery.isEmpty()) {
                        Text(
                            text = stringResource(R.string.spotlight_placeholder),
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.onGlassMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                IconButton(
                    onClick = {
                        if (state.spotlightQuery.isNotEmpty()) onQueryChange("") else onDismiss()
                    },
                    modifier = Modifier.testTag("spotlight_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = palette.onGlassMuted,
                    )
                }
            }

            // Calculator instant result card
            if (calcResult != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassCard(RoundedCornerShape(24.dp), strong = true)
                        .padding(18.dp)
                        .testTag("spotlight_calc_card"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(AmberTint.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Calculate,
                            contentDescription = null,
                            tint = AmberTint,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${state.spotlightQuery.trim()} =",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.onGlassMuted,
                        )
                        Text(
                            text = calcResult,
                            style = MaterialTheme.typography.headlineLarge,
                            color = palette.onGlass,
                        )
                    }
                }
            }

            // Matching apps section
            if (matchingApps.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassCard(RoundedCornerShape(26.dp), strong = true)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.spotlight_section_apps),
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.onGlassMuted,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    val rows = matchingApps.chunked(4)
                    rows.forEach { rowApps ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            rowApps.forEach { app ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onAppClick(app) }
                                        .padding(vertical = 6.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    AppIconImage(app = app, size = 54.dp)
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
                            repeat(4 - rowApps.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Quick system settings shortcuts
            if (matchingShortcuts.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassCard(RoundedCornerShape(26.dp), strong = true)
                        .padding(vertical = 10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.spotlight_section_shortcuts),
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.onGlassMuted,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
                    )
                    matchingShortcuts.forEach { sc ->
                        val (icon, tint) = when (sc.id) {
                            "wifi" -> Icons.Rounded.Wifi to AzureBlue
                            "bluetooth" -> Icons.Rounded.Bluetooth to IndigoTint
                            "display" -> Icons.Rounded.Brightness6 to AmberTint
                            "sound" -> Icons.Rounded.VolumeUp to EmeraldTint
                            "battery" -> Icons.Rounded.BatterySaver to EmeraldTint
                            else -> Icons.Rounded.Storage to IndigoTint
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onShortcutClick(sc) }
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(tint.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sc.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.onGlass,
                                )
                                Text(
                                    text = sc.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.onGlassMuted,
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = palette.onGlassMuted,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            // Web Search fallback
            if (state.spotlightQuery.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassCard(RoundedCornerShape(22.dp), strong = true)
                        .clickable { onWebSearch(state.spotlightQuery) }
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                        .testTag("spotlight_web_search"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(AzureBlue.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = AzureBlue,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Text(
                        text = stringResource(R.string.spotlight_web_query, state.spotlightQuery.trim()),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                        color = palette.onGlass,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
            } else if (matchingApps.isEmpty() && matchingShortcuts.isEmpty()) {
                Text(
                    text = stringResource(R.string.spotlight_no_results, state.spotlightQuery),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
