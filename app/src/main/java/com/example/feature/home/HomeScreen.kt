package com.example.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.core.design.DownloadStatusBadge
import com.example.core.design.LanguagePillSwitch
import com.example.core.design.PoraLogoBadge
import com.example.core.design.PoraStrings
import com.example.core.design.TextbookCoverArt
import com.example.core.design.poraStrings
import com.example.core.design.toBengaliDigits
import com.example.domain.model.AppLanguage
import com.example.domain.model.DownloadState
import com.example.domain.model.DownloadStatus
import com.example.domain.model.EducationCategory
import com.example.domain.model.NotificationItem
import com.example.domain.model.ReadingProgress
import com.example.domain.model.Textbook
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MadrasaSapphire
import com.example.ui.theme.MadrasaSapphireDark
import com.example.ui.theme.SoftGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenSearch: () -> Unit,
    onSelectCategory: (EducationCategory) -> Unit,
    onOpenBookReader: (String) -> Unit,
    onOpenDownloadsTab: () -> Unit,
    onOpenLibraryPopular: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = poraStrings()
    var showNotificationsSheet by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Premium Emerald Top Header
        Surface(
            color = EmeraldPrimary,
            shadowElevation = 4.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PoraLogoBadge(size = 36.dp)
                    Column {
                        Text(
                            text = "PORA",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = if (strings.language == AppLanguage.BENGALI) strings.taglineBn else strings.taglineEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftGold,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    LanguagePillSwitch(
                        currentLanguage = strings.language,
                        onSelectLanguage = viewModel::setLanguage,
                        modifier = Modifier.testTag("home_language_switch"),
                    )
                    IconButton(
                        onClick = { showNotificationsSheet = true },
                        modifier = Modifier.testTag("home_notification_button"),
                    ) {
                        BadgedBox(
                            badge = {
                                if (state.unreadNotificationCount > 0) {
                                    Badge(containerColor = SoftGold, contentColor = Color(0xFF1D1600)) {
                                        Text("${state.unreadNotificationCount}")
                                    }
                                }
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = strings.notificationsTitle,
                                tint = Color.White,
                            )
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Search Bar Trigger
            item {
                Surface(
                    onClick = onOpenSearch,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_bar"),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                    shadowElevation = 1.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = strings.searchPlaceholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // 2027 Academic Year Hero Banner
            item {
                AcademicYear2027Banner(strings = strings)
            }

            // Education Categories (General vs Madrasa — Strictly Separated)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    EducationCategoryCard(
                        title = strings.generalEducationTitle,
                        subtitle = strings.generalEducationSubtitle,
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        gradient = Brush.linearGradient(listOf(EmeraldPrimary, EmeraldDark)),
                        onClick = { onSelectCategory(EducationCategory.GENERAL) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("category_general_card"),
                    )
                    EducationCategoryCard(
                        title = strings.madrasaEducationTitle,
                        subtitle = strings.madrasaEducationSubtitle,
                        icon = Icons.Filled.AccountBalance,
                        gradient = Brush.linearGradient(listOf(MadrasaSapphire, MadrasaSapphireDark)),
                        onClick = { onSelectCategory(EducationCategory.MADRASA) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("category_madrasa_card"),
                    )
                }
            }

            // Continue Reading Section
            state.continueReading?.let { (book, progress) ->
                item {
                    ContinueReadingCard(
                        book = book,
                        progress = progress,
                        strings = strings,
                        onContinue = { onOpenBookReader(book.id) },
                    )
                }
            }

            // Special Features Highlight Card (Soft Gold Accent)
            item {
                SpecialFeaturesCard(strings = strings)
            }

            // Popular Books
            item {
                SectionHeader(
                    title = strings.popularBooks,
                    icon = Icons.Filled.LocalFireDepartment,
                    iconTint = Color(0xFFE65100),
                    actionLabel = strings.viewAll,
                    onAction = onOpenLibraryPopular,
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.popularBooks, key = { it.id }) { book ->
                        HomeBookCarouselCard(
                            book = book,
                            downloadState = state.downloadsMap[book.id],
                            strings = strings,
                            onRead = { onOpenBookReader(book.id) },
                            onDownload = { viewModel.startDownload(book.id) },
                        )
                    }
                }
            }

            // Recently Added Books
            item {
                SectionHeader(
                    title = strings.recentlyAdded,
                    icon = Icons.Filled.NewReleases,
                    iconTint = EmeraldPrimary,
                    actionLabel = strings.viewAll,
                    onAction = onOpenLibraryPopular,
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.recentlyAddedBooks, key = { "recent_${it.id}" }) { book ->
                        HomeBookCarouselCard(
                            book = book,
                            downloadState = state.downloadsMap[book.id],
                            strings = strings,
                            onRead = { onOpenBookReader(book.id) },
                            onDownload = { viewModel.startDownload(book.id) },
                        )
                    }
                }
            }

            // Recently Read Books
            if (state.recentlyReadBooks.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = strings.recentlyRead,
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        iconTint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.recentlyReadBooks, key = { "read_${it.first.id}" }) { (book, _) ->
                            HomeBookCarouselCard(
                                book = book,
                                downloadState = state.downloadsMap[book.id],
                                strings = strings,
                                onRead = { onOpenBookReader(book.id) },
                                onDownload = { viewModel.startDownload(book.id) },
                            )
                        }
                    }
                }
            }

            // Downloaded Books Shortcut Section
            item {
                DownloadedSummaryBanner(
                    downloadedBooks = state.downloadedBooks,
                    strings = strings,
                    onOpenDownloads = onOpenDownloadsTab,
                    onOpenBook = onOpenBookReader,
                )
            }
        }
    }

    if (showNotificationsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNotificationsSheet = false },
        ) {
            NotificationsSheetContent(
                notifications = state.notifications,
                strings = strings,
                onMarkAllRead = viewModel::markAllNotificationsRead,
            )
        }
    }
}

@Composable
private fun AcademicYear2027Banner(strings: PoraStrings) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_bangladesh_2027)
    } else null

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp),
        ) {
            AsyncImage(
                model = R.drawable.img_hero_bangladesh_2027,
                contentDescription = strings.academicYearBannerTitle,
                placeholder = previewPainter,
                error = previewPainter,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xF5FFFFFF),
                                Color(0xDDFFFFFF),
                                Color(0x22FFFFFF),
                            ),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SoftGold,
                ) {
                    Text(
                        text = if (strings.language == AppLanguage.BENGALI) "শিক্ষাবর্ষ ২০২৭" else "SESSION 2027",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF281D00),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = strings.academicYearBannerTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = EmeraldPrimary,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = strings.academicYearBannerSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF1E3227),
                )
            }
        }
    }
}

@Composable
private fun EducationCategoryCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    gradient: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(126.dp),
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 3.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .padding(14.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.9f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ContinueReadingCard(
    book: Textbook,
    progress: ReadingProgress,
    strings: PoraStrings,
    onContinue: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("continue_reading_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TextbookCoverArt(
                book = book,
                appLanguage = strings.language,
                modifier = Modifier
                    .width(56.dp)
                    .height(78.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.continueReading,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = book.displayTitle(strings.language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = strings.pageProgressFormat(progress.lastReadPage + 1, progress.totalPages),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                )
            }
            Button(
                onClick = onContinue,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.readOnline, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun SpecialFeaturesCard(strings: PoraStrings) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = Color(0xFFB5820D),
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = strings.specialFeaturesTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
            listOf(strings.specialFeature1, strings.specialFeature2, strings.specialFeature3).forEach { feature ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(17.dp),
                    )
                    Text(
                        text = feature,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        }
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel)
                Spacer(modifier = Modifier.width(2.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun HomeBookCarouselCard(
    book: Textbook,
    downloadState: DownloadState?,
    strings: PoraStrings,
    onRead: () -> Unit,
    onDownload: () -> Unit,
) {
    Card(
        modifier = Modifier
            .width(164.dp)
            .clickable { onRead() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box {
                TextbookCoverArt(
                    book = book,
                    appLanguage = strings.language,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp),
                )
                Box(modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)) {
                    DownloadStatusBadge(downloadState = downloadState, strings = strings)
                }
            }
            Text(
                text = book.displayTitle(strings.language),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${strings.classShortLabel(book.classLevel)} • ${strings.categoryLabel(book.category)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onRead,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = if (downloadState?.status == DownloadStatus.DOWNLOADED) strings.openBook else strings.readOnline,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                    )
                }
                if (downloadState?.status != DownloadStatus.DOWNLOADED) {
                    IconButton(
                        onClick = onDownload,
                        enabled = downloadState?.status != DownloadStatus.DOWNLOADING,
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

@Composable
private fun DownloadedSummaryBanner(
    downloadedBooks: List<Pair<Textbook, DownloadState>>,
    strings: PoraStrings,
    onOpenDownloads: () -> Unit,
    onOpenBook: (String) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.DownloadDone,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = strings.downloadedBooksTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                OutlinedButton(
                    onClick = onOpenDownloads,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = if (strings.language == AppLanguage.BENGALI) {
                            "${toBengaliDigits(downloadedBooks.size)}টি বই"
                        } else {
                            "${downloadedBooks.size} Offline"
                        },
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }

            if (downloadedBooks.isEmpty()) {
                Text(
                    text = strings.noDownloadsSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(downloadedBooks.take(6), key = { "dl_${it.first.id}" }) { (book, _) ->
                        Surface(
                            onClick = { onOpenBook(book.id) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                TextbookCoverArt(
                                    book = book,
                                    appLanguage = strings.language,
                                    modifier = Modifier.size(width = 38.dp, height = 52.dp),
                                )
                                Column(modifier = Modifier.width(110.dp)) {
                                    Text(
                                        text = book.displayTitle(strings.language),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = strings.classShortLabel(book.classLevel),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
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

@Composable
private fun NotificationsSheetContent(
    notifications: List<NotificationItem>,
    strings: PoraStrings,
    onMarkAllRead: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = strings.notificationsTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            TextButton(onClick = onMarkAllRead) {
                Text(strings.markAllRead)
            }
        }
        notifications.forEach { item ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (item.isUnread) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                },
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = if (strings.language == AppLanguage.BENGALI) item.titleBn else item.titleEn,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = if (strings.language == AppLanguage.BENGALI) item.timestampLabelBn else item.timestampLabelEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (strings.language == AppLanguage.BENGALI) item.bodyBn else item.bodyEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
