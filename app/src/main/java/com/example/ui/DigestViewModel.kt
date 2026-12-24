package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.ArticleEntity
import com.example.data.local.AuditEntity
import com.example.data.local.TopicEntity
import com.example.data.model.EvidenceTier
import com.example.data.model.IfFilter
import com.example.data.model.JournalCatalog
import com.example.data.model.JournalEntry
import com.example.data.model.JournalGroup
import com.example.data.model.RelDateWindow
import com.example.data.model.StudyFilter
import com.example.data.model.TumourStreamCatalog
import com.example.data.preferences.ReaderPreferences
import com.example.data.preferences.ReaderSettings
import com.example.data.remote.PubMedApiService
import com.example.data.repository.DigestRepository
import com.example.data.repository.SyncOutcome
import com.example.ui.theme.AppThemeMode
import com.example.util.NetworkMonitor
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    DIGEST("Digest"),
    JOURNALS("Journals"),
    LIBRARY("Library"),
    TOPICS("Streams"),
}

enum class JournalViewMode(val label: String) {
    SHELF("Shelf"),
    FEED("Feed"),
}

data class JournalShelfItem(
    val entry: JournalEntry,
    val group: JournalGroup,
    val cachedCount: Int,
    val unreadCount: Int,
    val latestHeadline: String?,
    val latestPubDate: String?,
)

enum class LibraryFilter(val label: String) {
    BOOKMARKED("Bookmarked"),
    READ_LOG("CPD Read Log"),
    ANNOTATED("With Notes"),
    ALL_CACHED("All Cached"),
}

data class DomainStats(
    val total: Int = 0,
    val read: Int = 0,
)

data class SyncBannerState(
    val isSyncing: Boolean = false,
    val syncingLabel: String = "",
    val lastError: String? = null,
)

class DigestViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    private val repository = DigestRepository(database.digestDao(), PubMedApiService.create())
    private val preferences = ReaderPreferences(application)
    private val networkMonitor = NetworkMonitor(application)

    private val _activeTab = MutableStateFlow(AppTab.DIGEST)
    val activeTab: StateFlow<AppTab> = _activeTab

    private val _selectedTopicSlug = MutableStateFlow<String?>(null)
    val selectedTopicSlug: StateFlow<String?> = _selectedTopicSlug

    private val _selectedSubdomainSlug = MutableStateFlow<String?>(null)
    val selectedSubdomainSlug: StateFlow<String?> = _selectedSubdomainSlug

    private val _studyFilter = MutableStateFlow(StudyFilter.ALL)
    val studyFilter: StateFlow<StudyFilter> = _studyFilter

    private val _ifFilter = MutableStateFlow(IfFilter.ANY)
    val ifFilter: StateFlow<IfFilter> = _ifFilter

    private val _selectedJournals = MutableStateFlow<Set<String>>(emptySet())
    val selectedJournals: StateFlow<Set<String>> = _selectedJournals

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _unreadOnly = MutableStateFlow(false)
    val unreadOnly: StateFlow<Boolean> = _unreadOnly

    private val _libraryFilter = MutableStateFlow(LibraryFilter.BOOKMARKED)
    val libraryFilter: StateFlow<LibraryFilter> = _libraryFilter

    private val _selectedArticlePmid = MutableStateFlow<String?>(null)
    val selectedArticlePmid: StateFlow<String?> = _selectedArticlePmid

    private val _selectedJournalGroupId = MutableStateFlow<String?>(null)
    val selectedJournalGroupId: StateFlow<String?> = _selectedJournalGroupId

    private val _focusedJournalAbbrev = MutableStateFlow<String?>(null)
    val focusedJournalAbbrev: StateFlow<String?> = _focusedJournalAbbrev

    private val _journalViewMode = MutableStateFlow(JournalViewMode.SHELF)
    val journalViewMode: StateFlow<JournalViewMode> = _journalViewMode

    private val _journalSearchQuery = MutableStateFlow("")
    val journalSearchQuery: StateFlow<String> = _journalSearchQuery

    private val _syncState = MutableStateFlow(SyncBannerState())
    val syncState: StateFlow<SyncBannerState> = _syncState

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnlineFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), networkMonitor.isCurrentlyOnline())

    val readerSettings: StateFlow<ReaderSettings> = preferences.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReaderSettings())

    val topics: StateFlow<List<TopicEntity>> = repository.topics
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allArticles: StateFlow<List<ArticleEntity>> = repository.allArticles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val audits: StateFlow<List<AuditEntity>> = repository.audits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalCount: StateFlow<Int> = repository.totalCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val bookmarkedCount: StateFlow<Int> = repository.bookmarkedCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val domainStats: StateFlow<Map<String, DomainStats>> = combine(allArticles, topics) { articles, _ ->
        articles.groupBy { it.topicSlug }.mapValues { (_, list) ->
            DomainStats(total = list.size, read = list.count { it.isRead })
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val unreadTotalCount: StateFlow<Int> = combine(allArticles) { arr ->
        arr[0].count { !it.isRead }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val filteredDigestArticles: StateFlow<List<ArticleEntity>> = combine(
        combine(allArticles, selectedTopicSlug, selectedSubdomainSlug, selectedJournals) { articles, topic, sub, journals ->
            ScopeParams(articles, topic, sub, journals)
        },
        combine(studyFilter, ifFilter, searchQuery, unreadOnly, readerSettings) { sf, iff, q, uo, rs ->
            FilterParams(sf, iff, q, uo, rs.hideCorrespondence, rs.humanEvidenceOnly)
        },
    ) { sp, fp ->
        val q = fp.query.trim().lowercase()
        sp.articles.filter { article ->
            val domainMatch = sp.topicSlug == null || article.topicSlug == sp.topicSlug
            val subMatch = sp.subdomainSlug == null || article.subdomainSlug == sp.subdomainSlug
            val journalMatch = JournalCatalog.matchesSelected(
                journalIso = article.journalIso,
                journalTitle = article.journalTitle,
                selectedTas = sp.selectedJournals,
            )
            val studyMatch = matchesStudyFilter(article.tier, fp.studyFilter)
            val ifMatch = fp.ifFilter == IfFilter.ANY ||
                article.impactFactor == null ||
                article.impactFactor >= fp.ifFilter.minIf
            val correspMatch = !fp.hideCorrespondence || !article.isCorrespondence
            // Keep unindexed ahead-of-print trials and human+correlative studies visible even when Human-only is ON
            val humanMatch = !fp.humanEvidenceOnly || !article.isPreclinicalOnly
            val unreadMatch = !fp.unreadOnly || !article.isRead
            val searchMatch = q.isEmpty() ||
                article.title.lowercase().contains(q) ||
                article.abstractPlain.lowercase().contains(q) ||
                article.authorsFormatted.lowercase().contains(q) ||
                article.journalTitle.lowercase().contains(q) ||
                article.meshTermsCsv.lowercase().contains(q) ||
                article.pmid.contains(q)
            domainMatch && subMatch && journalMatch && studyMatch && ifMatch && correspMatch && humanMatch && unreadMatch && searchMatch
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredLibraryArticles: StateFlow<List<ArticleEntity>> = combine(
        allArticles,
        libraryFilter,
    ) { articles, filter ->
        when (filter) {
            LibraryFilter.BOOKMARKED -> articles.filter { it.isBookmarked }
            LibraryFilter.READ_LOG -> articles.filter { it.isRead }.sortedByDescending { it.readAt }
            LibraryFilter.ANNOTATED -> articles.filter { it.userNote.isNotBlank() }
            LibraryFilter.ALL_CACHED -> articles
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedArticle: StateFlow<ArticleEntity?> = combine(
        allArticles,
        selectedArticlePmid,
    ) { articles, pmid ->
        if (pmid == null) null else articles.firstOrNull { it.pmid == pmid }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val journalShelfItems: StateFlow<List<JournalShelfItem>> = combine(
        allArticles,
        selectedJournalGroupId,
        journalSearchQuery,
    ) { articles, groupId, rawQuery ->
        val q = rawQuery.trim().lowercase()
        val groupsToShow = if (groupId == null) JournalCatalog.groups else listOfNotNull(JournalCatalog.groupById(groupId))
        groupsToShow.flatMap { group ->
            group.journals.mapNotNull { entry ->
                val matches = articles.filter { JournalCatalog.matchesJournal(it.journalIso, it.journalTitle, entry.titleAbbrev) }
                if (q.isNotEmpty()) {
                    val metaMatch = entry.displayName.lowercase().contains(q) ||
                        entry.titleAbbrev.lowercase().contains(q) ||
                        group.label.lowercase().contains(q)
                    val articleMatch = matches.any { it.title.lowercase().contains(q) }
                    if (!metaMatch && !articleMatch) return@mapNotNull null
                }
                val latest = matches.firstOrNull()
                JournalShelfItem(
                    entry = entry,
                    group = group,
                    cachedCount = matches.size,
                    unreadCount = matches.count { !it.isRead },
                    latestHeadline = latest?.title,
                    latestPubDate = latest?.pubDateDisplay?.takeIf { it.isNotBlank() },
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private data class JournalFeedFilterResult(
        val articles: List<ArticleEntity> = emptyList(),
        val hiddenByIf: Int = 0,
        val hiddenPreclinical: Int = 0,
    )

    private val journalFeedResult: StateFlow<JournalFeedFilterResult> = combine(
        combine(allArticles, selectedJournalGroupId, focusedJournalAbbrev, selectedJournals) { articles, groupId, focusedTa, customTas ->
            JournalScopeParams(articles, groupId, focusedTa, customTas)
        },
        combine(studyFilter, ifFilter, journalSearchQuery, unreadOnly, readerSettings) { sf, iff, q, uo, rs ->
            FilterParams(sf, iff, q, uo, rs.hideCorrespondence, rs.humanEvidenceOnly)
        },
    ) { jsp, fp ->
        val q = fp.query.trim().lowercase()
        val targetTas = when {
            jsp.focusedTa != null -> setOf(jsp.focusedTa)
            jsp.customTas.isNotEmpty() -> jsp.customTas
            jsp.groupId != null -> JournalCatalog.groupById(jsp.groupId)?.journals?.map { it.titleAbbrev }?.toSet().orEmpty()
            else -> JournalCatalog.allJournals.map { it.titleAbbrev }.toSet()
        }
        val baseFiltered = jsp.articles.filter { article ->
            val inJournal = JournalCatalog.matchesSelected(article.journalIso, article.journalTitle, targetTas)
            val studyMatch = matchesStudyFilter(article.tier, fp.studyFilter)
            val correspMatch = !fp.hideCorrespondence || !article.isCorrespondence
            val unreadMatch = !fp.unreadOnly || !article.isRead
            val queryOk = q.isEmpty() ||
                article.title.lowercase().contains(q) ||
                article.abstractPlain.lowercase().contains(q) ||
                article.journalTitle.lowercase().contains(q) ||
                article.journalIso.lowercase().contains(q) ||
                article.authorsFormatted.lowercase().contains(q) ||
                article.meshTermsCsv.lowercase().contains(q) ||
                article.pmid.contains(q)
            inJournal && studyMatch && correspMatch && unreadMatch && queryOk
        }
        val afterHuman = if (fp.humanEvidenceOnly) {
            baseFiltered.filter { !it.isPreclinicalOnly }
        } else {
            baseFiltered
        }
        val hiddenPreclinical = (baseFiltered.size - afterHuman.size).coerceAtLeast(0)
        val finalFiltered = if (fp.ifFilter == IfFilter.ANY) {
            afterHuman
        } else {
            // Unlisted journals (impactFactor == null) stay visible
            afterHuman.filter { it.impactFactor == null || it.impactFactor >= fp.ifFilter.minIf }
        }
        JournalFeedFilterResult(
            articles = finalFiltered,
            hiddenByIf = (afterHuman.size - finalFiltered.size).coerceAtLeast(0),
            hiddenPreclinical = hiddenPreclinical,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), JournalFeedFilterResult())

    val journalFeedArticles: StateFlow<List<ArticleEntity>> = combine(journalFeedResult) { arr ->
        arr[0].articles
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val journalHiddenByIfCount: StateFlow<Int> = combine(journalFeedResult) { arr ->
        arr[0].hiddenByIf
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val journalHiddenPreclinicalCount: StateFlow<Int> = combine(journalFeedResult) { arr ->
        arr[0].hiddenPreclinical
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val estimatedCacheKb: StateFlow<Int> = combine(allArticles) { arr ->
        val bytes = arr[0].sumOf {
            (it.title.length + it.abstractPlain.length + it.authorsFormatted.length +
                it.meshTermsCsv.length + it.userNote.length + 280) * 2
        }
        (bytes / 1024).coerceAtLeast(if (arr[0].isEmpty()) 0 else 1)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        viewModelScope.launch {
            repository.ensureDefaultTopicsSeeded()
            val prefs = preferences.settingsFlow.first()
            _unreadOnly.value = prefs.unreadOnlyDefault
            val existingCount = database.digestDao().observeTotalCount().first()
            if (prefs.autoSyncOnLaunch && networkMonitor.isCurrentlyOnline() && existingCount == 0) {
                syncAllTopics()
            }
        }
    }

    private fun matchesStudyFilter(tier: EvidenceTier, filter: StudyFilter): Boolean = when (filter) {
        StudyFilter.ALL -> true
        StudyFilter.RCT_PHASE3 -> tier == EvidenceTier.RCT || tier == EvidenceTier.PHASE_III
        StudyFilter.EARLY_PHASE -> tier == EvidenceTier.PHASE_I || tier == EvidenceTier.PHASE_II
        StudyFilter.SYS_REVIEW -> tier == EvidenceTier.SYSTEMATIC_REVIEW
        StudyFilter.META_ANALYSIS -> tier == EvidenceTier.META_ANALYSIS
        StudyFilter.GUIDELINE -> tier == EvidenceTier.GUIDELINE
        StudyFilter.REVIEW -> tier == EvidenceTier.REVIEW
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun selectTopic(slug: String?) {
        _selectedTopicSlug.value = slug
        _selectedSubdomainSlug.value = null
    }

    fun selectSubdomain(subdomainSlug: String?) {
        val next = if (_selectedSubdomainSlug.value == subdomainSlug) null else subdomainSlug
        _selectedSubdomainSlug.value = next
        val domainSlug = _selectedTopicSlug.value
        if (next != null && domainSlug != null) {
            val cachedInSub = allArticles.value.any { it.subdomainSlug == next }
            if (!cachedInSub && networkMonitor.isCurrentlyOnline()) {
                syncActiveScope()
            }
        }
    }

    fun selectStudyFilter(filter: StudyFilter) {
        _studyFilter.value = filter
    }

    fun selectIfFilter(filter: IfFilter) {
        _ifFilter.value = filter
    }

    fun toggleJournal(titleAbbrev: String) {
        val current = _selectedJournals.value
        _selectedJournals.value = if (titleAbbrev in current) current - titleAbbrev else current + titleAbbrev
    }

    fun clearSelectedJournals() {
        _selectedJournals.value = emptySet()
    }

    fun setJournalGroupSelected(groupId: String, selectAll: Boolean) {
        val groupTas = JournalCatalog.groupById(groupId)?.journals?.map { it.titleAbbrev }?.toSet().orEmpty()
        if (groupTas.isEmpty()) return
        _selectedJournals.value = if (selectAll) {
            _selectedJournals.value + groupTas
        } else {
            _selectedJournals.value - groupTas
        }
    }

    fun selectJournalGroup(groupId: String?) {
        _selectedJournalGroupId.value = groupId
        _focusedJournalAbbrev.value = null
    }

    fun focusJournal(titleAbbrev: String?) {
        _focusedJournalAbbrev.value = titleAbbrev
    }

    fun setJournalViewMode(mode: JournalViewMode) {
        _journalViewMode.value = mode
    }

    fun updateJournalSearchQuery(query: String) {
        _journalSearchQuery.value = query
    }

    fun setHumanEvidenceOnly(enabled: Boolean) {
        viewModelScope.launch { preferences.setHumanEvidenceOnly(enabled) }
    }

    fun setJournalOncoScopeOnly(enabled: Boolean) {
        viewModelScope.launch { preferences.setJournalOncoScopeOnly(enabled) }
    }

    fun syncJournal(entry: JournalEntry) {
        if (_syncState.value.isSyncing) return
        if (!networkMonitor.isCurrentlyOnline()) {
            _snackbarEvents.tryEmit("Offline — reconnect to fetch ${entry.displayName}")
            return
        }
        val window = readerSettings.value.relDateWindow
        val oncoOnly = readerSettings.value.journalOncoScopeOnly
        val humanOnly = readerSettings.value.humanEvidenceOnly
        val study = _studyFilter.value
        viewModelScope.launch {
            _syncState.value = SyncBannerState(
                isSyncing = true,
                syncingLabel = "Fetching ${entry.displayName} (past ${window.label})…",
            )
            when (
                val outcome = repository.syncJournal(
                    entry = entry,
                    relDateWindow = window,
                    studyFilter = study,
                    oncoScopeOnly = oncoOnly,
                    humanOnly = humanOnly,
                    maxResults = 300,
                )
            ) {
                is SyncOutcome.Success -> {
                    _syncState.value = SyncBannerState(isSyncing = false)
                    val msg = if (outcome.totalMatched > outcome.articlesSaved) {
                        "Cached ${outcome.articlesSaved} of ${outcome.totalMatched} from ${entry.displayName} (try shorter window)"
                    } else {
                        "Cached all ${outcome.articlesSaved} paper(s) from ${entry.displayName}"
                    }
                    _snackbarEvents.tryEmit(msg)
                }
                is SyncOutcome.Failure -> {
                    _syncState.value = SyncBannerState(isSyncing = false, lastError = outcome.message)
                    _snackbarEvents.tryEmit(outcome.message)
                }
            }
        }
    }

    fun syncJournalGroup(groupId: String?) {
        val customTas = _selectedJournals.value
        if (customTas.isNotEmpty()) {
            syncCustomJournals(customTas)
            return
        }
        val group = JournalCatalog.groupById(groupId) ?: JournalCatalog.groups.first()
        if (_syncState.value.isSyncing) return
        if (!networkMonitor.isCurrentlyOnline()) {
            _snackbarEvents.tryEmit("Offline — reconnect to fetch ${group.label}")
            return
        }
        val window = readerSettings.value.relDateWindow
        val oncoOnly = readerSettings.value.journalOncoScopeOnly
        val humanOnly = readerSettings.value.humanEvidenceOnly
        val study = _studyFilter.value
        viewModelScope.launch {
            _syncState.value = SyncBannerState(
                isSyncing = true,
                syncingLabel = "Fetching ${group.label} (past ${window.label})…",
            )
            when (
                val outcome = repository.syncJournalGroup(
                    group = group,
                    relDateWindow = window,
                    studyFilter = study,
                    oncoScopeOnly = oncoOnly,
                    humanOnly = humanOnly,
                    maxResults = 300,
                )
            ) {
                is SyncOutcome.Success -> {
                    _syncState.value = SyncBannerState(isSyncing = false)
                    val msg = if (outcome.totalMatched > outcome.articlesSaved) {
                        "Cached ${outcome.articlesSaved} of ${outcome.totalMatched} from ${group.label} (try 7d or single journal)"
                    } else {
                        "Cached all ${outcome.articlesSaved} paper(s) from ${group.label}"
                    }
                    _snackbarEvents.tryEmit(msg)
                }
                is SyncOutcome.Failure -> {
                    _syncState.value = SyncBannerState(isSyncing = false, lastError = outcome.message)
                    _snackbarEvents.tryEmit(outcome.message)
                }
            }
        }
    }

    private fun syncCustomJournals(titleAbbrevs: Set<String>) {
        if (_syncState.value.isSyncing) return
        if (!networkMonitor.isCurrentlyOnline()) {
            _snackbarEvents.tryEmit("Offline — reconnect to fetch selected journals")
            return
        }
        val window = readerSettings.value.relDateWindow
        val oncoOnly = readerSettings.value.journalOncoScopeOnly
        val humanOnly = readerSettings.value.humanEvidenceOnly
        val study = _studyFilter.value
        viewModelScope.launch {
            _syncState.value = SyncBannerState(
                isSyncing = true,
                syncingLabel = "Fetching ${titleAbbrevs.size} selected journal(s) (past ${window.label})…",
            )
            when (
                val outcome = repository.syncSelectedJournals(
                    titleAbbrevs = titleAbbrevs,
                    relDateWindow = window,
                    studyFilter = study,
                    oncoScopeOnly = oncoOnly,
                    humanOnly = humanOnly,
                    maxResults = 300,
                )
            ) {
                is SyncOutcome.Success -> {
                    _syncState.value = SyncBannerState(isSyncing = false)
                    val msg = if (outcome.totalMatched > outcome.articlesSaved) {
                        "Cached ${outcome.articlesSaved} of ${outcome.totalMatched} papers (narrow date window for all)"
                    } else {
                        "Cached all ${outcome.articlesSaved} paper(s) from selected journals"
                    }
                    _snackbarEvents.tryEmit(msg)
                }
                is SyncOutcome.Failure -> {
                    _syncState.value = SyncBannerState(isSyncing = false, lastError = outcome.message)
                    _snackbarEvents.tryEmit(outcome.message)
                }
            }
        }
    }

    fun selectRelDateWindow(window: RelDateWindow) {
        viewModelScope.launch {
            preferences.setRelDateWindow(window)
        }
    }

    fun setHideCorrespondence(hide: Boolean) {
        viewModelScope.launch { preferences.setHideCorrespondence(hide) }
    }

    fun resetFilters() {
        _studyFilter.value = StudyFilter.ALL
        _ifFilter.value = IfFilter.ANY
        _selectedJournals.value = emptySet()
        _unreadOnly.value = false
        _searchQuery.value = ""
        viewModelScope.launch {
            preferences.setHideCorrespondence(false)
            preferences.setJournalOncoScopeOnly(false)
            preferences.setHumanEvidenceOnly(true)
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleUnreadOnly() {
        _unreadOnly.value = !_unreadOnly.value
    }

    fun selectLibraryFilter(filter: LibraryFilter) {
        _libraryFilter.value = filter
    }

    fun searchByMeshTerm(term: String) {
        _selectedArticlePmid.value = null
        _activeTab.value = AppTab.DIGEST
        _selectedTopicSlug.value = null
        _selectedSubdomainSlug.value = null
        _selectedJournals.value = emptySet()
        _studyFilter.value = StudyFilter.ALL
        _ifFilter.value = IfFilter.ANY
        _searchQuery.value = term
    }

    fun openArticle(pmid: String) {
        _selectedArticlePmid.value = pmid
        viewModelScope.launch { repository.setRead(pmid, true) }
    }

    fun closeArticle() {
        _selectedArticlePmid.value = null
    }

    fun toggleBookmark(article: ArticleEntity) {
        viewModelScope.launch {
            repository.toggleBookmark(article)
            _snackbarEvents.tryEmit(
                if (article.isBookmarked) "Removed from offline library" else "Pinned for offline reading",
            )
        }
    }

    fun toggleReadState(article: ArticleEntity) {
        viewModelScope.launch { repository.setRead(article.pmid, !article.isRead) }
    }

    fun saveNote(pmid: String, note: String) {
        viewModelScope.launch {
            repository.saveNote(pmid, note)
            _snackbarEvents.tryEmit("Clinical note saved offline")
        }
    }

    fun refreshArticle(pmid: String) {
        if (!networkMonitor.isCurrentlyOnline()) {
            _snackbarEvents.tryEmit("Offline — reconnect to refresh this record from PubMed")
            return
        }
        viewModelScope.launch {
            when (val outcome = repository.refreshArticle(pmid)) {
                is SyncOutcome.Success -> _snackbarEvents.tryEmit(
                    if (outcome.articlesSaved > 0) "Updated verbatim abstract from PubMed"
                    else "Refreshed — PubMed still has no abstract for this record",
                )
                is SyncOutcome.Failure -> _snackbarEvents.tryEmit(outcome.message)
            }
        }
    }

    fun syncActiveScope() {
        val domainSlug = _selectedTopicSlug.value
        val subdomainSlug = _selectedSubdomainSlug.value
        if (domainSlug == null) {
            syncAllTopics()
            return
        }
        if (_syncState.value.isSyncing) return
        if (!networkMonitor.isCurrentlyOnline()) {
            _snackbarEvents.tryEmit("Offline — showing cached abstracts")
            return
        }
        val window = readerSettings.value.relDateWindow
        val humanOnly = readerSettings.value.humanEvidenceOnly
        val study = _studyFilter.value
        val label = TumourStreamCatalog.substreamBySlug(subdomainSlug)?.name
            ?: TumourStreamCatalog.bySlug(domainSlug)?.shortName
            ?: domainSlug

        viewModelScope.launch {
            _syncState.value = SyncBannerState(isSyncing = true, syncingLabel = "Fetching $label (${window.label})…")
            when (
                val outcome = repository.syncTopic(
                    topicSlug = domainSlug,
                    subdomainSlug = subdomainSlug.orEmpty(),
                    relDateWindow = window,
                    studyFilter = study,
                    humanOnly = humanOnly,
                    maxResults = 45,
                )
            ) {
                is SyncOutcome.Success -> {
                    _syncState.value = SyncBannerState(isSyncing = false)
                    _snackbarEvents.tryEmit("Cached ${outcome.articlesSaved} records for $label")
                }
                is SyncOutcome.Failure -> {
                    _syncState.value = SyncBannerState(isSyncing = false, lastError = outcome.message)
                    _snackbarEvents.tryEmit(outcome.message)
                }
            }
        }
    }

    fun syncAllTopics() {
        if (_syncState.value.isSyncing) return
        if (!networkMonitor.isCurrentlyOnline()) {
            _snackbarEvents.tryEmit("Offline — showing your cached PubMed articles")
            return
        }
        val window = readerSettings.value.relDateWindow
        val humanOnly = readerSettings.value.humanEvidenceOnly
        viewModelScope.launch {
            _syncState.value = SyncBannerState(
                isSyncing = true,
                syncingLabel = "Syncing 10 tumour streams (past ${window.label})…",
            )
            when (
                val outcome = repository.syncAllTopics(
                    relDateWindow = window,
                    humanOnly = humanOnly,
                    limitPerTopic = 18,
                )
            ) {
                is SyncOutcome.Success -> {
                    _syncState.value = SyncBannerState(isSyncing = false)
                    _snackbarEvents.tryEmit(
                        "Synced ${outcome.articlesSaved} records across ${outcome.topicsSynced} streams",
                    )
                }
                is SyncOutcome.Failure -> {
                    _syncState.value = SyncBannerState(isSyncing = false, lastError = outcome.message)
                    _snackbarEvents.tryEmit(outcome.message)
                }
            }
        }
    }

    fun syncSingleTopic(topic: TopicEntity) {
        if (_syncState.value.isSyncing) return
        if (!networkMonitor.isCurrentlyOnline()) {
            _snackbarEvents.tryEmit("Offline — reconnect to refresh ${topic.name}")
            return
        }
        val window = readerSettings.value.relDateWindow
        val humanOnly = readerSettings.value.humanEvidenceOnly
        viewModelScope.launch {
            _syncState.value = SyncBannerState(isSyncing = true, syncingLabel = "Refreshing ${topic.shortName}…")
            when (
                val outcome = repository.syncTopic(
                    topicSlug = topic.slug,
                    relDateWindow = window,
                    humanOnly = humanOnly,
                    maxResults = 40,
                )
            ) {
                is SyncOutcome.Success -> {
                    _syncState.value = SyncBannerState(isSyncing = false)
                    _snackbarEvents.tryEmit("Saved ${outcome.articlesSaved} articles for ${topic.shortName}")
                }
                is SyncOutcome.Failure -> {
                    _syncState.value = SyncBannerState(isSyncing = false, lastError = outcome.message)
                    _snackbarEvents.tryEmit(outcome.message)
                }
            }
        }
    }

    fun addCustomTopic(name: String, query: String, description: String) {
        if (name.isBlank() || query.isBlank()) return
        viewModelScope.launch {
            val topic = repository.addCustomTopic(name, query, description)
            _snackbarEvents.tryEmit("Added custom stream \"${topic.name}\"")
            if (networkMonitor.isCurrentlyOnline()) {
                syncSingleTopic(topic)
            }
        }
    }

    fun deleteCustomTopic(topic: TopicEntity) {
        if (topic.isBuiltIn) return
        viewModelScope.launch {
            if (_selectedTopicSlug.value == topic.slug) {
                _selectedTopicSlug.value = null
                _selectedSubdomainSlug.value = null
            }
            repository.deleteCustomTopic(topic.slug)
            _snackbarEvents.tryEmit("Removed custom stream \"${topic.name}\"")
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { preferences.setThemeMode(mode) }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { preferences.setFontScale(scale) }
    }

    fun setAutoSyncOnLaunch(enabled: Boolean) {
        viewModelScope.launch { preferences.setAutoSyncOnLaunch(enabled) }
    }

    fun setUnreadOnlyDefault(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setUnreadOnlyDefault(enabled)
            _unreadOnly.value = enabled
        }
    }

    fun pruneOldCache() {
        viewModelScope.launch {
            val removed = repository.pruneOldCache(olderThanDays = 30)
            _snackbarEvents.tryEmit(
                if (removed > 0) "Cleared $removed old unbookmarked article(s)"
                else "No old unbookmarked articles to clear",
            )
        }
    }

    fun clearUnbookmarkedCache() {
        viewModelScope.launch {
            val removed = repository.clearAllUnbookmarked()
            _snackbarEvents.tryEmit(
                if (removed > 0) "Cleared $removed unsaved article(s); bookmarks preserved"
                else "Only bookmarked articles remain offline",
            )
        }
    }

    fun activeAuditKey(): String? {
        if (_activeTab.value == AppTab.JOURNALS) {
            val focused = _focusedJournalAbbrev.value
            if (!focused.isNullOrBlank()) return "journal:$focused"
            val custom = _selectedJournals.value
            if (custom.size == 1) return "journal:${custom.first()}"
            if (custom.size > 1) return "jmulti:custom"
            val grp = _selectedJournalGroupId.value
            if (!grp.isNullOrBlank()) return "jgroup:$grp"
            return "jgroup:${JournalCatalog.groups.first().id}"
        }
        val domain = _selectedTopicSlug.value ?: return null
        val sub = _selectedSubdomainSlug.value
        return if (!sub.isNullOrBlank()) "$domain:$sub" else domain
    }

    fun buildLibraryExportMarkdown(): String {
        val target = filteredLibraryArticles.value.ifEmpty {
            allArticles.value.filter { it.isBookmarked }.ifEmpty { allArticles.value }
        }
        return repository.formatLibraryMarkdownExport(target)
    }

    fun buildLibraryExportCsv(): String {
        val target = filteredLibraryArticles.value.ifEmpty {
            allArticles.value.filter { it.isBookmarked }.ifEmpty { allArticles.value }
        }
        return repository.formatLibraryCsvExport(target)
    }

    fun buildLibraryExportRis(): String {
        val target = filteredLibraryArticles.value.ifEmpty {
            allArticles.value.filter { it.isBookmarked }.ifEmpty { allArticles.value }
        }
        return repository.formatLibraryRisExport(target)
    }

    private data class ScopeParams(
        val articles: List<ArticleEntity>,
        val topicSlug: String?,
        val subdomainSlug: String?,
        val selectedJournals: Set<String>,
    )

    private data class JournalScopeParams(
        val articles: List<ArticleEntity>,
        val groupId: String?,
        val focusedTa: String?,
        val customTas: Set<String>,
    )

    private data class FilterParams(
        val studyFilter: StudyFilter,
        val ifFilter: IfFilter,
        val query: String,
        val unreadOnly: Boolean,
        val hideCorrespondence: Boolean,
        val humanEvidenceOnly: Boolean,
    )
}
