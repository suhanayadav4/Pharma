# PharmaGuard 360: Enforcing Batch-Level Recall Containment, LASA Identity Resolution, and Schedule Compliance at the Point of Dispensing in Indian Retail Pharmacies

> **Paper Type:** Systems & Empirical Evaluation Paper (IEEE Conference / Journal Structure)  
> **Project:** PharmaGuard 360 (`Java 25.0.3`, `Spring Boot 3.5.16`, `React 19.3.1`, `PostgreSQL / Flyway`)  
> **Verification Baseline:** `31 / 31` automated JUnit 5 tests passing (`ResearchEvaluationTest`, `AuthenticDatasetSeedingTest`, and unit/security suites); frontend production bundle verified with `Vite 8.4.0` / `TypeScript 7.0.2`.

---

## Abstract

Retail pharmacy software systems in India predominantly function as reactive billing and tax-compliance tools, leaving critical patient-safety gaps between regulatory alert publication and counter dispensing. When the Central Drugs Standard Control Organisation (CDSCO) issues monthly Not of Standard Quality (NSQ) or spurious drug alerts, manual circular checks allow affected batches to remain saleable, look-alike/sound-alike (LASA) brand names introduce duplicate catalogue records, and concurrent counter billing can oversell scarce inventory.

This paper presents **PharmaGuard 360**, a multi-tenant **modular monolith** implemented in **Java 25** and **Spring Boot 3.5.16** that enforces regulatory recall status, batch expiry, and Indian **Drugs and Cosmetics Rules, 1945** schedule constraints as non-bypassable backend rules at the point of dispensing. Our core contribution centers on three tightly coupled mechanisms: (1) an **8-step Sales Eligibility Engine** backed by `@Version` optimistic locking, (2) a **DrugTrace Recall Quarantine Pipeline** seeded with **325 live official CDSCO NSQ and Spurious drug alerts** and enhanced with canonical batch-token normalization, and (3) a **Composite Fuzzy/Phonetic Identity Resolution Engine** combining normalized Levenshtein distance, Jaro-Winkler similarity, and Soundex phonetic bonuses. Across empirical benchmarks executed against the live Spring Boot + Flyway stack, the composite identity resolver achieves **0.9703 F1-score** at threshold `0.85` (and **1.0000 recall** at the `0.60` human-review lower bound) on a 100-pair LASA evaluation set; canonical batch normalization raises messy-format recall quarantine from **0.0000 to 1.0000** (`1.0000` precision, `49.80 ms` mean ingestion-to-quarantine latency); `@Version` optimistic locking guarantees **0 oversold units** under 20-thread contention (versus **15 oversold units** in an unprotected read-modify-write baseline); and the 8-step eligibility pipeline completes with **7.765 ms mean** and **24.783 ms p99** latency across 1,000 invocations.

---

## I. Introduction

### A. Problem Motivation in the Indian Pharmacy Context
Unsafe, substandard, and misdispensed medicines pose acute public health risks. In India, the **Central Drugs Standard Control Organisation (CDSCO)** publishes monthly public **Not of Standard Quality (NSQ)** and **Spurious Drug** alerts identifying specific batches tested by Central and State Drug Testing Laboratories. Crucially, CDSCO emphasizes that an NSQ failure applies to the **tested batch** rather than the entire product line, making **batch-level**—rather than merely drug-name-level—inventory tracking mandatory for accurate containment. Simultaneously, Schedule H and Schedule H1 rules (introduced via Gazette Notification **G.S.R. 588(E)** under the Drugs and Cosmetics Rules, 1945) require prescription validation and dedicated three-year dispensing logs for critical antibiotics and habit-forming drugs such as *Alprazolam*, *Cefixime*, and *Levofloxacin*.

### B. Limitations of Existing Pharmacy Software
Widely adopted Indian retail pharmacy platforms (such as **Marg ERP**, **RetailGraph**, and **PharmAssist**) optimize high-speed GST billing, e-Invoicing, First-Expired-First-Out (FEFO) picking, and distributor ordering. However, three architectural gaps persist in typical deployments:
1. **UI-level rather than service-enforced safety checks:** Counter overrides or API calls can bypass client-side warnings unless eligibility rules are enforced atomically in the backend transaction path.
2. **Inconsistent recall ingestion:** Official CDSCO alerts mix lab identifiers, manufacturer addresses, and varying batch formats (`OT-252343`, `531-761`, `AT2601081A`, prefixes/punctuation), causing brittle exact-string lookups to miss affected stock.
3. **Catalogue duplication and LASA confusion:** Manual entry of Indian branded generics creates spelling, hyphenation, and unit-spacing duplicates alongside clinically dangerous LASA pairs.

### C. Core Contributions
Rather than claiming novelty across all ten implemented operational modules, we frame PharmaGuard 360 as a **systems engineering paper** with one primary thesis—**enforcing regulatory recall alerts and schedule identity as hard backend invariants at the point of dispensing in the Indian retail context**—supported by three core contributions:
1. **Non-Bypassable Sales Eligibility & Concurrency Guard (`SalesEligibilityEngine`):** An 8-step server-side validation pipeline integrated with JPA `@Version` optimistic locking that halts recalled, quarantined, damaged, expired, or unverified Schedule H/H1/X transactions with `HTTP 422 Unprocessable Entity`.
2. **Batch-Normalized Recall Containment (`DrugTraceService`):** Automated ingestion of regulatory notices with canonical alphanumeric batch matching and atomic stock quarantine + immutable ledger logging (`RECALL_QUARANTINE`), demonstrated on **325 live official CDSCO records**.
3. **Empirically Evaluated LASA Identity Resolution (`FuzzyStringMatcher`):** A weighted multi-metric matcher (Levenshtein + Jaro-Winkler + Soundex + generic/strength scoring) with a `[0.60, 0.85)` pharmacist review queue, benchmarked via an ablation study on 100 labelled pairs.

Supporting modules—near-expiry financial exposure tiering, Reorder Point (ROP) analytics, privacy-preserving inter-pharmacy transfers, cold-chain temperature excursion logging, and a strictly read-only Gemini AI Copilot—complete the modular monolith and are positioned with lighter verification or future field evaluation.

---

## II. Related Work

### A. LASA Drug-Name Similarity & Identity Resolution
* **Lambert (1997)** [*American Journal of Health-System Pharmacy*, DOI: `10.1093/ajhp/54.10.1161`] demonstrated that Levenshtein edit-distance metrics classified 91% of confusable drug-name pairs (84% sensitivity, 99% specificity), establishing edit distance as a foundational baseline.
* **Kondrak & Dorr (2004, 2006)** [*COLING 2004*; *Artificial Intelligence in Medicine*, DOI: `10.1016/j.artmed.2005.07.005`] showed that combining multiple orthographic and phonetic similarity measures outperforms individual metrics on confusable drug names, while noting that generic phonetic encodings such as Soundex have limited standalone precision.
* **Millán-Hernández et al. (2019)** [*MCPR 2019*, Springer LNCS 11524, DOI: `10.1007/978-3-030-21077-9_40`] proposed **Soft-Bisim**, outperforming 17 competing similarity measures across 396,900 drug-name pairs via genetically tuned bigram weights.
* **ISMP Confused Drug Names Analysis (`PMC7238771`)** [*Therapeutic Innovation & Regulation Science*, DOI: `10.1177/2168479016667161`] characterized structural features across 401 ISMP confusable drug pairs, motivating our inclusion of classic ISMP LASA pairs as hard negative controls in our evaluation.

*Positioning:* PharmaGuard 360 combines normalized Levenshtein, Jaro-Winkler, and Soundex across **brand, generic salt, and dosage strength** rather than brand strings alone, routing uncertain `[0.60, 0.85)` candidates to a human-in-the-loop pharmacist queue (`medicine_review_queue`).

### B. Pharmaceutical Track-and-Trace & Point-of-Sale Sales Blocking
* **Kootstra & Kleinhout-Vliek (2021)** [*BMJ Global Health*, DOI: `10.1136/bmjgh-2020-003755`] conducted a realist review of pharmaceutical track-and-trace implementations against falsified and recalled medicines, highlighting institutional and workflow integration barriers.
* **Korea MFDS Automatic Sales Block System (ASBS)** [*APEC SCSC Workshop, `14_scsc_wksp_009`*, grey/policy literature] is the closest operational precedent: barcode data for recalled/unsafe products transmitted by Korea's Ministry of Food and Drug Safety automatically blocks retail POS checkout within minutes.
* **NHS Scan4Safety (GS1 UK, 2022)** [grey literature] reported that GS1 barcode scanning reduced clinical recall execution times from days/weeks to hours.

*Positioning:* Unlike Korea's centralized national barcode/DUR POS network, India's fragmented retail pharmacy market lacks mandatory universal 2D serialization at retail counters. PharmaGuard 360 brings **backend hard-blocking semantics** to standalone and networked Indian pharmacies using CDSCO batch-level alerts (`regulatory_notices`) and canonical batch matching without requiring national POS hardware rollouts.

### C. Indian Pharmacy ERP Landscape
Commercial Indian tools (**Marg ERP**, **RetailGraph**, **PharmAssist**) focus on GST invoicing, OCR purchase imports, FEFO picking, and chain stock management. PharmaGuard 360 complements this space by elevating **recall quarantine, Schedule H1 register modeling, and cross-tenant isolation** to first-class architectural invariants.

### D. Architecture, Inventory Optimization, Cold Chain & Grounded Healthcare LLMs
* **Modular Monolith vs. Microservices:** **Al-Qora'n & Ahmad (2025)** [*Future Internet*, DOI: `10.3390/fi17110496`], **Su & Li (2024)** [*arXiv:2401.11867*], and **Amr (2026)** [*TechRxiv*, DOI: `10.36227/techrxiv.177069590.04655255/v1`] analyze how modular monoliths retain strong ACID consistency and lower operational latency compared to distributed microservices while preserving domain boundaries.
* **Pharmacy Inventory & Expiry Waste:** **Khairunnisa & Normasari (2025)** [*Jurnal OPSI*, DOI: `10.31315/opsi.v18i2.15481`], **Alshehri et al. (2025)** [DOI: `10.29070/79yfe734`], and **George & Elrashid** [*SAGE Open*, DOI: `10.1177/21582440221149717`] demonstrate how reorder-point heuristics, FEFO, and shelf-life awareness curb expiration waste.
* **Cold Chain:** **Matthias et al. (2007)** [*Vaccine*, DOI: `10.1016/j.vaccine.2007.02.052`] and **Fahrni et al. (2022)** [*Journal of Pharmaceutical Policy and Practice*, DOI: `10.1186/s40545-022-00411-5`] review cold-chain excursions primarily in vaccine distribution; PharmaGuard 360 adapts configurable threshold monitoring (`minThreshold`–`maxThreshold`) to **general retail pharmacy storage** (`2–8°C` refrigerators and ambient zones).
* **Grounded Healthcare LLMs:** **PLOS Digital Health Systematic Review** [DOI: `10.1371/journal.pdig.0000877`] underscores that clinical LLMs require strict retrieval grounding and system-level guardrails to curb hallucinations; accordingly, `AiCopilotService` denies the LLM direct SQL access and feeds only Java-aggregated, tenant-filtered operational metrics.

---

## III. System Architecture & Data Design

### A. Verified Technology Stack
* **Backend:** Java `25.0.3` (target `25`), Spring Boot `3.5.16`, Spring Web, Spring Data JPA, Spring Security 6, Flyway, SpringDoc OpenAPI `2.10.1`, JJWT `0.12.6`, Apache Commons Text `1.12.0`, Commons Codec, PostgreSQL JDBC `42.7.12` (`prod`), H2 PostgreSQL compatibility mode (`dev`).
* **Frontend:** React `19.3.1`, TypeScript `7.0.2`, Vite `8.4.0`, Axios `1.21.1`, Recharts `3.11.3`, Lucide React `1.84.0`.

### B. Modular Monolith & Multi-Tenant Isolation
Domain modules (`auth`, `pharmacy`, `medicine`, `identity`, `inventory`, `purchase`, `supplier`, `drugtrace`, `eligibility`, `prescription`, `expiry`, `truth`, `demand`, `network`, `storage`, `copilot`, `admin`, `manufacturer`, `system`) are organized into isolated packages sharing a single ACID transaction manager:
* **Tenant Isolation:** `PharmacyContextHolder` binds the authenticated tenant UUID to `ThreadLocal<UUID>`; cross-tenant batch or prescription access throws `PharmacyIsolationException` (`HTTP 403`).
* **Role Governance:** `SecurityConfig` enforces stateless JWT authentication and `BCryptPasswordEncoder(12)` across 7 operational roles (`SYSTEM_ADMIN`, `PHARMACY_ADMIN`, `PHARMACIST`, `STAFF`, `AUDITOR`, `CUSTOMER`, `MANUFACTURER`) plus gated `*_PENDING` review states where professional licence documents are stored outside the public web root (`LicenseDocumentStorageService`).
* **Concurrency & Auditability:** Operational entities inherit `AuditableEntity` (`UUID` primary key, JPA audit fields, `@Version` optimistic locking), while `audit_logs` and `stock_movements` capture immutable state transitions.

### C. Authentic Datasets & Consistent Nomenclature
To prevent ambiguity across documentation and experiments, we define three distinct dataset tiers:
1. **Upstream Catalogue (`253,973` rows):** Full `indian_medicine_data.csv` from `junioralive/Indian-Medicine-Dataset` (**MIT License**), spanning `7,648` manufacturers (`0` missing names/manufacturers/primary compositions, `99.998%` valid positive INR prices).
2. **Curated Repository Subset (`10,000` rows):** Active (`Is_discontinued = FALSE`), deduplicated real Indian formulations across `2,316` manufacturers stored in `dataset/indian_medicines/indian_medicines_10k.csv` (`100%` explicit dosage forms, parsed generics, strengths, and INR MRPs).
3. **Database-Seeded Catalogue (`505` rows):** `5` baseline formulations (`V3`, migrated to valid UUIDs in `V14`) plus `500` curated real Indian medicines across `22` major manufacturers (`V13`). Because the upstream MIT dataset omits statutory drug schedules, `V14` classifies a **verified 72-medicine reference subset** under the Drugs and Cosmetics Rules, 1945 & G.S.R. 588(E) (**12 `SCHEDULE_H1`** containing *Alprazolam*, *Cefixime*, or *Levofloxacin*; **60 `SCHEDULE_H`** containing *Azithromycin*, *Amoxycillin*, *Ciprofloxacin*, or *Lorazepam*), leaving the remaining `428` `V13` rows as `GENERAL_PRESCRIPTION`.
4. **Official Regulatory Alerts (`325` rows):** Live public JSON records fetched directly from India's CDSCO portal (`cdscoonline.gov.in/CDSCO/viewPublicNSQDrug`), comprising **324 NSQ alerts** (`OCT-2026`, `100%` field completeness) and **1 Spurious drug alert** (`SEP-2026`), seeded into `regulatory_notices` by `V13`.

---

## IV. Core Methods

### A. 8-Step Sales Eligibility Engine (`SalesEligibilityEngine`)
Before any sale or stock deduction commits, `validateBatchEligibility(pharmacyId, batchId, requestedQty, prescriptionId)` enforces:
1. Batch existence check (`404 ResourceNotFoundException`).
2. Multi-tenant ownership check (`403 PharmacyIsolationException`).
3. Recall hard-block (`RECALLED` $\rightarrow$ `422 RECALL_BLOCKED`).
4. Quarantine/damage hard-block (`QUARANTINED` / `DAMAGED` $\rightarrow$ `422 BATCH_NOT_SALEABLE`).
5. Expiry hard-block (`expiryDate < today` $\rightarrow$ `422 BATCH_EXPIRED`).
6. Stock sufficiency check (`quantityAvailable < requestedQty` $\rightarrow$ `422 INSUFFICIENT_STOCK`).
7. Schedule H / H1 / X prescription check (`prescriptionId == null` $\rightarrow$ `422 PRESCRIPTION_REQUIRED`; status $\neq$ `VERIFIED` $\rightarrow$ `422 PRESCRIPTION_UNVERIFIED`; flags `requiresH1Register = true` for `SCHEDULE_H1` to support Schedule H1 register logging).
8. Near-expiry advisory warning if `expiryDate` falls within 30 days.

### B. DrugTrace Normalized Recall Quarantine (`DrugTraceService`)
Regulatory notices are persisted in `regulatory_notices`, and affected batch tokens are matched against `inventory_batches`. In our initial baseline, `batchNum.trim()` failed on real-world formatting inconsistencies (lowercase, spaces replacing hyphens, `"Batch:"` prefixes, trailing periods). We enhanced `DrugTraceService` with a two-stage lookup (`findMatchingBatches`): exact match first, followed by prefix/punctuation stripping (`cleanBatchToken`) and alphanumeric canonicalization (`canonicalizeBatch`, minimum length 4), atomically transitioning matched batches to `RECALLED`, moving `quantityAvailable` to `quantityQuarantined`, and recording `MovementType.RECALL_QUARANTINE` in `stock_movements`.

### C. Composite LASA Identity Resolution (`FuzzyStringMatcher`)
Strings are normalized (`lowercase`, punctuation stripped, dosage spacing standardized e.g., `500 mg` $\rightarrow$ `500mg`). Composite similarity combines brand, generic salt, and strength:
$$\text{BrandScore} = \min\big(1.0,\; 0.4 \cdot \text{Lev}(b_1, b_2) + 0.6 \cdot \text{JW}(b_1, b_2) + 0.05 \cdot \mathbb{I}[\text{Soundex}(b_1)=\text{Soundex}(b_2)]\big)$$
$$\text{CompositeScore} = 0.45 \cdot \text{BrandScore} + 0.35 \cdot \text{GenericScore} + 0.20 \cdot \text{StrengthScore}$$
Scores $\ge 0.98$ map to `EXACT_MATCH`, $[0.85, 0.98)$ to `PROBABLE_MATCH`, $[0.60, 0.85)$ to `NEEDS_REVIEW` (persisted to `medicine_review_queue`), and $< 0.60$ to `NEW_MEDICINE`.

---

## V. Empirical Evaluation & Results

All five experiments were implemented and executed in [ResearchEvaluationTest.java](file:///d:/PharmaGuard/backend/src/test/java/com/pharmaguard/ResearchEvaluationTest.java) against the live Spring Boot `3.5.16` context (`dev` profile, H2 PostgreSQL mode, JDK `25.0.3`), alongside all unit and integration tests (**31 / 31 passing**).

### Experiment 1: LASA Identity Resolution Ablation & Threshold Tuning (`N = 100` pairs)
We evaluated **50 positive pairs** (25 Indian market orthographic/unit/hyphenation variants + 25 typographic/phonetic LASA variants) and **50 hard negative controls** (11 classic ISMP distinct-drug LASA pairs such as *Losec/Lasix*, *Lamictal/Lamisil*, *Celebrex/Celexa*, *Hydroxyzine/Hydralazine*, *Dopamine/Dobutamine*, plus distinct Indian brands/combinations).

| Method | Threshold | TP | FP | TN | FN | Precision | Recall | F1-Score | Accuracy |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| Levenshtein only (best F1) | `0.70` | 41 | 12 | 38 | 9 | 0.7736 | 0.8200 | 0.7961 | 0.7900 |
| Jaro-Winkler only (best F1) | `0.85` | 50 | 11 | 39 | 0 | 0.8197 | 1.0000 | 0.9009 | 0.8900 |
| Soundex only | `0.50–0.90` | 48 | 4 | 46 | 2 | 0.9231 | 0.9600 | 0.9412 | 0.9400 |
| Lev + JW (no Soundex) | `0.60` | 50 | 20 | 30 | 0 | 0.7143 | 1.0000 | 0.8333 | 0.8000 |
| Lev + JW (no Soundex) | `0.80` | 49 | 4 | 46 | 1 | 0.9245 | 0.9800 | 0.9515 | 0.9500 |
| Lev + JW (no Soundex) | `0.85` | 49 | 2 | 48 | 1 | 0.9608 | 0.9800 | **0.9703** | **0.9700** |
| **Composite Full (with Soundex)** | `0.60` | 50 | 20 | 30 | 0 | 0.7143 | **1.0000** | 0.8333 | 0.8000 |
| **Composite Full (with Soundex)** | `0.75` | 50 | 7 | 43 | 0 | 0.8772 | **1.0000** | 0.9346 | 0.9300 |
| **Composite Full (with Soundex)** | **`0.85`** | **49** | **2** | **48** | **1** | **0.9608** | **0.9800** | **0.9703** | **0.9700** |
| **Composite Full (with Soundex)** | `0.90` | 47 | 2 | 48 | 3 | 0.9592 | 0.9400 | 0.9495 | 0.9500 |

**Key Findings:**
1. Incorporating generic salt (`0.35`) and strength (`0.20`) alongside brand similarity (`0.45`) improves peak F1 from **0.7961** (Levenshtein alone) and **0.9009** (Jaro-Winkler alone) to **0.9703** at `0.85`.
2. Threshold `0.60` achieves **1.0000 recall** (`0` missed duplicates), empirically justifying `0.60` as the lower bound for routing candidates to the pharmacist review queue, while `0.85` achieves the optimal high-confidence trade-off (**0.9703 F1**, `2` false positives).
3. Ablation reveals that the `+0.05` Soundex bonus does not improve peak F1 at `0.85` (`0.9703` with or without Soundex) and slightly lowers precision at `0.80` (`0.9074` vs. `0.9245`), confirming Kondrak & Dorr's observation that generic English Soundex is noisy on pharmaceutical tokens.

### Experiment 2: DrugTrace Recall Quarantine Pipeline (`N = 200` batches, `M = 50` notices)
* **Clean CDSCO-format notices (15 positive notices targeting 30 batches + 10 negative controls):** Precision = **1.0000**, Recall = **1.0000** (`30/30` quarantined, `0` false positives).
* **Messy-format notices (15 positive notices with lowercase, space-separated tokens, `"Batch:"` prefixes, trailing periods + 10 negative controls):**
  * **Baseline exact-match (`trim()` only):** Precision = `0.0000`, Recall = **`0.0000`** (`0/15` matched).
  * **Canonicalized `DrugTraceService`:** Precision = **1.0000**, Recall = **`1.0000`** (`15/15` quarantined, `0` false positives).
* **Notice-to-Quarantine Latency (across 50 notices):** Mean = **49.799 ms**, Median (`p50`) = **46.245 ms**, `p95` = **86.066 ms**, Max = **107.541 ms**.

### Experiment 3: Concurrent Dispensing Safety (`20` threads, `quantityAvailable = 5`)
| Concurrency Mode | Initial Qty | Threads | Succeeded Sales | Optimistic Lock Rejections | Final Qty | Oversold Units |
|---|---:|---:|---:|---:|---:|---:|
| **PharmaGuard (`@Version` Optimistic Locking)** | 5 | 20 | **3** | **17** | **2** | **0** |
| Unprotected Read-Modify-Write Baseline | 5 | 20 | 20 | 0 | 4 | **15** |

Under 20 simultaneous billing threads, JPA `@Version` rejected 17 stale concurrent transactions and conserved exact inventory (`3 sold + 2 remaining = 5`, **0 oversold units**), whereas the unprotected baseline suffered severe lost updates and **15 oversold units**.

### Experiment 4: 8-Step `SalesEligibilityEngine` Latency & `V14` Schedule Verification (`1,000` calls)
Evaluated across all 6 enforcement outcomes (including `V14`-classified `Alprax 0.25 Tablet` [`SCHEDULE_H1`] and `Augmentin 625 Duo Tablet` [`SCHEDULE_H`]):
* **Mean Latency:** **7.765 ms** | **p50:** **6.606 ms** | **p95:** **15.547 ms** | **p99:** **24.783 ms** | **Throughput:** **128.6 checks/s** (well within the `200 ms` NFR-PER-02 budget).

### Experiment 5: AI Copilot Grounding Accuracy (`AiCopilotService`)
Across 4 operational query categories (expiry risk, recall count, inventory discrepancies, overall summary) evaluated against live database ground truth in deterministic fallback mode (`GEMINI_API_KEY` unset): **6 / 6 numerical assertions matched (`100.00%` grounding accuracy)** with zero fabricated counts or rupee exposure values.

---

## VI. Discussion & Threats to Validity

1. **In-Memory `dev` Database vs. Production PostgreSQL:** Latency and concurrency measurements ran on H2 in PostgreSQL compatibility mode; production PostgreSQL (`application-prod.yml`) introduces network and disk fsync latency not captured here.
2. **Schedule Classification Coverage:** Only `72` of the `500` `V13` real Indian medicines (`14.4%`) carry verified `SCHEDULE_H` / `SCHEDULE_H1` tags (`V14`); the remaining `428` (`85.6%`) remain `GENERAL_PRESCRIPTION` until mapped against official CDSCO lists.
3. **Synthetic Operational Inventory & Labelled LASA Set:** While the 500 medicines and 325 CDSCO alerts are real external records, inventory batch quantities, expiry dates, and the 100-pair LASA evaluation benchmark were constructed for controlled testing rather than collected from live pharmacy POS logs.
4. **No Clinical Field Study:** Usability, counter throughput with pharmacists, and live Gemini API phrasing variance (outside deterministic fallback mode) were not evaluated with human participants.
5. **Unpaginated Catalogue Endpoint:** `MedicineController.getAllMedicines()` returns a flat list, suitable for the `505` database-seeded records but requiring `PageResponse<T>` pagination before loading all `253,973` upstream rows.

---

## VII. Conclusion & Future Work

PharmaGuard 360 demonstrates that proactive pharmaceutical safety—batch-level CDSCO recall quarantine, LASA deduplication, `@Version` concurrency protection, and Schedule H/H1 verification—can be enforced deterministically at the backend service boundary within `< 25 ms` `p99` eligibility latency. Future work includes: (1) integrating GS1 DataMatrix / GTIN+batch barcode scanning at intake and POS, (2) adding server-side `PageResponse<T>` pagination for scaling from `505` seeded medicines to the full `253,973`-row Indian catalogue, (3) completing statutory Schedule H/H1/X/OTC mapping against official Drugs & Cosmetics Rules gazettes, (4) replacing Soundex with pharmaceutical-tuned phonetic/bigram similarity (e.g., Soft-Bisim or Double Metaphone), and (5) conducting a live pilot study in Indian community pharmacies with PostgreSQL and live Gemini grounding evaluation.
