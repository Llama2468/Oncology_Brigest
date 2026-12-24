package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ArticleEntity
import com.example.data.local.AuditEntity
import com.example.data.local.TopicEntity
import com.example.data.model.IfFilter
import com.example.data.model.RelDateWindow
import com.example.data.model.StudyFilter
import com.example.data.model.TumourStreamCatalog
import com.example.ui.DomainStats
import com.example.ui.SyncBannerState
import com.example.ui.components.ArticleListCard
import com.example.ui.components.DomainProgressRingChip
import com.example.ui.components.EmptyEditorialState
import com.example.ui.components.EvidenceMixBar
import com.example.ui.components.FeaturedLeadArticleCard
import com.example.ui.components.HeroDigestBanner
import com.example.ui.theme.LocalEditorialColors

@Composable
fun DigestScreen(
    topics: List<TopicEntity>,
    articles: List<ArticleEntity>,
    domainStats: Map<String, DomainStats>,
    totalCachedCount: Int,
    unreadTotalCount: Int,
    selectedTopicSlug: String?,
    selectedSubdomainSlug: String?,
    relDateWindow: RelDateWindow,
    studyFilter: StudyFilter,
    ifFilter: IfFilter,
    selectedJournalsCount: Int = 0,
    searchQuery: String,
    unreadOnly: Boolean,
    hideCorrespondence: Boolean,
    humanEvidenceOnly: Boolean = true,
    selectedArticlePmid: String?,
    isOnline: Boolean,
    syncState: SyncBannerState,
    activeAudit: AuditEntity?,
    onSelectTopic: (String?) -> Unit,
    onSelectSubdomain: (String?) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenFilters: () -> Unit,
    onOpenAudit: () -> Unit,
    onSyncActive: () -> Unit,
    onResetFilters: () -> Unit,
    onOpenArticle: (ArticleEntity) -> Unit,
    onToggleBookmark: (ArticleEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val editorial = LocalEditorialColors.current
    val topicMap = remember(topics) { topics.associateBy { it.slug } }
    val activeStreamSpec = remember(selectedTopicSlug) { TumourStreamCatalog.bySlug(selectedTopicSlug) }
    val activeDomainColor = editorial.domainColor(selectedTopicSlug)

    val activeFilterCount = listOf(
        studyFilter != StudyFilter.ALL,
        ifFilter != IfFilter.ANY,
        unreadOnly,
        hideCorrespondence,
    ).count { it } + selectedJournalsCount

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("digest_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "hero") {
            HeroDigestBanner(
                cachedCount = totalCachedCount,
                unreadCount = unreadTotalCount,
                isOnline = isOnline,
                isSyncing = syncState.isSyncing,
                syncLabel = syncState.syncingLabel,
                humanOnlyActive = humanEvidenceOnly,
                activeAccent = activeDomainColor,
                onSyncClick = onSyncActive,
            )
        }

        if (syncState.isSyncing) {
            item(key = "sync_progress") {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = activeDomainColor,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                )
            }
        }

        // Domain reading-progress ring strip
        item(key = "domain_rings") {
            val allReadCount = (totalCachedCount - unreadTotalCount).coerceAtLeast(0)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
            ) {
                item(key = "all_ring") {
                    DomainProgressRingChip(
                        code = "ALL",
                        label = "All Streams",
                        accent = MaterialTheme.colorScheme.primary,
                        totalCount = totalCachedCount,
                        readCount = allReadCount,
                        isSelected = selectedTopicSlug == null,
                        isCore = true,
                        onClick = { onSelectTopic(null) },
                    )
                }
                items(topics, key = { it.slug }) { topic ->
                    val spec = TumourStreamCatalog.bySlug(topic.slug)
                    val stats = domainStats[topic.slug] ?: DomainStats()
                    DomainProgressRingChip(
                        code = spec?.code ?: topic.shortName.take(3).uppercase(),
                        label = topic.shortName,
                        accent = editorial.domainColor(topic.slug),
                        totalCount = stats.total,
                        readCount = stats.read,
                        isSelected = selectedTopicSlug == topic.slug,
                        isCore = spec?.isCore ?: false,
                        onClick = { onSelectTopic(topic.slug) },
                    )
                }
            }
        }

        // Sub-stream pill selector when inside a tumour stream
        val substreams = activeStreamSpec?.substreams.orEmpty()
        if (substreams.isNotEmpty()) {
            item(key = "subdomain_pills") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item(key = "sub_broad") {
                        FilterChip(
                            selected = selectedSubdomainSlug == null,
                            onClick = { onSelectSubdomain(null) },
                            label = { Text("Broad Stream") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = activeDomainColor,
                                selectedLabelColor = MaterialTheme.colorScheme.surface,
                            ),
                            modifier = Modifier.testTag("sub_chip_broad"),
                        )
                    }
                    items(substreams, key = { it.slug }) { sub ->
                        FilterChip(
                            selected = selectedSubdomainSlug == sub.slug,
                            onClick = { onSelectSubdomain(sub.slug) },
                            label = { Text("${sub.number} ${sub.name}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = activeDomainColor.copy(alpha = 0.18f),
                                selectedLabelColor = activeDomainColor,
                            ),
                            modifier = Modifier.testTag("sub_chip_${sub.slug}"),
                        )
                    }
                }
            }
        }

        // Clean single-row search + Filter sheet + Query Audit triggers
        item(key = "controls_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("digest_search_input"),
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "Search abstracts, authors, MeSH…",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp),
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchChange("") },
                                modifier = Modifier.testTag("clear_search_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = stringResource(R.string.action_clear_search),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = activeDomainColor,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (activeFilterCount > 0) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (activeFilterCount > 0) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant,
                    ),
                ) {
                    IconButton(
                        onClick = onOpenFilters,
                        modifier = Modifier.testTag("open_filters_button"),
                    ) {
                        BadgedBox(
                            badge = {
                                if (activeFilterCount > 0) {
                                    Badge(
                                        containerColor = MaterialTheme.colorScheme.secondary,
                                        contentColor = MaterialTheme.colorScheme.onSecondary,
                                    ) {
                                        Text(activeFilterCount.toString())
                                    }
                                }
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Tune,
                                contentDescription = "Filters (${relDateWindow.label})",
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (activeAudit?.isTruncated == true) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (activeAudit?.isTruncated == true) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.outlineVariant,
                    ),
                ) {
                    IconButton(
                        onClick = onOpenAudit,
                        modifier = Modifier.testTag("open_audit_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Policy,
                            contentDescription = "PubMed Query Audit",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        // Visual evidence breakdown bar
        if (articles.isNotEmpty()) {
            item(key = "evidence_mix") {
                EvidenceMixBar(articles = articles)
            }

            item(key = "section_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val activeSub = TumourStreamCatalog.substreamBySlug(selectedSubdomainSlug)
                    val heading = when {
                        activeSub != null -> "${activeSub.number} · ${activeSub.name}"
                        activeStreamSpec != null -> activeStreamSpec.name
                        else -> "Recent Oncology Literature"
                    }
                    Text(
                        text = heading,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Past ${relDateWindow.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = activeDomainColor,
                    )
                }
            }

            val showLeadCard = selectedTopicSlug == null && searchQuery.isBlank() && activeFilterCount == 0
            if (showLeadCard) {
                val lead = articles.first()
                item(key = "lead_${lead.pmid}") {
                    FeaturedLeadArticleCard(
                        article = lead,
                        topicName = topicMap[lead.topicSlug]?.shortName ?: "Oncology",
                        isSelected = selectedArticlePmid == lead.pmid,
                        onClick = { onOpenArticle(lead) },
                        onToggleBookmark = { onToggleBookmark(lead) },
                    )
                }
                items(articles.drop(1), key = { it.pmid }) { article ->
                    ArticleListCard(
                        article = article,
                        topicName = topicMap[article.topicSlug]?.shortName ?: "Oncology",
                        isSelected = selectedArticlePmid == article.pmid,
                        onClick = { onOpenArticle(article) },
                        onToggleBookmark = { onToggleBookmark(article) },
                    )
                }
            } else {
                items(articles, key = { it.pmid }) { article ->
                    ArticleListCard(
                        article = article,
                        topicName = topicMap[article.topicSlug]?.shortName ?: "Oncology",
                        isSelected = selectedArticlePmid == article.pmid,
                        onClick = { onOpenArticle(article) },
                        onToggleBookmark = { onToggleBookmark(article) },
                    )
                }
            }
        } else {
            item(key = "empty") {
                val hasActiveFilters = searchQuery.isNotBlank() || activeFilterCount > 0
                EmptyEditorialState(
                    title = when {
                        hasActiveFilters -> "No matching articles"
                        syncState.isSyncing -> "Querying NCBI PubMed…"
                        else -> "Ready to sync this stream"
                    },
                    subtitle = when {
                        hasActiveFilters -> "Clear your search, study-type, or Impact Factor filter to inspect all cached records."
                        !isOnline -> "Reconnect to download verbatim PubMed abstracts for offline CPD reading."
                        else -> "Fetch the latest verbatim human clinical oncology abstracts directly from PubMed."
                    },
                    actionLabel = when {
                        hasActiveFilters -> "Reset Filters"
                        !syncState.isSyncing -> if (selectedTopicSlug != null) "Sync This Stream" else "Sync All 10 Streams"
                        else -> null
                    },
                    onAction = when {
                        hasActiveFilters -> onResetFilters
                        !syncState.isSyncing -> onSyncActive
                        else -> null
                    },
                )
            }
        }

        item(key = "bottom_space") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
