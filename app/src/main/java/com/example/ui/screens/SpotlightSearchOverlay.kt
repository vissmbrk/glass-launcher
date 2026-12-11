package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppCatalogRepository
import com.example.model.InstalledApp
import com.example.model.LauncherUiState
import com.example.ui.glass.GlassTone
import com.example.ui.glass.LauncherAppIconTile
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.glass.StyledAppIconGlyph
import com.example.ui.icons.SfSymbolImage
import com.example.ui.icons.SfSymbols
import com.example.ui.theme.GlassDivider

@Composable
fun SpotlightSearchOverlay(
    uiState: LauncherUiState,
    appCatalogRepository: AppCatalogRepository,
    onQueryChange: (String) -> Unit,
    onAppClick: (InstalledApp) -> Unit,
    onVoiceSearchClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }
    val tintColor = Color(uiState.tintColorArgb)

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    val filteredApps = remember(uiState.spotlightQuery, uiState.allApps) {
        val q = uiState.spotlightQuery.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else uiState.allApps.filter {
            it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.10f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .testTag("spotlight_overlay"),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Spacer(modifier = Modifier.height(6.dp))

            // Top Suggestions Header + Frosted 4-App Glass Strip (PDF Page 2)
            Text(
                text = stringResource(R.string.suggestions_title),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = Color.White,
                modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
            )

            LiquidGlassSurface(
                shape = RoundedCornerShape(32.dp),
                cornerRadiusHint = 32.dp,
                tone = GlassTone.CLEAR_DARK,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    uiState.suggestedApps.take(4).forEach { app ->
                        LauncherAppIconTile(
                            app = app,
                            appCatalogRepository = appCatalogRepository,
                            iconStyleMode = uiState.iconStyleMode,
                            tintColor = tintColor,
                            isLargeIcons = false,
                            showLabel = true,
                            iconSize = 60.dp,
                            onClick = { onAppClick(app) }
                        )
                    }
                }
            }

            // Live Filtered Results
            if (uiState.spotlightQuery.isNotBlank()) {
                Spacer(modifier = Modifier.height(16.dp))

                LiquidGlassSurface(
                    shape = RoundedCornerShape(26.dp),
                    cornerRadiusHint = 26.dp,
                    tone = GlassTone.FROST_DARK,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                ) {
                    if (filteredApps.isEmpty()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                        ) {
                            Text(
                                text = "No matching apps for \"${uiState.spotlightQuery}\"",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            items(filteredApps, key = { it.key }) { app ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onAppClick(app) }
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                        .testTag("spotlight_result_${app.packageName}")
                                ) {
                                    StyledAppIconGlyph(
                                        packageName = app.packageName,
                                        activityName = app.activityName,
                                        label = app.label,
                                        appCatalogRepository = appCatalogRepository,
                                        iconStyleMode = uiState.iconStyleMode,
                                        tintColor = tintColor,
                                        size = 42.dp
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = app.label,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontWeight = FontWeight.Medium
                                            ),
                                            color = Color.White
                                        )
                                        Text(
                                            text = app.category.displayTitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.62f)
                                        )
                                    }
                                }
                                HorizontalDivider(
                                    color = GlassDivider,
                                    modifier = Modifier.padding(start = 72.dp, end = 16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Bottom Floating Liquid Glass Search Pill (PDF Page 2)
        LiquidGlassSurface(
            shape = CircleShape,
            cornerRadiusHint = 28.dp,
            tone = GlassTone.CLEAR_DARK,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
            ) {
                SfSymbolImage(
                    resId = R.drawable.sf_magnifyingglass,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(21.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))

                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (uiState.spotlightQuery.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp),
                            color = Color.White.copy(alpha = 0.50f)
                        )
                    }
                    BasicTextField(
                        value = uiState.spotlightQuery,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
                        cursorBrush = SolidColor(Color(0xFF0A84FF)),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                filteredApps.firstOrNull()?.let(onAppClick)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                            .testTag("spotlight_input")
                    )
                }

                if (uiState.spotlightQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.size(48.dp)
                    ) {
                        SfSymbolImage(
                            resId = R.drawable.sf_xmark,
                            contentDescription = "Clear search",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    IconButton(
                        onClick = onVoiceSearchClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("spotlight_mic_button")
                    ) {
                        SfSymbolImage(
                            resId = R.drawable.sf_mic_fill,
                            contentDescription = "Voice search",
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}
