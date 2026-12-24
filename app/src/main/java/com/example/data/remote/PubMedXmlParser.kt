package com.example.data.remote

import android.util.Xml
import com.example.data.local.ArticleEntity
import com.example.data.model.AbstractSection
import com.example.data.model.EvidenceTier
import com.example.data.model.ImpactFactorMap
import com.example.data.model.encodeAbstractSections
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.util.Calendar
import java.util.Locale

object PubMedXmlParser {

    fun parseArticles(
        xml: String,
        topicSlug: String,
        subdomainSlug: String = "",
        fetchedAt: Long = System.currentTimeMillis(),
    ): List<ArticleEntity> {
        if (xml.isBlank()) return emptyList()
        val results = mutableListOf<ArticleEntity>()
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(xml))

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            if (eventType == XmlPullParser.START_TAG && parser.name == "PubmedArticle") {
                parseSingleArticle(parser, topicSlug, subdomainSlug, fetchedAt)?.let { results.add(it) }
            }
            eventType = parser.next()
        }
        return results
    }

    private fun parseSingleArticle(
        parser: XmlPullParser,
        topicSlug: String,
        subdomainSlug: String,
        fetchedAt: Long,
    ): ArticleEntity? {
        var pmid = ""
        var title = ""
        val abstractSections = mutableListOf<AbstractSection>()
        val otherAbstractSections = mutableListOf<AbstractSection>()
        val authors = mutableListOf<String>()
        var journalTitle = ""
        var journalIso = ""
        var volume = ""
        var issue = ""
        var pages = ""
        var pubYear = ""
        var pubMonth = ""
        var pubDay = ""
        var medlineDate = ""
        var articleYear = ""
        var articleMonth = ""
        var articleDay = ""
        var doi = ""
        var pmcId = ""
        val pubTypes = mutableListOf<String>()
        val meshTerms = mutableListOf<String>()
        var hasHumansMesh = false
        var hasAnimalsMesh = false

        var depth = 1
        var inAbstract = false
        var inOtherAbstractEng = false
        var inArticleIdList = false
        var inJournalIssue = false
        var inPubDate = false
        var inArticleDate = false
        var inAuthor = false
        var inMeshHeading = false
        var authorLast = ""
        var authorInitials = ""
        var authorCollective = ""

        while (depth > 0) {
            val event = parser.next()
            when (event) {
                XmlPullParser.START_TAG -> {
                    depth++
                    when (parser.name) {
                        "PMID" -> if (pmid.isEmpty()) pmid = readInnerText(parser).also { depth-- }
                        "ArticleTitle" -> if (title.isEmpty()) title = readMixedContent(parser).also { depth-- }
                        "Abstract" -> inAbstract = true
                        "OtherAbstract" -> {
                            val lang = parser.getAttributeValue(null, "Language").orEmpty().trim()
                            inOtherAbstractEng = lang.isEmpty() || lang.startsWith("en", ignoreCase = true)
                        }
                        "AbstractText" -> {
                            val rawLabel = parser.getAttributeValue(null, "Label").orEmpty().trim()
                            val nlmCategory = parser.getAttributeValue(null, "NlmCategory").orEmpty().trim()
                            val label = when {
                                rawLabel.isNotBlank() -> rawLabel
                                nlmCategory.isNotBlank() && !nlmCategory.equals("UNASSIGNED", ignoreCase = true) -> nlmCategory
                                else -> ""
                            }
                            val text = readMixedContent(parser).also { depth-- }
                            if (text.isNotBlank()) {
                                val section = AbstractSection(label = label, text = text)
                                if (inAbstract) {
                                    abstractSections.add(section)
                                } else if (inOtherAbstractEng) {
                                    otherAbstractSections.add(section)
                                } else if (abstractSections.isEmpty()) {
                                    otherAbstractSections.add(section)
                                }
                            }
                        }
                        "JournalIssue" -> inJournalIssue = true
                        "PubDate" -> if (inJournalIssue) inPubDate = true
                        "ArticleDate" -> if (articleYear.isEmpty()) inArticleDate = true
                        "Year" -> {
                            val v = readInnerText(parser).also { depth-- }
                            if (inArticleDate && articleYear.isEmpty()) articleYear = v
                            else if (inPubDate && pubYear.isEmpty()) pubYear = v
                        }
                        "Month" -> {
                            val v = readInnerText(parser).also { depth-- }
                            if (inArticleDate && articleMonth.isEmpty()) articleMonth = v
                            else if (inPubDate && pubMonth.isEmpty()) pubMonth = v
                        }
                        "Day" -> {
                            val v = readInnerText(parser).also { depth-- }
                            if (inArticleDate && articleDay.isEmpty()) articleDay = v
                            else if (inPubDate && pubDay.isEmpty()) pubDay = v
                        }
                        "MedlineDate" -> if (inPubDate) medlineDate = readInnerText(parser).also { depth-- }
                        "Volume" -> if (inJournalIssue) volume = readInnerText(parser).also { depth-- }
                        "Issue" -> if (inJournalIssue) issue = readInnerText(parser).also { depth-- }
                        "MedlinePgn" -> pages = readInnerText(parser).also { depth-- }
                        "Title" -> if (journalTitle.isEmpty()) journalTitle = readInnerText(parser).also { depth-- }
                        "ISOAbbreviation" -> if (journalIso.isEmpty()) journalIso = readInnerText(parser).also { depth-- }
                        "Author" -> {
                            inAuthor = true
                            authorLast = ""
                            authorInitials = ""
                            authorCollective = ""
                        }
                        "LastName" -> if (inAuthor) authorLast = readInnerText(parser).also { depth-- }
                        "Initials" -> if (inAuthor) authorInitials = readInnerText(parser).also { depth-- }
                        "CollectiveName" -> if (inAuthor) authorCollective = readInnerText(parser).also { depth-- }
                        "PublicationType" -> {
                            val pt = readInnerText(parser).also { depth-- }
                            if (pt.isNotBlank()) pubTypes.add(pt)
                        }
                        "MeshHeading" -> inMeshHeading = true
                        "DescriptorName" -> if (inMeshHeading) {
                            val desc = readInnerText(parser).also { depth-- }
                            if (desc.equals("Humans", ignoreCase = true)) hasHumansMesh = true
                            if (desc.equals("Animals", ignoreCase = true)) hasAnimalsMesh = true
                            if (desc.isNotBlank() && meshTerms.size < 12) meshTerms.add(desc)
                        }
                        "ArticleIdList" -> inArticleIdList = true
                        "ArticleId" -> if (inArticleIdList) {
                            val idType = parser.getAttributeValue(null, "IdType").orEmpty()
                            val v = readInnerText(parser).also { depth-- }
                            when (idType) {
                                "doi" -> if (doi.isEmpty()) doi = v
                                "pmc" -> if (pmcId.isEmpty()) pmcId = v
                            }
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    when (parser.name) {
                        "Abstract" -> inAbstract = false
                        "OtherAbstract" -> inOtherAbstractEng = false
                        "JournalIssue" -> inJournalIssue = false
                        "PubDate" -> inPubDate = false
                        "ArticleDate" -> inArticleDate = false
                        "Author" -> {
                            if (inAuthor) {
                                val formatted = when {
                                    authorLast.isNotBlank() && authorInitials.isNotBlank() -> "$authorLast $authorInitials"
                                    authorLast.isNotBlank() -> authorLast
                                    authorCollective.isNotBlank() -> authorCollective
                                    else -> ""
                                }
                                if (formatted.isNotBlank()) authors.add(formatted)
                            }
                            inAuthor = false
                        }
                        "MeshHeading" -> inMeshHeading = false
                        "ArticleIdList" -> inArticleIdList = false
                    }
                    depth--
                }
                XmlPullParser.END_DOCUMENT -> break
            }
        }

        if (pmid.isBlank() || title.isBlank()) return null

        val cleanTitle = sanitizeControlChars(cleanWhitespace(title)).trimEnd('.')
        val chosenSections = abstractSections.ifEmpty { otherAbstractSections }
        val cleanSections = chosenSections.map {
            AbstractSection(
                label = sanitizeControlChars(it.label),
                text = sanitizeControlChars(it.text),
            )
        }
        val abstractPlain = cleanSections.joinToString(" ") {
            if (it.label.isNotBlank()) "${it.label}: ${it.text}" else it.text
        }.trim()
        val finalYear = articleYear.ifBlank { pubYear }.ifBlank { extractYear(medlineDate) }
        val finalMonth = articleMonth.ifBlank { pubMonth }
        val finalDay = articleDay.ifBlank { pubDay }
        val pubDateDisplay = buildDateDisplay(finalYear, finalMonth, finalDay, medlineDate)
        val pubDateMillis = parseDateMillis(finalYear, finalMonth, finalDay)

        val authorsFormatted = when {
            authors.isEmpty() -> ""
            authors.size <= 6 -> authors.joinToString(", ")
            else -> authors.take(3).joinToString(", ") + ", et al."
        }
        val firstAuthor = authors.firstOrNull().orEmpty()

        val volIssuePages = buildString {
            if (volume.isNotBlank()) append(volume)
            if (issue.isNotBlank()) append("($issue)")
            if (pages.isNotBlank()) {
                if (isNotEmpty()) append(":")
                append(pages)
            }
        }

        val pubTypesRaw = pubTypes.joinToString("|")
        val tier = EvidenceTier.fromPublicationTypes(pubTypesRaw)
        val cleanJournalTitle = sanitizeControlChars(journalTitle.trim())
        val cleanJournalIso = sanitizeControlChars(journalIso.trim().ifBlank { cleanJournalTitle })
        val impactFactor = ImpactFactorMap.lookup(cleanJournalIso, cleanJournalTitle)

        return ArticleEntity(
            pmid = pmid.trim(),
            title = cleanTitle,
            abstractEncoded = encodeAbstractSections(cleanSections),
            abstractPlain = abstractPlain,
            authorsFormatted = sanitizeControlChars(authorsFormatted),
            firstAuthor = sanitizeControlChars(firstAuthor),
            journalTitle = cleanJournalTitle,
            journalIso = cleanJournalIso,
            pubDateDisplay = pubDateDisplay,
            pubDateMillis = pubDateMillis,
            volumeIssuePages = volIssuePages,
            doi = doi.trim(),
            pmcId = pmcId.trim(),
            publicationTypesRaw = pubTypesRaw,
            evidenceTier = tier.name,
            meshTermsCsv = meshTerms.distinct().joinToString("|") { sanitizeControlChars(it) },
            topicSlug = topicSlug,
            subdomainSlug = subdomainSlug,
            impactFactor = impactFactor,
            isCorrespondence = tier.isCorrespondence,
            isHumanIndexed = hasHumansMesh,
            isPreclinicalOnly = hasAnimalsMesh && !hasHumansMesh,
            fetchedAt = fetchedAt,
        )
    }

    private fun readInnerText(parser: XmlPullParser): String {
        val sb = StringBuilder()
        var depth = 1
        while (depth > 0) {
            when (parser.next()) {
                XmlPullParser.TEXT, XmlPullParser.CDSECT -> sb.append(parser.text)
                XmlPullParser.START_TAG -> depth++
                XmlPullParser.END_TAG -> depth--
                XmlPullParser.END_DOCUMENT -> break
            }
        }
        return sb.toString().trim()
    }

    private fun readMixedContent(parser: XmlPullParser): String {
        val sb = StringBuilder()
        var depth = 1
        while (depth > 0) {
            when (parser.next()) {
                XmlPullParser.TEXT, XmlPullParser.CDSECT -> sb.append(parser.text)
                XmlPullParser.START_TAG -> {
                    val tag = parser.name?.lowercase(Locale.US).orEmpty()
                    if (tag == "p" || tag == "br" || tag == "li") sb.append(' ')
                    depth++
                }
                XmlPullParser.END_TAG -> {
                    val tag = parser.name?.lowercase(Locale.US).orEmpty()
                    if (tag == "p" || tag == "li") sb.append(' ')
                    depth--
                }
                XmlPullParser.END_DOCUMENT -> break
            }
        }
        return cleanWhitespace(sb.toString())
    }

    private fun sanitizeControlChars(raw: String): String =
        raw.replace(Regex("[\\u0000-\\u0008\\u000B\\u000C\\u000E-\\u001F]"), "")

    private fun cleanWhitespace(raw: String): String =
        raw.replace(Regex("\\s+"), " ").trim()

    private fun extractYear(raw: String): String =
        Regex("\\b(19|20)\\d{2}\\b").find(raw)?.value.orEmpty()

    private fun parseMonthIndex(raw: String): Int {
        val trimmed = raw.trim().lowercase(Locale.US)
        trimmed.toIntOrNull()?.let { if (it in 1..12) return it - 1 }
        return when {
            trimmed.startsWith("jan") -> 0
            trimmed.startsWith("feb") -> 1
            trimmed.startsWith("mar") -> 2
            trimmed.startsWith("apr") -> 3
            trimmed.startsWith("may") -> 4
            trimmed.startsWith("jun") -> 5
            trimmed.startsWith("jul") -> 6
            trimmed.startsWith("aug") -> 7
            trimmed.startsWith("sep") -> 8
            trimmed.startsWith("oct") -> 9
            trimmed.startsWith("nov") -> 10
            trimmed.startsWith("dec") -> 11
            else -> 0
        }
    }

    private fun monthShortName(monthZeroBased: Int): String {
        val names = arrayOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        return names.getOrElse(monthZeroBased) { "Jan" }
    }

    private fun buildDateDisplay(year: String, month: String, day: String, medlineDate: String): String {
        if (year.isBlank()) return medlineDate.trim()
        return buildString {
            append(year)
            if (month.isNotBlank()) {
                append(" ")
                append(monthShortName(parseMonthIndex(month)))
                day.toIntOrNull()?.let {
                    append(" ")
                    append(it)
                }
            }
        }
    }

    private fun parseDateMillis(year: String, month: String, day: String): Long {
        val y = year.toIntOrNull() ?: return 0L
        val m = if (month.isNotBlank()) parseMonthIndex(month) else 0
        val d = day.toIntOrNull()?.coerceIn(1, 28) ?: 1
        return Calendar.getInstance().apply {
            clear()
            set(y, m, d)
        }.timeInMillis
    }
}
