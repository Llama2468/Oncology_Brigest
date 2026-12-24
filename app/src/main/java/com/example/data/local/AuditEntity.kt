package com.example.data.local

import android.net.Uri
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "query_audits")
data class AuditEntity(
    @PrimaryKey val auditKey: String,
    val domainSlug: String,
    val subdomainSlug: String,
    val displayLabel: String,
    val reldateDays: Int,
    val querySent: String,
    val ncbiTranslation: String,
    val totalMatchedCount: Int,
    val fetchedCount: Int,
    val syncedAt: Long,
) {
    val isTruncated: Boolean get() = totalMatchedCount > fetchedCount

    val verifyPubMedUrl: String
        get() = "https://pubmed.ncbi.nlm.nih.gov/?term=${Uri.encode(querySent)}&sort=date"
}
