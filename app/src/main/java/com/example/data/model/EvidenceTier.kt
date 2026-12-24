package com.example.data.model

enum class EvidenceTier(val label: String, val shortLabel: String) {
    GUIDELINE("Practice Guideline", "GUIDELINE"),
    META_ANALYSIS("Meta-Analysis", "META-ANALYSIS"),
    SYSTEMATIC_REVIEW("Systematic Review", "SYS REVIEW"),
    PHASE_III("Phase III Trial", "PHASE III"),
    RCT("Randomized Trial", "RCT"),
    PHASE_II("Phase II Trial", "PHASE II"),
    PHASE_I("Phase I Trial", "PHASE I"),
    REVIEW("Review", "REVIEW"),
    STUDY("Clinical Study", "STUDY"),
    CORRESPONDENCE("Correspondence", "CORRESP.");

    val isCorrespondence: Boolean get() = this == CORRESPONDENCE

    companion object {
        private val correspondenceKeywords = listOf(
            "letter", "comment", "editorial", "erratum", "published erratum",
            "corrigendum", "retraction of publication", "retracted publication",
        )

        fun fromPublicationTypes(rawTypes: String): EvidenceTier {
            val types = rawTypes.lowercase().split("|").map { it.trim() }.filter { it.isNotEmpty() }
            return when {
                types.any { t -> correspondenceKeywords.any { kw -> t == kw || t.contains(kw) } } -> CORRESPONDENCE
                types.any { "guideline" in it || "consensus development" in it } -> GUIDELINE
                types.any { "meta-analysis" in it } -> META_ANALYSIS
                types.any { "systematic review" in it } -> SYSTEMATIC_REVIEW
                types.any { "phase iii" in it } -> PHASE_III
                types.any { "randomized controlled trial" in it } -> RCT
                types.any { "phase ii" in it } -> PHASE_II
                types.any { "phase i" in it } -> PHASE_I
                types.any { "review" in it } -> REVIEW
                else -> STUDY
            }
        }
    }
}

enum class StudyFilter(val label: String, val pubMedClause: String) {
    ALL("All Types", ""),
    RCT_PHASE3("Phase III / RCT", """AND ("randomized controlled trial"[pt] OR "clinical trial, phase iii"[pt])"""),
    EARLY_PHASE("Phase I–II", """AND ("clinical trial, phase i"[pt] OR "clinical trial, phase ii"[pt])"""),
    SYS_REVIEW("Systematic Review", """AND "systematic review"[pt]"""),
    META_ANALYSIS("Meta-Analysis", """AND "meta-analysis"[pt]"""),
    GUIDELINE("Guideline", """AND ("practice guideline"[pt] OR "guideline"[pt])"""),
    REVIEW("Review", """AND "review"[pt]"""),
}

enum class IfFilter(val label: String, val minIf: Float) {
    ANY("Any IF", 0f),
    GE_5("IF ≥ 5", 5f),
    GE_10("IF ≥ 10", 10f),
    GE_20("IF ≥ 20", 20f),
    GE_40("IF ≥ 40", 40f),
}

enum class RelDateWindow(val label: String, val days: Int) {
    D7("7d", 7),
    D14("14d", 14),
    D30("30d", 30),
    D90("90d", 90),
}

data class AbstractSection(
    val label: String,
    val text: String,
)

private const val SECTION_SEP = "\u001E"
private const val FIELD_SEP = "\u001F"

fun encodeAbstractSections(sections: List<AbstractSection>): String =
    sections.joinToString(SECTION_SEP) { "${it.label.replace(FIELD_SEP, " ")}$FIELD_SEP${it.text.replace(FIELD_SEP, " ")}" }

fun decodeAbstractSections(raw: String): List<AbstractSection> {
    if (raw.isBlank()) return emptyList()
    return raw.split(SECTION_SEP).mapNotNull { entry ->
        val parts = entry.split(FIELD_SEP, limit = 2)
        when (parts.size) {
            2 -> if (parts[1].isNotBlank()) AbstractSection(parts[0].trim(), parts[1].trim()) else null
            1 -> if (parts[0].isNotBlank()) AbstractSection("", parts[0].trim()) else null
            else -> null
        }
    }
}
