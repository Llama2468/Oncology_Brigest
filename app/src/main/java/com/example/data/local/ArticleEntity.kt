package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.AbstractSection
import com.example.data.model.EvidenceTier
import com.example.data.model.decodeAbstractSections
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Entity(
    tableName = "articles",
    indices = [
        Index(value = ["topicSlug"]),
        Index(value = ["subdomainSlug"]),
        Index(value = ["pubDateMillis"]),
        Index(value = ["isBookmarked"]),
    ],
)
data class ArticleEntity(
    @PrimaryKey val pmid: String,
    val title: String,
    val abstractEncoded: String,
    val abstractPlain: String,
    val authorsFormatted: String,
    val firstAuthor: String,
    val journalTitle: String,
    val journalIso: String,
    val pubDateDisplay: String,
    val pubDateMillis: Long,
    val volumeIssuePages: String,
    val doi: String,
    val pmcId: String,
    val publicationTypesRaw: String,
    val evidenceTier: String,
    val meshTermsCsv: String,
    val topicSlug: String,
    val subdomainSlug: String = "",
    val impactFactor: Float? = null,
    val isCorrespondence: Boolean = false,
    val isHumanIndexed: Boolean = false,
    val isPreclinicalOnly: Boolean = false,
    val isBookmarked: Boolean = false,
    val isRead: Boolean = false,
    val readAt: Long = 0L,
    val userNote: String = "",
    val fetchedAt: Long = System.currentTimeMillis(),
) {
    val tier: EvidenceTier
        get() = runCatching { EvidenceTier.valueOf(evidenceTier) }.getOrDefault(EvidenceTier.STUDY)

    val abstractSections: List<AbstractSection>
        get() = decodeAbstractSections(abstractEncoded)

    val meshTerms: List<String>
        get() = meshTermsCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }

    val isOpenAccess: Boolean
        get() = pmcId.isNotBlank()

    val pubMedUrl: String
        get() = "https://pubmed.ncbi.nlm.nih.gov/$pmid/"

    val pmcUrl: String
        get() = if (pmcId.isNotBlank()) "https://pmc.ncbi.nlm.nih.gov/articles/$pmcId/" else ""

    val doiUrl: String
        get() = if (doi.isNotBlank() && DOI_REGEX.matches(doi)) "https://doi.org/$doi" else ""

    fun formatIf(): String = impactFactor?.let {
        if (it >= 100f) String.format(Locale.US, "%.0f", it) else String.format(Locale.US, "%.1f", it)
    } ?: ""

    fun formatAmaCitation(): String {
        val authorsPart = if (authorsFormatted.isNotBlank()) "$authorsFormatted. " else ""
        val journalPart = journalIso.ifBlank { journalTitle }
        val citationTail = buildString {
            append(journalPart)
            if (pubDateDisplay.isNotBlank()) append(". $pubDateDisplay")
            if (volumeIssuePages.isNotBlank()) append(";$volumeIssuePages")
            append(".")
            if (doi.isNotBlank()) append(" doi:$doi")
            append(" PMID: $pmid.")
        }
        return "$authorsPart$title $citationTail"
    }

    fun formatMarkdown(): String = buildString {
        appendLine("### $title")
        appendLine("- **Authors:** ${authorsFormatted.ifBlank { "Not listed" }}")
        val ifSuffix = if (impactFactor != null) " (approx. IF ${formatIf()})" else ""
        appendLine("- **Journal:** $journalTitle$ifSuffix — $pubDateDisplay")
        appendLine("- **Evidence:** ${tier.label}")
        appendLine("- **PMID:** [$pmid]($pubMedUrl)")
        if (doiUrl.isNotBlank()) appendLine("- **DOI:** $doiUrl")
        if (pmcId.isNotBlank()) appendLine("- **Open Access:** [$pmcId]($pmcUrl)")
        if (readAt > 0L) {
            val d = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(readAt))
            appendLine("- **Read on:** $d")
        }
        if (userNote.isNotBlank()) {
            appendLine("- **Clinical Note:** $userNote")
        }
    }

    fun formatCsvRow(): String {
        fun escCsv(v: String) = "\"" + v.replace("\"", "\"\"") + "\""
        val readDate = if (readAt > 0L) SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(readAt)) else ""
        return listOf(
            pmid,
            title,
            journalIso.ifBlank { journalTitle },
            formatIf(),
            tier.label,
            pubDateDisplay,
            doi,
            topicSlug,
            subdomainSlug,
            if (isHumanIndexed) "Human" else if (isPreclinicalOnly) "Preclinical" else "Unindexed",
            if (isBookmarked) "Yes" else "No",
            if (isRead) "Yes" else "No",
            readDate,
            userNote,
        ).joinToString(",") { escCsv(it) }
    }

    fun formatRis(): String = buildString {
        fun clean(s: String): String = s.replace(Regex("[\\r\\n]+"), " ").replace(Regex("\\s+"), " ").trim()
        appendLine("TY  - JOUR")
        val cleanedAuthors = authorsFormatted
            .replace(Regex(",?\\s*et\\s+al\\.?$", RegexOption.IGNORE_CASE), "")
            .trim()
        if (cleanedAuthors.isNotBlank()) {
            cleanedAuthors.split(",")
                .map { clean(it) }
                .filter { it.isNotBlank() }
                .forEach { appendLine("AU  - $it") }
        }
        appendLine("TI  - ${clean(title)}")
        val jo = journalIso.ifBlank { journalTitle }
        if (jo.isNotBlank()) appendLine("JO  - ${clean(jo)}")
        if (journalTitle.isNotBlank() && journalTitle != jo) appendLine("JF  - ${clean(journalTitle)}")
        val yearMatch = YEAR_REGEX.find(pubDateDisplay)?.value
            ?: if (pubDateMillis > 0L) SimpleDateFormat("yyyy", Locale.US).format(Date(pubDateMillis)) else ""
        if (yearMatch.isNotBlank()) appendLine("PY  - $yearMatch")
        if (doi.isNotBlank()) appendLine("DO  - ${clean(doi)}")
        if (abstractPlain.isNotBlank()) appendLine("AB  - ${clean(abstractPlain)}")
        appendLine("UR  - $pubMedUrl")
        appendLine("ID  - $pmid")
        if (userNote.isNotBlank()) appendLine("N1  - ${clean(userNote)}")
        appendLine("ER  - ")
    }

    companion object {
        // Basic strict DOI validation to avoid malformed href injection
        private val DOI_REGEX = Regex("^10\\.\\d{4,9}/[-._;()/:A-Z0-9]+$", RegexOption.IGNORE_CASE)
        private val YEAR_REGEX = Regex("\\b(19|20)\\d{2}\\b")
    }
}
