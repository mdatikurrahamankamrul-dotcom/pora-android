package com.example.feature.reader

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.design.poraStrings
import com.example.core.design.toBengaliDigits
import com.example.domain.model.AppLanguage
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SoftGold

private val NightReaderColorMatrix = ColorMatrix(
    floatArrayOf(
        -0.88f, 0f, 0f, 0f, 235f,
        0f, -0.85f, 0f, 0f, 235f,
        0f, 0f, -0.88f, 0f, 228f,
        0f, 0f, 0f, 1f, 0f,
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfReaderScreen(
    viewModel: PdfReaderViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler {
        if (viewModel.uiState.value.isFullScreen) {
            viewModel.toggleFullScreen()
        } else {
            onBack()
        }
    }

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = poraStrings()
    var showBookmarksSheet by remember { mutableStateOf(false) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(state.currentPage, state.zoomScale) {
        if (state.zoomScale <= 1.02f) {
            panOffset = Offset.Zero
        }
    }

    val bgColor = if (state.isNightMode) Color(0xFF0A1410) else Color(0xFF1A2820)
    val chromeColor = if (state.isNightMode) Color(0xFF0D1D16) else EmeraldDeep

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Chrome (hidden in Full Screen)
            AnimatedVisibility(visible = !state.isFullScreen) {
                Surface(
                    color = chromeColor,
                    shadowElevation = 4.dp,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(bottom = 6.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("reader_back_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White,
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = state.book?.displayTitle(strings.language) ?: "PORA",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = if (state.isOfflineCopy) strings.offlineReadingBadge else strings.onlineReadingBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SoftGold,
                                    )
                                    state.book?.let { b ->
                                        Text(
                                            text = "• ${strings.classShortLabel(b.classLevel)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.78f),
                                        )
                                    }
                                }
                            }

                            IconButton(
                                onClick = viewModel::toggleSearchBar,
                                modifier = Modifier.testTag("reader_search_toggle"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = strings.searchInPdf,
                                    tint = if (state.isSearchBarVisible) SoftGold else Color.White,
                                )
                            }
                            IconButton(
                                onClick = viewModel::toggleBookmarkCurrentPage,
                                modifier = Modifier.testTag("reader_bookmark_toggle"),
                            ) {
                                Icon(
                                    imageVector = if (state.isCurrentPageBookmarked) {
                                        Icons.Filled.Bookmark
                                    } else {
                                        Icons.Filled.BookmarkBorder
                                    },
                                    contentDescription = strings.bookmarksTitle,
                                    tint = if (state.isCurrentPageBookmarked) SoftGold else Color.White,
                                )
                            }
                            IconButton(
                                onClick = { showBookmarksSheet = true },
                                modifier = Modifier.testTag("reader_bookmarks_list"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bookmarks,
                                    contentDescription = strings.bookmarksTitle,
                                    tint = Color.White,
                                )
                            }
                            IconButton(
                                onClick = viewModel::toggleNightMode,
                                modifier = Modifier.testTag("reader_night_mode_toggle"),
                            ) {
                                Icon(
                                    imageVector = if (state.isNightMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                    contentDescription = strings.nightMode,
                                    tint = if (state.isNightMode) SoftGold else Color.White,
                                )
                            }
                        }

                        // Preview Notice strip when running without remote backend PDF
                        if (!state.isRemoteServerFile) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp),
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White.copy(alpha = 0.12f),
                            ) {
                                Text(
                                    text = strings.previewModeNotice,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        // In-PDF Search Bar
                        AnimatedVisibility(visible = state.isSearchBarVisible) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedTextField(
                                    value = state.searchQuery,
                                    onValueChange = viewModel::updateSearchQuery,
                                    placeholder = { Text(strings.searchPdfHint, color = Color.White.copy(alpha = 0.7f)) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = SoftGold,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.45f),
                                        cursorColor = SoftGold,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("reader_search_input"),
                                )
                                if (state.searchQuery.isNotBlank()) {
                                    Text(
                                        text = if (state.matchingPages.isEmpty()) {
                                            "0"
                                        } else {
                                            "${state.activeMatchIndex + 1}/${state.matchingPages.size}"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SoftGold,
                                    )
                                    IconButton(onClick = viewModel::nextSearchMatch) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = "Next match",
                                            tint = Color.White,
                                        )
                                    }
                                }
                                IconButton(onClick = viewModel::toggleSearchBar) {
                                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            // PDF Viewport (adapts smoothly to portrait & landscape)
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                val density = LocalDensity.current
                val widthPx = with(density) { maxWidth.roundToPx() }
                LaunchedEffect(widthPx) {
                    viewModel.onViewportWidthChanged(widthPx)
                }

                when {
                    state.isLoading -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = SoftGold)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = strings.readerLoading,
                                color = Color.White,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }

                    state.errorMessage != null -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp),
                        ) {
                            Text(
                                text = strings.readerError,
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(onClick = viewModel::loadDocument) {
                                Icon(Icons.Filled.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.retry)
                            }
                        }
                    }

                    state.renderedBitmap != null -> {
                        val bmp = state.renderedBitmap!!
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(state.isFullScreen) {
                                    detectTapGestures(
                                        onTap = { viewModel.toggleFullScreen() },
                                        onDoubleTap = {
                                            if (state.zoomScale > 1.2f) {
                                                viewModel.resetZoom()
                                                panOffset = Offset.Zero
                                            } else {
                                                viewModel.updateZoom(2.0f)
                                            }
                                        },
                                    )
                                }
                                .pointerInput(Unit) {
                                    detectTransformGestures { _, pan, zoom, _ ->
                                        val nextScale = (state.zoomScale * zoom).coerceIn(1.0f, 3.0f)
                                        viewModel.updateZoom(nextScale)
                                        if (nextScale > 1.02f) {
                                            panOffset += pan
                                        } else {
                                            panOffset = Offset.Zero
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = strings.pageLabel(state.currentPage + 1, state.totalPages),
                                colorFilter = if (state.isNightMode) ColorFilter.colorMatrix(NightReaderColorMatrix) else null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 8.dp, vertical = 8.dp)
                                    .graphicsLayer {
                                        scaleX = state.zoomScale
                                        scaleY = state.zoomScale
                                        translationX = panOffset.x
                                        translationY = panOffset.y
                                    },
                            )
                        }
                    }
                }
            }

            // Bottom Navigation & Zoom Bar (hidden in Full Screen)
            AnimatedVisibility(visible = !state.isFullScreen) {
                Surface(
                    color = chromeColor,
                    shadowElevation = 6.dp,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        if (state.totalPages > 1) {
                            Slider(
                                value = state.currentPage.toFloat(),
                                onValueChange = { viewModel.goToPage(it.toInt()) },
                                valueRange = 0f..(state.totalPages - 1).toFloat(),
                                colors = SliderDefaults.colors(
                                    thumbColor = SoftGold,
                                    activeTrackColor = EmeraldPrimary,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.25f),
                                ),
                                modifier = Modifier.fillMaxWidth().height(26.dp),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = viewModel::previousPage,
                                    enabled = state.currentPage > 0,
                                    modifier = Modifier.testTag("reader_prev_page"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                        contentDescription = strings.previousPage,
                                        tint = if (state.currentPage > 0) Color.White else Color.White.copy(alpha = 0.35f),
                                    )
                                }
                                Text(
                                    text = strings.pageLabel(
                                        (state.currentPage + 1).coerceAtLeast(1),
                                        state.totalPages.coerceAtLeast(1),
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.testTag("reader_page_counter"),
                                )
                                IconButton(
                                    onClick = viewModel::nextPage,
                                    enabled = state.currentPage < state.totalPages - 1,
                                    modifier = Modifier.testTag("reader_next_page"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = strings.nextPage,
                                        tint = if (state.currentPage < state.totalPages - 1) Color.White else Color.White.copy(alpha = 0.35f),
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = viewModel::zoomOut,
                                    enabled = state.zoomScale > 1.0f,
                                    modifier = Modifier.testTag("reader_zoom_out"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ZoomOut,
                                        contentDescription = strings.zoomOut,
                                        tint = Color.White,
                                    )
                                }
                                IconButton(
                                    onClick = viewModel::zoomIn,
                                    enabled = state.zoomScale < 3.0f,
                                    modifier = Modifier.testTag("reader_zoom_in"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ZoomIn,
                                        contentDescription = strings.zoomIn,
                                        tint = Color.White,
                                    )
                                }
                                IconButton(
                                    onClick = viewModel::toggleFullScreen,
                                    modifier = Modifier.testTag("reader_fullscreen_toggle"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Fullscreen,
                                        contentDescription = strings.fullScreen,
                                        tint = Color.White,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating Exit Full Screen Button
        if (state.isFullScreen) {
            FloatingActionButton(
                onClick = viewModel::toggleFullScreen,
                containerColor = chromeColor.copy(alpha = 0.85f),
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(16.dp),
            ) {
                Icon(Icons.Filled.FullscreenExit, contentDescription = strings.exitFullScreen)
            }
        }
    }

    if (showBookmarksSheet) {
        ModalBottomSheet(onDismissRequest = { showBookmarksSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = strings.bookmarksTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                if (state.bookmarks.isEmpty()) {
                    Text(
                        text = strings.noBookmarksYet,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp),
                    ) {
                        items(state.bookmarks, key = { it.id }) { bm ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        viewModel.goToPage(bm.pageNumber)
                                        showBookmarksSheet = false
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(
                                            Icons.Filled.Bookmark,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            text = if (strings.language == AppLanguage.BENGALI) {
                                                "পৃষ্ঠা ${toBengaliDigits(bm.pageNumber + 1)}"
                                            } else {
                                                "Page ${bm.pageNumber + 1}"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    TextButton(
                                        onClick = {
                                            viewModel.goToPage(bm.pageNumber)
                                            showBookmarksSheet = false
                                        },
                                    ) {
                                        Text(strings.openBook)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
