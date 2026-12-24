package com.example.data.model

data class JournalEntry(
    val displayName: String,
    val titleAbbrev: String,
    val approxIf: Float,
)

data class JournalGroup(
    val id: String,
    val label: String,
    val shortLabel: String,
    val defaultDomainSlug: String,
    val needsOncoScope: Boolean,
    val journals: List<JournalEntry>,
)

/**
 * Curated human-focused oncology & malignant haematology journal catalog (6 groups, 39 journals).
 * Prioritizes clinical trial, guideline, and practice-changing literature over bench-only titles.
 */
object JournalCatalog {
    // Applied optionally when syncing broad general high-impact journals so hits stay oncology-relevant
    private const val ONCO_SCOPE_CLAUSE =
        """("neoplasms"[MH] OR "medical oncology"[MH] OR "hematologic neoplasms"[MH] OR "lymphoma"[MH] OR "leukemia"[MH] OR "multiple myeloma"[MH] OR "melanoma"[MH] OR "carcinoma"[MH] OR "sarcoma"[MH] OR "cancer"[tiab] OR "oncology"[tiab])"""

    // Excludes pure animal/cell-line studies while retaining human trials with correlative preclinical data
    const val HUMAN_EVIDENCE_CLAUSE =
        """("humans"[MH] NOT ("animals"[MH] NOT "humans"[MH]))"""

    val groups: List<JournalGroup> = listOf(
        JournalGroup(
            id = "general",
            label = "General High-Impact",
            shortLabel = "High-Impact",
            defaultDomainSlug = "tho",
            needsOncoScope = true,
            journals = listOf(
                JournalEntry("NEJM", "N Engl J Med", 96.2f),
                JournalEntry("Lancet", "Lancet", 98.4f),
                JournalEntry("JAMA", "JAMA", 63.1f),
                JournalEntry("BMJ", "BMJ", 39.0f),
                JournalEntry("Nature Medicine", "Nat Med", 87.2f),
                JournalEntry("Ann Intern Med", "Ann Intern Med", 21.4f),
                JournalEntry("JAMA Intern Med", "JAMA Intern Med", 22.5f),
            ),
        ),
        JournalGroup(
            id = "flagship",
            label = "Flagship Clinical Oncology",
            shortLabel = "Flagship",
            defaultDomainSlug = "br",
            needsOncoScope = false,
            journals = listOf(
                JournalEntry("J Clin Oncol", "J Clin Oncol", 45.3f),
                JournalEntry("Lancet Oncology", "Lancet Oncol", 51.1f),
                JournalEntry("Annals of Oncology", "Ann Oncol", 51.8f),
                JournalEntry("JAMA Oncology", "JAMA Oncol", 28.4f),
                JournalEntry("Nat Rev Clin Oncol", "Nat Rev Clin Oncol", 81.1f),
                JournalEntry("CA Cancer J Clin", "CA Cancer J Clin", 254.7f),
                JournalEntry("ESMO Open", "ESMO Open", 7.1f),
                JournalEntry("JNCI", "J Natl Cancer Inst", 12.9f),
            ),
        ),
        JournalGroup(
            id = "translational",
            label = "Translational & Immuno-Oncology",
            shortLabel = "Immuno/Trans",
            defaultDomainSlug = "mel",
            needsOncoScope = false,
            journals = listOf(
                JournalEntry("Cancer Discovery", "Cancer Discov", 29.7f),
                JournalEntry("Clin Cancer Res", "Clin Cancer Res", 11.5f),
                JournalEntry("J Immunother Cancer", "J Immunother Cancer", 10.3f),
                JournalEntry("Eur J Cancer", "Eur J Cancer", 8.4f),
                JournalEntry("Br J Cancer", "Br J Cancer", 9.1f),
                JournalEntry("Cancer", "Cancer", 6.9f),
            ),
        ),
        JournalGroup(
            id = "subspecialty",
            label = "Organ-Site & Subspecialty",
            shortLabel = "Organ-Site",
            defaultDomainSlug = "gi",
            needsOncoScope = false,
            journals = listOf(
                JournalEntry("J Thorac Oncol", "J Thorac Oncol", 21.0f),
                JournalEntry("Lung Cancer", "Lung Cancer", 5.3f),
                JournalEntry("The Breast", "Breast", 5.7f),
                JournalEntry("Gynecol Oncol", "Gynecol Oncol", 4.7f),
                JournalEntry("Eur Urol", "Eur Urol", 25.3f),
                JournalEntry("J Neurooncol", "J Neurooncol", 3.2f),
                JournalEntry("Neuro-Oncology", "Neuro Oncol", 16.4f),
                JournalEntry("Oral Oncology", "Oral Oncol", 4.0f),
            ),
        ),
        JournalGroup(
            id = "haematology",
            label = "Haematology & Cellular Therapy",
            shortLabel = "Haem",
            defaultDomainSlug = "hem-l",
            needsOncoScope = false,
            journals = listOf(
                JournalEntry("Blood", "Blood", 21.0f),
                JournalEntry("Lancet Haematol", "Lancet Haematol", 15.4f),
                JournalEntry("J Hematol Oncol", "J Hematol Oncol", 29.5f),
                JournalEntry("Leukemia", "Leukemia", 12.8f),
                JournalEntry("Am J Hematol", "Am J Hematol", 10.1f),
                JournalEntry("Blood Advances", "Blood Adv", 7.4f),
            ),
        ),
        JournalGroup(
            id = "radiation",
            label = "Radiation & Supportive Care",
            shortLabel = "Rad/Supp",
            defaultDomainSlug = "hnc",
            needsOncoScope = false,
            journals = listOf(
                JournalEntry("IJROBP (Red Journal)", "Int J Radiat Oncol Biol Phys", 6.4f),
                JournalEntry("Radiother Oncol", "Radiother Oncol", 5.7f),
                JournalEntry("Support Care Cancer", "Support Care Cancer", 2.8f),
                JournalEntry("J Pain Symptom Manage", "J Pain Symptom Manage", 3.2f),
            ),
        ),
    )

    val allJournals: List<JournalEntry> = groups.flatMap { it.journals }

    fun groupById(id: String?): JournalGroup? =
        if (id == null) null else groups.firstOrNull { it.id == id }

    fun findGroupForJournal(titleAbbrev: String): JournalGroup? =
        groups.firstOrNull { g -> g.journals.any { it.titleAbbrev == titleAbbrev } }

    fun findJournalByAbbrev(titleAbbrev: String?): JournalEntry? =
        if (titleAbbrev == null) null else allJournals.firstOrNull { it.titleAbbrev == titleAbbrev }

    fun matchesJournal(journalIso: String, journalTitle: String, titleAbbrev: String): Boolean {
        val normIso = normalize(journalIso)
        val normTitle = normalize(journalTitle)
        val strippedIso = stripParens(normIso)
        val normTa = normalize(titleAbbrev)
        val strippedTa = stripParens(normTa)
        return normIso == normTa || strippedIso == strippedTa || normTitle == normTa ||
            (strippedTa.length >= 6 && normTitle.contains(strippedTa))
    }

    fun matchesSelected(journalIso: String, journalTitle: String, selectedTas: Set<String>): Boolean {
        if (selectedTas.isEmpty()) return true
        return selectedTas.any { ta -> matchesJournal(journalIso, journalTitle, ta) }
    }

    fun buildJournalQuery(entry: JournalEntry, oncoScopeOnly: Boolean = false): String {
        val group = findGroupForJournal(entry.titleAbbrev)
        val taClause = "\"${entry.titleAbbrev}\"[ta]"
        return if (oncoScopeOnly && group?.needsOncoScope == true) {
            "($taClause) AND $ONCO_SCOPE_CLAUSE"
        } else {
            taClause
        }
    }

    fun buildGroupQuery(group: JournalGroup, oncoScopeOnly: Boolean = false): String {
        val taUnion = group.journals.joinToString(" OR ") { "\"${it.titleAbbrev}\"[ta]" }
        return if (oncoScopeOnly && group.needsOncoScope) {
            "($taUnion) AND $ONCO_SCOPE_CLAUSE"
        } else {
            "($taUnion)"
        }
    }

    fun buildMultiJournalQuery(titleAbbrevs: Collection<String>, oncoScopeOnly: Boolean = false): String {
        val taUnion = titleAbbrevs.distinct().sorted().joinToString(" OR ") { "\"$it\"[ta]" }
        if (taUnion.isBlank()) return ""
        val hasGeneral = titleAbbrevs.any { findGroupForJournal(it)?.needsOncoScope == true }
        return if (oncoScopeOnly && hasGeneral) {
            "($taUnion) AND $ONCO_SCOPE_CLAUSE"
        } else {
            "($taUnion)"
        }
    }

    private fun normalize(raw: String): String =
        raw.lowercase().replace(".", "").replace(Regex("\\s+"), " ").trim()

    private fun stripParens(raw: String): String =
        raw.replace(Regex("\\s*\\([^)]+\\)$"), "").trim()
}
