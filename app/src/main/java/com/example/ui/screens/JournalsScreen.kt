package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ArticleEntity
import com.example.data.local.AuditEntity
import com.example.data.local.TopicEntity
import com.example.data.model.IfFilter
import com.example.data.model.JournalCatalog
import com.example.data.model.JournalEntry
import com.example.data.model.RelDateWindow
import com.example.data.model.StudyFilter
import com.example.ui.JournalShelfItem
import com.example.ui.JournalViewMode
import com.example.ui.SyncBannerState
import com.example.ui.components.ArticleListCard
import com.example.ui.components.EmptyEditorialState
import com.example.ui.components.EvidenceMixBar
import com.example.ui.components.HeroDigestBanner
import com.example.ui.components.ImpactFactorBadge
import com.example.ui.theme.LocalEditorialColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalsScreen(
    topics: List<TopicEntity>,
    shelfItems: List<JournalShelfItem>,
    feedArticles: List<ArticleEntity>,
    selectedGroupId: String?,
    selectedCustomJournals: Set<String>,
    focusedJournalAbbrev: String?,
    viewMode: JournalViewMode,
    searchQuery: String,
    relDateWindow: RelDateWindow,
    studyFilter: StudyFilter,
    ifFilter: IfFilter,
    unreadOnly: Boolean,
    hideCorrespondence: Boolean,
    humanEvidenceOnly: Boolean = true,
    journalOncoScopeOnly: Boolean,
    hiddenByIfCount: Int,
    hiddenPreclinicalCount: Int = 0,
    activeAudit: AuditEntity?,
    selectedArticlePmid: String?,
    isOnline: Boolean,
    syncState: SyncBannerState,
    onSelectGroup: (String?) -> Unit,
    onToggleCustomJournal: (String) -> Unit,
    onClearCustomJournals: () -> Unit,
    onFocusJournal: (String?) -> Unit,
    onSetViewMode: (JournalViewMode) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenFilters: (expandJournals: Boolean) -> Unit,
    onOpenAudit: () -> Unit,
    onResetFilters: () -> Unit,
    onSyncJournal: (JournalEntry) -> Unit,
    onSyncGroup: (String?) -> Unit,
    onOpenArticle: (ArticleEntity) -> Unit,
    onToggleBookmark: (ArticleEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeFilterCount = listOf(
        studyFilter != StudyFilter.ALL,
        ifFilter != IfFilter.ANY,
        unreadOnly,
        hideCorrespondence,
        journalOncoScopeOnly,
    ).count { it } + if (focusedJournalAbbrev == null && selectedCustomJournals.isNotEmpty()) selectedCustomJournals.size else 0

    val focusedJournal = remember(focusedJournalAbbrev) {
        JournalCatalog.findJournalByAbbrev(focusedJournalAbbrev)
    }

    if (focusedJournal != null) {
        BackHandler { onFocusJournal(null) }
        FocusedJournalIssueView(
            journal = focusedJournal,
            topics = topics,
            articles = feedArticles,
            searchQuery = searchQuery,
            relDateWindow = relDateWindow,
            studyFilter = studyFilter,
            ifFilter = ifFilter,
            unreadOnly = unreadOnly,
            hideCorrespondence = hideCorrespondence,
            humanEvidenceOnly = humanEvidenceOnly,
            journalOncoScopeOnly = journalOncoScopeOnly,
            hiddenByIfCount = hiddenByIfCount,
            hiddenPreclinicalCount = hiddenPreclinicalCount,
            activeFilterCount = activeFilterCount,
            activeAudit = activeAudit,
            selectedArticlePmid = selectedArticlePmid,
            isOnline = isOnline,
            syncState = syncState,
            onBack = { onFocusJournal(null) },
            onSearchChange = onSearchChange,
            onOpenFilters = { onOpenFilters(false) },
            onOpenAudit = onOpenAudit,
            onResetFilters = onResetFilters,
            onSyncJournal = { onSyncJournal(focusedJournal) },
            onOpenArticle = onOpenArticle,
            onToggleBookmark = onToggleBookmark,
            modifier = modifier,
        )
        return
    }

    val topicMap = remember(topics) { topics.associateBy { it.slug } }
    val activeGroup = remember(selectedGroupId) { JournalCatalog.groupById(selectedGroupId) }
    val groupedShelf = remember(shelfItems) { shelfItems.groupBy { it.group } }
    val editorial = LocalEditorialColors.current
    val syncLabel = when {
        selectedCustomJournals.isNotEmpty() -> "Sync (${selectedCustomJournals.size})"
        activeGroup != null -> activeGroup.shortLabel
        else -> "High-Impact"
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("journals_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "header") {
            HeroDigestBanner(
                cachedCount = feedArticles.size,
                unreadCount = feedArticles.count { !it.isRead },
                isOnline = isOnline,
                isSyncing = syncState.isSyncing,
                syncLabel = syncState.syncingLabel,
                sectionSuffix = "Journal View",
                humanOnlyActive = humanEvidenceOnly,
                activeAccent = MaterialTheme.colorScheme.primary,
                onSyncClick = { onSyncGroup(selectedGroupId) },
            )
        }

        item(key = "view_mode_and_sync") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.weight(1f)) {
                    JournalViewMode.entries.forEachIndexed { idx, mode ->
                        SegmentedButton(
                            selected = viewMode == mode,
                            onClick = { onSetViewMode(mode) },
                            shape = SegmentedButtonDefaults.itemShape(idx, JournalViewMode.entries.size),
                            modifier = Modifier.testTag("journal_mode_${mode.name.lowercase()}"),
                        ) {
                            Text(mode.label)
                        }
                    }
                }

                Button(
                    onClick = { onSyncGroup(selectedGroupId) },
                    enabled = !syncState.isSyncing,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier.testTag("journal_sync_group_button"),
                ) {
                    if (syncState.isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Sync,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(syncLabel, maxLines = 1)
                }
            }
        }

        if (syncState.isSyncing) {
            item(key = "sync_bar") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    if (syncState.syncingLabel.isNotBlank()) {
                        Text(
                            text = syncState.syncingLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Bri-gest style removable journal chip row when custom journals are selected (plus Choose button)
        if (selectedCustomJournals.isNotEmpty()) {
            item(key = "selected_jchips") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items(selectedCustomJournals.sorted(), key = { "jc_$it" }) { ta ->
                        val label = JournalCatalog.findJournalByAbbrev(ta)?.displayName ?: ta
                        InputChip(
                            selected = true,
                            onClick = { onToggleCustomJournal(ta) },
                            label = { Text(label) },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Remove $label",
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            modifier = Modifier.testTag("active_jchip_${ta.lowercase().replace(Regex("[^a-z0-9]+"), "_")}"),
                        )
                    }
                    item(key = "edit_jchips") {
                        FilterChip(
                            selected = false,
                            onClick = { onOpenFilters(true) },
                            label = { Text("Edit") },
                            leadingIcon = {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            modifier = Modifier.testTag("edit_selected_journals"),
                        )
                    }
                    item(key = "clear_jchips") {
                        TextButton(
                            onClick = onClearCustomJournals,
                            modifier = Modifier.testTag("clear_selected_jchips"),
                        ) {
                            Text("Clear")
                        }
                    }
                }
            }
        } else {
            item(key = "group_chips") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item(key = "grp_all") {
                        FilterChip(
                            selected = selectedGroupId == null,
                            onClick = { onSelectGroup(null) },
                            label = { Text("All (${JournalCatalog.allJournals.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier.testTag("journal_group_all"),
                        )
                    }
                    items(JournalCatalog.groups, key = { it.id }) { group ->
                        val accent = editorial.domainColor(group.defaultDomainSlug)
                        FilterChip(
                            selected = selectedGroupId == group.id,
                            onClick = { onSelectGroup(group.id) },
                            label = { Text("${group.shortLabel} (${group.journals.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent.copy(alpha = 0.18f),
                                selectedLabelColor = accent,
                            ),
                            modifier = Modifier.testTag("journal_group_${group.id}"),
                        )
                    }
                    item(key = "choose_custom_journals") {
                        FilterChip(
                            selected = false,
                            onClick = { onOpenFilters(true) },
                            label = { Text("Pick…") },
                            leadingIcon = {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            modifier = Modifier.testTag("pick_custom_journals"),
                        )
                    }
                }
            }
        }

        // Exact same Search + Filter Sheet + Query Audit controls as Digest view
        item(key = "controls_row") {
            JournalControlsRow(
                searchQuery = searchQuery,
                placeholder = if (viewMode == JournalViewMode.SHELF) "Filter journals or headlines…" else "Search abstracts, authors, MeSH…",
                accentColor = MaterialTheme.colorScheme.primary,
                activeFilterCount = activeFilterCount,
                relDateWindow = relDateWindow,
                activeAudit = activeAudit,
                onSearchChange = onSearchChange,
                onOpenFilters = { onOpenFilters(false) },
                onOpenAudit = onOpenAudit,
            )
        }

        val hasNotice = (viewMode == JournalViewMode.FEED && (hiddenByIfCount > 0 || hiddenPreclinicalCount > 0)) ||
            studyFilter != StudyFilter.ALL || ifFilter != IfFilter.ANY || unreadOnly || hideCorrespondence || journalOncoScopeOnly || humanEvidenceOnly
        if (hasNotice) {
            item(key = "filter_notice") {
                ActiveFilterNoticeBanner(
                    relDateWindow = relDateWindow,
                    studyFilter = studyFilter,
                    ifFilter = ifFilter,
                    unreadOnly = unreadOnly,
                    hideCorrespondence = hideCorrespondence,
                    humanEvidenceOnly = humanEvidenceOnly,
                    journalOncoScopeOnly = journalOncoScopeOnly,
                    hiddenByIfCount = if (viewMode == JournalViewMode.FEED) hiddenByIfCount else 0,
                    hiddenPreclinicalCount = if (viewMode == JournalViewMode.FEED) hiddenPreclinicalCount else 0,
                    onReset = onResetFilters,
                )
            }
        }

        if (viewMode == JournalViewMode.SHELF) {
            if (groupedShelf.isEmpty()) {
                item(key = "empty_shelf") {
                    EmptyEditorialState(
                        title = "No matching journals",
                        subtitle = "Clear your search to browse all ${JournalCatalog.allJournals.size} curated oncology and haematology journals.",
                        actionLabel = "Clear Search",
                        onAction = { onSearchChange("") },
                    )
                }
            } else {
                groupedShelf.forEach { (group, entries) ->
                    val groupAccent = editorial.domainColor(group.defaultDomainSlug)
                    item(key = "grp_hdr_${group.id}") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = group.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = groupAccent,
                            )
                            Text(
                                text = if (journalOncoScopeOnly && group.needsOncoScope) "Onco-only [MH]" else "Full issues",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    items(entries, key = { "${group.id}:${it.entry.titleAbbrev}" }) { item ->
                        JournalRackCard(
                            item = item,
                            accent = groupAccent,
                            isSyncing = syncState.isSyncing,
                            onOpen = { onFocusJournal(item.entry.titleAbbrev) },
                            onSync = { onSyncJournal(item.entry) },
                        )
                    }
                }
            }
        } else {
            if (feedArticles.isNotEmpty()) {
                item(key = "feed_mix") {
                    EvidenceMixBar(articles = feedArticles)
                }
                item(key = "feed_meta") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val scopeTitle = when {
                            selectedCustomJournals.isNotEmpty() -> "${selectedCustomJournals.size} selected journal(s)"
                            activeGroup != null -> activeGroup.label
                            else -> "Curated Journals"
                        }
                        Text(
                            text = scopeTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        val countLabel = if (activeAudit != null && activeAudit.totalMatchedCount > 0) {
                            "${activeAudit.fetchedCount}/${activeAudit.totalMatchedCount} • ${relDateWindow.label}"
                        } else {
                            "${feedArticles.size} shown • ${relDateWindow.label}"
                        }
                        Text(
                            text = countLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (activeAudit?.isTruncated == true) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                items(feedArticles, key = { it.pmid }) { article ->
                    ArticleListCard(
                        article = article,
                        topicName = topicMap[article.topicSlug]?.shortName ?: "Oncology",
                        isSelected = selectedArticlePmid == article.pmid,
                        onClick = { onOpenArticle(article) },
                        onToggleBookmark = { onToggleBookmark(article) },
                    )
                }
            } else {
                item(key = "empty_feed") {
                    val hasFilters = searchQuery.isNotBlank() || activeFilterCount > 0
                    EmptyEditorialState(
                        title = if (hasFilters) "No matching papers" else "No cached papers yet",
                        subtitle = when {
                            hasFilters -> "Reset your filters or sync this journal scope to pull matching PubMed records."
                            isOnline -> "Tap below to query PubMed directly for ${activeGroup?.label ?: "General High-Impact"} (past ${relDateWindow.label})."
                            else -> "Reconnect to pull recent issues from these journals for offline reading."
                        },
                        actionLabel = if (hasFilters) "Reset Filters" else "Sync $syncLabel",
                        onAction = {
                            if (hasFilters) {
                                onSearchChange("")
                                onResetFilters()
                            } else {
                                onSyncGroup(selectedGroupId)
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun JournalControlsRow(
    searchQuery: String,
    placeholder: String,
    accentColor: Color,
    activeFilterCount: Int,
    relDateWindow: RelDateWindow,
    activeAudit: AuditEntity?,
    onSearchChange: (String) -> Unit,
    onOpenFilters: () -> Unit,
    onOpenAudit: () -> Unit,
) {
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
                .testTag("journals_search_input"),
            singleLine = true,
            placeholder = { Text(text = placeholder, style = MaterialTheme.typography.bodySmall) },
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
                        modifier = Modifier.testTag("journals_clear_search"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Clear search",
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = accentColor,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
        )

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (activeFilterCount > 0) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                1.dp,
                if (activeFilterCount > 0) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant,
            ),
        ) {
            IconButton(
                onClick = onOpenFilters,
                modifier = Modifier.testTag("journals_open_filters_button"),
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
            border = BorderStroke(
                1.dp,
                if (activeAudit?.isTruncated == true) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.outlineVariant,
            ),
        ) {
            IconButton(
                onClick = onOpenAudit,
                modifier = Modifier.testTag("journals_open_audit_button"),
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

@Composable
private fun ActiveFilterNoticeBanner(
    relDateWindow: RelDateWindow,
    studyFilter: StudyFilter,
    ifFilter: IfFilter,
    unreadOnly: Boolean,
    hideCorrespondence: Boolean,
    humanEvidenceOnly: Boolean,
    journalOncoScopeOnly: Boolean,
    hiddenByIfCount: Int,
    hiddenPreclinicalCount: Int,
    onReset: () -> Unit,
) {
    val chips = buildList {
        add("Past ${relDateWindow.label}")
        if (humanEvidenceOnly) add("Human-only")
        if (studyFilter != StudyFilter.ALL) add(studyFilter.label)
        if (ifFilter != IfFilter.ANY) add(ifFilter.label)
        if (unreadOnly) add("Unread")
        if (hideCorrespondence) add("No corresp.")
        if (journalOncoScopeOnly) add("Onco-only")
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = chips.joinToString("  •  "),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                val notes = buildList {
                    if (hiddenPreclinicalCount > 0) add("$hiddenPreclinicalCount preclinical hidden")
                    if (hiddenByIfCount > 0) add("$hiddenByIfCount below ${ifFilter.label}")
                }
                if (notes.isNotEmpty()) {
                    Text(
                        text = notes.joinToString(" · ") + ". Unlisted & ahead-of-print stay visible.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            TextButton(
                onClick = onReset,
                modifier = Modifier.testTag("journals_reset_filters_inline"),
            ) {
                Text("Reset")
            }
        }
    }
}

@Composable
private fun JournalRackCard(
    item: JournalShelfItem,
    accent: Color,
    isSyncing: Boolean,
    onOpen: () -> Unit,
    onSync: () -> Unit,
) {
    val monogram = remember(item.entry.displayName) {
        val parts = item.entry.displayName.split(" ").filter { it.isNotBlank() }
        when {
            parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
            else -> item.entry.displayName.take(2).uppercase()
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("journal_card_${item.entry.titleAbbrev.lowercase().replace(Regex("[^a-z0-9]+"), "_")}")
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = if (item.cachedCount > 0) 0.16f else 0.08f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = monogram,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                )
                if (item.unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = item.entry.displayName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    ImpactFactorBadge(impactFactor = item.entry.approxIf)
                }

                Text(
                    text = if (item.cachedCount > 0) {
                        "${item.entry.titleAbbrev}  •  ${item.cachedCount} cached" +
                            if (item.unreadCount > 0) " (${item.unreadCount} unread)" else ""
                    } else {
                        "${item.entry.titleAbbrev}  •  Tap sync to fetch"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (item.unreadCount > 0) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                if (!item.latestHeadline.isNullOrBlank()) {
                    Text(
                        text = item.latestHeadline,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            IconButton(
                onClick = onSync,
                enabled = !isSyncing,
                modifier = Modifier.testTag(
                    "sync_journal_${item.entry.titleAbbrev.lowercase().replace(Regex("[^a-z0-9]+"), "_")}",
                ),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Sync,
                    contentDescription = "Sync ${item.entry.displayName}",
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun FocusedJournalIssueView(
    journal: JournalEntry,
    topics: List<TopicEntity>,
    articles: List<ArticleEntity>,
    searchQuery: String,
    relDateWindow: RelDateWindow,
    studyFilter: StudyFilter,
    ifFilter: IfFilter,
    unreadOnly: Boolean,
    hideCorrespondence: Boolean,
    humanEvidenceOnly: Boolean,
    journalOncoScopeOnly: Boolean,
    hiddenByIfCount: Int,
    hiddenPreclinicalCount: Int,
    activeFilterCount: Int,
    activeAudit: AuditEntity?,
    selectedArticlePmid: String?,
    isOnline: Boolean,
    syncState: SyncBannerState,
    onBack: () -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenFilters: () -> Unit,
    onOpenAudit: () -> Unit,
    onResetFilters: () -> Unit,
    onSyncJournal: () -> Unit,
    onOpenArticle: (ArticleEntity) -> Unit,
    onToggleBookmark: (ArticleEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val group = remember(journal.titleAbbrev) { JournalCatalog.findGroupForJournal(journal.titleAbbrev) }
    val topicMap = remember(topics) { topics.associateBy { it.slug } }
    val editorial = LocalEditorialColors.current
    val accent = editorial.domainColor(group?.defaultDomainSlug)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("focused_journal_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "issue_header") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("journal_issue_back"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Back to Journal Rack",
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = (group?.label ?: "JOURNAL ISSUE").uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                            )
                            Text(
                                text = journal.displayName,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        ImpactFactorBadge(impactFactor = journal.approxIf)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "PubMed tag: \"${journal.titleAbbrev}\"[ta]",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            val countText = if (activeAudit != null && activeAudit.totalMatchedCount > 0) {
                                "${activeAudit.fetchedCount}/${activeAudit.totalMatchedCount} from PubMed • Past ${relDateWindow.label}"
                            } else {
                                "${articles.size} cached • Past ${relDateWindow.label}"
                            }
                            Text(
                                text = countText + if (journalOncoScopeOnly && group?.needsOncoScope == true) " • Onco-only" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (activeAudit?.isTruncated == true) MaterialTheme.colorScheme.secondary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onSyncJournal,
                            enabled = !syncState.isSyncing,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = MaterialTheme.colorScheme.surface,
                            ),
                            modifier = Modifier.testTag("focused_journal_sync"),
                        ) {
                            if (syncState.isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.surface,
                                )
                            } else {
                                Icon(Icons.Outlined.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sync")
                        }
                    }

                    if (syncState.isSyncing) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp),
                            color = accent,
                        )
                    }
                }
            }
        }

        // Exact same Search + Filter + Audit bar inside focused journal issue
        item(key = "issue_controls") {
            JournalControlsRow(
                searchQuery = searchQuery,
                placeholder = "Search ${journal.displayName}…",
                accentColor = accent,
                activeFilterCount = activeFilterCount,
                relDateWindow = relDateWindow,
                activeAudit = activeAudit,
                onSearchChange = onSearchChange,
                onOpenFilters = onOpenFilters,
                onOpenAudit = onOpenAudit,
            )
        }

        val hasNotice = hiddenByIfCount > 0 || hiddenPreclinicalCount > 0 ||
            studyFilter != StudyFilter.ALL || ifFilter != IfFilter.ANY || unreadOnly || hideCorrespondence || journalOncoScopeOnly || humanEvidenceOnly
        if (hasNotice) {
            item(key = "issue_filter_notice") {
                ActiveFilterNoticeBanner(
                    relDateWindow = relDateWindow,
                    studyFilter = studyFilter,
                    ifFilter = ifFilter,
                    unreadOnly = unreadOnly,
                    hideCorrespondence = hideCorrespondence,
                    humanEvidenceOnly = humanEvidenceOnly,
                    journalOncoScopeOnly = journalOncoScopeOnly,
                    hiddenByIfCount = hiddenByIfCount,
                    hiddenPreclinicalCount = hiddenPreclinicalCount,
                    onReset = onResetFilters,
                )
            }
        }

        if (articles.isNotEmpty()) {
            item(key = "issue_mix") {
                EvidenceMixBar(articles = articles)
            }
            items(articles, key = { it.pmid }) { article ->
                ArticleListCard(
                    article = article,
                    topicName = topicMap[article.topicSlug]?.shortName ?: "Oncology",
                    isSelected = selectedArticlePmid == article.pmid,
                    onClick = { onOpenArticle(article) },
                    onToggleBookmark = { onToggleBookmark(article) },
                )
            }
        } else {
            item(key = "issue_empty") {
                val hasFilters = searchQuery.isNotBlank() || activeFilterCount > 0
                EmptyEditorialState(
                    title = if (hasFilters) "No matching articles" else "No cached ${journal.displayName} articles",
                    subtitle = when {
                        hasFilters -> "Reset your filters or re-sync to fetch matching PubMed records from ${journal.displayName}."
                        isOnline -> "Fetch all PubMed papers from ${journal.displayName} (past ${relDateWindow.label}) directly into your offline library."
                        else -> "Reconnect to fetch the latest ${journal.displayName} issue from PubMed."
                    },
                    actionLabel = when {
                        hasFilters -> "Reset Filters"
                        !syncState.isSyncing -> "Fetch from PubMed"
                        else -> null
                    },
                    onAction = when {
                        hasFilters -> {
                            {
                                onSearchChange("")
                                onResetFilters()
                            }
                        }
                        !syncState.isSyncing -> onSyncJournal
                        else -> null
                    },
                )
            }
        }
    }
}
