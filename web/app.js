/* Oncology Brigest v1.0 — Zero-Build Progressive Web App (Safari & Chrome)
 * Verbatim NCBI PubMed E-utilities reader with offline cache, human-only filtering,
 * 10 tumour streams, 39-journal shelf, and iOS/Android home screen support.
 */
(function () {
  "use strict";

  const DATA = window.ONCO_DATA;
  const EUTILS = "https://eutils.ncbi.nlm.nih.gov/entrez/eutils";
  const STORAGE_KEY = "onco_brigest_web_v1";
  const DOI_REGEX = /^10\.\d{4,9}\/[-._;()/:A-Z0-9]+$/i;
  const MAX_ARTICLES_STORED = 800;

  const ICONS = {
    digest: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M4 6h16M4 12h10M4 18h14"/></svg>',
    journals: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/><path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/></svg>',
    library: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M19 21l-7-5-7 5V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2z"/></svg>',
    streams: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-4 0v-.09a1.65 1.65 0 0 0-1-1.51 1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1 0-4h.09a1.65 1.65 0 0 0 1.51-1 1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33h.01a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82v.01a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z"/></svg>',
    sync: '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><polyline points="23 4 23 10 17 10"/><polyline points="1 20 1 14 7 14"/><path d="M3.51 9a9 9 0 0 1 14.85-3.36L23 10M1 14l4.64 4.36A9 9 0 0 0 20.49 15"/></svg>',
    search: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>',
    filter: '<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="4" y1="21" x2="4" y2="14"/><line x1="4" y1="10" x2="4" y2="3"/><line x1="12" y1="21" x2="12" y2="12"/><line x1="12" y1="8" x2="12" y2="3"/><line x1="20" y1="21" x2="20" y2="16"/><line x1="20" y1="12" x2="20" y2="3"/><line x1="1" y1="14" x2="7" y2="14"/><line x1="9" y1="8" x2="15" y2="8"/><line x1="17" y1="16" x2="23" y2="16"/></svg>',
    bookmark: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M19 21l-7-5-7 5V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2z"/></svg>',
    bookmarkFilled: '<svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M19 21l-7-5-7 5V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2z"/></svg>',
    check: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><polyline points="20 6 9 17 4 12"/></svg>',
    close: '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>',
    info: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><line x1="12" y1="16" x2="12" y2="12"/><line x1="12" y1="8" x2="12.01" y2="8"/></svg>',
    chevDown: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="6 9 12 15 18 9"/></svg>',
    chevUp: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="18 15 12 9 6 15"/></svg>',
    external: '<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6"/><polyline points="15 3 21 3 21 9"/><line x1="10" y1="14" x2="21" y2="3"/></svg>',
    share: '<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M4 12v8a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-8"/><polyline points="16 6 12 2 8 6"/><line x1="12" y1="2" x2="12" y2="15"/></svg>',
    trash: '<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="3 6 5 6 21 6"/><path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"/><path d="M10 11v6M14 11v6"/></svg>',
  };

  const DEFAULT_STATE = {
    tab: "digest",
    activeStream: null, // null = All Streams
    activeSubstream: null,
    searchQuery: "",
    studyFilter: "ALL",
    ifFilter: "ANY",
    dateWindow: "D30",
    hideCorrespondence: true,
    humanEvidenceOnly: true,
    journalOncoScopeOnly: false,
    themeMode: "system", // light | dark | system
    fontScale: 1.0,
    selectedJournals: ["J Clin Oncol", "Lancet Oncol", "Ann Oncol", "N Engl J Med", "Blood"],
    expandedJournalGroups: { flagship: true, general: true, haematology: true },
    journalSearch: "",
    libraryTab: "saved", // saved | read
    customStreams: [],
    articles: {}, // pmid -> article
    audits: {}, // key -> audit object
    lastSyncedAt: 0,
  };

  let state = loadState();
  let isSyncing = false;
  let syncLabel = "";
  let syncError = "";
  let journalTotalHits = 0;
  let journalFetchedCount = 0;
  let modal = null; // null | { type: 'reader', pmid } | { type: 'filter' } | { type: 'audit' }
  let toastTimer = null;
  let mediaDark = window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)");

  function loadState() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) return cloneDefault();
      const parsed = JSON.parse(raw);
      return Object.assign(cloneDefault(), parsed, {
        selectedJournals: Array.isArray(parsed.selectedJournals) ? parsed.selectedJournals : DEFAULT_STATE.selectedJournals.slice(),
        expandedJournalGroups: parsed.expandedJournalGroups || Object.assign({}, DEFAULT_STATE.expandedJournalGroups),
        customStreams: Array.isArray(parsed.customStreams) ? parsed.customStreams : [],
        articles: parsed.articles && typeof parsed.articles === "object" ? parsed.articles : {},
        audits: parsed.audits && typeof parsed.audits === "object" ? parsed.audits : {},
      });
    } catch (_) {
      return cloneDefault();
    }
  }

  function cloneDefault() {
    return JSON.parse(JSON.stringify(DEFAULT_STATE));
  }

  function saveState() {
    try {
      pruneForQuota();
      localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch (_) {
      // Drop oldest unbookmarked articles if storage quota is tight (e.g. Safari private mode)
      const list = Object.values(state.articles)
        .filter((a) => !a.isBookmarked && !a.isRead)
        .sort((a, b) => (a.fetchedAt || 0) - (b.fetchedAt || 0));
      list.slice(0, Math.ceil(list.length / 2)).forEach((a) => delete state.articles[a.pmid]);
      try {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
      } catch (__) { /* ignore */ }
    }
  }

  function pruneForQuota() {
    const all = Object.values(state.articles);
    if (all.length <= MAX_ARTICLES_STORED) return;
    const removable = all
      .filter((a) => !a.isBookmarked && !a.isRead)
      .sort((a, b) => (a.fetchedAt || 0) - (b.fetchedAt || 0));
    const excess = all.length - MAX_ARTICLES_STORED;
    removable.slice(0, excess).forEach((a) => delete state.articles[a.pmid]);
  }

  function escapeHtml(str) {
    return String(str == null ? "" : str)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function isDarkActive() {
    if (state.themeMode === "dark") return true;
    if (state.themeMode === "light") return false;
    return !!(mediaDark && mediaDark.matches);
  }

  function applyThemeAndScale() {
    const dark = isDarkActive();
    document.documentElement.setAttribute("data-theme", dark ? "dark" : "light");
    document.documentElement.style.setProperty("--reader-scale", String(state.fontScale || 1));
    const accent = getStreamAccent(state.activeStream, dark);
    document.documentElement.style.setProperty("--active-accent", accent);
  }

  function getStreamAccent(slug, dark) {
    const pair = DATA.STREAM_ACCENTS[slug];
    if (!pair) return dark ? "#D49AC6" : "#6B2D5C";
    return dark ? pair.dark : pair.light;
  }

  function allStreams() {
    return DATA.TUMOUR_STREAMS.concat(state.customStreams || []);
  }

  function getStreamBySlug(slug) {
    return allStreams().find((s) => s.slug === slug) || null;
  }

  function showToast(msg) {
    const root = document.getElementById("toast-root");
    if (!root) return;
    root.innerHTML = `<div class="toast">${escapeHtml(msg)}</div>`;
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => {
      root.innerHTML = "";
    }, 2800);
  }

  function classifyEvidenceTier(pubTypes) {
    const corr = ["letter", "comment", "editorial", "erratum", "published erratum", "corrigendum", "retraction of publication", "retracted publication"];
    const lower = pubTypes.map((t) => t.toLowerCase().trim()).filter(Boolean);
    if (lower.some((t) => corr.some((kw) => t === kw || t.includes(kw)))) return { id: "CORRESPONDENCE", label: "Practice Note", shortLabel: "CORRESP.", isCorr: true };
    if (lower.some((t) => t.includes("guideline") || t.includes("consensus development"))) return { id: "GUIDELINE", label: "Practice Guideline", shortLabel: "GUIDELINE", isCorr: false };
    if (lower.some((t) => t.includes("meta-analysis"))) return { id: "META_ANALYSIS", label: "Meta-Analysis", shortLabel: "META-ANALYSIS", isCorr: false };
    if (lower.some((t) => t.includes("systematic review"))) return { id: "SYSTEMATIC_REVIEW", label: "Systematic Review", shortLabel: "SYS REVIEW", isCorr: false };
    if (lower.some((t) => t.includes("phase iii"))) return { id: "PHASE_III", label: "Phase III Trial", shortLabel: "PHASE III", isCorr: false };
    if (lower.some((t) => t.includes("randomized controlled trial"))) return { id: "RCT", label: "Randomized Trial", shortLabel: "RCT", isCorr: false };
    if (lower.some((t) => t.includes("phase ii"))) return { id: "PHASE_II", label: "Phase II Trial", shortLabel: "PHASE II", isCorr: false };
    if (lower.some((t) => t.includes("phase i"))) return { id: "PHASE_I", label: "Phase I Trial", shortLabel: "PHASE I", isCorr: false };
    if (lower.some((t) => t.includes("review"))) return { id: "REVIEW", label: "Review", shortLabel: "REVIEW", isCorr: false };
    return { id: "STUDY", label: "Clinical Study", shortLabel: "STUDY", isCorr: false };
  }

  function cleanText(el) {
    return (el ? el.textContent || "" : "").replace(/\s+/g, " ").trim();
  }

  function parsePubDate(articleNode) {
    const pubDate = articleNode.querySelector("Journal > JournalIssue > PubDate");
    const year = cleanText(pubDate && pubDate.querySelector("Year"));
    const month = cleanText(pubDate && pubDate.querySelector("Month"));
    const day = cleanText(pubDate && pubDate.querySelector("Day"));
    const medline = cleanText(pubDate && pubDate.querySelector("MedlineDate"));
    const display = [year, month, day].filter(Boolean).join(" ") || medline || "";
    const monthMap = { jan: 0, feb: 1, mar: 2, apr: 3, may: 4, jun: 5, jul: 6, aug: 7, sep: 8, oct: 9, nov: 10, dec: 11 };
    const yrMatch = (year || medline).match(/\b(19|20)\d{2}\b/);
    let millis = 0;
    if (yrMatch) {
      const y = parseInt(yrMatch[0], 10);
      const mKey = month.slice(0, 3).toLowerCase();
      const m = monthMap[mKey] != null ? monthMap[mKey] : (parseInt(month, 10) ? parseInt(month, 10) - 1 : 0);
      const d = parseInt(day, 10) || 1;
      millis = Date.UTC(y, Math.max(0, Math.min(11, m)), Math.max(1, Math.min(31, d)));
    }
    return { display, millis };
  }

  function parsePubMedXml(xmlText, topicSlug, substreamSlug) {
    const doc = new DOMParser().parseFromString(xmlText, "text/xml");
    const nodes = Array.from(doc.querySelectorAll("PubmedArticle"));
    const out = [];
    const now = Date.now();

    for (const node of nodes) {
      const pmid = cleanText(node.querySelector("MedlineCitation > PMID"));
      if (!pmid) continue;
      const articleNode = node.querySelector("MedlineCitation > Article");
      if (!articleNode) continue;

      const rawTitle = cleanText(articleNode.querySelector("ArticleTitle")).replace(/\.$/, "");
      const journalTitle = cleanText(articleNode.querySelector("Journal > Title"));
      const journalIso = cleanText(articleNode.querySelector("Journal > ISOAbbreviation")) || journalTitle;
      const volume = cleanText(articleNode.querySelector("Journal > JournalIssue > Volume"));
      const issue = cleanText(articleNode.querySelector("Journal > JournalIssue > Issue"));
      const pages = cleanText(articleNode.querySelector("Pagination > MedlinePgn"));
      const volIssuePages = [volume ? (issue ? `${volume}(${issue})` : volume) : "", pages].filter(Boolean).join(":");
      const { display: pubDateDisplay, millis: pubDateMillis } = parsePubDate(articleNode);

      // Authors
      const authorNodes = Array.from(articleNode.querySelectorAll("AuthorList > Author"));
      const names = authorNodes.map((au) => {
        const last = cleanText(au.querySelector("LastName"));
        const init = cleanText(au.querySelector("Initials"));
        const coll = cleanText(au.querySelector("CollectiveName"));
        return last ? `${last} ${init}`.trim() : coll;
      }).filter(Boolean);
      const authorsFormatted = names.length > 6 ? `${names.slice(0, 6).join(", ")}, et al.` : names.join(", ");

      // Abstract (verbatim) with English OtherAbstract fallback
      const absNodes = Array.from(articleNode.querySelectorAll("Abstract > AbstractText"));
      let sections = absNodes.map((el) => ({
        label: (el.getAttribute("Label") || el.getAttribute("NlmCategory") || "").trim(),
        text: cleanText(el),
      })).filter((s) => s.text);

      if (!sections.length) {
        const otherEng = Array.from(node.querySelectorAll("MedlineCitation > OtherAbstract"))
          .find((el) => (el.getAttribute("Language") || "").toLowerCase() === "eng");
        if (otherEng) {
          sections = Array.from(otherEng.querySelectorAll("AbstractText")).map((el) => ({
            label: (el.getAttribute("Label") || el.getAttribute("NlmCategory") || "").trim(),
            text: cleanText(el),
          })).filter((s) => s.text);
        }
      }
      const abstractPlain = sections.map((s) => (s.label ? `${s.label}: ${s.text}` : s.text)).join("\n\n");

      // IDs
      const idNodes = Array.from(node.querySelectorAll("PubmedData > ArticleIdList > ArticleId"));
      const doi = cleanText(idNodes.find((el) => el.getAttribute("IdType") === "doi"));
      const pmcId = cleanText(idNodes.find((el) => el.getAttribute("IdType") === "pmc"));

      // Publication types
      const pubTypes = Array.from(articleNode.querySelectorAll("PublicationTypeList > PublicationType")).map(cleanText).filter(Boolean);
      const tier = classifyEvidenceTier(pubTypes);

      // Scan ALL MeSH descriptors for Humans / Animals before capping display chips to 12
      const descriptorNodes = Array.from(node.querySelectorAll("MeshHeadingList > MeshHeading > DescriptorName"));
      let hasHumans = false;
      let hasAnimals = false;
      const meshDisplay = [];
      for (const dn of descriptorNodes) {
        const name = cleanText(dn);
        if (!name) continue;
        const low = name.toLowerCase();
        if (low === "humans") hasHumans = true;
        if (low === "animals") hasAnimals = true;
        if (meshDisplay.length < 12) meshDisplay.push(name);
      }

      const prev = state.articles[pmid];
      out.push({
        pmid,
        title: rawTitle || `PubMed Record ${pmid}`,
        sections,
        abstractPlain,
        authorsFormatted,
        journalTitle,
        journalIso,
        pubDateDisplay,
        pubDateMillis,
        volIssuePages,
        doi,
        pmcId,
        pubTypes,
        tierId: tier.id,
        tierLabel: tier.label,
        tierShort: tier.shortLabel,
        isCorrespondence: tier.isCorr,
        meshTerms: meshDisplay,
        isHumanIndexed: hasHumans,
        isPreclinicalOnly: hasAnimals && !hasHumans,
        impactFactor: DATA.lookupImpactFactor(journalIso, journalTitle),
        topicSlug: prev && prev.topicSlug ? prev.topicSlug : topicSlug,
        subdomainSlug: prev && prev.subdomainSlug ? prev.subdomainSlug : (substreamSlug || ""),
        isBookmarked: prev ? !!prev.isBookmarked : false,
        isRead: prev ? !!prev.isRead : false,
        readAt: prev ? prev.readAt || 0 : 0,
        userNote: prev ? prev.userNote || "" : "",
        fetchedAt: now,
      });
    }
    return out;
  }

  function buildDigestQuery() {
    const stream = getStreamBySlug(state.activeStream);
    const substream = stream && state.activeSubstream
      ? (stream.substreams || []).find((ss) => ss.slug === state.activeSubstream)
      : null;

    let core;
    if (substream) {
      core = substream.query;
    } else if (stream) {
      core = stream.broadQuery;
    } else {
      core = "(" + DATA.TUMOUR_STREAMS.map((s) => s.broadQuery).join(" OR ") + ")";
    }

    const parts = [core];
    if (state.humanEvidenceOnly) parts.push(DATA.HUMAN_EVIDENCE_CLAUSE);
    const sf = DATA.STUDY_FILTERS.find((f) => f.id === state.studyFilter);
    if (sf && sf.clause) parts.push(sf.clause);
    if (state.hideCorrespondence) {
      parts.push('NOT ("letter"[pt] OR "editorial"[pt] OR "comment"[pt] OR "erratum"[pt])');
    }
    return parts.join(" AND ").replace(/\bAND\s+AND\b/g, "AND").replace(/\bAND\s+NOT\b/g, "NOT");
  }

  function buildJournalQuery(journalAbbrevs) {
    const taUnion = journalAbbrevs.map((ta) => `"${ta}"[ta]`).join(" OR ");
    if (!taUnion) return "";
    const parts = [`(${taUnion})`];
    const hasGeneral = journalAbbrevs.some((ta) => {
      const g = DATA.JOURNAL_GROUPS.find((grp) => grp.journals.some((j) => j.titleAbbrev === ta));
      return g && g.needsOncoScope;
    });
    if (state.journalOncoScopeOnly && hasGeneral) parts.push(DATA.ONCO_SCOPE_CLAUSE);
    if (state.humanEvidenceOnly) parts.push(DATA.HUMAN_EVIDENCE_CLAUSE);
    return parts.join(" AND ");
  }

  async function runPubMedFetch({ term, retstart = 0, retmax = 35, topicSlug = "tho", substreamSlug = "", auditKey = "digest" }) {
    const dw = DATA.DATE_WINDOWS.find((w) => w.id === state.dateWindow) || DATA.DATE_WINDOWS[2];
    const searchUrl = `${EUTILS}/esearch.fcgi?db=pubmed&retmode=json&sort=pub+date&reldate=${dw.days}&datetype=pdat&retstart=${retstart}&retmax=${retmax}&tool=OncoBrigestWeb&term=${encodeURIComponent(term)}`;
    const sResp = await fetch(searchUrl);
    if (!sResp.ok) throw new Error(`PubMed search failed (${sResp.status})`);
    const sJson = await sResp.json();
    const res = sJson && sJson.esearchresult;
    if (!res) throw new Error("Unexpected PubMed response");

    const totalHits = parseInt(res.count || "0", 10) || 0;
    const idList = Array.isArray(res.idlist) ? res.idlist : [];
    let fetched = 0;

    if (idList.length > 0) {
      const fetchUrl = `${EUTILS}/efetch.fcgi?db=pubmed&retmode=xml&tool=OncoBrigestWeb&id=${idList.join(",")}`;
      const fResp = await fetch(fetchUrl);
      if (!fResp.ok) throw new Error(`PubMed abstract fetch failed (${fResp.status})`);
      const xmlText = await fResp.text();
      const parsed = parsePubMedXml(xmlText, topicSlug, substreamSlug);
      parsed.forEach((a) => {
        state.articles[a.pmid] = a;
      });
      fetched = parsed.length;
    }

    state.audits[auditKey] = {
      key: auditKey,
      term,
      totalHits,
      fetchedCount: fetched,
      dateWindow: dw.label,
      humanOnly: state.humanEvidenceOnly,
      oncoScopeOnly: state.journalOncoScopeOnly,
      timestamp: Date.now(),
    };
    state.lastSyncedAt = Date.now();
    saveState();
    return { totalHits, fetched };
  }

  async function syncDigest() {
    if (isSyncing) return;
    if (!navigator.onLine) {
      syncError = "Offline — showing cached PubMed records.";
      render();
      return;
    }
    isSyncing = true;
    syncError = "";
    syncLabel = "Searching PubMed…";
    render();
    try {
      const term = buildDigestQuery();
      const topicSlug = state.activeStream || "tho";
      const substreamSlug = state.activeSubstream || "";
      const key = substreamSlug ? `sub:${substreamSlug}` : (state.activeStream ? `stream:${state.activeStream}` : "stream:all");
      const { totalHits, fetched } = await runPubMedFetch({ term, retmax: 40, topicSlug, substreamSlug, auditKey: key });
      showToast(`Synced ${fetched} verbatim record${fetched === 1 ? "" : "s"} (${totalHits.toLocaleString()} hits)`);
    } catch (err) {
      syncError = err.message || "Could not reach PubMed E-utilities.";
    } finally {
      isSyncing = false;
      syncLabel = "";
      render();
    }
  }

  async function syncJournals(loadMore = false) {
    if (isSyncing) return;
    if (!state.selectedJournals.length) {
      showToast("Select at least one journal first.");
      return;
    }
    if (!navigator.onLine) {
      syncError = "Offline — showing cached journal issues.";
      render();
      return;
    }
    isSyncing = true;
    syncError = "";
    const retstart = loadMore ? journalFetchedCount : 0;
    syncLabel = loadMore ? "Loading more articles…" : "Fetching journal shelf…";
    render();
    try {
      const term = buildJournalQuery(state.selectedJournals);
      const { totalHits, fetched } = await runPubMedFetch({
        term,
        retstart,
        retmax: 35,
        topicSlug: "journals",
        substreamSlug: "",
        auditKey: "journals",
      });
      journalTotalHits = totalHits;
      journalFetchedCount = retstart + fetched;
      showToast(`Loaded ${fetched} article${fetched === 1 ? "" : "s"} from ${state.selectedJournals.length} journal${state.selectedJournals.length === 1 ? "" : "s"}`);
    } catch (err) {
      syncError = err.message || "Journal sync failed.";
    } finally {
      isSyncing = false;
      syncLabel = "";
      render();
    }
  }

  function matchesIfFilter(a) {
    const f = DATA.IF_FILTERS.find((x) => x.id === state.ifFilter);
    if (!f || f.minIf <= 0) return true;
    return a.impactFactor != null && a.impactFactor >= f.minIf;
  }

  function matchesStudyFilter(a) {
    switch (state.studyFilter) {
      case "RCT_PHASE3": return a.tierId === "PHASE_III" || a.tierId === "RCT";
      case "EARLY_PHASE": return a.tierId === "PHASE_I" || a.tierId === "PHASE_II";
      case "SYS_REVIEW": return a.tierId === "SYSTEMATIC_REVIEW";
      case "META_ANALYSIS": return a.tierId === "META_ANALYSIS";
      case "GUIDELINE": return a.tierId === "GUIDELINE";
      case "REVIEW": return a.tierId === "REVIEW";
      default: return true;
    }
  }

  function matchesSearch(a, q) {
    const query = (q || "").trim().toLowerCase();
    if (!query) return true;
    const hay = `${a.title} ${a.abstractPlain} ${a.authorsFormatted} ${a.journalTitle} ${a.journalIso} ${a.pmid} ${(a.meshTerms || []).join(" ")}`.toLowerCase();
    return hay.includes(query);
  }

  function getDigestArticles() {
    let list = Object.values(state.articles).filter((a) => a.topicSlug !== "journals");
    if (state.activeStream) list = list.filter((a) => a.topicSlug === state.activeStream);
    if (state.activeSubstream) list = list.filter((a) => a.subdomainSlug === state.activeSubstream);
    if (state.hideCorrespondence) list = list.filter((a) => !a.isCorrespondence);
    if (state.humanEvidenceOnly) list = list.filter((a) => !a.isPreclinicalOnly);
    list = list.filter((a) => matchesStudyFilter(a) && matchesIfFilter(a) && matchesSearch(a, state.searchQuery));
    list.sort((a, b) => (b.pubDateMillis || b.fetchedAt || 0) - (a.pubDateMillis || a.fetchedAt || 0));
    return list;
  }

  function getJournalArticles() {
    const selectedNorm = new Set(state.selectedJournals.map(DATA.normalizeJournal));
    let all = Object.values(state.articles).filter((a) => {
      if (!selectedNorm.size) return a.topicSlug === "journals";
      const iso = DATA.normalizeJournal(a.journalIso);
      const title = DATA.normalizeJournal(a.journalTitle);
      const sIso = DATA.stripParens(iso);
      return selectedNorm.has(iso) || selectedNorm.has(sIso) || selectedNorm.has(title) ||
        Array.from(selectedNorm).some((ta) => ta.length >= 6 && title.includes(ta));
    });
    const hiddenPreclinical = state.humanEvidenceOnly ? all.filter((a) => a.isPreclinicalOnly).length : 0;
    if (state.humanEvidenceOnly) all = all.filter((a) => !a.isPreclinicalOnly);
    all = all.filter((a) => matchesSearch(a, state.journalSearch));
    all.sort((a, b) => (b.pubDateMillis || b.fetchedAt || 0) - (a.pubDateMillis || a.fetchedAt || 0));
    return { items: all, hiddenPreclinical };
  }

  function getLibraryArticles() {
    return Object.values(state.articles)
      .filter((a) => (state.libraryTab === "saved" ? a.isBookmarked : a.isRead))
      .sort((a, b) => (b.readAt || b.fetchedAt || 0) - (a.readAt || a.fetchedAt || 0));
  }

  function formatIf(val) {
    if (val == null) return "";
    return val >= 100 ? val.toFixed(0) : val.toFixed(1);
  }

  function formatTimeAgo(ts) {
    if (!ts) return "Not synced yet";
    const diff = Math.max(0, Math.floor((Date.now() - ts) / 1000));
    if (diff < 60) return "Synced just now";
    if (diff < 3600) return `Synced ${Math.floor(diff / 60)}m ago`;
    if (diff < 86400) return `Synced ${Math.floor(diff / 3600)}h ago`;
    return `Synced ${Math.floor(diff / 86400)}d ago`;
  }

  function safeDoiUrl(doi) {
    const clean = (doi || "").trim();
    return clean && DOI_REGEX.test(clean) ? `https://doi.org/${encodeURIComponent(clean).replace(/%2F/g, "/")}` : "";
  }

  function buildAmaCitation(a) {
    const au = a.authorsFormatted ? `${a.authorsFormatted}. ` : "";
    const jo = a.journalIso || a.journalTitle;
    const tail = `${jo}.${a.pubDateDisplay ? " " + a.pubDateDisplay : ""}${a.volIssuePages ? ";" + a.volIssuePages : ""}.${a.doi ? " doi:" + a.doi : ""} PMID: ${a.pmid}.`;
    return `${au}${a.title} ${tail}`;
  }

  function buildMarkdownExport(articles) {
    const lines = [
      "# Oncology Brigest — CPD Reading Log",
      "",
      `Exported ${articles.length} verbatim PubMed record(s) from offline cache.`,
      "",
    ];
    for (const a of articles) {
      lines.push(`### ${a.title}`);
      lines.push(`- **Authors:** ${a.authorsFormatted || "Not listed"}`);
      lines.push(`- **Journal:** ${a.journalTitle}${a.impactFactor != null ? ` (approx. IF ${formatIf(a.impactFactor)})` : ""} — ${a.pubDateDisplay}`);
      lines.push(`- **Evidence:** ${a.tierLabel}`);
      lines.push(`- **PMID:** [${a.pmid}](https://pubmed.ncbi.nlm.nih.gov/${a.pmid}/)`);
      const dUrl = safeDoiUrl(a.doi);
      if (dUrl) lines.push(`- **DOI:** ${dUrl}`);
      if (a.userNote) lines.push(`- **Clinical Note:** ${a.userNote}`);
      lines.push("", "---", "");
    }
    return lines.join("\n");
  }

  function buildCsvExport(articles) {
    const esc = (v) => `"${String(v == null ? "" : v).replace(/"/g, '""')}"`;
    const rows = ["PMID,Title,Journal,Approx_IF_2024,Evidence_Tier,PubDate,DOI,Stream,Substream,Evidence_Scope,Bookmarked,Read,Clinical_Note"];
    for (const a of articles) {
      const scope = a.isHumanIndexed ? "Human" : a.isPreclinicalOnly ? "Preclinical" : "Unindexed";
      rows.push([a.pmid, a.title, a.journalIso || a.journalTitle, formatIf(a.impactFactor), a.tierLabel, a.pubDateDisplay, a.doi, a.topicSlug, a.subdomainSlug, scope, a.isBookmarked ? "Yes" : "No", a.isRead ? "Yes" : "No", a.userNote || ""].map(esc).join(","));
    }
    return rows.join("\n");
  }

  function buildRisExport(articles) {
    const clean = (s) => String(s || "").replace(/[\r\n]+/g, " ").replace(/\s+/g, " ").trim();
    return articles.map((a) => {
      const lines = ["TY  - JOUR"];
      if (a.authorsFormatted) {
        a.authorsFormatted.replace(/,?\s*et\s+al\.?$/i, "").split(",").map(clean).filter(Boolean).forEach((au) => lines.push(`AU  - ${au}`));
      }
      lines.push(`TI  - ${clean(a.title)}`);
      if (a.journalIso || a.journalTitle) lines.push(`JO  - ${clean(a.journalIso || a.journalTitle)}`);
      const yr = (a.pubDateDisplay || "").match(/\b(19|20)\d{2}\b/);
      if (yr) lines.push(`PY  - ${yr[0]}`);
      if (a.doi) lines.push(`DO  - ${clean(a.doi)}`);
      if (a.abstractPlain) lines.push(`AB  - ${clean(a.abstractPlain)}`);
      lines.push(`UR  - https://pubmed.ncbi.nlm.nih.gov/${a.pmid}/`);
      lines.push(`ID  - ${a.pmid}`);
      if (a.userNote) lines.push(`N1  - ${clean(a.userNote)}`);
      lines.push("ER  - ");
      return lines.join("\n");
    }).join("\n\n");
  }

  async function shareOrDownload(filename, mime, content, title) {
    try {
      const file = new File([content], filename, { type: mime });
      if (navigator.canShare && navigator.canShare({ files: [file] })) {
        await navigator.share({ title, files: [file] });
        return;
      }
    } catch (err) {
      if (err && err.name === "AbortError") return;
    }
    const blob = new Blob([content], { type: mime });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = filename;
    document.body.appendChild(link);
    link.click();
    link.remove();
    setTimeout(() => URL.revokeObjectURL(url), 1000);
    showToast(`Exported ${filename}`);
  }

  function renderNav() {
    const items = [
      { id: "digest", label: "Digest", icon: ICONS.digest },
      { id: "journals", label: "Journals", icon: ICONS.journals },
      { id: "library", label: "Library", icon: ICONS.library },
      { id: "streams", label: "Streams", icon: ICONS.streams },
    ];
    const rail = document.getElementById("rail-nav-items");
    const bottom = document.getElementById("bottom-nav");
    rail.innerHTML = items.map((it) => `
      <button class="nav-btn ${state.tab === it.id ? "active" : ""}" data-nav="${it.id}" style="width:100%">
        ${it.icon}<span>${it.label}</span>
      </button>
    `).join("");
    bottom.innerHTML = items.map((it) => `
      <button class="nav-btn ${state.tab === it.id ? "active" : ""}" data-nav="${it.id}" aria-label="${it.label}">
        <span class="nav-icon-pill">${it.icon}</span>
        <span>${it.label}</span>
      </button>
    `).join("");
  }

  function renderHero({ sectionSuffix, onSyncAction, cachedCount }) {
    const online = navigator.onLine;
    const sub = `V1.0 · ONCOLOGY & HAEMATOLOGY · PUBMED${sectionSuffix ? " · " + sectionSuffix : ""}`;
    return `
      <header class="hero-card">
        <div class="hero-top">
          <div style="min-width:0;flex:1">
            <div class="hero-title-row">
              <h1 class="hero-title">Oncology Brigest</h1>
              <span class="hero-ver">v1.0</span>
            </div>
            <div class="hero-sub">${escapeHtml(sub)}</div>
            ${isSyncing && syncLabel ? `<div class="hero-sub" style="color:var(--active-accent);margin-top:4px">${escapeHtml(syncLabel)}</div>` : ""}
          </div>
          <div class="hero-sync-row">
            <button class="icon-btn" data-action="open-audit" aria-label="View PubMed query audit" title="Query Audit">${ICONS.info}</button>
            <button class="sync-btn ${isSyncing ? "spinning" : ""}" data-action="${onSyncAction}" aria-label="Sync PubMed" title="Sync PubMed">${ICONS.sync}</button>
          </div>
        </div>
        <div class="hero-footer">
          <span>
            <span class="status-dot ${online ? "" : "offline"}"></span>
            ${online ? formatTimeAgo(state.lastSyncedAt) : "Offline cache"} · ${cachedCount} saved
          </span>
          <span>
            <span class="status-dot human"></span>
            ${state.humanEvidenceOnly ? "Human-only ON" : "Human + preclinical"}
          </span>
        </div>
      </header>
      ${syncError ? `<div class="notice-banner error"><span>${escapeHtml(syncError)}</span><button data-action="dismiss-error" aria-label="Dismiss">${ICONS.close}</button></div>` : ""}
    `;
  }

  function renderEvidenceMix(articles) {
    if (!articles.length) return "";
    const counts = {
      p3: articles.filter((a) => a.tierId === "PHASE_III" || a.tierId === "RCT").length,
      p12: articles.filter((a) => a.tierId === "PHASE_I" || a.tierId === "PHASE_II").length,
      meta: articles.filter((a) => a.tierId === "META_ANALYSIS" || a.tierId === "SYSTEMATIC_REVIEW").length,
      guide: articles.filter((a) => a.tierId === "GUIDELINE").length,
      other: 0,
    };
    counts.other = Math.max(0, articles.length - counts.p3 - counts.p12 - counts.meta - counts.guide);
    const total = articles.length;
    const seg = (n, color) => (n > 0 ? `<div style="flex:${n};background:${color}"></div>` : "");
    return `
      <div class="mix-card">
        <div class="mix-header">
          <span><strong>Evidence Mix</strong> · ${total} record${total === 1 ? "" : "s"}</span>
          <span>${counts.p3 ? `${counts.p3} PhIII/RCT` : "Live PubMed triage"}</span>
        </div>
        <div class="mix-bar">
          ${seg(counts.guide, "#C98A18")}
          ${seg(counts.meta, "#6B3899")}
          ${seg(counts.p3, "#B02A63")}
          ${seg(counts.p12, "#4B56A8")}
          ${seg(counts.other, "#8C98A9")}
        </div>
        <div class="mix-legend">
          ${counts.guide ? `<span>Guideline ${counts.guide}</span>` : ""}
          ${counts.meta ? `<span>Meta/SR ${counts.meta}</span>` : ""}
          ${counts.p3 ? `<span>PhIII/RCT ${counts.p3}</span>` : ""}
          ${counts.p12 ? `<span>PhI–II ${counts.p12}</span>` : ""}
          ${counts.other ? `<span>Other ${counts.other}</span>` : ""}
        </div>
      </div>
    `;
  }

  function renderArticleCard(a) {
    const ifStr = formatIf(a.impactFactor);
    const ifCls = a.impactFactor != null && a.impactFactor >= 20 ? "if-high" : "";
    const snippet = (a.abstractPlain || "").replace(/\s+/g, " ").trim();
    return `
      <article class="article-card ${a.isRead ? "is-read" : ""}" data-open-pmid="${escapeHtml(a.pmid)}">
        <div class="badges-row">
          <span class="badge ${escapeHtml(a.tierId)}">${escapeHtml(a.tierShort)}</span>
          ${ifStr ? `<span class="badge ${ifCls}">IF ${escapeHtml(ifStr)}</span>` : ""}
          ${a.isHumanIndexed ? '<span class="badge human">HUMAN [MH]</span>' : a.isPreclinicalOnly ? '<span class="badge preclinical">PRECLINICAL</span>' : ""}
          ${a.pmcId ? '<span class="badge oa">OPEN ACCESS</span>' : ""}
        </div>
        <h2 class="article-title">${escapeHtml(a.title)}</h2>
        ${snippet ? `<p class="article-snippet">${escapeHtml(snippet)}</p>` : ""}
        <div class="article-meta">
          <div class="article-meta-left">
            <span class="article-journal">${escapeHtml(a.journalIso || a.journalTitle)}</span>
            ${a.pubDateDisplay ? ` · ${escapeHtml(a.pubDateDisplay)}` : ""}
            ${a.authorsFormatted ? ` · ${escapeHtml(a.authorsFormatted.split(",")[0])}` : ""}
          </div>
          <div class="card-actions">
            <button class="card-action-btn ${a.isRead ? "active" : ""}" data-toggle-read="${escapeHtml(a.pmid)}" aria-label="Toggle read status" title="Mark read">${ICONS.check}</button>
            <button class="card-action-btn ${a.isBookmarked ? "active" : ""}" data-toggle-save="${escapeHtml(a.pmid)}" aria-label="Toggle bookmark" title="Save">${a.isBookmarked ? ICONS.bookmarkFilled : ICONS.bookmark}</button>
          </div>
        </div>
      </article>
    `;
  }

  function renderDigestTab() {
    const articles = getDigestArticles();
    const activeStreamObj = getStreamBySlug(state.activeStream);
    const activeFiltersCount =
      (state.studyFilter !== "ALL" ? 1 : 0) +
      (state.ifFilter !== "ANY" ? 1 : 0) +
      (state.dateWindow !== "D30" ? 1 : 0) +
      (!state.humanEvidenceOnly ? 1 : 0);
    const dark = isDarkActive();

    const streamPills = [
      `<button class="pill ${!state.activeStream ? "active" : ""}" data-stream="">All Streams</button>`,
      ...allStreams().map((s) => `
        <button class="pill ${state.activeStream === s.slug ? "active" : ""}" data-stream="${escapeHtml(s.slug)}">
          <span class="pill-dot" style="background:${getStreamAccent(s.slug, dark)}"></span>
          ${escapeHtml(s.shortName || s.name)}
        </button>
      `),
    ].join("");

    const subPills = activeStreamObj && activeStreamObj.substreams && activeStreamObj.substreams.length
      ? `<div class="pill-rail">
          <button class="pill sub ${!state.activeSubstream ? "active" : ""}" data-substream="">All ${escapeHtml(activeStreamObj.shortName)}</button>
          ${activeStreamObj.substreams.map((ss) => `
            <button class="pill sub ${state.activeSubstream === ss.slug ? "active" : ""}" data-substream="${escapeHtml(ss.slug)}">${escapeHtml(ss.number)} · ${escapeHtml(ss.name)}</button>
          `).join("")}
        </div>`
      : "";

    const body = articles.length
      ? `<div class="section-head"><span class="section-title">Recent Oncology Literature</span><span class="section-title">${articles.length} cached</span></div>
         <div class="article-list">${articles.map(renderArticleCard).join("")}</div>`
      : `<div class="empty-state">
          <img src="./img/empty-library.jpg" alt="Stack of clinical oncology journals" />
          <h3>${activeStreamObj ? `No cached ${escapeHtml(activeStreamObj.name)} papers` : "Your Oncology Digest is ready"}</h3>
          <p>Tap Sync to pull verbatim Phase I–III trials, guidelines, and reviews directly from PubMed E-utilities for offline reading on Safari and Chrome.</p>
          <button class="btn-primary" data-action="sync-digest">${ICONS.sync}<span>Sync PubMed Now</span></button>
        </div>`;

    return `
      ${renderHero({ sectionSuffix: "", onSyncAction: "sync-digest", cachedCount: Object.keys(state.articles).length })}
      <div class="pill-rail" role="tablist">${streamPills}</div>
      ${subPills}
      <div class="toolbar-row">
        <div class="search-wrap">
          ${ICONS.search}
          <input class="search-input" id="digest-search" type="search" placeholder="Search title, biomarker, drug, PMID…" value="${escapeHtml(state.searchQuery)}" />
          ${state.searchQuery ? `<button class="search-clear" data-action="clear-digest-search" aria-label="Clear search">${ICONS.close}</button>` : ""}
        </div>
        <button class="filter-btn ${activeFiltersCount ? "has-filters" : ""}" data-action="open-filter">
          ${ICONS.filter}<span>Filter${activeFiltersCount ? ` (${activeFiltersCount})` : ""}</span>
        </button>
      </div>
      ${renderEvidenceMix(articles)}
      ${body}
    `;
  }

  function renderJournalsTab() {
    const { items, hiddenPreclinical } = getJournalArticles();
    const selSet = new Set(state.selectedJournals);
    const groupsHtml = DATA.JOURNAL_GROUPS.map((g) => {
      const expanded = !!state.expandedJournalGroups[g.id];
      const count = g.journals.filter((j) => selSet.has(j.titleAbbrev)).length;
      return `
        <div class="journal-group">
          <div class="journal-group-head">
            <button style="flex:1;text-align:left;display:flex;flex-direction:column;gap:2px" data-toggle-group="${g.id}">
              <span class="journal-group-title">${escapeHtml(g.label)}${g.needsOncoScope ? ' <span class="badge">General</span>' : ""}</span>
              <span class="journal-group-sub">${count} of ${g.journals.length} selected</span>
            </button>
            <button class="btn-secondary" style="min-height:36px;padding:0 10px;font-size:12px" data-group-all="${g.id}">${count === g.journals.length ? "None" : "All"}</button>
            <button class="icon-btn" data-toggle-group="${g.id}" aria-label="Expand group">${expanded ? ICONS.chevUp : ICONS.chevDown}</button>
          </div>
          ${expanded ? `<div class="journal-items">
            ${g.journals.map((j) => `
              <label class="journal-check">
                <input type="checkbox" data-toggle-journal="${escapeHtml(j.titleAbbrev)}" ${selSet.has(j.titleAbbrev) ? "checked" : ""} />
                <span style="flex:1;min-width:0;overflow:hidden;text-overflow:ellipsis;white-space:nowrap">${escapeHtml(j.displayName)}</span>
                <span class="journal-group-sub">${escapeHtml(formatIf(j.approxIf))}</span>
              </label>
            `).join("")}
          </div>` : ""}
        </div>
      `;
    }).join("");

    const canLoadMore = journalTotalHits > journalFetchedCount && journalFetchedCount > 0;

    return `
      ${renderHero({ sectionSuffix: "JOURNAL VIEW", onSyncAction: "sync-journals", cachedCount: Object.keys(state.articles).length })}
      <div class="notice-banner">
        <span><strong>${state.selectedJournals.length}</strong> of ${DATA.ALL_JOURNALS.length} journals selected · ${state.journalOncoScopeOnly ? "Oncology-only in general journals" : "Full TOC in general journals"}</span>
        <button class="btn-primary" style="min-height:36px;padding:0 12px;font-size:12px" data-action="sync-journals">Fetch TOC</button>
      </div>
      ${groupsHtml}
      <div class="toolbar-row" style="margin-top:12px">
        <div class="search-wrap">
          ${ICONS.search}
          <input class="search-input" id="journal-search" type="search" placeholder="Filter fetched journal articles…" value="${escapeHtml(state.journalSearch)}" />
          ${state.journalSearch ? `<button class="search-clear" data-action="clear-journal-search" aria-label="Clear search">${ICONS.close}</button>` : ""}
        </div>
      </div>
      ${hiddenPreclinical > 0 ? `<div class="notice-banner"><span>Hiding ${hiddenPreclinical} preclinical-only record${hiddenPreclinical === 1 ? "" : "s"} (Human-only ON).</span><button class="btn-secondary" style="min-height:32px;font-size:11px;padding:0 10px" data-action="toggle-human-only">Show all</button></div>` : ""}
      ${items.length
        ? `<div class="section-head"><span class="section-title">Journal Table of Contents</span><span class="section-title">${items.length} shown</span></div>
           <div class="article-list">${items.map(renderArticleCard).join("")}</div>
           ${canLoadMore ? `<div style="text-align:center;margin-top:14px"><button class="btn-secondary" data-action="sync-journals-more">Load next batch (${journalFetchedCount} of ${journalTotalHits})</button></div>` : ""}`
        : `<div class="empty-state"><h3>No journal articles fetched yet</h3><p>Choose journals from the 6 groups above and tap Fetch TOC to browse recent issues.</p><button class="btn-primary" data-action="sync-journals">${ICONS.sync}<span>Fetch Selected Journals</span></button></div>`}
    `;
  }

  function renderLibraryTab() {
    const all = Object.values(state.articles);
    const savedCount = all.filter((a) => a.isBookmarked).length;
    const readCount = all.filter((a) => a.isRead).length;
    const items = getLibraryArticles();

    return `
      ${renderHero({ sectionSuffix: "CPD LIBRARY", onSyncAction: "sync-digest", cachedCount: all.length })}
      <div class="btn-row" style="margin-bottom:12px">
        <button class="pill ${state.libraryTab === "saved" ? "active" : ""}" data-lib-tab="saved">Bookmarks (${savedCount})</button>
        <button class="pill ${state.libraryTab === "read" ? "active" : ""}" data-lib-tab="read">Read CPD Log (${readCount})</button>
      </div>
      <div class="settings-card">
        <h3>Export Reading Log</h3>
        <div class="btn-row">
          <button class="btn-secondary" data-action="export-md">${ICONS.share}<span>Markdown</span></button>
          <button class="btn-secondary" data-action="export-csv">${ICONS.share}<span>CSV</span></button>
          <button class="btn-secondary" data-action="export-ris">${ICONS.share}<span>RIS (Zotero/EndNote)</span></button>
        </div>
      </div>
      ${items.length
        ? `<div class="article-list">${items.map(renderArticleCard).join("")}</div>`
        : `<div class="empty-state"><img src="./img/empty-library.jpg" alt="Empty reading library" /><h3>No ${state.libraryTab === "saved" ? "saved bookmarks" : "read articles"} yet</h3><p>Tap the bookmark or checkmark on any PubMed record to build your offline CPD log.</p></div>`}
    `;
  }

  function renderStreamsTab() {
    return `
      ${renderHero({ sectionSuffix: "STREAMS & READER", onSyncAction: "sync-digest", cachedCount: Object.keys(state.articles).length })}
      <div class="settings-card">
        <h3>Clinical Filtering</h3>
        <div class="setting-row">
          <div>
            <div class="setting-label">Human-only clinical evidence</div>
            <div class="setting-desc">Filters out animal-only/cell-line studies while keeping unindexed ahead-of-print trials.</div>
          </div>
          <label class="switch"><input type="checkbox" id="set-human-only" ${state.humanEvidenceOnly ? "checked" : ""} /><span class="slider"></span></label>
        </div>
        <div class="setting-row">
          <div>
            <div class="setting-label">Oncology-only in general journals</div>
            <div class="setting-desc">Applies oncology MeSH/tiab scope when fetching NEJM, Lancet, JAMA, BMJ, and Nature Medicine.</div>
          </div>
          <label class="switch"><input type="checkbox" id="set-onco-scope" ${state.journalOncoScopeOnly ? "checked" : ""} /><span class="slider"></span></label>
        </div>
        <div class="setting-row">
          <div>
            <div class="setting-label">Hide correspondence & errata</div>
            <div class="setting-desc">Excludes letters, editorials, comments, and errata from the Digest stream.</div>
          </div>
          <label class="switch"><input type="checkbox" id="set-hide-corr" ${state.hideCorrespondence ? "checked" : ""} /><span class="slider"></span></label>
        </div>
      </div>

      <div class="settings-card">
        <h3>Appearance & Typography</h3>
        <div class="btn-row" style="margin-bottom:12px">
          ${["light", "dark", "system"].map((m) => `
            <button class="pill ${state.themeMode === m ? "active" : ""}" data-theme-mode="${m}">${m === "light" ? "Porcelain" : m === "dark" ? "Obsidian" : "System"}</button>
          `).join("")}
        </div>
        <div class="setting-label">Reader Text Size (${Math.round((state.fontScale || 1) * 100)}%)</div>
        <input type="range" id="set-font-scale" min="0.85" max="1.3" step="0.05" value="${state.fontScale || 1}" style="width:100%;margin-top:8px;accent-color:var(--primary)" />
      </div>

      <div class="settings-card">
        <h3>Install on iPhone & Android</h3>
        <p class="setting-desc" style="font-size:13px;margin:0;line-height:1.5">
          <strong>iPhone (Safari):</strong> Tap the Share icon, then choose <em>Add to Home Screen</em>.<br/>
          <strong>Android (Chrome):</strong> Tap the ⋮ menu, then choose <em>Install app</em> or <em>Add to Home screen</em>.
        </p>
      </div>

      <div class="settings-card">
        <h3>Add Custom Stream</h3>
        <form id="add-stream-form">
          <div class="form-field">
            <label for="cs-name">Stream Name</label>
            <input id="cs-name" required placeholder="e.g., Hereditary Cancer" />
          </div>
          <div class="form-field">
            <label for="cs-query">PubMed Query</label>
            <textarea id="cs-query" rows="2" required placeholder='e.g., ("Lynch syndrome"[tiab] OR "BRCA1"[tiab]) AND "screening"[tiab]'></textarea>
          </div>
          <button type="submit" class="btn-primary">Add Stream</button>
        </form>
        ${state.customStreams.length ? `<div style="margin-top:12px">${state.customStreams.map((cs) => `
          <div class="setting-row">
            <div><div class="setting-label">${escapeHtml(cs.name)}</div><div class="setting-desc">${escapeHtml(cs.broadQuery)}</div></div>
            <button class="icon-btn" data-del-stream="${escapeHtml(cs.slug)}" aria-label="Delete stream">${ICONS.trash}</button>
          </div>`).join("")}</div>` : ""}
      </div>

      <div class="settings-card">
        <h3>Offline Cache & Attribution</h3>
        <div class="btn-row" style="margin-bottom:10px">
          <button class="btn-secondary" data-action="prune-cache">Prune Unsaved &gt;30d</button>
          <button class="btn-secondary" data-action="clear-cache">Clear Unsaved Cache</button>
        </div>
        <p class="setting-desc" style="font-size:12px;line-height:1.5;margin:0">
          Abstracts are displayed verbatim from NCBI PubMed E-utilities with zero AI summarization. Oncology Brigest v1.0 covers 10 solid-tumour &amp; haematology streams (45 sub-streams) and 39 curated journals. Personal CPD tool — not clinical decision support.
        </p>
      </div>
    `;
  }

  function renderModal() {
    const root = document.getElementById("modal-root");
    if (!modal) {
      root.innerHTML = "";
      return;
    }

    if (modal.type === "reader") {
      const a = state.articles[modal.pmid];
      if (!a) {
        modal = null;
        root.innerHTML = "";
        return;
      }
      const doiUrl = safeDoiUrl(a.doi);
      const pmcUrl = a.pmcId ? `https://pmc.ncbi.nlm.nih.gov/articles/${encodeURIComponent(a.pmcId)}/` : "";
      const pmUrl = `https://pubmed.ncbi.nlm.nih.gov/${encodeURIComponent(a.pmid)}/`;
      const absHtml = a.sections && a.sections.length
        ? a.sections.map((s) => `<div class="abstract-block">${s.label ? `<div class="abstract-label">${escapeHtml(s.label)}</div>` : ""}<p class="abstract-text">${escapeHtml(s.text)}</p></div>`).join("")
        : '<p class="abstract-text" style="color:var(--muted)">No abstract provided in PubMed for this record.</p>';

      root.innerHTML = `
        <div class="modal-backdrop" data-close-modal="1">
          <div class="modal-sheet" role="dialog" aria-modal="true" aria-label="Article reader">
            <div class="modal-head">
              <span class="badge ${escapeHtml(a.tierId)}">${escapeHtml(a.tierLabel)}</span>
              <div class="card-actions">
                <button class="icon-btn ${a.isRead ? "active" : ""}" data-reader-read="${escapeHtml(a.pmid)}" aria-label="Mark read">${ICONS.check}</button>
                <button class="icon-btn ${a.isBookmarked ? "active" : ""}" data-reader-save="${escapeHtml(a.pmid)}" aria-label="Bookmark">${a.isBookmarked ? ICONS.bookmarkFilled : ICONS.bookmark}</button>
                <button class="icon-btn" data-close-modal="1" aria-label="Close reader">${ICONS.close}</button>
              </div>
            </div>
            <div class="modal-body">
              <div class="badges-row">
                ${a.impactFactor != null ? `<span class="badge ${a.impactFactor >= 20 ? "if-high" : ""}">Approx. IF ${escapeHtml(formatIf(a.impactFactor))}</span>` : ""}
                ${a.isHumanIndexed ? '<span class="badge human">HUMAN [MH]</span>' : a.isPreclinicalOnly ? '<span class="badge preclinical">PRECLINICAL</span>' : ""}
                ${a.pmcId ? '<span class="badge oa">OPEN ACCESS</span>' : ""}
              </div>
              <h2 class="reader-title">${escapeHtml(a.title)}</h2>
              ${a.authorsFormatted ? `<div class="reader-authors">${escapeHtml(a.authorsFormatted)}</div>` : ""}
              <div class="reader-citation">${escapeHtml(a.journalTitle)}${a.pubDateDisplay ? " · " + escapeHtml(a.pubDateDisplay) : ""}${a.volIssuePages ? " · " + escapeHtml(a.volIssuePages) : ""} · PMID ${escapeHtml(a.pmid)}</div>
              <div class="btn-row" style="margin-bottom:18px">
                <a class="btn-secondary" href="${pmUrl}" target="_blank" rel="noopener noreferrer">PubMed ${ICONS.external}</a>
                ${pmcUrl ? `<a class="btn-secondary" href="${pmcUrl}" target="_blank" rel="noopener noreferrer">Full Text (PMC) ${ICONS.external}</a>` : ""}
                ${doiUrl ? `<a class="btn-secondary" href="${doiUrl}" target="_blank" rel="noopener noreferrer">DOI ${ICONS.external}</a>` : ""}
                <button class="btn-secondary" data-copy-ama="${escapeHtml(a.pmid)}">Copy AMA</button>
              </div>
              ${absHtml}
              ${a.meshTerms && a.meshTerms.length ? `<div style="margin-top:16px"><div class="abstract-label">MeSH Terms</div><div class="mesh-list">${a.meshTerms.map((m) => `<span class="mesh-chip">${escapeHtml(m)}</span>`).join("")}</div></div>` : ""}
              <div style="margin-top:18px">
                <div class="abstract-label">Personal Clinical / CPD Note</div>
                <textarea class="note-box" id="reader-note" data-note-pmid="${escapeHtml(a.pmid)}" placeholder="Save key trial endpoints, dosing caveats, or journal club takeaways…">${escapeHtml(a.userNote || "")}</textarea>
              </div>
            </div>
          </div>
        </div>
      `;
      return;
    }

    if (modal.type === "filter") {
      root.innerHTML = `
        <div class="modal-backdrop" data-close-modal="1">
          <div class="modal-sheet" role="dialog" aria-modal="true" aria-label="Filters">
            <div class="modal-head">
              <strong>Evidence & Journal Filters</strong>
              <button class="icon-btn" data-close-modal="1" aria-label="Close">${ICONS.close}</button>
            </div>
            <div class="modal-body">
              <div class="setting-row">
                <div><div class="setting-label">Human-only clinical evidence</div><div class="setting-desc">ON by default · keeps unindexed ahead-of-print trials</div></div>
                <label class="switch"><input type="checkbox" id="flt-human-only" ${state.humanEvidenceOnly ? "checked" : ""} /><span class="slider"></span></label>
              </div>
              <div class="setting-row">
                <div><div class="setting-label">Oncology-only in general journals</div><div class="setting-desc">Applies to NEJM, Lancet, JAMA, BMJ & Nat Med</div></div>
                <label class="switch"><input type="checkbox" id="flt-onco-scope" ${state.journalOncoScopeOnly ? "checked" : ""} /><span class="slider"></span></label>
              </div>
              <div style="margin-top:14px"><div class="abstract-label">Study Design</div><div class="btn-row" style="margin-top:6px">
                ${DATA.STUDY_FILTERS.map((f) => `<button class="pill ${state.studyFilter === f.id ? "active" : ""}" data-study-filter="${f.id}">${escapeHtml(f.label)}</button>`).join("")}
              </div></div>
              <div style="margin-top:14px"><div class="abstract-label">Minimum Impact Factor</div><div class="btn-row" style="margin-top:6px">
                ${DATA.IF_FILTERS.map((f) => `<button class="pill ${state.ifFilter === f.id ? "active" : ""}" data-if-filter="${f.id}">${escapeHtml(f.label)}</button>`).join("")}
              </div></div>
              <div style="margin-top:14px"><div class="abstract-label">Publication Window</div><div class="btn-row" style="margin-top:6px">
                ${DATA.DATE_WINDOWS.map((w) => `<button class="pill ${state.dateWindow === w.id ? "active" : ""}" data-date-window="${w.id}">${escapeHtml(w.label)}</button>`).join("")}
              </div></div>
              <div class="btn-row" style="margin-top:20px;justify-content:flex-end">
                <button class="btn-secondary" data-action="reset-filters">Reset</button>
                <button class="btn-primary" data-action="apply-filters-sync">Apply & Sync</button>
              </div>
            </div>
          </div>
        </div>
      `;
      return;
    }

    if (modal.type === "audit") {
      const key = state.tab === "journals" ? "journals" : (state.activeSubstream ? `sub:${state.activeSubstream}` : (state.activeStream ? `stream:${state.activeStream}` : "stream:all"));
      const audit = state.audits[key];
      const preview = state.tab === "journals" ? buildJournalQuery(state.selectedJournals) : buildDigestQuery();
      root.innerHTML = `
        <div class="modal-backdrop" data-close-modal="1">
          <div class="modal-sheet" role="dialog" aria-modal="true" aria-label="PubMed query audit">
            <div class="modal-head">
              <strong>PubMed Query Audit</strong>
              <button class="icon-btn" data-close-modal="1" aria-label="Close">${ICONS.close}</button>
            </div>
            <div class="modal-body">
              ${audit ? `<p class="setting-desc" style="font-size:13px;margin:0 0 12px">Last sync: <strong>${new Date(audit.timestamp).toLocaleString()}</strong> · Window: ${escapeHtml(audit.dateWindow)} · ${audit.totalHits.toLocaleString()} total hits · ${audit.fetchedCount} fetched · Human-only: ${audit.humanOnly ? "ON" : "OFF"}</p>` : '<p class="setting-desc" style="font-size:13px;margin:0 0 12px">No sync recorded for this view yet. Below is the exact query that will be sent to NCBI PubMed E-utilities:</p>'}
              <div class="query-box">${escapeHtml(preview || "(No journals selected)")}</div>
            </div>
          </div>
        </div>
      `;
    }
  }

  function render() {
    applyThemeAndScale();
    renderNav();
    const main = document.getElementById("main-content");
    if (state.tab === "digest") main.innerHTML = renderDigestTab();
    else if (state.tab === "journals") main.innerHTML = renderJournalsTab();
    else if (state.tab === "library") main.innerHTML = renderLibraryTab();
    else main.innerHTML = renderStreamsTab();
    renderModal();
  }

  // Event delegation
  document.addEventListener("click", (ev) => {
    const closeEl = ev.target.closest("[data-close-modal]");
    if (closeEl && (ev.target === closeEl || closeEl.tagName === "BUTTON")) {
      modal = null;
      renderModal();
      return;
    }

    const navBtn = ev.target.closest("[data-nav]");
    if (navBtn) {
      state.tab = navBtn.getAttribute("data-nav");
      saveState();
      render();
      window.scrollTo({ top: 0, behavior: "instant" });
      return;
    }

    const streamBtn = ev.target.closest("[data-stream]");
    if (streamBtn) {
      const slug = streamBtn.getAttribute("data-stream");
      state.activeStream = slug || null;
      state.activeSubstream = null;
      saveState();
      render();
      return;
    }

    const subBtn = ev.target.closest("[data-substream]");
    if (subBtn) {
      const slug = subBtn.getAttribute("data-substream");
      state.activeSubstream = slug || null;
      saveState();
      render();
      return;
    }

    const libBtn = ev.target.closest("[data-lib-tab]");
    if (libBtn) {
      state.libraryTab = libBtn.getAttribute("data-lib-tab");
      saveState();
      render();
      return;
    }

    const readBtn = ev.target.closest("[data-toggle-read],[data-reader-read]");
    if (readBtn) {
      ev.stopPropagation();
      const pmid = readBtn.getAttribute("data-toggle-read") || readBtn.getAttribute("data-reader-read");
      const a = state.articles[pmid];
      if (a) {
        a.isRead = !a.isRead;
        a.readAt = a.isRead ? Date.now() : 0;
        saveState();
        render();
      }
      return;
    }

    const saveBtn = ev.target.closest("[data-toggle-save],[data-reader-save]");
    if (saveBtn) {
      ev.stopPropagation();
      const pmid = saveBtn.getAttribute("data-toggle-save") || saveBtn.getAttribute("data-reader-save");
      const a = state.articles[pmid];
      if (a) {
        a.isBookmarked = !a.isBookmarked;
        saveState();
        render();
      }
      return;
    }

    const copyBtn = ev.target.closest("[data-copy-ama]");
    if (copyBtn) {
      const a = state.articles[copyBtn.getAttribute("data-copy-ama")];
      if (a && navigator.clipboard) {
        navigator.clipboard.writeText(buildAmaCitation(a)).then(() => showToast("AMA citation copied"));
      }
      return;
    }

    const card = ev.target.closest("[data-open-pmid]");
    if (card) {
      modal = { type: "reader", pmid: card.getAttribute("data-open-pmid") };
      renderModal();
      return;
    }

    const grpToggle = ev.target.closest("[data-toggle-group]");
    if (grpToggle) {
      const id = grpToggle.getAttribute("data-toggle-group");
      state.expandedJournalGroups[id] = !state.expandedJournalGroups[id];
      saveState();
      render();
      return;
    }

    const grpAll = ev.target.closest("[data-group-all]");
    if (grpAll) {
      const g = DATA.JOURNAL_GROUPS.find((x) => x.id === grpAll.getAttribute("data-group-all"));
      if (g) {
        const set = new Set(state.selectedJournals);
        const allSelected = g.journals.every((j) => set.has(j.titleAbbrev));
        g.journals.forEach((j) => (allSelected ? set.delete(j.titleAbbrev) : set.add(j.titleAbbrev)));
        state.selectedJournals = Array.from(set);
        saveState();
        render();
      }
      return;
    }

    const themeBtn = ev.target.closest("[data-theme-mode]");
    if (themeBtn) {
      state.themeMode = themeBtn.getAttribute("data-theme-mode");
      saveState();
      render();
      return;
    }

    const sfBtn = ev.target.closest("[data-study-filter]");
    if (sfBtn) {
      state.studyFilter = sfBtn.getAttribute("data-study-filter");
      saveState();
      renderModal();
      return;
    }

    const ifBtn = ev.target.closest("[data-if-filter]");
    if (ifBtn) {
      state.ifFilter = ifBtn.getAttribute("data-if-filter");
      saveState();
      renderModal();
      return;
    }

    const dwBtn = ev.target.closest("[data-date-window]");
    if (dwBtn) {
      state.dateWindow = dwBtn.getAttribute("data-date-window");
      saveState();
      renderModal();
      return;
    }

    const delStream = ev.target.closest("[data-del-stream]");
    if (delStream) {
      const slug = delStream.getAttribute("data-del-stream");
      state.customStreams = state.customStreams.filter((s) => s.slug !== slug);
      if (state.activeStream === slug) state.activeStream = null;
      saveState();
      render();
      showToast("Custom stream removed");
      return;
    }

    const actionEl = ev.target.closest("[data-action]");
    if (actionEl) {
      const act = actionEl.getAttribute("data-action");
      if (act === "sync-digest") syncDigest();
      else if (act === "sync-journals") syncJournals(false);
      else if (act === "sync-journals-more") syncJournals(true);
      else if (act === "open-filter") { modal = { type: "filter" }; renderModal(); }
      else if (act === "open-audit") { modal = { type: "audit" }; renderModal(); }
      else if (act === "dismiss-error") { syncError = ""; render(); }
      else if (act === "clear-digest-search") { state.searchQuery = ""; render(); }
      else if (act === "clear-journal-search") { state.journalSearch = ""; render(); }
      else if (act === "toggle-human-only") { state.humanEvidenceOnly = !state.humanEvidenceOnly; saveState(); render(); }
      else if (act === "reset-filters") {
        state.studyFilter = "ALL";
        state.ifFilter = "ANY";
        state.dateWindow = "D30";
        state.humanEvidenceOnly = true;
        saveState();
        renderModal();
      } else if (act === "apply-filters-sync") {
        modal = null;
        renderModal();
        syncDigest();
      } else if (act === "export-md") {
        const items = getLibraryArticles();
        if (!items.length) return showToast("Nothing to export yet");
        shareOrDownload("oncology-brigest-cpd.md", "text/markdown", buildMarkdownExport(items), "Oncology Brigest CPD Log");
      } else if (act === "export-csv") {
        const items = getLibraryArticles();
        if (!items.length) return showToast("Nothing to export yet");
        shareOrDownload("oncology-brigest-cpd.csv", "text/csv", buildCsvExport(items), "Oncology Brigest CPD CSV");
      } else if (act === "export-ris") {
        const items = getLibraryArticles();
        if (!items.length) return showToast("Nothing to export yet");
        shareOrDownload("oncology-brigest-citations.ris", "application/x-research-info-systems", buildRisExport(items), "Oncology Brigest Citations");
      } else if (act === "prune-cache") {
        const cutoff = Date.now() - 30 * 86400 * 1000;
        let removed = 0;
        Object.values(state.articles).forEach((a) => {
          if (!a.isBookmarked && !a.isRead && (a.fetchedAt || 0) < cutoff) {
            delete state.articles[a.pmid];
            removed++;
          }
        });
        saveState();
        render();
        showToast(`Removed ${removed} old unsaved record${removed === 1 ? "" : "s"}`);
      } else if (act === "clear-cache") {
        let removed = 0;
        Object.values(state.articles).forEach((a) => {
          if (!a.isBookmarked && !a.isRead) {
            delete state.articles[a.pmid];
            removed++;
          }
        });
        saveState();
        render();
        showToast(`Cleared ${removed} unsaved record${removed === 1 ? "" : "s"}`);
      }
    }
  });

  document.addEventListener("input", (ev) => {
    const t = ev.target;
    if (t.id === "digest-search") {
      state.searchQuery = t.value;
      const pos = t.selectionStart;
      render();
      const inp = document.getElementById("digest-search");
      if (inp) { inp.focus(); try { inp.setSelectionRange(pos, pos); } catch (_) {} }
    } else if (t.id === "journal-search") {
      state.journalSearch = t.value;
      const pos = t.selectionStart;
      render();
      const inp = document.getElementById("journal-search");
      if (inp) { inp.focus(); try { inp.setSelectionRange(pos, pos); } catch (_) {} }
    } else if (t.id === "set-font-scale") {
      state.fontScale = parseFloat(t.value) || 1;
      applyThemeAndScale();
      saveState();
    } else if (t.id === "reader-note") {
      const pmid = t.getAttribute("data-note-pmid");
      if (state.articles[pmid]) {
        state.articles[pmid].userNote = t.value;
        saveState();
      }
    }
  });

  document.addEventListener("change", (ev) => {
    const t = ev.target;
    if (t.hasAttribute("data-toggle-journal")) {
      const ta = t.getAttribute("data-toggle-journal");
      const set = new Set(state.selectedJournals);
      if (t.checked) set.add(ta); else set.delete(ta);
      state.selectedJournals = Array.from(set);
      saveState();
      render();
    } else if (t.id === "set-human-only" || t.id === "flt-human-only") {
      state.humanEvidenceOnly = !!t.checked;
      saveState();
      render();
    } else if (t.id === "set-onco-scope" || t.id === "flt-onco-scope") {
      state.journalOncoScopeOnly = !!t.checked;
      saveState();
      render();
    } else if (t.id === "set-hide-corr") {
      state.hideCorrespondence = !!t.checked;
      saveState();
      render();
    }
  });

  document.addEventListener("submit", (ev) => {
    if (ev.target.id === "add-stream-form") {
      ev.preventDefault();
      const name = (document.getElementById("cs-name").value || "").trim();
      const query = (document.getElementById("cs-query").value || "").trim();
      if (!name || !query) return;
      const slug = "custom-" + Date.now();
      state.customStreams.push({
        slug,
        name,
        shortName: name.slice(0, 14),
        code: "CST",
        broadQuery: query,
        substreams: [],
      });
      saveState();
      render();
      showToast(`Added stream: ${name}`);
    }
  });

  if (mediaDark && mediaDark.addEventListener) {
    mediaDark.addEventListener("change", () => {
      if (state.themeMode === "system") applyThemeAndScale();
    });
  }
  window.addEventListener("online", () => render());
  window.addEventListener("offline", () => render());

  if ("serviceWorker" in navigator) {
    window.addEventListener("load", () => {
      navigator.serviceWorker.register("./sw.js").catch(() => {});
    });
  }

  render();
})();
