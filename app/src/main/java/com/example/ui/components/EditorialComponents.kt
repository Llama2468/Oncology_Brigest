package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ArticleEntity
import com.example.data.model.EvidenceTier
import com.example.ui.theme.LocalEditorialColors
import java.util.concurrent.TimeUnit

@Composable
fun EvidenceBadge(
    tier: EvidenceTier,
    modifier: Modifier = Modifier,
) {
    val editorial = LocalEditorialColors.current
    val (bg, ink) = when (tier) {
        EvidenceTier.GUIDELINE -> editorial.guidelineBg to editorial.guidelineInk
        EvidenceTier.META_ANALYSIS -> editorial.metaAnalysisBg to editorial.metaAnalysisInk
        EvidenceTier.SYSTEMATIC_REVIEW -> editorial.sysReviewBg to editorial.sysReviewInk
        EvidenceTier.PHASE_III, EvidenceTier.RCT -> editorial.rctBg to editorial.rctInk
        EvidenceTier.PHASE_II, EvidenceTier.PHASE_I -> editorial.phase12Bg to editorial.phase12Ink
        EvidenceTier.REVIEW -> editorial.reviewBg to editorial.reviewInk
        EvidenceTier.STUDY -> MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurfaceVariant
        EvidenceTier.CORRESPONDENCE -> MaterialTheme.colorScheme.surfaceContainer to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(6.dp),
    ) {
        Text(
            text = tier.shortLabel,
            style = MaterialTheme.typography.labelSmall,
            color = ink,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
        )
    }
}

@Composable
fun OpenAccessBadge(modifier: Modifier = Modifier) {
    val editorial = LocalEditorialColors.current
    Surface(
        modifier = modifier,
        color = editorial.openAccessBg,
        shape = RoundedCornerShape(6.dp),
    ) {
        Text(
            text = "OPEN PMC",
            style = MaterialTheme.typography.labelSmall,
            color = editorial.openAccessInk,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
        )
    }
}

@Composable
fun HeroDigestBanner(
    cachedCount: Int,
    unreadCount: Int,
    isOnline: Boolean,
    isSyncing: Boolean,
    syncLabel: String,
    sectionSuffix: String? = null,
    humanOnlyActive: Boolean = true,
    activeAccent: Color,
    onSyncClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val subLine = buildString {
        append("V1.0 · ONCOLOGY & HAEMATOLOGY · PUBMED")
        if (!sectionSuffix.isNullOrBlank()) {
            append(" · ")
            append(sectionSuffix)
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Text(
                            text = "Oncology Brigest",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Text(
                            text = "v1.0",
                            style = MaterialTheme.typography.labelMedium,
                            color = activeAccent,
                            modifier = Modifier.padding(bottom = 2.dp),
                        )
                    }
                    Text(
                        text = subLine,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (isSyncing && syncLabel.isNotBlank()) {
                        Text(
                            text = syncLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = activeAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = if (isOnline) Icons.Outlined.CloudDone else Icons.Outlined.CloudOff,
                                contentDescription = null,
                                tint = if (isOnline) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = when {
                                    !isOnline -> "Offline · $cachedCount cached"
                                    cachedCount > 0 -> "$cachedCount cached · $unreadCount unread"
                                    else -> "Ready to sync"
                                } + if (humanOnlyActive) " · Human-only" else " · All evidence",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onSyncClick,
                    enabled = !isSyncing,
                    modifier = Modifier
                        .testTag("hero_sync_button")
                        .clip(CircleShape)
                        .background(activeAccent.copy(alpha = 0.12f)),
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = activeAccent,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Sync,
                            contentDescription = stringResource(R.string.action_sync),
                            tint = activeAccent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(activeAccent.copy(alpha = 0.85f)),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FeaturedLeadArticleCard(
    article: ArticleEntity,
    topicName: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val editorial = LocalEditorialColors.current
    val domainColor = editorial.domainColor(article.topicSlug)
    val borderColor = if (isSelected) domainColor else MaterialTheme.colorScheme.outlineVariant

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("featured_article_${article.pmid}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
        tonalElevation = 1.dp,
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(domainColor),
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 15.dp, top = 16.dp, end = 12.dp, bottom = 16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (!article.isRead) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(domainColor),
                            )
                        }
                        Text(
                            text = "LEAD BRIEF  •  ${topicName.uppercase()}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = domainColor,
                        )
                    }

                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("bookmark_button_${article.pmid}"),
                    ) {
                        Icon(
                            imageVector = if (article.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = stringResource(R.string.action_bookmark),
                            tint = if (article.isBookmarked) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = article.title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    EvidenceBadge(tier = article.tier)
                    article.impactFactor?.let { ImpactFactorBadge(it) }
                    if (article.isOpenAccess) OpenAccessBadge()
                }

                if (article.abstractPlain.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = article.abstractPlain,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = buildString {
                            append(article.journalIso.ifBlank { article.journalTitle })
                            if (article.pubDateDisplay.isNotBlank()) append("  •  ${article.pubDateDisplay}")
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = domainColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "PMID ${article.pmid}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArticleListCard(
    article: ArticleEntity,
    topicName: String,
    isSelected: Boolean,
    showNotePreview: Boolean = false,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val editorial = LocalEditorialColors.current
    val domainColor = editorial.domainColor(article.topicSlug)
    val isCorresp = article.isCorrespondence

    val cardColor = when {
        isSelected -> domainColor.copy(alpha = if (editorial.isDark) 0.16f else 0.08f)
        isCorresp -> MaterialTheme.colorScheme.surfaceContainerLow
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = if (isSelected) domainColor else MaterialTheme.colorScheme.outlineVariant

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("article_card_${article.pmid}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = cardColor,
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(if (isCorresp) 2.5.dp else 4.dp)
                    .fillMaxHeight()
                    .background(if (isCorresp) MaterialTheme.colorScheme.outline else domainColor.copy(alpha = if (article.isRead) 0.45f else 1f)),
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(
                        start = 13.dp,
                        top = if (isCorresp) 10.dp else 13.dp,
                        end = 6.dp,
                        bottom = if (isCorresp) 10.dp else 13.dp,
                    ),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (!article.isRead && !isCorresp) {
                                Box(
                                    modifier = Modifier
                                        .size(6.5.dp)
                                        .clip(CircleShape)
                                        .background(domainColor),
                                )
                            }
                            Text(
                                text = topicName.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isCorresp) MaterialTheme.colorScheme.onSurfaceVariant else domainColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (article.pubDateDisplay.isNotBlank()) {
                                Text(
                                    text = "• ${article.pubDateDisplay}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(5.dp))

                        Text(
                            text = article.title,
                            style = if (isCorresp) {
                                MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                            } else {
                                MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = if (article.isRead) FontWeight.Medium else FontWeight.SemiBold,
                                )
                            },
                            color = when {
                                isCorresp -> MaterialTheme.colorScheme.onSurfaceVariant
                                article.isRead -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.86f)
                                else -> MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = if (isCorresp) 2 else 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("bookmark_button_${article.pmid}"),
                    ) {
                        Icon(
                            imageVector = if (article.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = stringResource(R.string.action_bookmark),
                            tint = if (article.isBookmarked) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }

                if (!isCorresp && article.abstractPlain.isNotBlank()) {
                    Text(
                        text = article.abstractPlain,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 5.dp, end = 12.dp),
                    )
                } else if (!isCorresp) {
                    Text(
                        text = "No PubMed abstract (often Comment / Editorial / short piece)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 5.dp, end = 12.dp),
                    )
                }

                if (showNotePreview && article.userNote.isNotBlank()) {
                    Surface(
                        color = domainColor.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, end = 12.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Description,
                                contentDescription = null,
                                tint = domainColor,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = article.userNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(9.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        EvidenceBadge(tier = article.tier)
                        article.impactFactor?.let { ImpactFactorBadge(it) }
                        if (article.isOpenAccess) OpenAccessBadge()
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = article.journalIso.ifBlank { article.journalTitle },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isCorresp) MaterialTheme.colorScheme.onSurfaceVariant else domainColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyEditorialState(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_onco_empty)
    } else {
        null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AsyncImage(
            model = R.drawable.img_onco_empty,
            contentDescription = stringResource(R.string.desc_empty_library),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .width(210.dp)
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(16.dp)),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier.testTag("empty_state_action_button"),
            ) {
                Text(actionLabel)
            }
        }
    }
}

fun formatRelativeTime(timestampMillis: Long): String {
    if (timestampMillis <= 0L) return "Not synced yet"
    val diff = (System.currentTimeMillis() - timestampMillis).coerceAtLeast(0L)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(diff)
    val hours = TimeUnit.MILLISECONDS.toHours(diff)
    val days = TimeUnit.MILLISECONDS.toDays(diff)
    return when {
        minutes < 1 -> "Just now"
        minutes < 60 -> "${minutes}m ago"
        hours < 24 -> "${hours}h ago"
        days < 7 -> "${days}d ago"
        else -> "${days / 7}w ago"
    }
}
