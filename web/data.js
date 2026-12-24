/* Oncology Brigest v1.0 — Curated Oncology & Haematology Data Catalogs
 * Parity port of TumourStreamCatalog.kt, JournalCatalog.kt, ImpactFactorMap.kt, and EvidenceTier.kt.
 */
(function (global) {
  "use strict";

  const HUMAN_EVIDENCE_CLAUSE = '("humans"[MH] NOT ("animals"[MH] NOT "humans"[MH]))';
  const ONCO_SCOPE_CLAUSE =
    '("neoplasms"[MH] OR "medical oncology"[MH] OR "hematologic neoplasms"[MH] OR "lymphoma"[MH] OR "leukemia"[MH] OR "multiple myeloma"[MH] OR "melanoma"[MH] OR "carcinoma"[MH] OR "sarcoma"[MH] OR "cancer"[tiab] OR "oncology"[tiab])';

  const STREAM_ACCENTS = {
    tho: { light: "#6B2D5C", dark: "#D49AC6" },
    br: { light: "#942B4F", dark: "#EB8DAA" },
    gi: { light: "#1F636B", dark: "#6BC7D0" },
    gu: { light: "#374785", dark: "#98A9F0" },
    gyn: { light: "#9A4624", dark: "#EB9B79" },
    mel: { light: "#2C5B85", dark: "#7FB8E8" },
    hnc: { light: "#246648", dark: "#77CFA5" },
    sar: { light: "#8F5C0A", dark: "#EDB75E" },
    "hem-l": { light: "#70457B", dark: "#CDA0DC" },
    "hem-m": { light: "#445263", dark: "#9EB0C5" },
  };

  const TUMOUR_STREAMS = [
    {
      slug: "tho",
      name: "Thoracic Oncology",
      shortName: "Thoracic",
      code: "THO",
      source: "ESMO; NCCN; ASCO; IASLC",
      description: "NSCLC drivers & IO, SCLC, mesothelioma, thymic tumours & perioperative care",
      broadQuery: '("lung neoplasms"[MH] OR "mesothelioma"[MH] OR "thymoma"[MH] OR "thymic carcinoma"[tiab] OR "NSCLC"[tiab] OR "SCLC"[tiab])',
      substreams: [
        { slug: "tho-01", number: "01", name: "NSCLC Targeted Drivers", query: '("carcinoma, non-small-cell lung"[MH] OR "NSCLC"[tiab] OR "non-small cell lung cancer"[tiab]) AND ("EGFR"[tiab] OR "ALK"[tiab] OR "ROS1"[tiab] OR "BRAF"[tiab] OR "MET exon 14"[tiab] OR "RET"[tiab] OR "KRAS G12C"[tiab] OR "HER2"[tiab] OR "NTRK"[tiab] OR osimertinib[tiab] OR alectinib[tiab] OR lorlatinib[tiab] OR amivantamab[tiab] OR lazertinib[tiab] OR sotorasib[tiab] OR adagrasib[tiab] OR trastuzumab deruxtecan[tiab])' },
        { slug: "tho-02", number: "02", name: "NSCLC Immunotherapy & Chemo", query: '("carcinoma, non-small-cell lung"[MH] OR "NSCLC"[tiab] OR "non-small cell lung cancer"[tiab]) AND ("immune checkpoint inhibitor"[tiab] OR "immune checkpoint inhibitors"[tiab] OR "PD-1"[tiab] OR "PD-L1"[tiab] OR pembrolizumab[tiab] OR nivolumab[tiab] OR atezolizumab[tiab] OR durvalumab[tiab] OR cemiplimab[tiab] OR datopotamab[tiab] OR "antibody-drug conjugate"[tiab])' },
        { slug: "tho-03", number: "03", name: "Early & Perioperative NSCLC", query: '("carcinoma, non-small-cell lung"[MH] OR "NSCLC"[tiab] OR "non-small cell lung cancer"[tiab]) AND ("neoadjuvant"[tiab] OR "perioperative"[tiab] OR "adjuvant"[tiab] OR "resectable"[tiab] OR "stage III"[tiab] OR "chemoradiotherapy"[tiab] OR "SBRT"[tiab] OR "stereotactic body"[tiab] OR "lung cancer screening"[tiab] OR "low-dose CT"[tiab])' },
        { slug: "tho-04", number: "04", name: "Small Cell Lung Cancer", query: '("small cell lung carcinoma"[MH] OR "small cell lung cancer"[tiab] OR "small-cell lung cancer"[tiab] OR "SCLC"[tiab] OR tarlatamab[tiab] OR lurbinectedin[tiab] OR ("durvalumab"[tiab] AND "SCLC"[tiab]) OR ("atezolizumab"[tiab] AND "SCLC"[tiab]))' },
        { slug: "tho-05", number: "05", name: "Mesothelioma & Thymic", query: '("mesothelioma"[MH] OR "pleural mesothelioma"[tiab] OR "malignant mesothelioma"[tiab] OR "peritoneal mesothelioma"[tiab] OR "thymoma"[MH] OR "thymoma"[tiab] OR "thymic carcinoma"[tiab] OR "thymic epithelial tumour"[tiab] OR "thymic epithelial tumor"[tiab])' },
      ],
    },
    {
      slug: "br",
      name: "Breast Cancer",
      shortName: "Breast",
      code: "BR",
      source: "ESMO; St Gallen; NCCN; ASCO",
      description: "HR+/HER2−, HER2+, TNBC, early/adjuvant therapy & hereditary BRCA disease",
      broadQuery: '("breast neoplasms"[MH] OR "breast cancer"[tiab] OR "breast carcinoma"[tiab] OR "triple negative breast neoplasms"[MH])',
      substreams: [
        { slug: "br-01", number: "01", name: "HR+ / HER2− Disease", query: '("breast neoplasms"[MH] OR "breast cancer"[tiab]) AND ("hormone receptor-positive"[tiab] OR "HR-positive"[tiab] OR "ER-positive"[tiab] OR "oestrogen receptor"[tiab] OR "estrogen receptor"[tiab] OR "luminal"[tiab] OR "CDK4/6"[tiab] OR ribociclib[tiab] OR abemaciclib[tiab] OR palbociclib[tiab] OR elacestrant[tiab] OR capivasertib[tiab] OR inavolisib[tiab] OR alpelisib[tiab] OR "ESR1"[tiab] OR "PIK3CA"[tiab])' },
        { slug: "br-02", number: "02", name: "HER2+ & HER2-Low", query: '("breast neoplasms"[MH] OR "breast cancer"[tiab]) AND ("HER2-positive"[tiab] OR "HER2+"[tiab] OR "HER2-low"[tiab] OR "HER2-ultralow"[tiab] OR "ERBB2"[tiab] OR "trastuzumab deruxtecan"[tiab] OR "T-DXd"[tiab] OR trastuzumab[tiab] OR pertuzumab[tiab] OR tucatinib[tiab] OR "T-DM1"[tiab] OR margetuximab[tiab])' },
        { slug: "br-03", number: "03", name: "Triple-Negative (TNBC)", query: '("triple negative breast neoplasms"[MH] OR "triple-negative breast cancer"[tiab] OR "triple negative breast cancer"[tiab] OR "TNBC"[tiab] OR sacituzumab[tiab] OR datopotamab[tiab] OR ("pembrolizumab"[tiab] AND "breast"[tiab]))' },
        { slug: "br-04", number: "04", name: "Early, Adjuvant & Neoadjuvant", query: '("breast neoplasms"[MH] OR "breast cancer"[tiab]) AND ("neoadjuvant"[tiab] OR "adjuvant"[tiab] OR "pathologic complete response"[tiab] OR "pathological complete response"[tiab] OR "Oncotype DX"[tiab] OR "MammaPrint"[tiab] OR "endocrine therapy"[tiab] OR "aromatase inhibitor"[tiab] OR "ovarian suppression"[tiab] OR "hypofractionation"[tiab])' },
        { slug: "br-05", number: "05", name: "Hereditary & BRCA", query: '("breast neoplasms"[MH] OR "breast cancer"[tiab]) AND ("BRCA1"[tiab] OR "BRCA2"[tiab] OR "PALB2"[tiab] OR "CHEK2"[tiab] OR "ATM mutation"[tiab] OR "PARP inhibitor"[tiab] OR olaparib[tiab] OR talazoparib[tiab] OR "hereditary breast"[tiab] OR "risk-reducing mastectomy"[tiab])' },
      ],
    },
    {
      slug: "gi",
      name: "Gastrointestinal Oncology",
      shortName: "GI",
      code: "GI",
      source: "ESMO; NCCN; ASCO GI",
      description: "Colorectal, oesophagogastric, hepatobiliary (HCC/BTC), pancreatic & GI-NET/anal",
      broadQuery: '("colorectal neoplasms"[MH] OR "stomach neoplasms"[MH] OR "esophageal neoplasms"[MH] OR "liver neoplasms"[MH] OR "biliary tract neoplasms"[MH] OR "pancreatic neoplasms"[MH] OR "anus neoplasms"[MH])',
      substreams: [
        { slug: "gi-01", number: "01", name: "Colorectal Cancer", query: '("colorectal neoplasms"[MH] OR "colorectal cancer"[tiab] OR "colon cancer"[tiab] OR "rectal cancer"[tiab] OR "mCRC"[tiab] OR "dMMR"[tiab] OR "MSI-H"[tiab] OR "ctDNA"[tiab] OR "total neoadjuvant"[tiab] OR encorafenib[tiab] OR fruquintinib[tiab] OR trifluridine[tiab])' },
        { slug: "gi-02", number: "02", name: "Oesophagogastric", query: '("stomach neoplasms"[MH] OR "esophageal neoplasms"[MH] OR "gastric cancer"[tiab] OR "gastroesophageal"[tiab] OR "gastro-oesophageal"[tiab] OR "oesophageal cancer"[tiab] OR "esophageal cancer"[tiab] OR "claudin 18.2"[tiab] OR zolbetuximab[tiab] OR "FLOT"[tiab] OR "HER2 gastric"[tiab])' },
        { slug: "gi-03", number: "03", name: "Hepatobiliary (HCC & BTC)", query: '("carcinoma, hepatocellular"[MH] OR "cholangiocarcinoma"[MH] OR "biliary tract neoplasms"[MH] OR "hepatocellular carcinoma"[tiab] OR "HCC"[tiab] OR "cholangiocarcinoma"[tiab] OR "biliary tract cancer"[tiab] OR "gallbladder cancer"[tiab] OR "atezolizumab bevacizumab"[tiab] OR tremelimumab[tiab] OR "FGFR2"[tiab] OR "IDH1"[tiab] OR "TACE"[tiab] OR "TARE"[tiab])' },
        { slug: "gi-04", number: "04", name: "Pancreatic Cancer", query: '("pancreatic neoplasms"[MH] OR "pancreatic ductal adenocarcinoma"[tiab] OR "pancreatic cancer"[tiab] OR "PDAC"[tiab] OR "FOLFIRINOX"[tiab] OR "NALIRIFOX"[tiab] OR ("KRAS"[tiab] AND "pancreatic"[tiab]) OR ("olaparib"[tiab] AND "pancreatic"[tiab]))' },
        { slug: "gi-05", number: "05", name: "GI-NET & Anal Carcinoma", query: '("neuroendocrine tumors"[MH] OR "anus neoplasms"[MH] OR "anal cancer"[tiab] OR "anal squamous cell carcinoma"[tiab] OR "GEP-NET"[tiab] OR "gastroenteropancreatic neuroendocrine"[tiab] OR "PRRT"[tiab] OR "177Lu-DOTATATE"[tiab] OR "NETTER"[tiab] OR "appendiceal neoplasm"[tiab])' },
      ],
    },
    {
      slug: "gu",
      name: "Genitourinary Oncology",
      shortName: "GU",
      code: "GU",
      source: "ESMO; EAU; NCCN; ASCO GU",
      description: "Prostate, urothelial/bladder, renal cell carcinoma & testicular germ cell tumours",
      broadQuery: '("prostatic neoplasms"[MH] OR "urinary bladder neoplasms"[MH] OR "urothelial carcinoma"[tiab] OR "carcinoma, renal cell"[MH] OR "testicular neoplasms"[MH])',
      substreams: [
        { slug: "gu-01", number: "01", name: "Prostate Cancer", query: '("prostatic neoplasms"[MH] OR "prostate cancer"[tiab] OR "mCRPC"[tiab] OR "mHSPC"[tiab] OR "PSMA"[tiab] OR "lutetium-177 PSMA"[tiab] OR "177Lu-PSMA"[tiab] OR enzalutamide[tiab] OR apalutamide[tiab] OR darolutamide[tiab] OR abiraterone[tiab] OR "androgen deprivation therapy"[tiab] OR "ARPI"[tiab])' },
        { slug: "gu-02", number: "02", name: "Urothelial & Bladder", query: '("urinary bladder neoplasms"[MH] OR "urothelial carcinoma"[tiab] OR "bladder cancer"[tiab] OR "enfortumab vedotin"[tiab] OR erdafitinib[tiab] OR "muscle-invasive bladder"[tiab] OR "NMIBC"[tiab] OR "BCG-unresponsive"[tiab] OR "upper tract urothelial"[tiab])' },
        { slug: "gu-03", number: "03", name: "Renal Cell Carcinoma", query: '("carcinoma, renal cell"[MH] OR "renal cell carcinoma"[tiab] OR "kidney cancer"[tiab] OR "ccRCC"[tiab] OR belzutifan[tiab] OR cabozantinib[tiab] OR lenvatinib[tiab] OR axitinib[tiab] OR ("nivolumab"[tiab] AND "ipilimumab"[tiab] AND "renal"[tiab]) OR ("pembrolizumab"[tiab] AND "adjuvant"[tiab] AND "renal"[tiab]))' },
        { slug: "gu-04", number: "04", name: "Testicular & Germ Cell", query: '("testicular neoplasms"[MH] OR "germ cell tumor"[tiab] OR "germ cell tumour"[tiab] OR "seminoma"[tiab] OR "non-seminomatous"[tiab] OR "nonseminomatous"[tiab] OR "penile carcinoma"[tiab] OR "penile cancer"[tiab])' },
      ],
    },
    {
      slug: "gyn",
      name: "Gynaecological Oncology",
      shortName: "Gynae",
      code: "GYN",
      source: "ESGO; ESMO; IGCS; NCCN",
      description: "Ovarian/fallopian/peritoneal, endometrial, cervical, vulval/vaginal & GTN",
      broadQuery: '("ovarian neoplasms"[MH] OR "endometrial neoplasms"[MH] OR "uterine cervical neoplasms"[MH] OR "vulvar neoplasms"[MH] OR "vaginal neoplasms"[MH] OR "gestational trophoblastic disease"[MH])',
      substreams: [
        { slug: "gyn-01", number: "01", name: "Ovarian & Peritoneal", query: '("ovarian neoplasms"[MH] OR "fallopian tube neoplasms"[MH] OR "peritoneal neoplasms"[MH] OR "ovarian cancer"[tiab] OR "high-grade serous"[tiab] OR "HGSOC"[tiab] OR "HRD"[tiab] OR niraparib[tiab] OR rucaparib[tiab] OR mirvetuximab[tiab] OR ("olaparib"[tiab] AND "ovarian"[tiab]) OR "HIPEC"[tiab])' },
        { slug: "gyn-02", number: "02", name: "Endometrial Cancer", query: '("endometrial neoplasms"[MH] OR "endometrial cancer"[tiab] OR "endometrial carcinoma"[tiab] OR "uterine cancer"[tiab] OR "POLE-mutated"[tiab] OR dostarlimab[tiab] OR ("lenvatinib"[tiab] AND "pembrolizumab"[tiab] AND "endometrial"[tiab]) OR ("dMMR"[tiab] AND "endometrial"[tiab]))' },
        { slug: "gyn-03", number: "03", name: "Cervical Cancer", query: '("uterine cervical neoplasms"[MH] OR "cervical cancer"[tiab] OR "cervical carcinoma"[tiab] OR "tisotumab vedotin"[tiab] OR ("pembrolizumab"[tiab] AND "cervical"[tiab]) OR "locally advanced cervical"[tiab] OR "HPV-associated cervical"[tiab])' },
        { slug: "gyn-04", number: "04", name: "Vulval, Vaginal & GTN", query: '("vulvar neoplasms"[MH] OR "vaginal neoplasms"[MH] OR "gestational trophoblastic disease"[MH] OR "vulval cancer"[tiab] OR "vulvar cancer"[tiab] OR "vaginal cancer"[tiab] OR "choriocarcinoma"[tiab] OR "gestational trophoblastic neoplasia"[tiab])' },
      ],
    },
    {
      slug: "mel",
      name: "Melanoma & Skin Cancer",
      shortName: "Skin",
      code: "MEL",
      source: "ESMO; NCCN; ASCO; EADO",
      description: "Cutaneous melanoma, non-melanoma skin cancer (cSCC/BCC/Merkel) & uveal/mucosal",
      broadQuery: '("melanoma"[MH] OR "carcinoma, merkel cell"[MH] OR "cutaneous squamous cell carcinoma"[tiab] OR "basal cell carcinoma"[MH] OR "uveal melanoma"[tiab])',
      substreams: [
        { slug: "mel-01", number: "01", name: "Cutaneous Melanoma", query: '("melanoma"[MH] OR "cutaneous melanoma"[tiab] OR "metastatic melanoma"[tiab]) AND ("nivolumab"[tiab] OR "ipilimumab"[tiab] OR "pembrolizumab"[tiab] OR "relatlimab"[tiab] OR "BRAF"[tiab] OR "MEK"[tiab] OR dabrafenib[tiab] OR trametinib[tiab] OR encorafenib[tiab] OR lifileucel[tiab] OR "TIL therapy"[tiab] OR "neoadjuvant"[tiab] OR "adjuvant"[tiab]) NOT ("uveal melanoma"[tiab] OR "ocular melanoma"[tiab])' },
        { slug: "mel-02", number: "02", name: "cSCC, BCC & Merkel Cell", query: '("cutaneous squamous cell carcinoma"[tiab] OR "cSCC"[tiab] OR "carcinoma, basal cell"[MH] OR "basal cell carcinoma"[tiab] OR "carcinoma, merkel cell"[MH] OR "Merkel cell carcinoma"[tiab] OR cemiplimab[tiab] OR avelumab[tiab] OR sonidegib[tiab] OR vismodegib[tiab])' },
        { slug: "mel-03", number: "03", name: "Uveal & Mucosal Melanoma", query: '("uveal neoplasms"[MH] OR "uveal melanoma"[tiab] OR "ocular melanoma"[tiab] OR "choroidal melanoma"[tiab] OR "mucosal melanoma"[tiab] OR tebentafusp[tiab] OR "acral melanoma"[tiab])' },
      ],
    },
    {
      slug: "hnc",
      name: "Head, Neck & CNS",
      shortName: "H&N / CNS",
      code: "HNC",
      source: "ESMO; EANO; NCCN; ASCO",
      description: "HNSCC/NPC/salivary, glioma/GBM, brain metastases & meningioma/other CNS",
      broadQuery: '("head and neck neoplasms"[MH] OR "nasopharyngeal neoplasms"[MH] OR "salivary gland neoplasms"[MH] OR "glioma"[MH] OR "glioblastoma"[MH] OR "brain neoplasms"[MH] OR "meningioma"[MH])',
      substreams: [
        { slug: "hnc-01", number: "01", name: "HNSCC, NPC & Salivary", query: '("head and neck neoplasms"[MH] OR "squamous cell carcinoma of head and neck"[MH] OR "HNSCC"[tiab] OR "oropharyngeal cancer"[tiab] OR "nasopharyngeal carcinoma"[tiab] OR "NPC"[tiab] OR "salivary gland carcinoma"[tiab] OR "HPV-positive"[tiab] OR toripalimab[tiab] OR cetuximab[tiab])' },
        { slug: "hnc-02", number: "02", name: "Glioma & Glioblastoma", query: '("glioblastoma"[MH] OR "glioma"[MH] OR "glioblastoma"[tiab] OR "astrocytoma"[tiab] OR "oligodendroglioma"[tiab] OR "IDH-mutant"[tiab] OR vorasidenib[tiab] OR temozolomide[tiab] OR "tumor treating fields"[tiab] OR "tumour treating fields"[tiab] OR "MGMT"[tiab])' },
        { slug: "hnc-03", number: "03", name: "Brain & Leptomeningeal Mets", query: '("brain metastases"[tiab] OR "brain metastasis"[tiab] OR "CNS metastases"[tiab] OR "leptomeningeal metastasis"[tiab] OR "leptomeningeal disease"[tiab] OR "stereotactic radiosurgery"[tiab] OR "whole-brain radiotherapy"[tiab] OR ("brain"[tiab] AND "neoplasms/secondary"[MH]))' },
        { slug: "hnc-04", number: "04", name: "Meningioma & Other CNS", query: '("meningioma"[MH] OR "meningioma"[tiab] OR "medulloblastoma"[MH] OR "ependymoma"[MH] OR "PCNSL"[tiab] OR "primary central nervous system lymphoma"[tiab] OR "schwannoma"[tiab] OR "pituitary carcinoma"[tiab])' },
      ],
    },
    {
      slug: "sar",
      name: "Sarcoma & Rare Tumours",
      shortName: "Sarcoma",
      code: "SAR",
      source: "ESMO; EURACAN; NCCN; CTOS",
      description: "Soft-tissue sarcoma, bone sarcoma, GIST, thyroid/endocrine cancer & CUP",
      broadQuery: '("sarcoma"[MH] OR "gastrointestinal stromal tumors"[MH] OR "osteosarcoma"[MH] OR "thyroid neoplasms"[MH] OR "neoplasms, unknown primary"[MH] OR "adrenocortical carcinoma"[tiab])',
      substreams: [
        { slug: "sar-01", number: "01", name: "Soft-Tissue Sarcoma", query: '("sarcoma"[MH] OR "soft tissue sarcoma"[tiab] OR "soft-tissue sarcoma"[tiab] OR "liposarcoma"[tiab] OR "leiomyosarcoma"[tiab] OR "synovial sarcoma"[tiab] OR "angiosarcoma"[tiab] OR "desmoid tumor"[tiab] OR "desmoid tumour"[tiab] OR nirogacestat[tiab] OR afamitresgene[tiab] OR trabectedin[tiab]) NOT ("osteosarcoma"[tiab] OR "Ewing"[tiab] OR "GIST"[tiab])' },
        { slug: "sar-02", number: "02", name: "Bone Sarcoma", query: '("osteosarcoma"[MH] OR "sarcoma, ewing"[MH] OR "chondrosarcoma"[MH] OR "osteosarcoma"[tiab] OR "Ewing sarcoma"[tiab] OR "chondrosarcoma"[tiab] OR "chordoma"[tiab] OR "giant cell tumor of bone"[tiab])' },
        { slug: "sar-03", number: "03", name: "GIST", query: '("gastrointestinal stromal tumors"[MH] OR "gastrointestinal stromal tumour"[tiab] OR "gastrointestinal stromal tumor"[tiab] OR "GIST"[tiab] OR ripretinib[tiab] OR avapritinib[tiab] OR ("imatinib"[tiab] AND "GIST"[tiab]) OR ("sunitinib"[tiab] AND "GIST"[tiab]))' },
        { slug: "sar-04", number: "04", name: "Thyroid & Endocrine Cancer", query: '("thyroid neoplasms"[MH] OR "differentiated thyroid cancer"[tiab] OR "medullary thyroid carcinoma"[tiab] OR "anaplastic thyroid"[tiab] OR "adrenocortical carcinoma"[tiab] OR "pheochromocytoma"[MH] OR "paraganglioma"[MH] OR selpercatinib[tiab] OR (lenvatinib[tiab] AND ("thyroid"[tiab] OR "adrenal"[tiab])))' },
        { slug: "sar-05", number: "05", name: "CUP & Tumour-Agnostic", query: '("neoplasms, unknown primary"[MH] OR "cancer of unknown primary"[tiab] OR "unknown primary"[tiab] OR "tumour-agnostic"[tiab] OR "tumor-agnostic"[tiab] OR "tissue-agnostic"[tiab] OR ("NTRK fusion"[tiab] OR "RET fusion"[tiab]) AND "solid"[tiab])' },
      ],
    },
    {
      slug: "hem-l",
      name: "Haematology — Lymphoid",
      shortName: "Lymphoid",
      code: "HEM-L",
      source: "EHA; ESMO; NCCN; ASH",
      description: "Aggressive NHL/DLBCL, indolent lymphoma & CLL, Hodgkin, myeloma & T-cell/MCL",
      broadQuery: '("lymphoma"[MH] OR "leukemia, lymphocytic, chronic, b-cell"[MH] OR "multiple myeloma"[MH] OR "waldenstrom macroglobulinemia"[MH] OR "light chain amyloidosis"[tiab])',
      substreams: [
        { slug: "heml-01", number: "01", name: "Aggressive NHL & DLBCL", query: '("lymphoma, large b-cell, diffuse"[MH] OR "DLBCL"[tiab] OR "diffuse large B-cell lymphoma"[tiab] OR "high-grade B-cell lymphoma"[tiab] OR "Burkitt lymphoma"[tiab] OR "polatuzumab"[tiab] OR glofitamab[tiab] OR epcoritamab[tiab] OR odronextamab[tiab] OR tafasitamab[tiab])' },
        { slug: "heml-02", number: "02", name: "Indolent NHL & CLL/SLL", query: '("leukemia, lymphocytic, chronic, b-cell"[MH] OR "lymphoma, follicular"[MH] OR "chronic lymphocytic leukemia"[tiab] OR "chronic lymphocytic leukaemia"[tiab] OR "CLL"[tiab] OR "follicular lymphoma"[tiab] OR "marginal zone lymphoma"[tiab] OR "Waldenstrom"[tiab] OR ibrutinib[tiab] OR acalabrutinib[tiab] OR zanubrutinib[tiab] OR pirtobrutinib[tiab] OR venetoclax[tiab])' },
        { slug: "heml-03", number: "03", name: "Hodgkin Lymphoma", query: '("hodgkin disease"[MH] OR "Hodgkin lymphoma"[tiab] OR "classical Hodgkin"[tiab] OR "brentuximab vedotin"[tiab] OR ("nivolumab"[tiab] AND "AVD"[tiab]) OR ("pembrolizumab"[tiab] AND "Hodgkin"[tiab]) OR "BrECADD"[tiab])' },
        { slug: "heml-04", number: "04", name: "Multiple Myeloma & AL", query: '("multiple myeloma"[MH] OR "multiple myeloma"[tiab] OR "smouldering myeloma"[tiab] OR "smoldering myeloma"[tiab] OR "AL amyloidosis"[tiab] OR "light-chain amyloidosis"[tiab] OR daratumumab[tiab] OR isatuximab[tiab] OR teclistamab[tiab] OR talquetamab[tiab] OR elranatamab[tiab] OR ciltacabtagene[tiab] OR idecabtagene[tiab])' },
        { slug: "heml-05", number: "05", name: "Mantle Cell & T-Cell NHL", query: '("lymphoma, mantle-cell"[MH] OR "lymphoma, t-cell"[MH] OR "mantle cell lymphoma"[tiab] OR "peripheral T-cell lymphoma"[tiab] OR "PTCL"[tiab] OR "cutaneous T-cell lymphoma"[tiab] OR "mycosis fungoides"[tiab] OR "Sezary"[tiab] OR mogamulizumab[tiab])' },
      ],
    },
    {
      slug: "hem-m",
      name: "Haematology — Myeloid & Cellular",
      shortName: "Myeloid",
      code: "HEM-M",
      source: "ELN; EHA; ASH; EBMT",
      description: "AML, MDS/MPN, ALL, haematopoietic stem cell transplant & CAR-T/bispecific therapy",
      broadQuery: '("leukemia, myeloid, acute"[MH] OR "myelodysplastic syndromes"[MH] OR "myeloproliferative disorders"[MH] OR "precursor cell lymphoblastic leukemia-lymphoma"[MH] OR "hematopoietic stem cell transplantation"[MH] OR "immunotherapy, adoptive"[MH])',
      substreams: [
        { slug: "hemm-01", number: "01", name: "AML", query: '("leukemia, myeloid, acute"[MH] OR "acute myeloid leukemia"[tiab] OR "acute myeloid leukaemia"[tiab] OR "AML"[tiab] OR "acute promyelocytic"[tiab] OR "APL"[tiab] OR "FLT3"[tiab] OR "NPM1"[tiab] OR "menin inhibitor"[tiab] OR revumenib[tiab] OR quizartinib[tiab] OR gilteritinib[tiab] OR ("venetoclax"[tiab] AND "azacitidine"[tiab]))' },
        { slug: "hemm-02", number: "02", name: "MDS, CML & MPN", query: '("myelodysplastic syndromes"[MH] OR "myeloproliferative disorders"[MH] OR "leukemia, myelogenous, chronic, bcr-abl positive"[MH] OR "myelodysplastic"[tiab] OR "MDS"[tiab] OR "myelofibrosis"[tiab] OR "polycythaemia vera"[tiab] OR "polycythemia vera"[tiab] OR "essential thrombocythaemia"[tiab] OR "CML"[tiab] OR asciminib[tiab] OR luspatercept[tiab] OR imetelstat[tiab] OR ruxolitinib[tiab] OR momelotinib[tiab])' },
        { slug: "hemm-03", number: "03", name: "ALL", query: '("precursor cell lymphoblastic leukemia-lymphoma"[MH] OR "acute lymphoblastic leukemia"[tiab] OR "acute lymphoblastic leukaemia"[tiab] OR "B-ALL"[tiab] OR "T-ALL"[tiab] OR "Ph-positive ALL"[tiab] OR blinatumomab[tiab] OR inotuzumab[tiab] OR ponatinib[tiab] OR "minimal residual disease"[tiab])' },
        { slug: "hemm-04", number: "04", name: "Stem Cell Transplant (HSCT)", query: '("hematopoietic stem cell transplantation"[MH] OR "stem cell transplant"[tiab] OR "allo-HSCT"[tiab] OR "auto-HSCT"[tiab] OR "allogeneic hematopoietic"[tiab] OR "graft-versus-host disease"[tiab] OR "GVHD"[tiab] OR "post-transplant cyclophosphamide"[tiab] OR belumosudil[tiab] OR axatilimab[tiab])' },
        { slug: "hemm-05", number: "05", name: "CAR-T & Bispecific Therapy", query: '("receptors, chimeric antigen"[MH] OR "CAR-T"[tiab] OR "CAR T-cell"[tiab] OR "chimeric antigen receptor"[tiab] OR "bispecific antibody"[tiab] OR "bispecific antibodies"[tiab] OR "T-cell engager"[tiab] OR "cytokine release syndrome"[tiab] OR "ICANS"[tiab] OR ("CRS"[tiab] AND ("lymphoma"[tiab] OR "myeloma"[tiab] OR "leukemia"[tiab] OR "cancer"[tiab])))' },
      ],
    },
  ];

  const JOURNAL_GROUPS = [
    {
      id: "general",
      label: "General High-Impact",
      shortLabel: "High-Impact",
      needsOncoScope: true,
      journals: [
        { displayName: "NEJM", titleAbbrev: "N Engl J Med", approxIf: 96.2 },
        { displayName: "Lancet", titleAbbrev: "Lancet", approxIf: 98.4 },
        { displayName: "JAMA", titleAbbrev: "JAMA", approxIf: 63.1 },
        { displayName: "BMJ", titleAbbrev: "BMJ", approxIf: 39.0 },
        { displayName: "Nature Medicine", titleAbbrev: "Nat Med", approxIf: 87.2 },
        { displayName: "Ann Intern Med", titleAbbrev: "Ann Intern Med", approxIf: 21.4 },
        { displayName: "JAMA Intern Med", titleAbbrev: "JAMA Intern Med", approxIf: 22.5 },
      ],
    },
    {
      id: "flagship",
      label: "Flagship Clinical Oncology",
      shortLabel: "Flagship",
      needsOncoScope: false,
      journals: [
        { displayName: "J Clin Oncol", titleAbbrev: "J Clin Oncol", approxIf: 45.3 },
        { displayName: "Lancet Oncology", titleAbbrev: "Lancet Oncol", approxIf: 51.1 },
        { displayName: "Annals of Oncology", titleAbbrev: "Ann Oncol", approxIf: 51.8 },
        { displayName: "JAMA Oncology", titleAbbrev: "JAMA Oncol", approxIf: 28.4 },
        { displayName: "Nat Rev Clin Oncol", titleAbbrev: "Nat Rev Clin Oncol", approxIf: 81.1 },
        { displayName: "CA Cancer J Clin", titleAbbrev: "CA Cancer J Clin", approxIf: 254.7 },
        { displayName: "ESMO Open", titleAbbrev: "ESMO Open", approxIf: 7.1 },
        { displayName: "JNCI", titleAbbrev: "J Natl Cancer Inst", approxIf: 12.9 },
      ],
    },
    {
      id: "translational",
      label: "Translational & Immuno-Oncology",
      shortLabel: "Immuno/Trans",
      needsOncoScope: false,
      journals: [
        { displayName: "Cancer Discovery", titleAbbrev: "Cancer Discov", approxIf: 29.7 },
        { displayName: "Clin Cancer Res", titleAbbrev: "Clin Cancer Res", approxIf: 11.5 },
        { displayName: "J Immunother Cancer", titleAbbrev: "J Immunother Cancer", approxIf: 10.3 },
        { displayName: "Eur J Cancer", titleAbbrev: "Eur J Cancer", approxIf: 8.4 },
        { displayName: "Br J Cancer", titleAbbrev: "Br J Cancer", approxIf: 9.1 },
        { displayName: "Cancer", titleAbbrev: "Cancer", approxIf: 6.9 },
      ],
    },
    {
      id: "subspecialty",
      label: "Organ-Site & Subspecialty",
      shortLabel: "Organ-Site",
      needsOncoScope: false,
      journals: [
        { displayName: "J Thorac Oncol", titleAbbrev: "J Thorac Oncol", approxIf: 21.0 },
        { displayName: "Lung Cancer", titleAbbrev: "Lung Cancer", approxIf: 5.3 },
        { displayName: "The Breast", titleAbbrev: "Breast", approxIf: 5.7 },
        { displayName: "Gynecol Oncol", titleAbbrev: "Gynecol Oncol", approxIf: 4.7 },
        { displayName: "Eur Urol", titleAbbrev: "Eur Urol", approxIf: 25.3 },
        { displayName: "J Neurooncol", titleAbbrev: "J Neurooncol", approxIf: 3.2 },
        { displayName: "Neuro-Oncology", titleAbbrev: "Neuro Oncol", approxIf: 16.4 },
        { displayName: "Oral Oncology", titleAbbrev: "Oral Oncol", approxIf: 4.0 },
      ],
    },
    {
      id: "haematology",
      label: "Haematology & Cellular Therapy",
      shortLabel: "Haem",
      needsOncoScope: false,
      journals: [
        { displayName: "Blood", titleAbbrev: "Blood", approxIf: 21.0 },
        { displayName: "Lancet Haematol", titleAbbrev: "Lancet Haematol", approxIf: 15.4 },
        { displayName: "J Hematol Oncol", titleAbbrev: "J Hematol Oncol", approxIf: 29.5 },
        { displayName: "Leukemia", titleAbbrev: "Leukemia", approxIf: 12.8 },
        { displayName: "Am J Hematol", titleAbbrev: "Am J Hematol", approxIf: 10.1 },
        { displayName: "Blood Advances", titleAbbrev: "Blood Adv", approxIf: 7.4 },
      ],
    },
    {
      id: "radiation",
      label: "Radiation & Supportive Care",
      shortLabel: "Rad/Supp",
      needsOncoScope: false,
      journals: [
        { displayName: "IJROBP (Red Journal)", titleAbbrev: "Int J Radiat Oncol Biol Phys", approxIf: 6.4 },
        { displayName: "Radiother Oncol", titleAbbrev: "Radiother Oncol", approxIf: 5.7 },
        { displayName: "Support Care Cancer", titleAbbrev: "Support Care Cancer", approxIf: 2.8 },
        { displayName: "J Pain Symptom Manage", titleAbbrev: "J Pain Symptom Manage", approxIf: 3.2 },
      ],
    },
  ];

  const ALL_JOURNALS = JOURNAL_GROUPS.flatMap((g) => g.journals);

  const IMPACT_FACTORS = {
    "n engl j med": 96.2, "the new england journal of medicine": 96.2,
    "lancet": 98.4, "the lancet": 98.4, "jama": 63.1, "bmj": 39.0, "the bmj": 39.0,
    "nat med": 87.2, "nature medicine": 87.2, "nature": 50.5, "science": 44.7, "cell": 64.5,
    "nat commun": 14.7, "nature communications": 14.7, "sci transl med": 15.8,
    "science translational medicine": 15.8, "sci adv": 13.6, "elife": 6.4, "plos med": 10.5,
    "jama netw open": 13.8, "bmj open": 3.4, "ann intern med": 21.4, "annals of internal medicine": 21.4,
    "jama intern med": 22.5, "j clin invest": 15.9, "jci insight": 6.0, "cell rep": 8.8,
    "cell rep med": 14.3, "proc natl acad sci u s a": 10.7, "eclinicalmedicine": 9.6,
    "ebiomedicine": 9.7, "lancet reg health eur": 13.6, "lancet glob health": 34.3,
    "lancet healthy longev": 13.4, "nat rev dis primers": 76.9, "nat rev drug discov": 84.3,
    "nat rev immunol": 100.3, "nat rev mol cell biol": 113.0, "nat genet": 41.3,
    "nat immunol": 27.7, "immunity": 25.5, "bmc med": 9.3, "j intern med": 9.0,
    "ann med": 9.1, "mayo clin proc": 8.5,
    "ca cancer j clin": 254.7, "nat rev clin oncol": 81.1, "nat rev cancer": 72.5,
    "ann oncol": 51.8, "annals of oncology": 51.8, "lancet oncol": 51.1,
    "the lancet oncology": 51.1, "j clin oncol": 45.3, "journal of clinical oncology": 45.3,
    "cancer cell": 48.8, "cancer discov": 29.7, "cancer discovery": 29.7,
    "jama oncol": 28.4, "jama oncology": 28.4, "nat cancer": 23.5, "nature cancer": 23.5,
    "j natl cancer inst": 12.9, "clin cancer res": 11.5, "clinical cancer research": 11.5,
    "cancer res": 12.5, "cancer treat rev": 10.5, "j immunother cancer": 10.3,
    "mol cancer": 27.7, "signal transduct target ther": 40.8, "br j cancer": 9.1,
    "eur j cancer": 8.4, "esmo open": 7.1, "cancer": 6.9, "jco precis oncol": 5.3,
    "jco clin cancer inform": 4.4, "jco oncol pract": 4.1, "jco glob oncol": 3.2,
    "oncologist": 5.7, "int j cancer": 5.7, "target oncol": 5.5, "j natl compr canc netw": 14.8,
    "cancer commun": 20.1, "npj precis oncol": 6.8, "cancer epidemiol biomarkers prev": 4.3,
    "cancer med": 3.8, "cancers": 5.2, "front oncol": 4.7, "bmc cancer": 4.9,
    "cancer lett": 9.1, "oncogene": 6.9, "clin transl oncol": 3.0, "curr oncol": 2.8,
    "curr treat options oncol": 3.8, "crit rev oncol hematol": 5.5, "semin cancer biol": 12.1,
    "semin oncol": 3.6, "eur j cancer care": 2.2, "oncol rep": 3.8, "oncol lett": 2.9,
    "oncology": 2.5, "cancer control": 2.6, "cancer manag res": 2.5, "cancer sci": 4.5,
    "asia pac j clin oncol": 2.0, "acta oncol": 2.7, "j cancer res clin oncol": 2.7,
    "cancer immunol res": 8.1, "cancer immunol immunother": 4.6, "oncoimmunology": 6.5,
    "j immunother": 3.2, "cytotherapy": 3.7, "front immunol": 7.3, "j transl med": 6.1,
    "clin transl med": 10.6, "mol oncol": 5.0, "mol cancer ther": 5.3, "mol cancer res": 4.1,
    "drug resist updat": 15.8, "trends cancer": 14.3, "cancer metastasis rev": 7.7,
    "biochim biophys acta rev cancer": 9.7,
    "j thorac oncol": 21.0, "journal of thoracic oncology": 21.0, "lancet respir med": 76.2,
    "lung cancer": 5.3, "clin lung cancer": 3.3, "jto clin res rep": 3.0,
    "transl lung cancer res": 4.0, "thorax": 9.0, "eur respir j": 16.6, "chest": 9.5,
    "j thorac cardiovasc surg": 4.9, "ann thorac surg": 3.6, "eur j cardiothorac surg": 3.1,
    "breast": 5.7, "the breast": 5.7, "npj breast cancer": 6.5, "breast cancer res": 6.1,
    "breast cancer res treat": 3.0, "clin breast cancer": 2.9, "breast cancer": 4.0,
    "breast j": 2.0, "breast care": 2.1,
    "gastroenterology": 25.7, "gut": 24.5, "lancet gastroenterol hepatol": 30.9,
    "j hepatol": 26.8, "hepatology": 13.3, "clin gastroenterol hepatol": 13.4,
    "liver cancer": 11.6, "jhep rep": 8.2, "liver int": 7.0, "gastric cancer": 6.0,
    "dis colon rectum": 3.2, "colorectal dis": 3.4, "clin colorectal cancer": 3.3,
    "j gastrointest oncol": 2.1, "pancreatology": 3.8, "pancreas": 3.2,
    "aliment pharmacol ther": 7.5, "esophagus": 2.3, "hpb": 2.7,
    "eur urol": 25.3, "european urology": 25.3, "eur urol oncol": 8.3, "eur urol focus": 4.8,
    "j urol": 5.9, "bju int": 3.7, "prostate cancer prostatic dis": 5.1, "prostate": 2.6,
    "urol oncol": 2.4, "clin genitourin cancer": 2.3, "world j urol": 2.8,
    "bladder cancer": 2.2, "kidney cancer": 2.0,
    "gynecol oncol": 4.7, "gynecologic oncology": 4.7, "int j gynecol cancer": 4.1,
    "j gynecol oncol": 3.4, "am j obstet gynecol": 9.8, "obstet gynecol": 6.1,
    "bjog": 5.8, "hum reprod update": 14.8,
    "pigment cell melanoma res": 3.4, "melanoma res": 2.2, "j am acad dermatol": 12.8,
    "jama dermatol": 14.2, "br j dermatol": 11.0, "j invest dermatol": 5.7, "eur j dermatol": 2.0,
    "neuro oncol": 16.4, "neuro-oncology": 16.4, "neurooncol adv": 3.7, "neurooncol pract": 2.7,
    "j neurooncol": 3.2, "oral oncol": 4.0, "oral oncology": 4.0, "head neck": 3.4,
    "jama otolaryngol head neck surg": 6.0, "laryngoscope": 2.2, "j neurosurg": 3.5,
    "neurosurgery": 3.9, "brain": 10.6, "jama neurol": 29.0, "lancet neurol": 46.5,
    "sarcoma": 2.5, "j clin endocrinol metab": 5.5, "thyroid": 5.3, "endocr relat cancer": 4.1,
    "neuroendocrinology": 4.5, "eur j endocrinol": 5.0, "orphan j rare dis": 3.4,
    "blood": 21.0, "lancet haematol": 15.4, "the lancet haematology": 15.4,
    "j hematol oncol": 29.5, "leukemia": 12.8, "am j hematol": 10.1,
    "haematologica": 8.2, "blood adv": 7.4, "blood advances": 7.4, "blood cancer j": 12.9,
    "blood cancer discov": 11.5, "blood rev": 6.9, "br j haematol": 5.1,
    "bone marrow transplant": 4.5, "transplant cell ther": 3.2, "biol blood marrow transplant": 3.5,
    "leuk lymphoma": 2.2, "leuk res": 2.1, "eur j haematol": 2.3, "ann hematol": 3.0,
    "hematol oncol": 3.3, "clin lymphoma myeloma leuk": 2.7, "hemasphere": 7.6,
    "j thrombosis haemost": 5.5, "thromb haemost": 5.0, "curr hematol malig rep": 2.4,
    "acta haematol": 1.8, "exp hematol": 2.5,
    "int j radiat oncol biol phys": 6.4, "radiother oncol": 5.7, "pract radiat oncol": 3.5,
    "adv radiat oncol": 2.2, "radiat oncol": 3.3, "clin oncol": 3.2, "strahlenther onkol": 2.7,
    "semin radiat oncol": 3.3, "brachytherapy": 1.8,
    "support care cancer": 2.8, "j pain symptom manage": 3.2, "palliat med": 3.6,
    "bmj support palliat care": 2.0, "j palliat med": 2.2, "j geriatr oncol": 3.0,
    "j cancer surviv": 3.4, "psychooncology": 3.3, "j cachexia sarcopenia muscle": 9.4,
    "curr opin support palliat care": 2.2,
    "ann surg oncol": 4.5, "eur j surg oncol": 4.2, "j surg oncol": 2.8, "ann surg": 9.8,
    "br j surg": 8.6, "jama surg": 16.9, "radiology": 12.1, "j nucl med": 9.9,
    "eur j nucl med mol imaging": 9.1, "eur radiol": 5.9, "mod pathol": 6.6,
    "histopathology": 4.5, "am j surg pathol": 4.5, "j clin pathol": 3.0, "j thorac imaging": 2.5,
    "npj digit med": 12.4, "lancet digit health": 23.8, "j am med inform assoc": 6.4,
    "drugs": 10.2, "clin pharmacol ther": 7.5, "drug saf": 4.5, "int j epidemiol": 7.7,
    "am j epidemiol": 5.0, "sci rep": 4.6, "plos one": 3.0, "genome med": 10.4, "genome biol": 12.3,
  };

  function normalizeJournal(value) {
    return String(value || "")
      .toLowerCase()
      .replace(/\./g, "")
      .replace(/\s+/g, " ")
      .trim();
  }

  function stripParens(value) {
    return value.replace(/\s*\([^)]+\)$/, "").trim();
  }

  function lookupImpactFactor(journalIso, journalTitle) {
    const candidates = [journalIso, journalTitle].map(normalizeJournal).filter(Boolean);
    for (const c of candidates) {
      if (IMPACT_FACTORS[c] != null) return IMPACT_FACTORS[c];
      const stripped = stripParens(c);
      if (stripped && IMPACT_FACTORS[stripped] != null) return IMPACT_FACTORS[stripped];
    }
    return null;
  }

  const STUDY_FILTERS = [
    { id: "ALL", label: "All Types", clause: "" },
    { id: "RCT_PHASE3", label: "Phase III / RCT", clause: 'AND ("randomized controlled trial"[pt] OR "clinical trial, phase iii"[pt])' },
    { id: "EARLY_PHASE", label: "Phase I–II", clause: 'AND ("clinical trial, phase i"[pt] OR "clinical trial, phase ii"[pt])' },
    { id: "SYS_REVIEW", label: "Systematic Review", clause: 'AND "systematic review"[pt]' },
    { id: "META_ANALYSIS", label: "Meta-Analysis", clause: 'AND "meta-analysis"[pt]' },
    { id: "GUIDELINE", label: "Guideline", clause: 'AND ("practice guideline"[pt] OR "guideline"[pt])' },
    { id: "REVIEW", label: "Review", clause: 'AND "review"[pt]' },
  ];

  const IF_FILTERS = [
    { id: "ANY", label: "Any IF", minIf: 0 },
    { id: "GE_5", label: "IF ≥ 5", minIf: 5 },
    { id: "GE_10", label: "IF ≥ 10", minIf: 10 },
    { id: "GE_20", label: "IF ≥ 20", minIf: 20 },
    { id: "GE_40", label: "IF ≥ 40", minIf: 40 },
  ];

  const DATE_WINDOWS = [
    { id: "D7", label: "7d", days: 7 },
    { id: "D14", label: "14d", days: 14 },
    { id: "D30", label: "30d", days: 30 },
    { id: "D90", label: "90d", days: 90 },
  ];

  global.ONCO_DATA = {
    HUMAN_EVIDENCE_CLAUSE,
    ONCO_SCOPE_CLAUSE,
    STREAM_ACCENTS,
    TUMOUR_STREAMS,
    JOURNAL_GROUPS,
    ALL_JOURNALS,
    STUDY_FILTERS,
    IF_FILTERS,
    DATE_WINDOWS,
    lookupImpactFactor,
    normalizeJournal,
    stripParens,
  };
})(window);
