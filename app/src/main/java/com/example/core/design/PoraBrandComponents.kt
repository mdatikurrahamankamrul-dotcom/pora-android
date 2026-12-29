package com.example.core.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AppLanguage
import com.example.domain.model.BookLanguage
import com.example.domain.model.DownloadState
import com.example.domain.model.DownloadStatus
import com.example.domain.model.EducationCategory
import com.example.domain.model.Textbook
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.PoraDisplayFont
import com.example.ui.theme.SoftGold

@Composable
fun PoraLogoBadge(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
) {
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(10.dp),
        color = EmeraldPrimary,
        border = BorderStroke(1.2.dp, SoftGold.copy(alpha = 0.85f)),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "P",
                fontFamily = PoraDisplayFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (size.value * 0.52f).sp,
                color = Color.White,
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 4.dp)
                    .width(size * 0.5f)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(SoftGold),
            )
        }
    }
}

@Composable
fun TextbookCoverArt(
    book: Textbook,
    appLanguage: AppLanguage,
    modifier: Modifier = Modifier,
) {
    val primary = Color(book.coverPrimaryHex)
    val secondary = Color(book.coverSecondaryHex)
    val gradient = Brush.linearGradient(listOf(primary, secondary))

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .padding(8.dp),
        ) {
            // Spine highlight
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(3.dp)
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.30f)),
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 5.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = SoftGold.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(4.dp),
                    ) {
                        Text(
                            text = if (appLanguage == AppLanguage.BENGALI) toBengaliDigits(book.academicYear) else "${book.academicYear}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF281D00),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                        )
                    }
                    Icon(
                        imageVector = if (book.category == EducationCategory.MADRASA) {
                            Icons.Filled.School
                        } else {
                            Icons.AutoMirrored.Filled.MenuBook
                        },
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(14.dp),
                    )
                }

                Column {
                    if (book.titleAr != null) {
                        Text(
                            text = book.titleAr,
                            fontFamily = ArabicFontFamily,
                            fontSize = 11.sp,
                            color = SoftGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = book.displayTitle(appLanguage),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (appLanguage == AppLanguage.BENGALI) {
                            "${toBengaliDigits(book.classLevel)}ম শ্রেণি"
                        } else {
                            "Class ${book.classLevel}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun LanguagePillSwitch(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppLanguage.entries.forEach { lang ->
                val selected = lang == currentLanguage
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) SoftGold else Color.Transparent)
                        .clickable { onSelectLanguage(lang) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .then(
                            Modifier.testTag(
                                if (lang == AppLanguage.BENGALI) "lang_bn_pill" else "lang_en_pill",
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (lang == AppLanguage.BENGALI) "বাংলা" else "EN",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) Color(0xFF1A1400) else Color.White,
                    )
                }
            }
        }
    }
}

@Composable
fun DownloadStatusBadge(
    downloadState: DownloadState?,
    strings: PoraStrings,
) {
    when (downloadState?.status) {
        DownloadStatus.DOWNLOADED -> {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.DownloadDone,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = if (strings.language == AppLanguage.BENGALI) "অফলাইন" else "Offline",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        DownloadStatus.DOWNLOADING, DownloadStatus.QUEUED -> {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudDownload,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = "${downloadState.progressPercent}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        else -> Unit
    }
}

@Composable
fun BookLanguageChip(
    bookLanguage: BookLanguage,
    strings: PoraStrings,
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
    ) {
        Text(
            text = strings.bookLanguageLabel(bookLanguage),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}
