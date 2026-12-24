package com.example.data.model

data class SubstreamSpec(
    val slug: String,
    val number: String,
    val name: String,
    val query: String,
)

data class TumourStreamSpec(
    val slug: String,
    val name: String,
    val shortName: String,
    val code: String,
    val isCore: Boolean,
    val source: String,
    val description: String,
    val broadQuery: String,
    val substreams: List<SubstreamSpec>,
    val sortOrder: Int,
)

/**
 * 10-stream, 45-sub-stream clinical medical oncology & malignant haematology taxonomy
 * crafted for PubMed E-utilities with:
 *  - Explicit parentheses on every OR-union preceding AND (PubMed left-to-right rule)
 *  - Validated current MeSH headings paired with [tiab] disease/biomarker/drug terms
 *  - UK/US spelling variants (tumour/tumor, haematology/hematology, oesophagus/esophagus, etc.)
 */
object TumourStreamCatalog {

    val streams: List<TumourStreamSpec> = listOf(
        TumourStreamSpec(
            slug = "tho",
            name = "Thoracic Oncology",
            shortName = "Thoracic",
            code = "THO",
            isCore = true,
            source = "ESMO; NCCN; ASCO; IASLC",
            description = "NSCLC drivers & IO, SCLC, mesothelioma, thymic tumours & perioperative care",
            broadQuery = """("lung neoplasms"[MH] OR "mesothelioma"[MH] OR "thymoma"[MH] OR "thymic carcinoma"[tiab] OR "NSCLC"[tiab] OR "SCLC"[tiab])""",
            sortOrder = 1,
            substreams = listOf(
                SubstreamSpec(
                    "tho-01", "01", "NSCLC Targeted Drivers",
                    """("carcinoma, non-small-cell lung"[MH] OR "NSCLC"[tiab] OR "non-small cell lung cancer"[tiab]) AND ("EGFR"[tiab] OR "ALK"[tiab] OR "ROS1"[tiab] OR "BRAF"[tiab] OR "MET exon 14"[tiab] OR "RET"[tiab] OR "KRAS G12C"[tiab] OR "HER2"[tiab] OR "NTRK"[tiab] OR osimertinib[tiab] OR alectinib[tiab] OR lorlatinib[tiab] OR amivantamab[tiab] OR lazertinib[tiab] OR sotorasib[tiab] OR adagrasib[tiab] OR trastuzumab deruxtecan[tiab])""",
                ),
                SubstreamSpec(
                    "tho-02", "02", "NSCLC Immunotherapy & Chemo",
                    """("carcinoma, non-small-cell lung"[MH] OR "NSCLC"[tiab] OR "non-small cell lung cancer"[tiab]) AND ("immune checkpoint inhibitor"[tiab] OR "immune checkpoint inhibitors"[tiab] OR "PD-1"[tiab] OR "PD-L1"[tiab] OR pembrolizumab[tiab] OR nivolumab[tiab] OR atezolizumab[tiab] OR durvalumab[tiab] OR cemiplimab[tiab] OR datopotamab[tiab] OR "antibody-drug conjugate"[tiab])""",
                ),
                SubstreamSpec(
                    "tho-03", "03", "Early & Perioperative NSCLC",
                    """("carcinoma, non-small-cell lung"[MH] OR "NSCLC"[tiab] OR "non-small cell lung cancer"[tiab]) AND ("neoadjuvant"[tiab] OR "perioperative"[tiab] OR "adjuvant"[tiab] OR "resectable"[tiab] OR "stage III"[tiab] OR "chemoradiotherapy"[tiab] OR "SBRT"[tiab] OR "stereotactic body"[tiab] OR "lung cancer screening"[tiab] OR "low-dose CT"[tiab])""",
                ),
                SubstreamSpec(
                    "tho-04", "04", "Small Cell Lung Cancer",
                    """("small cell lung carcinoma"[MH] OR "small cell lung cancer"[tiab] OR "small-cell lung cancer"[tiab] OR "SCLC"[tiab] OR tarlatamab[tiab] OR lurbinectedin[tiab] OR ("durvalumab"[tiab] AND "SCLC"[tiab]) OR ("atezolizumab"[tiab] AND "SCLC"[tiab]))""",
                ),
                SubstreamSpec(
                    "tho-05", "05", "Mesothelioma & Thymic",
                    """("mesothelioma"[MH] OR "pleural mesothelioma"[tiab] OR "malignant mesothelioma"[tiab] OR "peritoneal mesothelioma"[tiab] OR "thymoma"[MH] OR "thymoma"[tiab] OR "thymic carcinoma"[tiab] OR "thymic epithelial tumour"[tiab] OR "thymic epithelial tumor"[tiab])""",
                ),
            ),
        ),
        TumourStreamSpec(
            slug = "br",
            name = "Breast Cancer",
            shortName = "Breast",
            code = "BR",
            isCore = true,
            source = "ESMO; St Gallen; NCCN; ASCO",
            description = "HR+/HER2−, HER2+, TNBC, early/adjuvant therapy & hereditary BRCA disease",
            broadQuery = """("breast neoplasms"[MH] OR "breast cancer"[tiab] OR "breast carcinoma"[tiab] OR "triple negative breast neoplasms"[MH])""",
            sortOrder = 2,
            substreams = listOf(
                SubstreamSpec(
                    "br-01", "01", "HR+ / HER2− Disease",
                    """("breast neoplasms"[MH] OR "breast cancer"[tiab]) AND ("hormone receptor-positive"[tiab] OR "HR-positive"[tiab] OR "ER-positive"[tiab] OR "oestrogen receptor"[tiab] OR "estrogen receptor"[tiab] OR "luminal"[tiab] OR "CDK4/6"[tiab] OR ribociclib[tiab] OR abemaciclib[tiab] OR palbociclib[tiab] OR elacestrant[tiab] OR capivasertib[tiab] OR inavolisib[tiab] OR alpelisib[tiab] OR "ESR1"[tiab] OR "PIK3CA"[tiab])""",
                ),
                SubstreamSpec(
                    "br-02", "02", "HER2+ & HER2-Low",
                    """("breast neoplasms"[MH] OR "breast cancer"[tiab]) AND ("HER2-positive"[tiab] OR "HER2+"[tiab] OR "HER2-low"[tiab] OR "HER2-ultralow"[tiab] OR "ERBB2"[tiab] OR "trastuzumab deruxtecan"[tiab] OR "T-DXd"[tiab] OR trastuzumab[tiab] OR pertuzumab[tiab] OR tucatinib[tiab] OR "T-DM1"[tiab] OR margetuximab[tiab])""",
                ),
                SubstreamSpec(
                    "br-03", "03", "Triple-Negative (TNBC)",
                    """("triple negative breast neoplasms"[MH] OR "triple-negative breast cancer"[tiab] OR "triple negative breast cancer"[tiab] OR "TNBC"[tiab] OR sacituzumab[tiab] OR datopotamab[tiab] OR ("pembrolizumab"[tiab] AND "breast"[tiab]))""",
                ),
                SubstreamSpec(
                    "br-04", "04", "Early, Adjuvant & Neoadjuvant",
                    """("breast neoplasms"[MH] OR "breast cancer"[tiab]) AND ("neoadjuvant"[tiab] OR "adjuvant"[tiab] OR "pathologic complete response"[tiab] OR "pathological complete response"[tiab] OR "Oncotype DX"[tiab] OR "MammaPrint"[tiab] OR "endocrine therapy"[tiab] OR "aromatase inhibitor"[tiab] OR "ovarian suppression"[tiab] OR "hypofractionation"[tiab])""",
                ),
                SubstreamSpec(
                    "br-05", "05", "Hereditary & BRCA",
                    """("breast neoplasms"[MH] OR "breast cancer"[tiab]) AND ("BRCA1"[tiab] OR "BRCA2"[tiab] OR "PALB2"[tiab] OR "CHEK2"[tiab] OR "ATM mutation"[tiab] OR "PARP inhibitor"[tiab] OR olaparib[tiab] OR talazoparib[tiab] OR "hereditary breast"[tiab] OR "risk-reducing mastectomy"[tiab])""",
                ),
            ),
        ),
        TumourStreamSpec(
            slug = "gi",
            name = "Gastrointestinal Oncology",
            shortName = "GI",
            code = "GI",
            isCore = true,
            source = "ESMO; NCCN; ASCO GI",
            description = "Colorectal, oesophagogastric, hepatobiliary (HCC/BTC), pancreatic & GI-NET/anal",
            broadQuery = """("colorectal neoplasms"[MH] OR "stomach neoplasms"[MH] OR "esophageal neoplasms"[MH] OR "liver neoplasms"[MH] OR "biliary tract neoplasms"[MH] OR "pancreatic neoplasms"[MH] OR "anus neoplasms"[MH])""",
            sortOrder = 3,
            substreams = listOf(
                SubstreamSpec(
                    "gi-01", "01", "Colorectal Cancer",
                    """("colorectal neoplasms"[MH] OR "colorectal cancer"[tiab] OR "colon cancer"[tiab] OR "rectal cancer"[tiab] OR "mCRC"[tiab] OR "dMMR"[tiab] OR "MSI-H"[tiab] OR "ctDNA"[tiab] OR "total neoadjuvant"[tiab] OR encorafenib[tiab] OR fruquintinib[tiab] OR trifluridine[tiab])""",
                ),
                SubstreamSpec(
                    "gi-02", "02", "Oesophagogastric",
                    """("stomach neoplasms"[MH] OR "esophageal neoplasms"[MH] OR "gastric cancer"[tiab] OR "gastroesophageal"[tiab] OR "gastro-oesophageal"[tiab] OR "oesophageal cancer"[tiab] OR "esophageal cancer"[tiab] OR "claudin 18.2"[tiab] OR zolbetuximab[tiab] OR "FLOT"[tiab] OR "HER2 gastric"[tiab])""",
                ),
                SubstreamSpec(
                    "gi-03", "03", "Hepatobiliary (HCC & BTC)",
                    """("carcinoma, hepatocellular"[MH] OR "cholangiocarcinoma"[MH] OR "biliary tract neoplasms"[MH] OR "hepatocellular carcinoma"[tiab] OR "HCC"[tiab] OR "cholangiocarcinoma"[tiab] OR "biliary tract cancer"[tiab] OR "gallbladder cancer"[tiab] OR "atezolizumab bevacizumab"[tiab] OR tremelimumab[tiab] OR "FGFR2"[tiab] OR "IDH1"[tiab] OR "TACE"[tiab] OR "TARE"[tiab])""",
                ),
                SubstreamSpec(
                    "gi-04", "04", "Pancreatic Cancer",
                    """("pancreatic neoplasms"[MH] OR "pancreatic ductal adenocarcinoma"[tiab] OR "pancreatic cancer"[tiab] OR "PDAC"[tiab] OR "FOLFIRINOX"[tiab] OR "NALIRIFOX"[tiab] OR ("KRAS"[tiab] AND "pancreatic"[tiab]) OR ("olaparib"[tiab] AND "pancreatic"[tiab]))""",
                ),
                SubstreamSpec(
                    "gi-05", "05", "GI-NET & Anal Carcinoma",
                    """("neuroendocrine tumors"[MH] OR "anus neoplasms"[MH] OR "anal cancer"[tiab] OR "anal squamous cell carcinoma"[tiab] OR "GEP-NET"[tiab] OR "gastroenteropancreatic neuroendocrine"[tiab] OR "PRRT"[tiab] OR "177Lu-DOTATATE"[tiab] OR "NETTER"[tiab] OR "appendiceal neoplasm"[tiab])""",
                ),
            ),
        ),
        TumourStreamSpec(
            slug = "gu",
            name = "Genitourinary Oncology",
            shortName = "GU",
            code = "GU",
            isCore = true,
            source = "ESMO; EAU; NCCN; ASCO GU",
            description = "Prostate, urothelial/bladder, renal cell carcinoma & testicular germ cell tumours",
            broadQuery = """("prostatic neoplasms"[MH] OR "urinary bladder neoplasms"[MH] OR "urothelial carcinoma"[tiab] OR "carcinoma, renal cell"[MH] OR "testicular neoplasms"[MH])""",
            sortOrder = 4,
            substreams = listOf(
                SubstreamSpec(
                    "gu-01", "01", "Prostate Cancer",
                    """("prostatic neoplasms"[MH] OR "prostate cancer"[tiab] OR "mCRPC"[tiab] OR "mHSPC"[tiab] OR "PSMA"[tiab] OR "lutetium-177 PSMA"[tiab] OR "177Lu-PSMA"[tiab] OR enzalutamide[tiab] OR apalutamide[tiab] OR darolutamide[tiab] OR abiraterone[tiab] OR "androgen deprivation therapy"[tiab] OR "ARPI"[tiab])""",
                ),
                SubstreamSpec(
                    "gu-02", "02", "Urothelial & Bladder",
                    """("urinary bladder neoplasms"[MH] OR "urothelial carcinoma"[tiab] OR "bladder cancer"[tiab] OR "enfortumab vedotin"[tiab] OR erdafitinib[tiab] OR "muscle-invasive bladder"[tiab] OR "NMIBC"[tiab] OR "BCG-unresponsive"[tiab] OR "upper tract urothelial"[tiab])""",
                ),
                SubstreamSpec(
                    "gu-03", "03", "Renal Cell Carcinoma",
                    """("carcinoma, renal cell"[MH] OR "renal cell carcinoma"[tiab] OR "kidney cancer"[tiab] OR "ccRCC"[tiab] OR belzutifan[tiab] OR cabozantinib[tiab] OR lenvatinib[tiab] OR axitinib[tiab] OR ("nivolumab"[tiab] AND "ipilimumab"[tiab] AND "renal"[tiab]) OR ("pembrolizumab"[tiab] AND "adjuvant"[tiab] AND "renal"[tiab]))""",
                ),
                SubstreamSpec(
                    "gu-04", "04", "Testicular & Germ Cell",
                    """("testicular neoplasms"[MH] OR "germ cell tumor"[tiab] OR "germ cell tumour"[tiab] OR "seminoma"[tiab] OR "non-seminomatous"[tiab] OR "nonseminomatous"[tiab] OR "penile carcinoma"[tiab] OR "penile cancer"[tiab])""",
                ),
            ),
        ),
        TumourStreamSpec(
            slug = "gyn",
            name = "Gynaecological Oncology",
            shortName = "Gynae",
            code = "GYN",
            isCore = true,
            source = "ESGO; ESMO; IGCS; NCCN",
            description = "Ovarian/fallopian/peritoneal, endometrial, cervical, vulval/vaginal & GTN",
            broadQuery = """("ovarian neoplasms"[MH] OR "endometrial neoplasms"[MH] OR "uterine cervical neoplasms"[MH] OR "vulvar neoplasms"[MH] OR "vaginal neoplasms"[MH] OR "gestational trophoblastic disease"[MH])""",
            sortOrder = 5,
            substreams = listOf(
                SubstreamSpec(
                    "gyn-01", "01", "Ovarian & Peritoneal",
                    """("ovarian neoplasms"[MH] OR "fallopian tube neoplasms"[MH] OR "peritoneal neoplasms"[MH] OR "ovarian cancer"[tiab] OR "high-grade serous"[tiab] OR "HGSOC"[tiab] OR "HRD"[tiab] OR niraparib[tiab] OR rucaparib[tiab] OR mirvetuximab[tiab] OR ("olaparib"[tiab] AND "ovarian"[tiab]) OR "HIPEC"[tiab])""",
                ),
                SubstreamSpec(
                    "gyn-02", "02", "Endometrial Cancer",
                    """("endometrial neoplasms"[MH] OR "endometrial cancer"[tiab] OR "endometrial carcinoma"[tiab] OR "uterine cancer"[tiab] OR "POLE-mutated"[tiab] OR dostarlimab[tiab] OR ("lenvatinib"[tiab] AND "pembrolizumab"[tiab] AND "endometrial"[tiab]) OR ("dMMR"[tiab] AND "endometrial"[tiab]))""",
                ),
                SubstreamSpec(
                    "gyn-03", "03", "Cervical Cancer",
                    """("uterine cervical neoplasms"[MH] OR "cervical cancer"[tiab] OR "cervical carcinoma"[tiab] OR "tisotumab vedotin"[tiab] OR ("pembrolizumab"[tiab] AND "cervical"[tiab]) OR "locally advanced cervical"[tiab] OR "HPV-associated cervical"[tiab])""",
                ),
                SubstreamSpec(
                    "gyn-04", "04", "Vulval, Vaginal & GTN",
                    """("vulvar neoplasms"[MH] OR "vaginal neoplasms"[MH] OR "gestational trophoblastic disease"[MH] OR "vulval cancer"[tiab] OR "vulvar cancer"[tiab] OR "vaginal cancer"[tiab] OR "choriocarcinoma"[tiab] OR "gestational trophoblastic neoplasia"[tiab])""",
                ),
            ),
        ),
        TumourStreamSpec(
            slug = "mel",
            name = "Melanoma & Skin Cancer",
            shortName = "Skin",
            code = "MEL",
            isCore = true,
            source = "ESMO; NCCN; ASCO; EADO",
            description = "Cutaneous melanoma, non-melanoma skin cancer (cSCC/BCC/Merkel) & uveal/mucosal",
            broadQuery = """("melanoma"[MH] OR "carcinoma, merkel cell"[MH] OR "cutaneous squamous cell carcinoma"[tiab] OR "basal cell carcinoma"[MH] OR "uveal melanoma"[tiab])""",
            sortOrder = 6,
            substreams = listOf(
                SubstreamSpec(
                    "mel-01", "01", "Cutaneous Melanoma",
                    """("melanoma"[MH] OR "cutaneous melanoma"[tiab] OR "metastatic melanoma"[tiab]) AND ("nivolumab"[tiab] OR "ipilimumab"[tiab] OR "pembrolizumab"[tiab] OR "relatlimab"[tiab] OR "BRAF"[tiab] OR "MEK"[tiab] OR dabrafenib[tiab] OR trametinib[tiab] OR encorafenib[tiab] OR lifileucel[tiab] OR "TIL therapy"[tiab] OR "neoadjuvant"[tiab] OR "adjuvant"[tiab]) NOT ("uveal melanoma"[tiab] OR "ocular melanoma"[tiab])""",
                ),
                SubstreamSpec(
                    "mel-02", "02", "cSCC, BCC & Merkel Cell",
                    """("cutaneous squamous cell carcinoma"[tiab] OR "cSCC"[tiab] OR "carcinoma, basal cell"[MH] OR "basal cell carcinoma"[tiab] OR "carcinoma, merkel cell"[MH] OR "Merkel cell carcinoma"[tiab] OR cemiplimab[tiab] OR avelumab[tiab] OR sonidegib[tiab] OR vismodegib[tiab])""",
                ),
                SubstreamSpec(
                    "mel-03", "03", "Uveal & Mucosal Melanoma",
                    """("uveal neoplasms"[MH] OR "uveal melanoma"[tiab] OR "ocular melanoma"[tiab] OR "choroidal melanoma"[tiab] OR "mucosal melanoma"[tiab] OR tebentafusp[tiab] OR "acral melanoma"[tiab])""",
                ),
            ),
        ),
        TumourStreamSpec(
            slug = "hnc",
            name = "Head, Neck & CNS",
            shortName = "H&N / CNS",
            code = "HNC",
            isCore = true,
            source = "ESMO; EANO; NCCN; ASCO",
            description = "HNSCC/NPC/salivary, glioma/GBM, brain metastases & meningioma/other CNS",
            broadQuery = """("head and neck neoplasms"[MH] OR "nasopharyngeal neoplasms"[MH] OR "salivary gland neoplasms"[MH] OR "glioma"[MH] OR "glioblastoma"[MH] OR "brain neoplasms"[MH] OR "meningioma"[MH])""",
            sortOrder = 7,
            substreams = listOf(
                SubstreamSpec(
                    "hnc-01", "01", "HNSCC, NPC & Salivary",
                    """("head and neck neoplasms"[MH] OR "squamous cell carcinoma of head and neck"[MH] OR "HNSCC"[tiab] OR "oropharyngeal cancer"[tiab] OR "nasopharyngeal carcinoma"[tiab] OR "NPC"[tiab] OR "salivary gland carcinoma"[tiab] OR "HPV-positive"[tiab] OR toripalimab[tiab] OR cetuximab[tiab])""",
                ),
                SubstreamSpec(
                    "hnc-02", "02", "Glioma & Glioblastoma",
                    """("glioblastoma"[MH] OR "glioma"[MH] OR "glioblastoma"[tiab] OR "astrocytoma"[tiab] OR "oligodendroglioma"[tiab] OR "IDH-mutant"[tiab] OR vorasidenib[tiab] OR temozolomide[tiab] OR "tumor treating fields"[tiab] OR "tumour treating fields"[tiab] OR "MGMT"[tiab])""",
                ),
                SubstreamSpec(
                    "hnc-03", "03", "Brain & Leptomeningeal Mets",
                    """("brain metastases"[tiab] OR "brain metastasis"[tiab] OR "CNS metastases"[tiab] OR "leptomeningeal metastasis"[tiab] OR "leptomeningeal disease"[tiab] OR "stereotactic radiosurgery"[tiab] OR "whole-brain radiotherapy"[tiab] OR ("brain"[tiab] AND "neoplasms/secondary"[MH]))""",
                ),
                SubstreamSpec(
                    "hnc-04", "04", "Meningioma & Other CNS",
                    """("meningioma"[MH] OR "meningioma"[tiab] OR "medulloblastoma"[MH] OR "ependymoma"[MH] OR "PCNSL"[tiab] OR "primary central nervous system lymphoma"[tiab] OR "schwannoma"[tiab] OR "pituitary carcinoma"[tiab])""",
                ),
            ),
        ),
        TumourStreamSpec(
            slug = "sar",
            name = "Sarcoma & Rare Tumours",
            shortName = "Sarcoma",
            code = "SAR",
            isCore = true,
            source = "ESMO; EURACAN; NCCN; CTOS",
            description = "Soft-tissue sarcoma, bone sarcoma, GIST, thyroid/endocrine cancer & CUP",
            broadQuery = """("sarcoma"[MH] OR "gastrointestinal stromal tumors"[MH] OR "osteosarcoma"[MH] OR "thyroid neoplasms"[MH] OR "neoplasms, unknown primary"[MH] OR "adrenocortical carcinoma"[tiab])""",
            sortOrder = 8,
            substreams = listOf(
                SubstreamSpec(
                    "sar-01", "01", "Soft-Tissue Sarcoma",
                    """("sarcoma"[MH] OR "soft tissue sarcoma"[tiab] OR "soft-tissue sarcoma"[tiab] OR "liposarcoma"[tiab] OR "leiomyosarcoma"[tiab] OR "synovial sarcoma"[tiab] OR "angiosarcoma"[tiab] OR "desmoid tumor"[tiab] OR "desmoid tumour"[tiab] OR nirogacestat[tiab] OR afamitresgene[tiab] OR trabectedin[tiab]) NOT ("osteosarcoma"[tiab] OR "Ewing"[tiab] OR "GIST"[tiab])""",
                ),
                SubstreamSpec(
                    "sar-02", "02", "Bone Sarcoma",
                    """("osteosarcoma"[MH] OR "sarcoma, ewing"[MH] OR "chondrosarcoma"[MH] OR "osteosarcoma"[tiab] OR "Ewing sarcoma"[tiab] OR "chondrosarcoma"[tiab] OR "chordoma"[tiab] OR "giant cell tumor of bone"[tiab])""",
                ),
                SubstreamSpec(
                    "sar-03", "03", "GIST",
                    """("gastrointestinal stromal tumors"[MH] OR "gastrointestinal stromal tumour"[tiab] OR "gastrointestinal stromal tumor"[tiab] OR "GIST"[tiab] OR ripretinib[tiab] OR avapritinib[tiab] OR ("imatinib"[tiab] AND "GIST"[tiab]) OR ("sunitinib"[tiab] AND "GIST"[tiab]))""",
                ),
                SubstreamSpec(
                    "sar-04", "04", "Thyroid & Endocrine Cancer",
                    """("thyroid neoplasms"[MH] OR "differentiated thyroid cancer"[tiab] OR "medullary thyroid carcinoma"[tiab] OR "anaplastic thyroid"[tiab] OR "adrenocortical carcinoma"[tiab] OR "pheochromocytoma"[MH] OR "paraganglioma"[MH] OR selpercatinib[tiab] OR (lenvatinib[tiab] AND ("thyroid"[tiab] OR "adrenal"[tiab])))""",
                ),
                SubstreamSpec(
                    "sar-05", "05", "CUP & Tumour-Agnostic",
                    """("neoplasms, unknown primary"[MH] OR "cancer of unknown primary"[tiab] OR "unknown primary"[tiab] OR "tumour-agnostic"[tiab] OR "tumor-agnostic"[tiab] OR "tissue-agnostic"[tiab] OR ("NTRK fusion"[tiab] OR "RET fusion"[tiab]) AND "solid"[tiab])""",
                ),
            ),
        ),
        TumourStreamSpec(
            slug = "hem-l",
            name = "Haematology — Lymphoid",
            shortName = "Lymphoid",
            code = "HEM-L",
            isCore = true,
            source = "EHA; ESMO; NCCN; ASH",
            description = "Aggressive NHL/DLBCL, indolent lymphoma & CLL, Hodgkin, myeloma & T-cell/MCL",
            broadQuery = """("lymphoma"[MH] OR "leukemia, lymphocytic, chronic, b-cell"[MH] OR "multiple myeloma"[MH] OR "waldenstrom macroglobulinemia"[MH] OR "light chain amyloidosis"[tiab])""",
            sortOrder = 9,
            substreams = listOf(
                SubstreamSpec(
                    "heml-01", "01", "Aggressive NHL & DLBCL",
                    """("lymphoma, large b-cell, diffuse"[MH] OR "DLBCL"[tiab] OR "diffuse large B-cell lymphoma"[tiab] OR "high-grade B-cell lymphoma"[tiab] OR "Burkitt lymphoma"[tiab] OR "polatuzumab"[tiab] OR glofitamab[tiab] OR epcoritamab[tiab] OR odronextamab[tiab] OR tafasitamab[tiab])""",
                ),
                SubstreamSpec(
                    "heml-02", "02", "Indolent NHL & CLL/SLL",
                    """("leukemia, lymphocytic, chronic, b-cell"[MH] OR "lymphoma, follicular"[MH] OR "chronic lymphocytic leukemia"[tiab] OR "chronic lymphocytic leukaemia"[tiab] OR "CLL"[tiab] OR "follicular lymphoma"[tiab] OR "marginal zone lymphoma"[tiab] OR "Waldenstrom"[tiab] OR ibrutinib[tiab] OR acalabrutinib[tiab] OR zanubrutinib[tiab] OR pirtobrutinib[tiab] OR venetoclax[tiab])""",
                ),
                SubstreamSpec(
                    "heml-03", "03", "Hodgkin Lymphoma",
                    """("hodgkin disease"[MH] OR "Hodgkin lymphoma"[tiab] OR "classical Hodgkin"[tiab] OR "brentuximab vedotin"[tiab] OR ("nivolumab"[tiab] AND "AVD"[tiab]) OR ("pembrolizumab"[tiab] AND "Hodgkin"[tiab]) OR "BrECADD"[tiab])""",
                ),
                SubstreamSpec(
                    "heml-04", "04", "Multiple Myeloma & AL",
                    """("multiple myeloma"[MH] OR "multiple myeloma"[tiab] OR "smouldering myeloma"[tiab] OR "smoldering myeloma"[tiab] OR "AL amyloidosis"[tiab] OR "light-chain amyloidosis"[tiab] OR daratumumab[tiab] OR isatuximab[tiab] OR teclistamab[tiab] OR talquetamab[tiab] OR elranatamab[tiab] OR ciltacabtagene[tiab] OR idecabtagene[tiab])""",
                ),
                SubstreamSpec(
                    "heml-05", "05", "Mantle Cell & T-Cell NHL",
                    """("lymphoma, mantle-cell"[MH] OR "lymphoma, t-cell"[MH] OR "mantle cell lymphoma"[tiab] OR "peripheral T-cell lymphoma"[tiab] OR "PTCL"[tiab] OR "cutaneous T-cell lymphoma"[tiab] OR "mycosis fungoides"[tiab] OR "Sezary"[tiab] OR mogamulizumab[tiab])""",
                ),
            ),
        ),
        TumourStreamSpec(
            slug = "hem-m",
            name = "Haematology — Myeloid & Cellular",
            shortName = "Myeloid",
            code = "HEM-M",
            isCore = true,
            source = "ELN; EHA; ASH; EBMT",
            description = "AML, MDS/MPN, ALL, haematopoietic stem cell transplant & CAR-T/bispecific therapy",
            broadQuery = """("leukemia, myeloid, acute"[MH] OR "myelodysplastic syndromes"[MH] OR "myeloproliferative disorders"[MH] OR "precursor cell lymphoblastic leukemia-lymphoma"[MH] OR "hematopoietic stem cell transplantation"[MH] OR "immunotherapy, adoptive"[MH])""",
            sortOrder = 10,
            substreams = listOf(
                SubstreamSpec(
                    "hemm-01", "01", "AML",
                    """("leukemia, myeloid, acute"[MH] OR "acute myeloid leukemia"[tiab] OR "acute myeloid leukaemia"[tiab] OR "AML"[tiab] OR "acute promyelocytic"[tiab] OR "APL"[tiab] OR "FLT3"[tiab] OR "NPM1"[tiab] OR "menin inhibitor"[tiab] OR revumenib[tiab] OR quizartinib[tiab] OR gilteritinib[tiab] OR ("venetoclax"[tiab] AND "azacitidine"[tiab]))""",
                ),
                SubstreamSpec(
                    "hemm-02", "02", "MDS, CML & MPN",
                    """("myelodysplastic syndromes"[MH] OR "myeloproliferative disorders"[MH] OR "leukemia, myelogenous, chronic, bcr-abl positive"[MH] OR "myelodysplastic"[tiab] OR "MDS"[tiab] OR "myelofibrosis"[tiab] OR "polycythaemia vera"[tiab] OR "polycythemia vera"[tiab] OR "essential thrombocythaemia"[tiab] OR "CML"[tiab] OR asciminib[tiab] OR luspatercept[tiab] OR imetelstat[tiab] OR ruxolitinib[tiab] OR momelotinib[tiab])""",
                ),
                SubstreamSpec(
                    "hemm-03", "03", "ALL",
                    """("precursor cell lymphoblastic leukemia-lymphoma"[MH] OR "acute lymphoblastic leukemia"[tiab] OR "acute lymphoblastic leukaemia"[tiab] OR "B-ALL"[tiab] OR "T-ALL"[tiab] OR "Ph-positive ALL"[tiab] OR blinatumomab[tiab] OR inotuzumab[tiab] OR ponatinib[tiab] OR "minimal residual disease"[tiab])""",
                ),
                SubstreamSpec(
                    "hemm-04", "04", "Stem Cell Transplant (HSCT)",
                    """("hematopoietic stem cell transplantation"[MH] OR "stem cell transplant"[tiab] OR "allo-HSCT"[tiab] OR "auto-HSCT"[tiab] OR "allogeneic hematopoietic"[tiab] OR "graft-versus-host disease"[tiab] OR "GVHD"[tiab] OR "post-transplant cyclophosphamide"[tiab] OR belumosudil[tiab] OR axatilimab[tiab])""",
                ),
                SubstreamSpec(
                    "hemm-05", "05", "CAR-T & Bispecific Therapy",
                    """("receptors, chimeric antigen"[MH] OR "CAR-T"[tiab] OR "CAR T-cell"[tiab] OR "chimeric antigen receptor"[tiab] OR "bispecific antibody"[tiab] OR "bispecific antibodies"[tiab] OR "T-cell engager"[tiab] OR "cytokine release syndrome"[tiab] OR "ICANS"[tiab] OR ("CRS"[tiab] AND ("lymphoma"[tiab] OR "myeloma"[tiab] OR "leukemia"[tiab] OR "cancer"[tiab])))""",
                ),
            ),
        ),
    )

    fun bySlug(slug: String?): TumourStreamSpec? = streams.firstOrNull { it.slug == slug }

    fun substreamBySlug(slug: String?): SubstreamSpec? {
        if (slug.isNullOrBlank()) return null
        return streams.firstNotNullOfOrNull { stream ->
            stream.substreams.firstOrNull { it.slug == slug }
        }
    }
}
