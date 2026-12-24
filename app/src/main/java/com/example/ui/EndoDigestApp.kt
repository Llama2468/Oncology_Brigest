package com.example.ui

import android.content.Intent
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.ArticleEntity
import com.example.data.local.AuditEntity
import com.example.data.local.TopicEntity
import com.example.data.model.IfFilter
import com.example.data.model.StudyFilter
import com.example.data.preferences.ReaderSettings
import com.example.ui.components.EmptyEditorialState
import com.example.ui.screens.ArticleReaderScreen
import com.example.ui.screens.DigestScreen
import com.example.ui.screens.FilterBottomSheet
import com.example.ui.screens.JournalsScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.QueryAuditBottomSheet
import com.example.ui.screens.TopicsSettingsScreen
import com.example.ui.theme.EndoDigestTheme

@Composable
fun EndoDigestApp(viewModel: DigestViewModel) {
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val topics by viewModel.topics.collectAsStateWithLifecycle()
    val allArticles by viewModel.allArticles.collectAsStateWithLifecycle()
    val digestArticles by viewModel.filteredDigestArticles.collectAsStateWithLifecycle()
    val libraryArticles by viewModel.filteredLibraryArticles.collectAsStateWithLifecycle()
    val journalShelfItems by viewModel.journalShelfItems.collectAsStateWithLifecycle()
    val journalFeedArticles by viewModel.journalFeedArticles.collectAsStateWithLifecycle()
    val journalHiddenByIfCount by viewModel.journalHiddenByIfCount.collectAsStateWithLifecycle()
    val journalHiddenPreclinicalCount by viewModel.journalHiddenPreclinicalCount.collectAsStateWithLifecycle()
    val selectedJournalGroupId by viewModel.selectedJournalGroupId.collectAsStateWithLifecycle()
    val focusedJournalAbbrev by viewModel.focusedJournalAbbrev.collectAsStateWithLifecycle()
    val journalViewMode by viewModel.journalViewMode.collectAsStateWithLifecycle()
    val journalSearchQuery by viewModel.journalSearchQuery.collectAsStateWithLifecycle()
    val selectedArticle by viewModel.selectedArticle.collectAsStateWithLifecycle()
    val domainStats by viewModel.domainStats.collectAsStateWithLifecycle()
    val unreadTotalCount by viewModel.unreadTotalCount.collectAsStateWithLifecycle()
    val audits by viewModel.audits.collectAsStateWithLifecycle()
    val selectedTopicSlug by viewModel.selectedTopicSlug.collectAsStateWithLifecycle()
    val selectedSubdomainSlug by viewModel.selectedSubdomainSlug.collectAsStateWithLifecycle()
    val studyFilter by viewModel.studyFilter.collectAsStateWithLifecycle()
    val ifFilter by viewModel.ifFilter.collectAsStateWithLifecycle()
    val selectedJournals by viewModel.selectedJournals.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val unreadOnly by viewModel.unreadOnly.collectAsStateWithLifecycle()
    val libraryFilter by viewModel.libraryFilter.collectAsStateWithLifecycle()
    val totalCount by viewModel.totalCount.collectAsStateWithLifecycle()
    val bookmarkedCount by viewModel.bookmarkedCount.collectAsStateWithLifecycle()
    val estimatedCacheKb by viewModel.estimatedCacheKb.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val syncState by viewModel.syncState.collectAsStateWithLifecycle()
    val readerSettings by viewModel.readerSettings.collectAsStateWithLifecycle()

    var showFilterSheet by remember { mutableStateOf(false) }
    var expandJournalsInSheet by remember { mutableStateOf(false) }
    var showAuditSheet by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val topicMap = remember(topics) { topics.associateBy { it.slug } }
    val readCount = remember(allArticles) { allArticles.count { it.isRead } }
    val activeAuditKey = viewModel.activeAuditKey()
    val activeAudit = remember(audits, activeAuditKey) {
        audits.firstOrNull { it.auditKey == activeAuditKey }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val exportMarkdownAction = {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Oncology Brigest — CPD Reading Log (Markdown)")
            putExtra(Intent.EXTRA_TEXT, viewModel.buildLibraryExportMarkdown())
        }
        context.startActivity(Intent.createChooser(intent, "Export CPD Markdown"))
    }

    val exportCsvAction = {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, "Oncology Brigest — CPD Reading Log (CSV)")
            putExtra(Intent.EXTRA_TEXT, viewModel.buildLibraryExportCsv())
        }
        context.startActivity(Intent.createChooser(intent, "Export CPD CSV"))
    }

    val exportRisAction = {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Oncology Brigest — Citations (.ris)")
            putExtra(Intent.EXTRA_TEXT, viewModel.buildLibraryExportRis())
        }
        context.startActivity(Intent.createChooser(intent, "Export RIS for Zotero / EndNote"))
    }

    EndoDigestTheme(themeMode = readerSettings.themeMode) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            val isExpanded = maxWidth >= 720.dp

            if (isExpanded) {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                            Spacer(modifier = Modifier.weight(0.1f))
                            AppTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = { TabIcon(tab, selected, bookmarkedCount) },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}"),
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }

                        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Box(
                            modifier = Modifier
                                .weight(if (activeTab == AppTab.TOPICS) 1f else 0.46f)
                                .fillMaxHeight(),
                        ) {
                            TabContent(
                                activeTab = activeTab,
                                topics = topics,
                                digestArticles = digestArticles,
                                libraryArticles = libraryArticles,
                                journalShelfItems = journalShelfItems,
                                journalFeedArticles = journalFeedArticles,
                                journalHiddenByIfCount = journalHiddenByIfCount,
                                journalHiddenPreclinicalCount = journalHiddenPreclinicalCount,
                                selectedJournalGroupId = selectedJournalGroupId,
                                selectedJournals = selectedJournals,
                                focusedJournalAbbrev = focusedJournalAbbrev,
                                journalViewMode = journalViewMode,
                                journalSearchQuery = journalSearchQuery,
                                domainStats = domainStats,
                                totalCount = totalCount,
                                unreadTotalCount = unreadTotalCount,
                                bookmarkedCount = bookmarkedCount,
                                readCount = readCount,
                                estimatedCacheKb = estimatedCacheKb,
                                selectedTopicSlug = selectedTopicSlug,
                                selectedSubdomainSlug = selectedSubdomainSlug,
                                studyFilter = studyFilter,
                                ifFilter = ifFilter,
                                selectedJournalsCount = selectedJournals.size,
                                searchQuery = searchQuery,
                                unreadOnly = unreadOnly,
                                libraryFilter = libraryFilter,
                                selectedArticlePmid = selectedArticle?.pmid,
                                isOnline = isOnline,
                                syncState = syncState,
                                activeAudit = activeAudit,
                                readerSettings = readerSettings,
                                viewModel = viewModel,
                                onOpenFilters = { expandJournals ->
                                    expandJournalsInSheet = expandJournals
                                    showFilterSheet = true
                                },
                                onOpenAudit = { showAuditSheet = true },
                                onExportMarkdown = exportMarkdownAction,
                                onExportCsv = exportCsvAction,
                                onExportRis = exportRisAction,
                            )
                        }

                        if (activeTab != AppTab.TOPICS) {
                            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Box(
                                modifier = Modifier
                                    .weight(0.54f)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.Center,
                            ) {
                                val article = selectedArticle
                                if (article != null) {
                                    ArticleReaderScreen(
                                        article = article,
                                        topicName = topicMap[article.topicSlug]?.name ?: "Oncology",
                                        fontScale = readerSettings.fontScale,
                                        showBackButton = false,
                                        onBack = viewModel::closeArticle,
                                        onToggleBookmark = { viewModel.toggleBookmark(article) },
                                        onToggleRead = { viewModel.toggleReadState(article) },
                                        onSaveNote = { note -> viewModel.saveNote(article.pmid, note) },
                                        onTapMeshTerm = viewModel::searchByMeshTerm,
                                        onRefreshArticle = { viewModel.refreshArticle(article.pmid) },
                                    )
                                } else {
                                    EmptyEditorialState(
                                        title = "Select an article to read",
                                        subtitle = "Choose any record to open its verbatim abstract, approximate IF, MeSH tags, and offline CPD notes.",
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                val article = selectedArticle
                if (article != null) {
                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets.safeDrawing,
                    ) { innerPadding ->
                        ArticleReaderScreen(
                            article = article,
                            topicName = topicMap[article.topicSlug]?.name ?: "Oncology",
                            fontScale = readerSettings.fontScale,
                            showBackButton = true,
                            onBack = viewModel::closeArticle,
                            onToggleBookmark = { viewModel.toggleBookmark(article) },
                            onToggleRead = { viewModel.toggleReadState(article) },
                            onSaveNote = { note -> viewModel.saveNote(article.pmid, note) },
                            onTapMeshTerm = viewModel::searchByMeshTerm,
                            onRefreshArticle = { viewModel.refreshArticle(article.pmid) },
                            modifier = Modifier.padding(innerPadding),
                        )
                    }
                } else {
                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        bottomBar = {
                            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                                AppTab.entries.forEach { tab ->
                                    val selected = activeTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(tab) },
                                        icon = { TabIcon(tab, selected, bookmarkedCount) },
                                        label = { Text(tab.label) },
                                        modifier = Modifier.testTag("nav_bar_${tab.name.lowercase()}"),
                                    )
                                }
                            }
                        },
                    ) { innerPadding ->
                        Crossfade(
                            targetState = activeTab,
                            label = "tab_crossfade",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                        ) { tab ->
                            TabContent(
                                activeTab = tab,
                                topics = topics,
                                digestArticles = digestArticles,
                                libraryArticles = libraryArticles,
                                journalShelfItems = journalShelfItems,
                                journalFeedArticles = journalFeedArticles,
                                journalHiddenByIfCount = journalHiddenByIfCount,
                                journalHiddenPreclinicalCount = journalHiddenPreclinicalCount,
                                selectedJournalGroupId = selectedJournalGroupId,
                                selectedJournals = selectedJournals,
                                focusedJournalAbbrev = focusedJournalAbbrev,
                                journalViewMode = journalViewMode,
                                journalSearchQuery = journalSearchQuery,
                                domainStats = domainStats,
                                totalCount = totalCount,
                                unreadTotalCount = unreadTotalCount,
                                bookmarkedCount = bookmarkedCount,
                                readCount = readCount,
                                estimatedCacheKb = estimatedCacheKb,
                                selectedTopicSlug = selectedTopicSlug,
                                selectedSubdomainSlug = selectedSubdomainSlug,
                                studyFilter = studyFilter,
                                ifFilter = ifFilter,
                                selectedJournalsCount = selectedJournals.size,
                                searchQuery = searchQuery,
                                unreadOnly = unreadOnly,
                                libraryFilter = libraryFilter,
                                selectedArticlePmid = null,
                                isOnline = isOnline,
                                syncState = syncState,
                                activeAudit = activeAudit,
                                readerSettings = readerSettings,
                                viewModel = viewModel,
                                onOpenFilters = { expandJournals ->
                                    expandJournalsInSheet = expandJournals
                                    showFilterSheet = true
                                },
                                onOpenAudit = { showAuditSheet = true },
                                onExportMarkdown = exportMarkdownAction,
                                onExportCsv = exportCsvAction,
                                onExportRis = exportRisAction,
                            )
                        }
                    }
                }
            }
        }

        if (showFilterSheet) {
            FilterBottomSheet(
                relDateWindow = readerSettings.relDateWindow,
                studyFilter = studyFilter,
                ifFilter = ifFilter,
                selectedJournals = selectedJournals,
                unreadOnly = unreadOnly,
                hideCorrespondence = readerSettings.hideCorrespondence,
                humanEvidenceOnly = readerSettings.humanEvidenceOnly,
                journalOncoScopeOnly = readerSettings.journalOncoScopeOnly,
                expandJournalsByDefault = expandJournalsInSheet || activeTab == AppTab.JOURNALS,
                onSelectRelDate = viewModel::selectRelDateWindow,
                onSelectStudyFilter = viewModel::selectStudyFilter,
                onSelectIfFilter = viewModel::selectIfFilter,
                onToggleJournal = viewModel::toggleJournal,
                onSetJournalGroupSelected = viewModel::setJournalGroupSelected,
                onClearJournals = viewModel::clearSelectedJournals,
                onToggleUnread = viewModel::toggleUnreadOnly,
                onToggleHideCorrespondence = viewModel::setHideCorrespondence,
                onToggleHumanEvidenceOnly = viewModel::setHumanEvidenceOnly,
                onToggleJournalOncoScope = viewModel::setJournalOncoScopeOnly,
                onResetAll = viewModel::resetFilters,
                onDismiss = {
                    showFilterSheet = false
                    expandJournalsInSheet = false
                },
            )
        }

        if (showAuditSheet) {
            QueryAuditBottomSheet(
                audits = audits,
                activeAuditKey = activeAuditKey,
                onDismiss = { showAuditSheet = false },
            )
        }
    }
}

@Composable
private fun TabIcon(tab: AppTab, selected: Boolean, bookmarkedCount: Int) {
    when (tab) {
        AppTab.DIGEST -> Icon(
            imageVector = if (selected) Icons.Filled.MenuBook else Icons.Outlined.MenuBook,
            contentDescription = tab.label,
        )
        AppTab.JOURNALS -> Icon(
            imageVector = if (selected) Icons.Filled.Newspaper else Icons.Outlined.Newspaper,
            contentDescription = tab.label,
        )
        AppTab.LIBRARY -> BadgedBox(
            badge = {
                if (bookmarkedCount > 0) {
                    Badge(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                    ) {
                        Text(if (bookmarkedCount > 99) "99+" else bookmarkedCount.toString())
                    }
                }
            },
        ) {
            Icon(
                imageVector = if (selected) Icons.Filled.Bookmarks else Icons.Outlined.Bookmarks,
                contentDescription = tab.label,
            )
        }
        AppTab.TOPICS -> Icon(
            imageVector = if (selected) Icons.Filled.Tune else Icons.Outlined.Tune,
            contentDescription = tab.label,
        )
    }
}

@Composable
private fun TabContent(
    activeTab: AppTab,
    topics: List<TopicEntity>,
    digestArticles: List<ArticleEntity>,
    libraryArticles: List<ArticleEntity>,
    journalShelfItems: List<JournalShelfItem>,
    journalFeedArticles: List<ArticleEntity>,
    journalHiddenByIfCount: Int,
    journalHiddenPreclinicalCount: Int,
    selectedJournalGroupId: String?,
    selectedJournals: Set<String>,
    focusedJournalAbbrev: String?,
    journalViewMode: JournalViewMode,
    journalSearchQuery: String,
    domainStats: Map<String, DomainStats>,
    totalCount: Int,
    unreadTotalCount: Int,
    bookmarkedCount: Int,
    readCount: Int,
    estimatedCacheKb: Int,
    selectedTopicSlug: String?,
    selectedSubdomainSlug: String?,
    studyFilter: StudyFilter,
    ifFilter: IfFilter,
    selectedJournalsCount: Int,
    searchQuery: String,
    unreadOnly: Boolean,
    libraryFilter: LibraryFilter,
    selectedArticlePmid: String?,
    isOnline: Boolean,
    syncState: SyncBannerState,
    activeAudit: AuditEntity?,
    readerSettings: ReaderSettings,
    viewModel: DigestViewModel,
    onOpenFilters: (expandJournals: Boolean) -> Unit,
    onOpenAudit: () -> Unit,
    onExportMarkdown: () -> Unit,
    onExportCsv: () -> Unit,
    onExportRis: () -> Unit,
) {
    when (activeTab) {
        AppTab.DIGEST -> DigestScreen(
            topics = topics,
            articles = digestArticles,
            domainStats = domainStats,
            totalCachedCount = totalCount,
            unreadTotalCount = unreadTotalCount,
            selectedTopicSlug = selectedTopicSlug,
            selectedSubdomainSlug = selectedSubdomainSlug,
            relDateWindow = readerSettings.relDateWindow,
            studyFilter = studyFilter,
            ifFilter = ifFilter,
            selectedJournalsCount = selectedJournalsCount,
            searchQuery = searchQuery,
            unreadOnly = unreadOnly,
            hideCorrespondence = readerSettings.hideCorrespondence,
            humanEvidenceOnly = readerSettings.humanEvidenceOnly,
            selectedArticlePmid = selectedArticlePmid,
            isOnline = isOnline,
            syncState = syncState,
            activeAudit = activeAudit,
            onSelectTopic = viewModel::selectTopic,
            onSelectSubdomain = viewModel::selectSubdomain,
            onSearchChange = viewModel::updateSearchQuery,
            onOpenFilters = { onOpenFilters(false) },
            onOpenAudit = onOpenAudit,
            onSyncActive = viewModel::syncActiveScope,
            onResetFilters = viewModel::resetFilters,
            onOpenArticle = { viewModel.openArticle(it.pmid) },
            onToggleBookmark = viewModel::toggleBookmark,
        )
        AppTab.JOURNALS -> JournalsScreen(
            topics = topics,
            shelfItems = journalShelfItems,
            feedArticles = journalFeedArticles,
            selectedGroupId = selectedJournalGroupId,
            selectedCustomJournals = selectedJournals,
            focusedJournalAbbrev = focusedJournalAbbrev,
            viewMode = journalViewMode,
            searchQuery = journalSearchQuery,
            relDateWindow = readerSettings.relDateWindow,
            studyFilter = studyFilter,
            ifFilter = ifFilter,
            unreadOnly = unreadOnly,
            hideCorrespondence = readerSettings.hideCorrespondence,
            humanEvidenceOnly = readerSettings.humanEvidenceOnly,
            journalOncoScopeOnly = readerSettings.journalOncoScopeOnly,
            hiddenByIfCount = journalHiddenByIfCount,
            hiddenPreclinicalCount = journalHiddenPreclinicalCount,
            activeAudit = activeAudit,
            selectedArticlePmid = selectedArticlePmid,
            isOnline = isOnline,
            syncState = syncState,
            onSelectGroup = viewModel::selectJournalGroup,
            onToggleCustomJournal = viewModel::toggleJournal,
            onClearCustomJournals = viewModel::clearSelectedJournals,
            onFocusJournal = viewModel::focusJournal,
            onSetViewMode = viewModel::setJournalViewMode,
            onSearchChange = viewModel::updateJournalSearchQuery,
            onOpenFilters = onOpenFilters,
            onOpenAudit = onOpenAudit,
            onResetFilters = viewModel::resetFilters,
            onSyncJournal = viewModel::syncJournal,
            onSyncGroup = viewModel::syncJournalGroup,
            onOpenArticle = { viewModel.openArticle(it.pmid) },
            onToggleBookmark = viewModel::toggleBookmark,
        )
        AppTab.LIBRARY -> LibraryScreen(
            topics = topics,
            articles = libraryArticles,
            totalCachedCount = totalCount,
            bookmarkedCount = bookmarkedCount,
            readCount = readCount,
            estimatedCacheKb = estimatedCacheKb,
            selectedFilter = libraryFilter,
            selectedArticlePmid = selectedArticlePmid,
            onSelectFilter = viewModel::selectLibraryFilter,
            onOpenArticle = { viewModel.openArticle(it.pmid) },
            onToggleBookmark = viewModel::toggleBookmark,
            onExportMarkdown = onExportMarkdown,
            onExportCsv = onExportCsv,
            onExportRis = onExportRis,
            onBrowseDigest = { viewModel.selectTab(AppTab.DIGEST) },
        )
        AppTab.TOPICS -> TopicsSettingsScreen(
            topics = topics,
            readerSettings = readerSettings,
            isSyncing = syncState.isSyncing,
            estimatedCacheKb = estimatedCacheKb,
            onSyncAll = viewModel::syncAllTopics,
            onSyncTopic = viewModel::syncSingleTopic,
            onOpenAudit = onOpenAudit,
            onAddCustomTopic = viewModel::addCustomTopic,
            onDeleteCustomTopic = viewModel::deleteCustomTopic,
            onSetThemeMode = viewModel::setThemeMode,
            onSetFontScale = viewModel::setFontScale,
            onSetAutoSync = viewModel::setAutoSyncOnLaunch,
            onSetUnreadOnlyDefault = viewModel::setUnreadOnlyDefault,
            onSetHideCorrespondence = viewModel::setHideCorrespondence,
            onSetHumanEvidenceOnly = viewModel::setHumanEvidenceOnly,
            onSetJournalOncoScope = viewModel::setJournalOncoScopeOnly,
            onPruneOldCache = viewModel::pruneOldCache,
            onClearUnbookmarked = viewModel::clearUnbookmarkedCache,
        )
    }
}
