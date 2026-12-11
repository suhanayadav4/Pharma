# PharmaGuard 360 — Authentic Reference & Regulatory Datasets

This directory contains verified, open-licensed pharmaceutical catalogue records and official government drug safety alerts integrated into PharmaGuard 360.

---

## 1. Sources & Licensing

### A. CDSCO Public NSQ & Spurious Drug Alerts (`dataset/cdsco/`)
- **Source Portal:** Central Drugs Standard Control Organisation (CDSCO), Ministry of Health & Family Welfare, Government of India — [https://cdscoonline.gov.in/CDSCO/viewPublicNSQDrug](https://cdscoonline.gov.in/CDSCO/viewPublicNSQDrug)
- **Live Endpoints Fetched:**
  - `/CDSCO/publicNsqDrugTable` (**324** official Not of Standard Quality alerts, reporting month `OCT-2026`)
  - `/CDSCO/viewPublicSpuriousDrugData` (**1** official Spurious Drug alert, reporting month `SEP-2026`, spurious investigation date `2026-10-23`)
- **Files:**
  - `cdsco/cdsco_nsq_alerts_oct2026.json` (raw official JSON)
  - `cdsco/cdsco_spurious_alerts_oct2026.json` (raw official JSON)
  - `cdsco/cdsco_alerts_oct2026.csv` (normalized CSV of all **325** official alerts)
- **Authenticity & Accuracy:**
  - **100% authentic** official Indian regulatory records directly from `cdscoonline.gov.in`.
  - **100% field completeness** across all 324 NSQ alerts (`str_product_name`, `str_batch_no`, `str_manufactured_by`, `str_nsq_result`, `str_reporting_source`, `str_reported_by_lab_or_state`, `dt_reporting_month_year`).

### B. Indian Medicine Dataset (`dataset/indian_medicines/`)
- **Source Repository:** [https://github.com/junioralive/Indian-Medicine-Dataset](https://github.com/junioralive/Indian-Medicine-Dataset) (`DATA/indian_medicine_data.csv`)
- **License:** **MIT License** (see `LICENSES/MIT_Indian-Medicine-Dataset.txt`)
- **Upstream Scale & Completeness:** 253,973 real Indian marketed allopathy medicines across 7,648 manufacturers (`0` missing names, `0` missing manufacturers, `0` missing primary compositions, `0` missing pack sizes; `99.998%` positive numeric INR prices).
- **Curated Subset (`indian_medicines_10k.csv`):**
  - **10,000** active (`Is_discontinued = FALSE`), deduplicated real Indian medicines across **2,316** real pharmaceutical manufacturers (prioritizing 2,500 formulations from 24 major Indian manufacturers plus 7,500 formulations from other real manufacturers).
  - **100% valid fields** in the curated 10K subset: explicit dosage form (`TABLET`, `CAPSULE`, `INJECTION`, `SYRUP`, `SUSPENSION`, `DROPS`, `GEL`, `CREAM`, `SOLUTION`, `OINTMENT`, `INHALER`, `SPRAY`, `LOTION`, `POWDER`), parsed `generic_name`, `strength`, `uom`, `pack_size_label`, and `mrp_inr`.
- **Important Clinical & Regulatory Limitation & `V14` Reference Subset:**
  - The upstream MIT dataset (`253,973` rows) provides commercial catalogue metadata (brand, composition, manufacturer, pack size, MRP), **not** statutory Indian Drugs & Cosmetics Rules 1945 schedule classifications (`OTC`, `SCHEDULE_H`, `SCHEDULE_H1`, `SCHEDULE_X`).
  - Accordingly, `V13` seeds the `500` curated database medicines conservatively as `GENERAL_PRESCRIPTION`.
  - Migration [V14__classify_verified_schedule_reference_subset.sql](../backend/src/main/resources/db/migration/V14__classify_verified_schedule_reference_subset.sql) then classifies a **verified 72-medicine reference subset** under the Drugs and Cosmetics Rules, 1945 & G.S.R. 588(E) (`12` `SCHEDULE_H1` entries covering Alprazolam, Cefixime, and Levofloxacin; `60` `SCHEDULE_H` entries covering Azithromycin, Amoxycillin, Ciprofloxacin, and Lorazepam) so `SalesEligibilityEngine` and `RxCheck` can be tested and demonstrated against real Indian brands. The remaining `428` `V13` rows stay `GENERAL_PRESCRIPTION` pending full statutory verification.

---

## 2. Database Integration (`V13` & `V14`)

Flyway migrations [V13__seed_authentic_cdsco_and_indian_medicines.sql](../backend/src/main/resources/db/migration/V13__seed_authentic_cdsco_and_indian_medicines.sql) and [V14__classify_verified_schedule_reference_subset.sql](../backend/src/main/resources/db/migration/V14__classify_verified_schedule_reference_subset.sql) automatically populate the live database (`505` total medicines = `5` baseline + `500` curated):
- **325** official CDSCO regulatory notices (`regulatory_notices`) powering **DrugTrace**.
- **500** curated real Indian medicines (`medicines`, with `72` classified under `SCHEDULE_H1`/`SCHEDULE_H` in `V14`) and **22** additional real manufacturers (`manufacturers`) powering the **Master Medicine Catalogue** and **Identity Resolution** search.
