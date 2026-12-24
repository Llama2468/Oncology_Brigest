package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.ArticleEntity
import com.example.data.local.AuditEntity
import com.example.data.local.DigestDao
import com.example.data.local.TopicEntity
import com.example.data.model.JournalCatalog
import com.example.data.model.JournalEntry
import com.example.data.model.JournalGroup
import com.example.data.model.RelDateWindow
import com.example.data.model.StudyFilter
import com.example.data.model.TumourStreamCatalog
import com.example.data.remote.PubMedApiService
import com.example.data.remote.PubMedXmlParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.concurrent.TimeUnit

sealed class SyncOutcome {
    data class Success(
        val articlesSaved: Int,
        val topicsSynced: Int,
        val totalMatched: Int = articlesSaved,
    ) : SyncOutcome()
    data class Failure(val message: String) : SyncOutcome()
}

class DigestRepository(
    private val dao: DigestDao,
    private val api: PubMedApiService,
) {
    val topics: Flow<List<TopicEntity>> = dao.observeTopics()
    val allArticles: Flow<List<ArticleEntity>> = dao.observeAllArticles()
    val audits: Flow<List<AuditEntity>> = dao.observeAudits()
    val totalCount: Flow<Int> = dao.observeTotalCount()
    val bookmarkedCount: Flow<Int> = dao.observeBookmarkedCount()

    suspend fun ensureDefaultTopicsSeeded() = withContext(Dispatchers.IO) {
        dao.insertTopicsIfAbsent(AppDatabase.defaultTopics)
    }

    suspend fun syncTopic(
        topicSlug: String,
        subdomainSlug: String = "",
        relDateWindow: RelDateWindow = RelDateWindow.D30,
        studyFilter: StudyFilter = StudyFilter.ALL,
        humanOnly: Boolean = true,
        maxResults: Int = 40,
    ): SyncOutcome = withContext(Dispatchers.IO) {
        val topic = dao.getTopicBySlug(topicSlug) ?: return@withContext SyncOutcome.Failure("Stream not found.")
        val substream = if (subdomainSlug.isNotBlank()) TumourStreamCatalog.substreamBySlug(subdomainSlug) else null
        val baseQuery = substream?.query ?: topic.query
        val displayLabel = if (substream != null) "${topic.name} › ${substream.name}" else topic.name

        try {
            val result = fetchAndStoreQuery(
                auditKey = if (subdomainSlug.isNotBlank()) "$topicSlug:$subdomainSlug" else topicSlug,
                topicSlug = topicSlug,
                subdomainSlug = subdomainSlug,
                displayLabel = displayLabel,
                baseQuery = baseQuery,
                relDateWindow = relDateWindow,
                studyFilter = studyFilter,
                humanOnly = humanOnly,
                maxResults = maxResults,
            )
            SyncOutcome.Success(articlesSaved = result.fetched, topicsSynced = 1, totalMatched = result.totalMatched)
        } catch (e: Exception) {
            SyncOutcome.Failure(friendlyErrorMessage(e))
        }
    }

    suspend fun syncAllTopics(
        relDateWindow: RelDateWindow = RelDateWindow.D30,
        humanOnly: Boolean = true,
        limitPerTopic: Int = 18,
    ): SyncOutcome = withContext(Dispatchers.IO) {
        ensureDefaultTopicsSeeded()
        val topicsList = dao.getTopicsOnce()
        if (topicsList.isEmpty()) return@withContext SyncOutcome.Failure("No streams configured.")

        var totalSaved = 0
        var syncedTopics = 0
        var lastError: Exception? = null

        for ((index, topic) in topicsList.withIndex()) {
            try {
                if (index > 0) delay(380L)
                totalSaved += fetchAndStoreQuery(
                    auditKey = topic.slug,
                    topicSlug = topic.slug,
                    subdomainSlug = "",
                    displayLabel = topic.name,
                    baseQuery = topic.query,
                    relDateWindow = relDateWindow,
                    studyFilter = StudyFilter.ALL,
                    humanOnly = humanOnly,
                    maxResults = limitPerTopic,
                ).fetched
                syncedTopics++
            } catch (e: Exception) {
                lastError = e
            }
        }

        if (syncedTopics == 0 && lastError != null) {
            SyncOutcome.Failure(friendlyErrorMessage(lastError))
        } else {
            SyncOutcome.Success(articlesSaved = totalSaved, topicsSynced = syncedTopics)
        }
    }

    suspend fun syncJournal(
        entry: JournalEntry,
        relDateWindow: RelDateWindow = RelDateWindow.D30,
        studyFilter: StudyFilter = StudyFilter.ALL,
        oncoScopeOnly: Boolean = false,
        humanOnly: Boolean = true,
        maxResults: Int = 300,
    ): SyncOutcome = withContext(Dispatchers.IO) {
        val group = JournalCatalog.findGroupForJournal(entry.titleAbbrev)
        val query = JournalCatalog.buildJournalQuery(entry, oncoScopeOnly = oncoScopeOnly)
        try {
            val result = fetchAndStoreQuery(
                auditKey = "journal:${entry.titleAbbrev}",
                topicSlug = group?.defaultDomainSlug ?: "tho",
                subdomainSlug = "",
                displayLabel = "Journal › ${entry.displayName}",
                baseQuery = query,
                relDateWindow = relDateWindow,
                studyFilter = studyFilter,
                humanOnly = humanOnly,
                maxResults = maxResults,
                preserveExistingTopic = true,
            )
            SyncOutcome.Success(articlesSaved = result.fetched, topicsSynced = 1, totalMatched = result.totalMatched)
        } catch (e: Exception) {
            SyncOutcome.Failure(friendlyErrorMessage(e))
        }
    }

    suspend fun syncJournalGroup(
        group: JournalGroup,
        relDateWindow: RelDateWindow = RelDateWindow.D30,
        studyFilter: StudyFilter = StudyFilter.ALL,
        oncoScopeOnly: Boolean = false,
        humanOnly: Boolean = true,
        maxResults: Int = 300,
    ): SyncOutcome = withContext(Dispatchers.IO) {
        val query = JournalCatalog.buildGroupQuery(group, oncoScopeOnly = oncoScopeOnly)
        try {
            val result = fetchAndStoreQuery(
                auditKey = "jgroup:${group.id}",
                topicSlug = group.defaultDomainSlug,
                subdomainSlug = "",
                displayLabel = "Journals › ${group.label}",
                baseQuery = query,
                relDateWindow = relDateWindow,
                studyFilter = studyFilter,
                humanOnly = humanOnly,
                maxResults = maxResults,
                preserveExistingTopic = true,
            )
            SyncOutcome.Success(articlesSaved = result.fetched, topicsSynced = 1, totalMatched = result.totalMatched)
        } catch (e: Exception) {
            SyncOutcome.Failure(friendlyErrorMessage(e))
        }
    }

    suspend fun syncSelectedJournals(
        titleAbbrevs: Set<String>,
        relDateWindow: RelDateWindow = RelDateWindow.D30,
        studyFilter: StudyFilter = StudyFilter.ALL,
        oncoScopeOnly: Boolean = false,
        humanOnly: Boolean = true,
        maxResults: Int = 300,
    ): SyncOutcome = withContext(Dispatchers.IO) {
        if (titleAbbrevs.isEmpty()) return@withContext SyncOutcome.Failure("Select at least one journal first.")
        val query = JournalCatalog.buildMultiJournalQuery(titleAbbrevs, oncoScopeOnly = oncoScopeOnly)
        val firstGroup = JournalCatalog.findGroupForJournal(titleAbbrevs.first())
        val label = if (titleAbbrevs.size == 1) {
            val j = JournalCatalog.findJournalByAbbrev(titleAbbrevs.first())
            "Journal › ${j?.displayName ?: titleAbbrevs.first()}"
        } else {
            "Journals › ${titleAbbrevs.size} selected"
        }
        val auditKey = if (titleAbbrevs.size == 1) "journal:${titleAbbrevs.first()}" else "jmulti:custom"
        try {
            val result = fetchAndStoreQuery(
                auditKey = auditKey,
                topicSlug = firstGroup?.defaultDomainSlug ?: "tho",
                subdomainSlug = "",
                displayLabel = label,
                baseQuery = query,
                relDateWindow = relDateWindow,
                studyFilter = studyFilter,
                humanOnly = humanOnly,
                maxResults = maxResults,
                preserveExistingTopic = true,
            )
            SyncOutcome.Success(articlesSaved = result.fetched, topicsSynced = 1, totalMatched = result.totalMatched)
        } catch (e: Exception) {
            SyncOutcome.Failure(friendlyErrorMessage(e))
        }
    }

    private data class FetchResult(val fetched: Int, val totalMatched: Int)

    private suspend fun fetchAndStoreQuery(
        auditKey: String,
        topicSlug: String,
        subdomainSlug: String,
        displayLabel: String,
        baseQuery: String,
        relDateWindow: RelDateWindow,
        studyFilter: StudyFilter,
        humanOnly: Boolean,
        maxResults: Int,
        preserveExistingTopic: Boolean = false,
    ): FetchResult {
        // Explicit parenthesization protects PubMed's strict left-to-right Boolean evaluation
        val trimmedBase = baseQuery.trim()
        val withStudy = if (studyFilter.pubMedClause.isNotBlank()) {
            "($trimmedBase) ${studyFilter.pubMedClause}"
        } else {
            trimmedBase
        }
        val finalTerm = if (humanOnly) {
            "($withStudy) AND ${JournalCatalog.HUMAN_EVIDENCE_CLAUSE}"
        } else {
            withStudy
        }

        val cappedLimit = maxResults.coerceIn(5, 400)
        val pageSize = minOf(cappedLimit, 200)
        val allIds = LinkedHashSet<String>()
        var totalMatched = 0
        var translation = ""
        var retStart = 0

        while (allIds.size < cappedLimit) {
            if (retStart > 0) delay(360L)
            val requestSize = minOf(pageSize, cappedLimit - allIds.size)
            val searchResponse = api.searchArticles(
                term = finalTerm,
                relDate = relDateWindow.days,
                dateType = "edat",
                retMax = requestSize,
                retStart = retStart,
            )
            val esearch = searchResponse.result
            val pageIds = esearch?.idList.orEmpty().filter { it.isNotBlank() }
            if (retStart == 0) {
                totalMatched = esearch?.count?.toIntOrNull() ?: pageIds.size
                translation = esearch?.queryTranslation.orEmpty()
            }
            if (pageIds.isEmpty()) break
            allIds.addAll(pageIds)
            retStart += pageIds.size
            if (retStart >= totalMatched || pageIds.size < requestSize) break
        }

        val ids = allIds.toList()
        val now = System.currentTimeMillis()

        if (ids.isEmpty()) {
            if (subdomainSlug.isBlank() && !preserveExistingTopic) {
                dao.updateTopicSyncMeta(topicSlug, now, 0)
            }
            dao.upsertAudit(
                AuditEntity(
                    auditKey = auditKey,
                    domainSlug = topicSlug,
                    subdomainSlug = subdomainSlug,
                    displayLabel = displayLabel,
                    reldateDays = relDateWindow.days,
                    querySent = finalTerm,
                    ncbiTranslation = translation,
                    totalMatchedCount = totalMatched,
                    fetchedCount = 0,
                    syncedAt = now,
                ),
            )
            return FetchResult(fetched = 0, totalMatched = totalMatched)
        }

        // Batch efetch in chunks of 100 IDs while respecting NCBI's 3 req/sec rate limit
        val parsed = mutableListOf<ArticleEntity>()
        for (chunk in ids.chunked(100)) {
            delay(360L)
            val xmlString = api.fetchArticlesXml(ids = chunk.joinToString(",")).string()
            parsed.addAll(
                PubMedXmlParser.parseArticles(
                    xml = xmlString,
                    topicSlug = topicSlug,
                    subdomainSlug = subdomainSlug,
                    fetchedAt = now,
                ),
            )
        }

        if (parsed.isNotEmpty()) {
            val existingMap = dao.getArticlesByPmids(parsed.map { it.pmid }).associateBy { it.pmid }
            val merged = parsed.map { incoming ->
                val existing = existingMap[incoming.pmid]
                if (existing != null) {
                    incoming.copy(
                        isBookmarked = existing.isBookmarked,
                        isRead = existing.isRead,
                        readAt = existing.readAt,
                        userNote = existing.userNote,
                        topicSlug = if (preserveExistingTopic || existing.isBookmarked) existing.topicSlug else incoming.topicSlug,
                        subdomainSlug = incoming.subdomainSlug.ifBlank { existing.subdomainSlug },
                    )
                } else {
                    incoming
                }
            }
            dao.upsertArticles(merged)
        }

        if (subdomainSlug.isBlank() && !preserveExistingTopic) {
            dao.updateTopicSyncMeta(topicSlug, now, parsed.size)
        }
        dao.upsertAudit(
            AuditEntity(
                auditKey = auditKey,
                domainSlug = topicSlug,
                subdomainSlug = subdomainSlug,
                displayLabel = displayLabel,
                reldateDays = relDateWindow.days,
                querySent = finalTerm,
                ncbiTranslation = translation,
                totalMatchedCount = totalMatched,
                fetchedCount = parsed.size,
                syncedAt = now,
            ),
        )
        return FetchResult(fetched = parsed.size, totalMatched = totalMatched)
    }

    suspend fun toggleBookmark(article: ArticleEntity) = withContext(Dispatchers.IO) {
        dao.setBookmarked(article.pmid, !article.isBookmarked)
    }

    suspend fun setRead(pmid: String, isRead: Boolean) = withContext(Dispatchers.IO) {
        dao.setRead(pmid, isRead, if (isRead) System.currentTimeMillis() else 0L)
    }

    suspend fun saveNote(pmid: String, note: String) = withContext(Dispatchers.IO) {
        dao.updateNote(pmid, note.trim())
    }

    suspend fun refreshArticle(pmid: String): SyncOutcome = withContext(Dispatchers.IO) {
        try {
            val existing = dao.getArticlesByPmids(listOf(pmid)).firstOrNull()
                ?: return@withContext SyncOutcome.Failure("Article not found locally.")
            val xmlString = api.fetchArticlesXml(ids = pmid).string()
            val parsed = PubMedXmlParser.parseArticles(
                xml = xmlString,
                topicSlug = existing.topicSlug,
                subdomainSlug = existing.subdomainSlug,
                fetchedAt = System.currentTimeMillis(),
            ).firstOrNull() ?: return@withContext SyncOutcome.Failure("PubMed did not return this record.")

            val merged = parsed.copy(
                isBookmarked = existing.isBookmarked,
                isRead = existing.isRead,
                readAt = existing.readAt,
                userNote = existing.userNote,
                topicSlug = existing.topicSlug,
                subdomainSlug = existing.subdomainSlug,
            )
            dao.upsertArticles(listOf(merged))
            SyncOutcome.Success(
                articlesSaved = if (merged.abstractPlain.isNotBlank()) 1 else 0,
                topicsSynced = 1,
                totalMatched = 1,
            )
        } catch (e: Exception) {
            SyncOutcome.Failure(friendlyErrorMessage(e))
        }
    }

    suspend fun addCustomTopic(
        name: String,
        query: String,
        description: String,
        maxResults: Int = 25,
    ): TopicEntity = withContext(Dispatchers.IO) {
        val cleanName = name.trim()
        val slugBase = cleanName.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifBlank { "custom-stream" }
        val slug = "$slugBase-${System.currentTimeMillis() % 10000}"
        val shortName = cleanName.split(" ").firstOrNull().orEmpty().take(12).ifBlank { cleanName.take(12) }
        val existingTopics = dao.getTopicsOnce()
        val nextSort = (existingTopics.maxOfOrNull { it.sortOrder } ?: 10) + 1
        val entity = TopicEntity(
            slug = slug,
            name = cleanName,
            shortName = shortName,
            query = query.trim(),
            description = description.trim().ifBlank { "Custom PubMed oncology feed" },
            isBuiltIn = false,
            sortOrder = nextSort,
            maxResults = maxResults.coerceIn(5, 60),
        )
        dao.upsertTopic(entity)
        entity
    }

    suspend fun deleteCustomTopic(slug: String) = withContext(Dispatchers.IO) {
        dao.clearUnbookmarkedForTopic(slug)
        dao.deleteCustomTopic(slug)
    }

    suspend fun pruneOldCache(olderThanDays: Int = 30): Int = withContext(Dispatchers.IO) {
        val cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(olderThanDays.toLong())
        dao.pruneUnbookmarkedOlderThan(cutoff)
    }

    suspend fun clearAllUnbookmarked(): Int = withContext(Dispatchers.IO) {
        dao.clearAllUnbookmarked()
    }

    fun formatLibraryMarkdownExport(articles: List<ArticleEntity>): String = buildString {
        appendLine("# Oncology Brigest — CPD Reading Log")
        appendLine()
        appendLine("Exported ${articles.size} verbatim PubMed record(s) from offline cache.")
        appendLine()
        articles.forEach { article ->
            appendLine(article.formatMarkdown())
            appendLine("---")
            appendLine()
        }
    }

    fun formatLibraryCsvExport(articles: List<ArticleEntity>): String = buildString {
        appendLine("PMID,Title,Journal,Approx_IF_2024,Evidence_Tier,PubDate,DOI,Stream,Substream,Evidence_Scope,Bookmarked,Read,ReadDate,Clinical_Note")
        articles.forEach { appendLine(it.formatCsvRow()) }
    }

    fun formatLibraryRisExport(articles: List<ArticleEntity>): String = buildString {
        articles.forEach { article ->
            appendLine(article.formatRis())
        }
    }.trimEnd()

    private fun friendlyErrorMessage(e: Exception): String {
        val raw = e.message.orEmpty().lowercase(Locale.US)
        return when {
            "unable to resolve host" in raw || "failed to connect" in raw ->
                "You appear offline. Showing your cached articles."
            "timeout" in raw ->
                "PubMed took too long to respond. Try syncing again shortly."
            "429" in raw ->
                "PubMed rate limit reached. Wait a few seconds and retry."
            else ->
                "Could not sync PubMed right now. Your offline library is still available."
        }
    }
}
