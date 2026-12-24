package com.example

import com.example.data.model.EvidenceTier
import com.example.data.model.ImpactFactorMap
import com.example.data.remote.PubMedXmlParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PubMedXmlParserTest {

    @Test
    fun parsesPhaseThreeOncologyStructuredAbstractAndHumanMesh() {
        val xml = """
            <PubmedArticleSet>
              <PubmedArticle>
                <MedlineCitation>
                  <PMID>41234567</PMID>
                  <Article>
                    <Journal>
                      <JournalIssue><Volume>44</Volume><Issue>2</Issue><PubDate><Year>2026</Year><Month>Dec</Month></PubDate></JournalIssue>
                      <Title>Journal of clinical oncology : official journal of the American Society of Clinical Oncology</Title>
                      <ISOAbbreviation>J Clin Oncol</ISOAbbreviation>
                    </Journal>
                    <ArticleTitle>Osimertinib plus <i>chemotherapy</i><sup>1</sup> in EGFR-mutant NSCLC.</ArticleTitle>
                    <Pagination><MedlinePgn>110-122</MedlinePgn></Pagination>
                    <Abstract>
                      <AbstractText Label="PURPOSE">Patients with <i>EGFR</i>-mutant NSCLC received combination therapy.</AbstractText>
                      <AbstractText NlmCategory="RESULTS">Median PFS improved with HR 0.62<br/>p&lt;0.001.</AbstractText>
                    </Abstract>
                    <PublicationTypeList>
                      <PublicationType>Clinical Trial, Phase III</PublicationType>
                      <PublicationType>Randomized Controlled Trial</PublicationType>
                    </PublicationTypeList>
                  </Article>
                  <MeshHeadingList>
                    <MeshHeading><DescriptorName>Humans</DescriptorName></MeshHeading>
                    <MeshHeading><DescriptorName>Carcinoma, Non-Small-Cell Lung</DescriptorName></MeshHeading>
                  </MeshHeadingList>
                </MedlineCitation>
              </PubmedArticle>
            </PubmedArticleSet>
        """.trimIndent()

        val articles = PubMedXmlParser.parseArticles(xml, topicSlug = "tho")
        assertEquals(1, articles.size)
        val a = articles.first()
        assertEquals("41234567", a.pmid)
        assertEquals("Osimertinib plus chemotherapy1 in EGFR-mutant NSCLC", a.title)
        assertEquals(EvidenceTier.PHASE_III, a.tier)
        assertTrue(a.isHumanIndexed)
        assertFalse(a.isPreclinicalOnly)
        assertEquals(2, a.abstractSections.size)
        assertEquals("PURPOSE", a.abstractSections[0].label)
        assertEquals("Patients with EGFR-mutant NSCLC received combination therapy.", a.abstractSections[0].text)
        assertEquals("RESULTS", a.abstractSections[1].label)
        assertEquals("Median PFS improved with HR 0.62 p<0.001.", a.abstractSections[1].text)
        assertTrue(a.abstractPlain.contains("RESULTS: Median PFS improved with HR 0.62 p<0.001."))
        assertNotNull(a.impactFactor)
        assertEquals(45.3f, a.impactFactor!!, 0.01f)
    }

    @Test
    fun distinguishesPreclinicalCorrelativeAndUnindexedAheadOfPrintRecords() {
        val fillerMesh = (1..14).joinToString("") {
            "<MeshHeading><DescriptorName>Descriptor $it</DescriptorName></MeshHeading>"
        }
        val xml = """
            <PubmedArticleSet>
              <PubmedArticle>
                <MedlineCitation>
                  <PMID>51000001</PMID>
                  <Article>
                    <Journal><Title>Nature Cancer</Title><ISOAbbreviation>Nat Cancer</ISOAbbreviation></Journal>
                    <ArticleTitle>Syngeneic murine checkpoint blockade model.</ArticleTitle>
                    <PublicationTypeList><PublicationType>Journal Article</PublicationType></PublicationTypeList>
                  </Article>
                  <MeshHeadingList>
                    $fillerMesh
                    <MeshHeading><DescriptorName>Animals</DescriptorName></MeshHeading>
                    <MeshHeading><DescriptorName>Mice</DescriptorName></MeshHeading>
                  </MeshHeadingList>
                </MedlineCitation>
              </PubmedArticle>
              <PubmedArticle>
                <MedlineCitation>
                  <PMID>51000002</PMID>
                  <Article>
                    <Journal><Title>Blood</Title><ISOAbbreviation>Blood</ISOAbbreviation></Journal>
                    <ArticleTitle>Human CAR-T trial with murine correlative xenograft validation.</ArticleTitle>
                    <PublicationTypeList><PublicationType>Clinical Trial, Phase II</PublicationType></PublicationTypeList>
                  </Article>
                  <MeshHeadingList>
                    $fillerMesh
                    <MeshHeading><DescriptorName>Animals</DescriptorName></MeshHeading>
                    <MeshHeading><DescriptorName>Humans</DescriptorName></MeshHeading>
                  </MeshHeadingList>
                </MedlineCitation>
              </PubmedArticle>
              <PubmedArticle>
                <MedlineCitation>
                  <PMID>51000003</PMID>
                  <Article>
                    <Journal><Title>The Lancet. Oncology</Title><ISOAbbreviation>Lancet Oncol</ISOAbbreviation></Journal>
                    <ArticleTitle>Ahead-of-print phase II trial awaiting MeSH indexing.</ArticleTitle>
                    <PublicationTypeList><PublicationType>Clinical Trial, Phase II</PublicationType></PublicationTypeList>
                  </Article>
                </MedlineCitation>
              </PubmedArticle>
            </PubmedArticleSet>
        """.trimIndent()

        val articles = PubMedXmlParser.parseArticles(xml, topicSlug = "hem-l")
        assertEquals(3, articles.size)

        val preclinical = articles[0]
        assertFalse(preclinical.isHumanIndexed)
        assertTrue(preclinical.isPreclinicalOnly)

        val correlative = articles[1]
        assertEquals(EvidenceTier.PHASE_II, correlative.tier)
        assertTrue(correlative.isHumanIndexed)
        assertFalse(correlative.isPreclinicalOnly)
        assertEquals(21.0f, ImpactFactorMap.lookup("Blood", "Blood")!!, 0.01f)

        val unindexed = articles[2]
        assertEquals(EvidenceTier.PHASE_II, unindexed.tier)
        assertFalse(unindexed.isHumanIndexed)
        assertFalse(unindexed.isPreclinicalOnly)
        assertEquals(51.1f, unindexed.impactFactor!!, 0.01f)
    }

    @Test
    fun fallsBackToOtherAbstractEnglishAndHandlesNoAbstractRecord() {
        val xml = """
            <PubmedArticleSet>
              <PubmedArticle>
                <MedlineCitation>
                  <PMID>22222222</PMID>
                  <Article>
                    <Journal><Title>Lancet (London, England)</Title><ISOAbbreviation>Lancet</ISOAbbreviation></Journal>
                    <ArticleTitle>Short Lancet Oncology comment without abstract.</ArticleTitle>
                    <PublicationTypeList><PublicationType>Journal Article</PublicationType></PublicationTypeList>
                  </Article>
                </MedlineCitation>
              </PubmedArticle>
              <PubmedArticle>
                <MedlineCitation>
                  <PMID>33333333</PMID>
                  <Article>
                    <Journal><Title>The Lancet. Oncology</Title><ISOAbbreviation>Lancet Oncol</ISOAbbreviation></Journal>
                    <ArticleTitle>Article with plain language OtherAbstract.</ArticleTitle>
                  </Article>
                  <OtherAbstract Language="eng">
                    <AbstractText><![CDATA[Verbatim English summary text.]]></AbstractText>
                  </OtherAbstract>
                </MedlineCitation>
              </PubmedArticle>
            </PubmedArticleSet>
        """.trimIndent()

        val articles = PubMedXmlParser.parseArticles(xml, topicSlug = "br")
        assertEquals(2, articles.size)
        assertEquals("", articles[0].abstractPlain)
        assertEquals("Verbatim English summary text.", articles[1].abstractPlain)
        assertEquals(1, articles[1].abstractSections.size)
    }
}
