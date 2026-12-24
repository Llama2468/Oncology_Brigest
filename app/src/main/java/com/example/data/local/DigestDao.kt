package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DigestDao {
    @Query("SELECT * FROM topics ORDER BY sortOrder ASC, name ASC")
    fun observeTopics(): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics ORDER BY sortOrder ASC, name ASC")
    suspend fun getTopicsOnce(): List<TopicEntity>

    @Query("SELECT * FROM topics WHERE slug = :slug LIMIT 1")
    suspend fun getTopicBySlug(slug: String): TopicEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTopic(topic: TopicEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTopicsIfAbsent(topics: List<TopicEntity>)

    @Query("UPDATE topics SET lastSyncedAt = :timestamp, lastSyncCount = :count WHERE slug = :slug")
    suspend fun updateTopicSyncMeta(slug: String, timestamp: Long, count: Int)

    @Query("DELETE FROM topics WHERE slug = :slug AND isBuiltIn = 0")
    suspend fun deleteCustomTopic(slug: String)

    @Query("SELECT * FROM articles ORDER BY pubDateMillis DESC, fetchedAt DESC")
    fun observeAllArticles(): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE pmid IN (:pmids)")
    suspend fun getArticlesByPmids(pmids: List<String>): List<ArticleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertArticles(articles: List<ArticleEntity>)

    @Query("UPDATE articles SET isBookmarked = :bookmarked WHERE pmid = :pmid")
    suspend fun setBookmarked(pmid: String, bookmarked: Boolean)

    @Query("UPDATE articles SET isRead = :read, readAt = :readAt WHERE pmid = :pmid")
    suspend fun setRead(pmid: String, read: Boolean, readAt: Long)

    @Query("UPDATE articles SET userNote = :note WHERE pmid = :pmid")
    suspend fun updateNote(pmid: String, note: String)

    @Query("DELETE FROM articles WHERE isBookmarked = 0 AND fetchedAt < :olderThanMillis")
    suspend fun pruneUnbookmarkedOlderThan(olderThanMillis: Long): Int

    @Query("DELETE FROM articles WHERE isBookmarked = 0 AND topicSlug = :topicSlug")
    suspend fun clearUnbookmarkedForTopic(topicSlug: String): Int

    @Query("DELETE FROM articles WHERE isBookmarked = 0")
    suspend fun clearAllUnbookmarked(): Int

    @Query("SELECT COUNT(*) FROM articles")
    fun observeTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM articles WHERE isBookmarked = 1")
    fun observeBookmarkedCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAudit(audit: AuditEntity)

    @Query("SELECT * FROM query_audits ORDER BY syncedAt DESC")
    fun observeAudits(): Flow<List<AuditEntity>>
}
