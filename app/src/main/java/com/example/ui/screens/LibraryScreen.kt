package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.ArticleEntity
import com.example.data.local.TopicEntity
import com.example.ui.LibraryFilter
import com.example.ui.components.ArticleListCard
import com.example.ui.components.EmptyEditorialState

@Composable
fun LibraryScreen(
    topics: List<TopicEntity>,
    articles: List<ArticleEntity>,
    totalCachedCount: Int,
    bookmarkedCount: Int,
    readCount: Int,
    estimatedCacheKb: Int,
    selectedFilter: LibraryFilter,
    selectedArticlePmid: String?,
    onSelectFilter: (LibraryFilter) -> Unit,
    onOpenArticle: (ArticleEntity) -> Unit,
    onToggleBookmark: (ArticleEntity) -> Unit,
    onExportMarkdown: () -> Unit,
    onExportCsv: () -> Unit,
    onExportRis: () -> Unit,
    onBrowseDigest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val topicMap = remember(topics) { topics.associateBy { it.slug } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("library_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Offline CPD Library",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Durable SQLite reading log for oncology CPD documentation.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "storage_card") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CloudDone,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "On-Device SQLite Cache",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Text(
                            text = if (estimatedCacheKb >= 1024) {
                                String.format("%.1f MB", estimatedCacheKb / 1024f)
                            } else {
                                "$estimatedCacheKb KB"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MetricTile(label = "SAVED", value = bookmarkedCount.toString(), modifier = Modifier.weight(1f))
                        MetricTile(label = "READ LOG", value = readCount.toString(), modifier = Modifier.weight(1f))
                        MetricTile(label = "CACHED", value = totalCachedCount.toString(), modifier = Modifier.weight(1f))
                    }

                    if (totalCachedCount > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            OutlinedButton(
                                onClick = onExportMarkdown,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_markdown_button"),
                            ) {
                                Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("Notes", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = onExportCsv,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_csv_button"),
                            ) {
                                Icon(Icons.Outlined.TableChart, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("CSV", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = onExportRis,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_ris_button"),
                            ) {
                                Icon(Icons.Outlined.LibraryBooks, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("RIS", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        item(key = "filter_row") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LibraryFilter.entries) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { onSelectFilter(filter) },
                        label = { Text(filter.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier.testTag("library_filter_${filter.name.lowercase()}"),
                    )
                }
            }
        }

        if (articles.isNotEmpty()) {
            items(articles, key = { it.pmid }) { article ->
                ArticleListCard(
                    article = article,
                    topicName = topicMap[article.topicSlug]?.shortName ?: "Oncology",
                    isSelected = selectedArticlePmid == article.pmid,
                    showNotePreview = true,
                    onClick = { onOpenArticle(article) },
                    onToggleBookmark = { onToggleBookmark(article) },
                )
            }
        } else {
            item(key = "empty") {
                val (title, subtitle) = when (selectedFilter) {
                    LibraryFilter.BOOKMARKED -> "No bookmarks yet" to
                        "Pin any paper from the Digest to keep it preserved offline even when pruning old cache."
                    LibraryFilter.READ_LOG -> "No CPD entries yet" to
                        "Papers you open are logged with a read date here so you can export them as Notes, CSV, or RIS."
                    LibraryFilter.ANNOTATED -> "No clinical notes yet" to
                        "Open any article to record appraisal notes, dosing takeaways, or journal club points."
                    LibraryFilter.ALL_CACHED -> "Offline cache is empty" to
                        "Sync PubMed from the Digest tab to populate your local SQLite library."
                }
                EmptyEditorialState(
                    title = title,
                    subtitle = subtitle,
                    actionLabel = "Browse Digest",
                    onAction = onBrowseDigest,
                )
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
