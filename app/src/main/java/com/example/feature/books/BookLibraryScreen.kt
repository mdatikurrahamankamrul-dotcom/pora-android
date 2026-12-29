package com.example.feature.books

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.design.BookLanguageChip
import com.example.core.design.DownloadStatusBadge
import com.example.core.design.PoraStrings
import com.example.core.design.TextbookCoverArt
import com.example.core.design.poraStrings
import com.example.core.design.toBengaliDigits
import com.example.domain.model.AppLanguage
import com.example.domain.model.BookLanguage
import com.example.domain.model.DownloadState
import com.example.domain.model.DownloadStatus
import com.example.domain.model.EducationCategory
import com.example.domain.model.ReadingProgress
import com.example.domain.model.Textbook
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MadrasaSapphire
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookLibraryScreen(
    viewModel: BookLibraryViewModel,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onOpenReader: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = poraStrings()
    var showFiltersExpanded by remember { mutableStateOf(true) }
    var bookToDelete by remember { mutableStateOf<Textbook?>(null) }

    val topBarTitle = buildString {
        val cls = state.filter.selectedClass
        val cat = state.filter.selectedCategory
        if (cls != null && cat != null) {
            append("${strings.classShortLabel(cls)} - ${strings.categoryLabel(cat)}")
        } else if (cat != null) {
            append(strings.categoryLabel(cat))
        } else {
            append(strings.navBooks)
        }
    }

    val topBarColor = if (state.filter.selectedCategory == EducationCategory.MADRASA) {
        MadrasaSapphire
    } else {
        EmeraldPrimary
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = topBarTitle,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showFiltersExpanded = !showFiltersExpanded },
                        modifier = Modifier.testTag("toggle_library_filters"),
                    ) {
                        Icon(Icons.Filled.FilterList, contentDescription = strings.filterTitle)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = topBarColor,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            // Search Input
            OutlinedTextField(
                value = state.filter.query,
                onValueChange = viewModel::updateQuery,
                placeholder = { Text(strings.searchPlaceholder) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.filter.query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateQuery("") }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("library_search_input"),
            )

            // Multi-Facet Filters (Category, Language, Class, Subject, Academic Year)
            if (showFiltersExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    // Category & Language Row
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item {
                            FilterChip(
                                selected = state.filter.selectedCategory == null,
                                onClick = { viewModel.selectCategory(null) },
                                label = { Text(strings.allCategories) },
                            )
                        }
                        item {
                            FilterChip(
                                selected = state.filter.selectedCategory == EducationCategory.GENERAL,
                                onClick = { viewModel.selectCategory(EducationCategory.GENERAL) },
                                label = { Text(strings.generalEducationTitle) },
                            )
                        }
                        item {
                            FilterChip(
                                selected = state.filter.selectedCategory == EducationCategory.MADRASA,
                                onClick = { viewModel.selectCategory(EducationCategory.MADRASA) },
                                label = { Text(strings.madrasaEducationTitle) },
                            )
                        }
                        item {
                            FilterChip(
                                selected = state.filter.selectedLanguage == BookLanguage.BENGALI,
                                onClick = {
                                    viewModel.selectLanguage(
                                        if (state.filter.selectedLanguage == BookLanguage.BENGALI) null else BookLanguage.BENGALI,
                                    )
                                },
                                label = { Text(strings.langBnLabel) },
                            )
                        }
                        item {
                            FilterChip(
                                selected = state.filter.selectedLanguage == BookLanguage.ENGLISH,
                                onClick = {
                                    viewModel.selectLanguage(
                                        if (state.filter.selectedLanguage == BookLanguage.ENGLISH) null else BookLanguage.ENGLISH,
                                    )
                                },
                                label = { Text(strings.langEnLabel) },
                            )
                        }
                        if (state.filter.selectedCategory != EducationCategory.GENERAL) {
                            item {
                                FilterChip(
                                    selected = state.filter.selectedLanguage == BookLanguage.ARABIC,
                                    onClick = {
                                        viewModel.selectLanguage(
                                            if (state.filter.selectedLanguage == BookLanguage.ARABIC) null else BookLanguage.ARABIC,
                                        )
                                    },
                                    label = { Text(strings.langArLabel) },
                                )
                            }
                        }
                    }

                    // Class Filter Row
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item {
                            FilterChip(
                                selected = state.filter.selectedClass == null,
                                onClick = { viewModel.selectClass(null) },
                                label = { Text(strings.allClasses) },
                            )
                        }
                        items((1..10).toList()) { cls ->
                            FilterChip(
                                selected = state.filter.selectedClass == cls,
                                onClick = {
                                    viewModel.selectClass(if (state.filter.selectedClass == cls) null else cls)
                                },
                                label = { Text(strings.classShortLabel(cls)) },
                            )
                        }
                    }

                    // Subject Filter Row
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item {
                            FilterChip(
                                selected = state.filter.selectedSubjectEn == null,
                                onClick = { viewModel.selectSubject(null) },
                                label = { Text(strings.allSubjects) },
                            )
                        }
                        items(state.availableSubjects, key = { it.first }) { (subjEn, subjBn) ->
                            FilterChip(
                                selected = state.filter.selectedSubjectEn == subjEn,
                                onClick = {
                                    viewModel.selectSubject(if (state.filter.selectedSubjectEn == subjEn) null else subjEn)
                                },
                                label = {
                                    Text(if (strings.language == AppLanguage.BENGALI) subjBn else subjEn)
                                },
                            )
                        }
                    }
                }
            }

            // Results Count + Academic Year 2027 Badge + Clear
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${strings.booksCountLabel(state.books.size)} • ${strings.academicYearLabel(state.filter.academicYear)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (state.filter.selectedCategory != null ||
                    state.filter.selectedClass != null ||
                    state.filter.selectedLanguage != null ||
                    state.filter.selectedSubjectEn != null ||
                    state.filter.query.isNotEmpty()
                ) {
                    TextButton(onClick = viewModel::clearFilters) {
                        Text(strings.clearFilters)
                    }
                }
            }

            if (state.books.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                            modifier = Modifier.size(56.dp),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = strings.noBooksFound,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.noBooksFoundTip,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.books, key = { it.id }) { book ->
                        TextbookLibraryCard(
                            book = book,
                            downloadState = state.downloadsMap[book.id],
                            readingProgress = state.progressMap[book.id],
                            strings = strings,
                            onRead = { onOpenReader(book.id) },
                            onDownload = { viewModel.startDownload(book.id) },
                            onCancelDownload = { viewModel.cancelDownload(book.id) },
                            onRetryDownload = { viewModel.retryDownload(book.id) },
                            onRequestDelete = { bookToDelete = book },
                        )
                    }
                }
            }
        }
    }

    bookToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { bookToDelete = null },
            title = { Text(strings.deleteConfirmTitle) },
            text = { Text("${target.displayTitle(strings.language)}\n\n${strings.deleteConfirmBody}") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteDownload(target.id)
                        bookToDelete = null
                    },
                ) {
                    Text(strings.confirmDelete, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { bookToDelete = null }) {
                    Text(strings.cancel)
                }
            },
        )
    }
}

@Composable
fun TextbookLibraryCard(
    book: Textbook,
    downloadState: DownloadState?,
    readingProgress: ReadingProgress?,
    strings: PoraStrings,
    onRead: () -> Unit,
    onDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onRetryDownload: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    val sizeFormatted = String.format(Locale.US, "%.1f MB", book.fileSizeMb)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("book_card_${book.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextbookCoverArt(
                book = book,
                appLanguage = strings.language,
                modifier = Modifier
                    .width(74.dp)
                    .height(104.dp),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = book.displaySubject(strings.language),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    DownloadStatusBadge(downloadState = downloadState, strings = strings)
                }

                Text(
                    text = book.displayTitle(strings.language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                if (book.titleAr != null) {
                    Text(
                        text = book.titleAr,
                        fontFamily = ArabicFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Text(
                    text = "${strings.classTitle(book.classLevel, book.category)} • ${book.displayEdition(strings.language)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BookLanguageChip(bookLanguage = book.language, strings = strings)
                    Text(
                        text = if (strings.language == AppLanguage.BENGALI) {
                            "${toBengaliDigits(sizeFormatted)} • ${toBengaliDigits(book.pageCount)} পৃষ্ঠা"
                        } else {
                            "$sizeFormatted • ${book.pageCount} pages"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (readingProgress != null) {
                    Text(
                        text = strings.pageProgressFormat(readingProgress.lastReadPage + 1, readingProgress.totalPages),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                // Download progress bar when active
                if (downloadState?.status == DownloadStatus.DOWNLOADING || downloadState?.status == DownloadStatus.QUEUED) {
                    Spacer(modifier = Modifier.height(2.dp))
                    LinearProgressIndicator(
                        progress = { (downloadState.progressPercent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(5.dp),
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Actions Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = onRead,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("read_button_${book.id}"),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = if (downloadState?.status == DownloadStatus.DOWNLOADED) {
                                strings.readOffline
                            } else {
                                strings.readOnline
                            },
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                        )
                    }

                    when (downloadState?.status) {
                        DownloadStatus.DOWNLOADED -> {
                            IconButton(
                                onClick = onRequestDelete,
                                modifier = Modifier.testTag("delete_download_${book.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = strings.deleteBook,
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        }

                        DownloadStatus.DOWNLOADING, DownloadStatus.QUEUED -> {
                            OutlinedButton(
                                onClick = onCancelDownload,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            ) {
                                Text(strings.cancel, style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        DownloadStatus.FAILED -> {
                            OutlinedButton(
                                onClick = onRetryDownload,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.retry, style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        else -> {
                            IconButton(
                                onClick = onDownload,
                                modifier = Modifier.testTag("download_button_${book.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudDownload,
                                    contentDescription = strings.download,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
