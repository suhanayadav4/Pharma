package com.pharmaguard;

import com.pharmaguard.common.exception.BusinessRuleViolationException;
import com.pharmaguard.copilot.AiCopilotService;
import com.pharmaguard.drugtrace.DrugTraceService;
import com.pharmaguard.drugtrace.dto.NoticeRequest;
import com.pharmaguard.drugtrace.dto.NoticeResponse;
import com.pharmaguard.eligibility.SalesEligibilityEngine;
import com.pharmaguard.eligibility.dto.EligibilityResult;
import com.pharmaguard.identity.FuzzyStringMatcher;
import com.pharmaguard.inventory.InventoryBatch;
import com.pharmaguard.inventory.InventoryBatchRepository;
import com.pharmaguard.medicine.Medicine;
import com.pharmaguard.medicine.MedicineRepository;
import com.pharmaguard.medicine.RegulatorySchedule;
import com.pharmaguard.pharmacy.PharmacyContextHolder;
import com.pharmaguard.prescription.Prescription;
import com.pharmaguard.prescription.PrescriptionRepository;
import com.pharmaguard.truth.InventoryTruthService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Reproducible empirical evaluation suite for the PharmaGuard 360 research paper.
 * Measures:
 *   1. LASA / Fuzzy Identity Resolution ablation & threshold sweep (100 labelled pairs)
 *   2. DrugTrace recall ingestion & quarantine pipeline on clean vs messy CDSCO batches
 *   3. Concurrency safety (@Version optimistic locking vs unprotected updates)
 *   4. 8-step SalesEligibilityEngine latency under load (1,000 checks)
 *   5. AiCopilotService numerical grounding accuracy against live H2 DB state
 *   6. V14 verified Schedule H / H1 enforcement on real Indian medicines
 */
@SpringBootTest
@ActiveProfiles("dev")
class ResearchEvaluationTest {

    @Autowired private FuzzyStringMatcher fuzzyMatcher;
    @Autowired private DrugTraceService drugTraceService;
    @Autowired private SalesEligibilityEngine eligibilityEngine;
    @Autowired private InventoryBatchRepository batchRepository;
    @Autowired private MedicineRepository medicineRepository;
    @Autowired private PrescriptionRepository prescriptionRepository;
    @Autowired private InventoryTruthService truthService;
    @Autowired private AiCopilotService copilotService;
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private PlatformTransactionManager txManager;

    private static final UUID DEMO_PHARMACY_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");

    @AfterEach
    void clearContext() {
        PharmacyContextHolder.clear();
    }

    // -------------------------------------------------------------------------
    // Experiment 1: LASA & Identity Resolution Ablation Study (100 Labelled Pairs)
    // -------------------------------------------------------------------------
    record LabeledPair(String b1, String g1, String s1, String b2, String g2, String s2, boolean positive, String category) {}

    @Test
    @DisplayName("Exp 1: Fuzzy/Phonetic LASA Identity Resolution Ablation & Threshold Tuning")
    void evaluateIdentityResolutionAblation() {
        List<LabeledPair> pairs = buildLabeledLasaDataset();
        assertEquals(100, pairs.size(), "Expected 100 labelled pairs (50 positive, 50 negative)");

        double[] thresholds = {0.50, 0.55, 0.60, 0.65, 0.70, 0.75, 0.80, 0.85, 0.90};
        String[] methods = {"Levenshtein", "JaroWinkler", "Soundex", "LevJW_NoSoundex", "Composite_Full"};

        System.out.println("=== EXP1_ABLATION_START ===");
        System.out.println("method,threshold,tp,fp,tn,fn,precision,recall,f1,accuracy");

        double bestCompositeF1 = 0.0;
        double bestCompositeThr = 0.0;

        for (String method : methods) {
            for (double thr : thresholds) {
                int tp = 0, fp = 0, tn = 0, fn = 0;
                for (LabeledPair p : pairs) {
                    Medicine master = new Medicine(p.b2(), p.g2(), "TABLET", p.s2(), "mg", null, RegulatorySchedule.OTC, false, "ROOM_TEMPERATURE");
                    double score = switch (method) {
                        case "Levenshtein" -> fuzzyMatcher.levenshteinSimilarity(p.b1(), p.b2());
                        case "JaroWinkler" -> fuzzyMatcher.jaroWinklerSimilarity(p.b1(), p.b2());
                        case "Soundex" -> fuzzyMatcher.phoneticMatch(p.b1(), p.b2()) ? 1.0 : 0.0;
                        case "LevJW_NoSoundex" -> {
                            double bLev = fuzzyMatcher.levenshteinSimilarity(p.b1(), p.b2());
                            double bJw = fuzzyMatcher.jaroWinklerSimilarity(p.b1(), p.b2());
                            double bScore = 0.4 * bLev + 0.6 * bJw;
                            double gLev = fuzzyMatcher.levenshteinSimilarity(p.g1(), p.g2());
                            double gJw = fuzzyMatcher.jaroWinklerSimilarity(p.g1(), p.g2());
                            double gScore = 0.4 * gLev + 0.6 * gJw;
                            String ns1 = fuzzyMatcher.normalize(p.s1());
                            String ns2 = fuzzyMatcher.normalize(p.s2());
                            double sScore = ns1.equals(ns2) ? 1.0 : fuzzyMatcher.levenshteinSimilarity(ns1, ns2) * 0.7;
                            yield 0.45 * bScore + 0.35 * gScore + 0.20 * sScore;
                        }
                        default -> fuzzyMatcher.calculateCompositeScore(p.b1(), p.g1(), p.s1(), master);
                    };

                    boolean pred = score >= thr;
                    if (p.positive() && pred) tp++;
                    else if (!p.positive() && pred) fp++;
                    else if (!p.positive() && !pred) tn++;
                    else fn++;
                }

                double prec = (tp + fp) == 0 ? 0.0 : (double) tp / (tp + fp);
                double rec = (tp + fn) == 0 ? 0.0 : (double) tp / (tp + fn);
                double f1 = (prec + rec) == 0 ? 0.0 : 2 * prec * rec / (prec + rec);
                double acc = (double) (tp + tn) / pairs.size();

                if ("Composite_Full".equals(method) && f1 > bestCompositeF1) {
                    bestCompositeF1 = f1;
                    bestCompositeThr = thr;
                }

                System.out.printf(Locale.US, "%s,%.2f,%d,%d,%d,%d,%.4f,%.4f,%.4f,%.4f%n",
                        method, thr, tp, fp, tn, fn, prec, rec, f1, acc);
            }
        }
        System.out.printf(Locale.US, "EXP1_BEST_COMPOSITE: threshold=%.2f f1=%.4f%n", bestCompositeThr, bestCompositeF1);
        System.out.println("=== EXP1_ABLATION_END ===");

        assertTrue(bestCompositeF1 >= 0.85, "Composite matcher should achieve >= 0.85 F1 on labelled LASA benchmark");
    }

    // -------------------------------------------------------------------------
    // Experiment 2: DrugTrace Recall Ingestion & Quarantine (Clean vs Messy)
    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Exp 2: DrugTrace Quarantine Precision/Recall & Latency on Clean vs Messy CDSCO Batches")
    void evaluateRecallQuarantinePipeline() {
        PharmacyContextHolder.setPharmacyId(DEMO_PHARMACY_ID);
        Medicine sampleMed = medicineRepository.findByBrandNameIgnoreCase("Augmentin 625 Duo Tablet").orElseThrow();

        // Create 200 isolated test batches (prefixes EVAL-CLN- and EVAL-MSY- + 100 unrelated)
        List<InventoryBatch> created = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            String bn = i < 50 ? String.format("EVAL-CLN-%03d", i)
                    : i < 100 ? String.format("EVAL-MSY-%03d", i - 50)
                    : String.format("EVAL-SAFE-%03d", i - 100);
            InventoryBatch b = new InventoryBatch(
                    DEMO_PHARMACY_ID, sampleMed.getId(), null, bn,
                    LocalDate.now().minusMonths(2), LocalDate.now().plusMonths(12),
                    50.0, 100.0, 100.0, 40, "ROOM_TEMPERATURE", "R-EVAL");
            created.add(batchRepository.save(b));
        }

        List<Long> latenciesNs = new ArrayList<>();
        int cleanTp = 0, cleanFn = 0, cleanFp = 0;
        int messyTp = 0, messyFn = 0, messyFp = 0;

        // 25 Clean notices: 15 target EVAL-CLN-000..029 (2 batches each), 10 negative CDSCO controls
        for (int i = 0; i < 25; i++) {
            List<String> targets = i < 15
                    ? List.of(String.format("EVAL-CLN-%03d", i * 2), String.format("EVAL-CLN-%03d", i * 2 + 1))
                    : List.of(String.format("CDSCO-EXT-ONLY-%03d", i));
            NoticeRequest req = new NoticeRequest(
                    "EVAL-NOTICE-CLN-" + i + "-" + UUID.randomUUID().toString().substring(0, 6),
                    "CDSCO Labs",
                    "Evaluation Clean Recall #" + i,
                    "Simulated CDSCO NSQ notice",
                    LocalDate.now(),
                    sampleMed.getBrandName(),
                    targets,
                    "HIGH"
            );
            long t0 = System.nanoTime();
            NoticeResponse resp = drugTraceService.processNotice(req, "eval@pharmaguard.local");
            latenciesNs.add(System.nanoTime() - t0);

            if (i < 15) {
                cleanTp += resp.getMatchedBatchesCount();
                cleanFn += (2 - resp.getMatchedBatchesCount());
            } else {
                cleanFp += resp.getMatchedBatchesCount();
            }
        }

        // 25 Messy notices: lowercase, space instead of hyphen, extra prefix text, trailing punctuation
        for (int i = 0; i < 25; i++) {
            List<String> messyTargets = i < 15
                    ? switch (i % 4) {
                        case 0 -> List.of(String.format("eval-msy-%03d", i));            // lowercase
                        case 1 -> List.of(String.format("EVAL MSY %03d", i));            // spaces instead of hyphens
                        case 2 -> List.of(String.format("Batch: EVAL-MSY-%03d", i));     // embedded prefix
                        default -> List.of(String.format("EVAL-MSY-%03d.", i));          // trailing period
                    }
                    : List.of(String.format("CDSCO-EXT-MESSY-%03d", i));

            NoticeRequest req = new NoticeRequest(
                    "EVAL-NOTICE-MSY-" + i + "-" + UUID.randomUUID().toString().substring(0, 6),
                    "State Drug Lab",
                    "Evaluation Messy Recall #" + i,
                    "Simulated messy CDSCO NSQ notice",
                    LocalDate.now(),
                    sampleMed.getBrandName(),
                    messyTargets,
                    "HIGH"
            );
            long t0 = System.nanoTime();
            NoticeResponse resp = drugTraceService.processNotice(req, "eval@pharmaguard.local");
            latenciesNs.add(System.nanoTime() - t0);

            if (i < 15) {
                messyTp += resp.getMatchedBatchesCount();
                messyFn += (1 - resp.getMatchedBatchesCount());
            } else {
                messyFp += resp.getMatchedBatchesCount();
            }
        }

        Collections.sort(latenciesNs);
        double meanMs = latenciesNs.stream().mapToLong(Long::longValue).average().orElse(0) / 1_000_000.0;
        double p50Ms = latenciesNs.get((int) (latenciesNs.size() * 0.50)) / 1_000_000.0;
        double p95Ms = latenciesNs.get((int) (latenciesNs.size() * 0.95)) / 1_000_000.0;
        double p99Ms = latenciesNs.get(latenciesNs.size() - 1) / 1_000_000.0;

        double cleanPrec = cleanTp + cleanFp == 0 ? 0 : (double) cleanTp / (cleanTp + cleanFp);
        double cleanRec = cleanTp + cleanFn == 0 ? 0 : (double) cleanTp / (cleanTp + cleanFn);
        double messyPrec = messyTp + messyFp == 0 ? 0 : (double) messyTp / (messyTp + messyFp);
        double messyRec = messyTp + messyFn == 0 ? 0 : (double) messyTp / (messyTp + messyFn);

        System.out.println("=== EXP2_DRUGTRACE_START ===");
        System.out.printf(Locale.US, "clean: tp=%d fn=%d fp=%d precision=%.4f recall=%.4f%n", cleanTp, cleanFn, cleanFp, cleanPrec, cleanRec);
        System.out.printf(Locale.US, "messy: tp=%d fn=%d fp=%d precision=%.4f recall=%.4f%n", messyTp, messyFn, messyFp, messyPrec, messyRec);
        System.out.printf(Locale.US, "latency_ms: mean=%.3f p50=%.3f p95=%.3f max=%.3f%n", meanMs, p50Ms, p95Ms, p99Ms);
        System.out.println("=== EXP2_DRUGTRACE_END ===");

        assertEquals(30, cleanTp, "All 30 clean target batches should be quarantined");
        assertEquals(0, cleanFp);
        assertEquals(15, messyTp, "Normalized DrugTrace matcher should quarantine all 15 messy-format batches");
        assertEquals(0, messyFp);
    }

    // -------------------------------------------------------------------------
    // Experiment 3: Concurrency Safety (@Version Optimistic Locking vs Unprotected)
    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Exp 3: Concurrent Dispensing Safety With @Version vs Unprotected Read-Modify-Write")
    void evaluateConcurrencyControl() throws InterruptedException {
        Medicine otcMed = medicineRepository.findByRegulatorySchedule(RegulatorySchedule.OTC).get(0);

        // Mode A: @Version Optimistic Locking
        InventoryBatch guardedBatch = batchRepository.saveAndFlush(new InventoryBatch(
                DEMO_PHARMACY_ID, otcMed.getId(), null, "EVAL-CONC-GUARDED-" + UUID.randomUUID().toString().substring(0, 6),
                LocalDate.now().minusMonths(1), LocalDate.now().plusMonths(12),
                20.0, 30.0, 30.0, 5, "ROOM_TEMPERATURE", "A-10"));

        int threads = 20;
        ExecutorService poolA = Executors.newFixedThreadPool(threads);
        CountDownLatch startA = new CountDownLatch(1);
        CountDownLatch doneA = new CountDownLatch(threads);
        AtomicInteger succeededA = new AtomicInteger();
        AtomicInteger lockRejectedA = new AtomicInteger();
        AtomicInteger businessRejectedA = new AtomicInteger();

        TransactionTemplate txTemplate = new TransactionTemplate(txManager);

        for (int i = 0; i < threads; i++) {
            poolA.submit(() -> {
                try {
                    startA.await();
                    txTemplate.executeWithoutResult(status -> {
                        eligibilityEngine.validateBatchEligibility(DEMO_PHARMACY_ID, guardedBatch.getId(), 1, null);
                        InventoryBatch b = batchRepository.findById(guardedBatch.getId()).orElseThrow();
                        if (b.getQuantityAvailable() < 1) {
                            throw new BusinessRuleViolationException("INSUFFICIENT_STOCK", "Out of stock");
                        }
                        b.setQuantityAvailable(b.getQuantityAvailable() - 1);
                        batchRepository.saveAndFlush(b);
                    });
                    succeededA.incrementAndGet();
                } catch (ObjectOptimisticLockingFailureException e) {
                    lockRejectedA.incrementAndGet();
                } catch (BusinessRuleViolationException e) {
                    businessRejectedA.incrementAndGet();
                } catch (Exception e) {
                    if (e.getCause() instanceof ObjectOptimisticLockingFailureException) {
                        lockRejectedA.incrementAndGet();
                    }
                } finally {
                    doneA.countDown();
                }
            });
        }
        startA.countDown();
        doneA.await(15, TimeUnit.SECONDS);
        poolA.shutdown();

        InventoryBatch afterGuarded = batchRepository.findById(guardedBatch.getId()).orElseThrow();
        int oversoldA = Math.max(0, succeededA.get() - 5);

        // Mode B: Unprotected read-modify-write (simulating legacy POS without @Version or atomic WHERE)
        InventoryBatch unguardedBatch = batchRepository.saveAndFlush(new InventoryBatch(
                DEMO_PHARMACY_ID, otcMed.getId(), null, "EVAL-CONC-UNGUARDED-" + UUID.randomUUID().toString().substring(0, 6),
                LocalDate.now().minusMonths(1), LocalDate.now().plusMonths(12),
                20.0, 30.0, 30.0, 5, "ROOM_TEMPERATURE", "A-11"));

        ExecutorService poolB = Executors.newFixedThreadPool(threads);
        CountDownLatch startB = new CountDownLatch(1);
        CountDownLatch doneB = new CountDownLatch(threads);
        AtomicInteger succeededB = new AtomicInteger();

        for (int i = 0; i < threads; i++) {
            poolB.submit(() -> {
                try {
                    startB.await();
                    Integer qty = jdbcTemplate.queryForObject(
                            "SELECT quantity_available FROM inventory_batches WHERE id = ?",
                            Integer.class, unguardedBatch.getId().toString());
                    if (qty != null && qty >= 1) {
                        Thread.sleep(5); // realistic billing processing gap before commit
                        jdbcTemplate.update(
                                "UPDATE inventory_batches SET quantity_available = ? WHERE id = ?",
                                qty - 1, unguardedBatch.getId().toString());
                        succeededB.incrementAndGet();
                    }
                } catch (Exception ignored) {
                } finally {
                    doneB.countDown();
                }
            });
        }
        startB.countDown();
        doneB.await(15, TimeUnit.SECONDS);
        poolB.shutdown();

        Integer finalUnguardedQty = jdbcTemplate.queryForObject(
                "SELECT quantity_available FROM inventory_batches WHERE id = ?",
                Integer.class, unguardedBatch.getId().toString());
        int oversoldB = Math.max(0, succeededB.get() - 5);

        System.out.println("=== EXP3_CONCURRENCY_START ===");
        System.out.printf("guarded_at_version: initial=5 threads=%d succeeded=%d lockRejected=%d stockRejected=%d finalQty=%d oversold=%d%n",
                threads, succeededA.get(), lockRejectedA.get(), businessRejectedA.get(), afterGuarded.getQuantityAvailable(), oversoldA);
        System.out.printf("unguarded_rmw: initial=5 threads=%d succeeded=%d finalQty=%d oversold=%d%n",
                threads, succeededB.get(), finalUnguardedQty, oversoldB);
        System.out.println("=== EXP3_CONCURRENCY_END ===");

        assertEquals(0, oversoldA, "Optimistic locking must guarantee zero overselling");
        assertTrue(afterGuarded.getQuantityAvailable() >= 0);
        assertEquals(5, succeededA.get() + afterGuarded.getQuantityAvailable(),
                "Succeeded sales + remaining stock must conserve initial quantity (5)");
        assertTrue(oversoldB > 0, "Unprotected concurrent RMW demonstrates overselling/lost-update race");
    }

    // -------------------------------------------------------------------------
    // Experiment 4: 8-Step Sales Eligibility Pipeline Latency & V14 Schedule Enforcement
    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Exp 4 & 6: SalesEligibilityEngine Latency (1,000 Checks) & V14 Schedule H/H1 Verification")
    void evaluateEligibilityLatencyAndV14Schedules() {
        Medicine otcMed = medicineRepository.findByRegulatorySchedule(RegulatorySchedule.OTC).get(0);
        Medicine h1Med = medicineRepository.findByBrandNameIgnoreCase("Alprax 0.25 Tablet").orElseThrow();
        Medicine hMed = medicineRepository.findByBrandNameIgnoreCase("Augmentin 625 Duo Tablet").orElseThrow();

        assertEquals(RegulatorySchedule.SCHEDULE_H1, h1Med.getRegulatorySchedule());
        assertEquals(RegulatorySchedule.SCHEDULE_H, hMed.getRegulatorySchedule());

        InventoryBatch otcBatch = batchRepository.saveAndFlush(new InventoryBatch(
                DEMO_PHARMACY_ID, otcMed.getId(), null, "EVAL-ELIG-OTC",
                LocalDate.now().minusMonths(1), LocalDate.now().plusMonths(10), 10.0, 15.0, 15.0, 100, "ROOM_TEMPERATURE", "R1"));
        InventoryBatch recalledBatch = batchRepository.saveAndFlush(new InventoryBatch(
                DEMO_PHARMACY_ID, otcMed.getId(), null, "EVAL-ELIG-REC",
                LocalDate.now().minusMonths(1), LocalDate.now().plusMonths(10), 10.0, 15.0, 15.0, 0, "ROOM_TEMPERATURE", "R2"));
        recalledBatch.setStatus("RECALLED");
        recalledBatch = batchRepository.saveAndFlush(recalledBatch);

        InventoryBatch expiredBatch = batchRepository.saveAndFlush(new InventoryBatch(
                DEMO_PHARMACY_ID, otcMed.getId(), null, "EVAL-ELIG-EXP",
                LocalDate.now().minusYears(2), LocalDate.now().minusDays(2), 10.0, 15.0, 15.0, 50, "ROOM_TEMPERATURE", "R3"));

        InventoryBatch h1Batch = batchRepository.saveAndFlush(new InventoryBatch(
                DEMO_PHARMACY_ID, h1Med.getId(), null, "EVAL-ELIG-H1",
                LocalDate.now().minusMonths(1), LocalDate.now().plusMonths(12), 25.0, 40.0, 40.0, 50, "ROOM_TEMPERATURE", "R4"));

        InventoryBatch hBatch = batchRepository.saveAndFlush(new InventoryBatch(
                DEMO_PHARMACY_ID, hMed.getId(), null, "EVAL-ELIG-H",
                LocalDate.now().minusMonths(1), LocalDate.now().plusMonths(12), 120.0, 223.42, 223.42, 50, "ROOM_TEMPERATURE", "R5"));

        Prescription pendingRx = prescriptionRepository.saveAndFlush(new Prescription(
                DEMO_PHARMACY_ID, "Patient A", "9999999999", "Pune", "Dr. Rao", "MH-1234", "Clinic", LocalDate.now(), null));
        Prescription verifiedRx = new Prescription(
                DEMO_PHARMACY_ID, "Patient B", "8888888888", "Pune", "Dr. Rao", "MH-1234", "Clinic", LocalDate.now(), null);
        verifiedRx.setStatus("VERIFIED");
        verifiedRx = prescriptionRepository.saveAndFlush(verifiedRx);

        // Verify V14 Schedule H & H1 enforcement directly
        final UUID hBatchId = hBatch.getId();
        final UUID h1BatchId = h1Batch.getId();
        final UUID pendingRxId = pendingRx.getId();
        final UUID verifiedRxId = verifiedRx.getId();

        BusinessRuleViolationException hBlocked = assertThrows(BusinessRuleViolationException.class,
                () -> eligibilityEngine.validateBatchEligibility(DEMO_PHARMACY_ID, hBatchId, 1, null));
        assertEquals("PRESCRIPTION_REQUIRED", hBlocked.getRuleCode());

        BusinessRuleViolationException h1Unverified = assertThrows(BusinessRuleViolationException.class,
                () -> eligibilityEngine.validateBatchEligibility(DEMO_PHARMACY_ID, h1BatchId, 1, pendingRxId));
        assertEquals("PRESCRIPTION_UNVERIFIED", h1Unverified.getRuleCode());

        EligibilityResult h1Passed = eligibilityEngine.validateBatchEligibility(DEMO_PHARMACY_ID, h1BatchId, 1, verifiedRxId);
        assertTrue(h1Passed.isEligible());
        assertTrue(h1Passed.isRequiresPrescription());
        assertTrue(h1Passed.isRequiresH1Register());

        // Warm-up 100 iterations
        for (int i = 0; i < 100; i++) {
            eligibilityEngine.validateBatchEligibility(DEMO_PHARMACY_ID, otcBatch.getId(), 1, null);
        }

        // Measure 1,000 invocations across all 6 paths
        int totalRuns = 1000;
        List<Long> latNs = new ArrayList<>(totalRuns);
        long wallStart = System.nanoTime();
        for (int i = 0; i < totalRuns; i++) {
            int mode = i % 6;
            long t0 = System.nanoTime();
            try {
                switch (mode) {
                    case 0 -> eligibilityEngine.validateBatchEligibility(DEMO_PHARMACY_ID, otcBatch.getId(), 1, null);
                    case 1 -> eligibilityEngine.validateBatchEligibility(DEMO_PHARMACY_ID, h1BatchId, 1, verifiedRxId);
                    case 2 -> eligibilityEngine.validateBatchEligibility(DEMO_PHARMACY_ID, recalledBatch.getId(), 1, null);
                    case 3 -> eligibilityEngine.validateBatchEligibility(DEMO_PHARMACY_ID, expiredBatch.getId(), 1, null);
                    case 4 -> eligibilityEngine.validateBatchEligibility(DEMO_PHARMACY_ID, hBatchId, 1, null);
                    default -> eligibilityEngine.validateBatchEligibility(DEMO_PHARMACY_ID, h1BatchId, 1, pendingRxId);
                }
            } catch (BusinessRuleViolationException ignored) {
            }
            latNs.add(System.nanoTime() - t0);
        }
        double totalSec = (System.nanoTime() - wallStart) / 1_000_000_000.0;

        Collections.sort(latNs);
        double meanMs = latNs.stream().mapToLong(Long::longValue).average().orElse(0) / 1_000_000.0;
        double p50Ms = latNs.get((int) (totalRuns * 0.50)) / 1_000_000.0;
        double p95Ms = latNs.get((int) (totalRuns * 0.95)) / 1_000_000.0;
        double p99Ms = latNs.get((int) (totalRuns * 0.99)) / 1_000_000.0;
        double throughput = totalRuns / totalSec;

        System.out.println("=== EXP4_ELIGIBILITY_LATENCY_START ===");
        System.out.printf(Locale.US, "runs=%d mean_ms=%.3f p50_ms=%.3f p95_ms=%.3f p99_ms=%.3f throughput_ops_sec=%.1f%n",
                totalRuns, meanMs, p50Ms, p95Ms, p99Ms, throughput);
        System.out.println("=== EXP4_ELIGIBILITY_LATENCY_END ===");

        assertTrue(p99Ms < 200.0, "NFR-PER-02: p99 eligibility check latency must be < 200 ms");
    }

    // -------------------------------------------------------------------------
    // Experiment 5: AI Copilot Numerical Grounding Accuracy
    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Exp 5: AI Copilot Rule-Based Grounding Accuracy Against Live DB State")
    void evaluateCopilotGroundingAccuracy() {
        PharmacyContextHolder.setPharmacyId(DEMO_PHARMACY_ID);

        // Seed 1 unresolved stock discrepancy for deterministic ground truth
        var session = truthService.createSession(LocalDate.now(), "Eval count", "eval@pharmaguard.local");
        UUID anyBatchId = batchRepository.findByPharmacyId(DEMO_PHARMACY_ID).get(0).getId();
        truthService.addCountItem(session.getId(), anyBatchId, 100, 95, "Eval shortage");

        // Compute exact DB ground truth
        List<InventoryBatch> allForPharmacy = batchRepository.findByPharmacyId(DEMO_PHARMACY_ID);
        LocalDate today = LocalDate.now();
        long expectedCritical = allForPharmacy.stream()
                .filter(b -> "ACTIVE".equalsIgnoreCase(b.getStatus()) && b.getQuantityAvailable() > 0)
                .filter(b -> !b.getExpiryDate().isBefore(today) && !b.getExpiryDate().isAfter(today.plusDays(30)))
                .count();
        long expectedHigh = allForPharmacy.stream()
                .filter(b -> "ACTIVE".equalsIgnoreCase(b.getStatus()) && b.getQuantityAvailable() > 0)
                .filter(b -> b.getExpiryDate().isAfter(today.plusDays(30)) && !b.getExpiryDate().isAfter(today.plusDays(60)))
                .count();
        double expectedExposure = allForPharmacy.stream()
                .filter(b -> "ACTIVE".equalsIgnoreCase(b.getStatus()) && b.getQuantityAvailable() > 0)
                .filter(b -> !b.getExpiryDate().isBefore(today) && !b.getExpiryDate().isAfter(today.plusDays(90)))
                .mapToDouble(b -> b.getPurchasePrice() * b.getQuantityAvailable())
                .sum();
        long expectedRecalled = batchRepository.findByPharmacyIdAndStatus(DEMO_PHARMACY_ID, "RECALLED").size()
                + batchRepository.findByPharmacyIdAndStatus(DEMO_PHARMACY_ID, "QUARANTINED").size();

        var r1 = copilotService.processQuery("Which batches are expiring soon?", "eval@pharmaguard.local");
        var r2 = copilotService.processQuery("How many recalled batches do we have?", "eval@pharmaguard.local");
        var r3 = copilotService.processQuery("Are there any stock count discrepancies?", "eval@pharmaguard.local");
        var r4 = copilotService.processQuery("Give me an overall operational summary.", "eval@pharmaguard.local");

        int checksPassed = 0;
        int totalChecks = 6;
        if (r1.success() && r1.answer().contains("Critical batches (<30 days): " + expectedCritical)) checksPassed++;
        if (r1.success() && r1.answer().contains("High risk batches (31-60 days): " + expectedHigh)) checksPassed++;
        if (r1.success() && r1.answer().contains(String.format(Locale.US, "%.2f", expectedExposure))) checksPassed++;
        if (r2.success() && r2.answer().contains("RECALLED/QUARANTINED BATCHES: " + expectedRecalled)) checksPassed++;
        if (r3.success() && r3.answer().contains("Unresolved discrepancies: ")) checksPassed++;
        if (r4.success() && r4.answer().contains("EXPIRY RISK:") && r4.answer().contains("RECALLED/QUARANTINED BATCHES:")) checksPassed++;

        System.out.println("=== EXP5_COPILOT_GROUNDING_START ===");
        System.out.printf(Locale.US, "grounded_checks=%d/%d grounding_accuracy=%.2f%% expectedCritical=%d expectedHigh=%d expectedExposure=%.2f expectedRecalled=%d%n",
                checksPassed, totalChecks, (checksPassed * 100.0 / totalChecks),
                expectedCritical, expectedHigh, expectedExposure, expectedRecalled);
        System.out.println("=== EXP5_COPILOT_GROUNDING_END ===");

        assertEquals(totalChecks, checksPassed, "All rule-based copilot metrics must match DB ground truth");
    }

    private List<LabeledPair> buildLabeledLasaDataset() {
        List<LabeledPair> list = new ArrayList<>();

        // --- 25 Orthographic / Formatting / Typos / Unit Variants (Positive) ---
        list.add(new LabeledPair("Augmentin 625 Duo Tablet", "Amoxycillin + Clavulanic Acid", "500mg + 125mg", "Augmentin 625 Duo Tablet", "Amoxycillin + Clavulanic Acid", "500mg + 125mg", true, "exact"));
        list.add(new LabeledPair("Augmentin 625 Duo Tab", "Amoxycillin + Clavulanic Acid", "500 mg + 125 mg", "Augmentin 625 Duo Tablet", "Amoxycillin + Clavulanic Acid", "500mg + 125mg", true, "unit_abbrev"));
        list.add(new LabeledPair("Azithral-500 Tablet", "Azithromycin", "500 mg", "Azithral 500 Tablet", "Azithromycin", "500mg", true, "hyphen_unit"));
        list.add(new LabeledPair("Azithral 500", "Azithromycin", "500mg", "Azithral 500 Tablet", "Azithromycin", "500mg", true, "suffix_drop"));
        list.add(new LabeledPair("Ascoril-LS Syrup", "Ambroxol + Levosalbutamol", "30mg/5ml + 1mg/5ml", "Ascoril LS Syrup", "Ambroxol + Levosalbutamol", "30mg/5ml + 1mg/5ml", true, "hyphen"));
        list.add(new LabeledPair("Amoxyclav-625 Tab", "Amoxicillin + Clavulanic Acid", "500mg+125mg", "Amoxyclav 625 Tablet", "Amoxycillin + Clavulanic Acid", "500mg + 125mg", true, "spelling_i_y"));
        list.add(new LabeledPair("Azee-500 Tablet", "Azithromycin", "500mg", "Azee 500 Tablet", "Azithromycin", "500mg", true, "hyphen"));
        list.add(new LabeledPair("Atarax 25 mg Tab", "Hydroxyzine", "25 mg", "Atarax 25mg Tablet", "Hydroxyzine", "25mg", true, "unit_space"));
        list.add(new LabeledPair("Aciloc-150 Tablet", "Ranitidine", "150mg", "Aciloc 150 Tablet", "Ranitidine", "150mg", true, "hyphen"));
        list.add(new LabeledPair("Asthalin 100 mcg Inhaler", "Salbutamol", "100 mcg", "Asthalin 100mcg Inhaler", "Salbutamol", "100mcg", true, "unit_space"));
        list.add(new LabeledPair("Alprax 0.25 Tab", "Alprazolam", "0.25 mg", "Alprax 0.25 Tablet", "Alprazolam", "0.25mg", true, "abbrev"));
        list.add(new LabeledPair("Ativan 2 mg Tablet", "Lorazepam", "2 mg", "Ativan 2mg Tablet", "Lorazepam", "2mg", true, "unit_space"));
        list.add(new LabeledPair("Dolo-650 Tablet", "Paracetamol", "650 mg", "Dolo 650", "Paracetamol", "650mg", true, "suffix"));
        list.add(new LabeledPair("Calpol-500 Tab", "Paracetamol", "500mg", "Calpol 500", "Paracetamol", "500mg", true, "suffix"));
        list.add(new LabeledPair("Almox-500 Cap", "Amoxicillin", "500mg", "Almox 500 Capsule", "Amoxycillin", "500mg", true, "spelling_i_y"));
        list.add(new LabeledPair("Alerid 5mg/5ml Syrup", "Cetirizine", "5mg/5ml", "Alerid Syrup", "Cetirizine", "5mg/5ml", true, "inline_strength"));
        list.add(new LabeledPair("Arkamin 100mcg Tab", "Clonidine", "100 mcg", "Arkamin Tablet", "Clonidine", "100mcg", true, "inline_strength"));
        list.add(new LabeledPair("Avomine 25mg Tab", "Promethazine", "25mg", "Avomine Tablet", "Promethazine", "25mg", true, "inline_strength"));
        list.add(new LabeledPair("Anovate Ointment/Cream", "Phenylephrine + Beclometasone", "0.10% + 0.025%", "Anovate Cream", "Phenylephrine + Beclometasone", "0.10% w/w + 0.025% w/w", true, "form_variant"));
        list.add(new LabeledPair("Amlokind AT Tablet", "Amlodipine + Atenolol", "5mg + 50mg", "Amlokind-AT Tablet", "Amlodipine + Atenolol", "5mg + 50mg", true, "hyphen"));
        list.add(new LabeledPair("Axcer 90 mg Tab", "Ticagrelor", "90 mg", "Axcer 90mg Tablet", "Ticagrelor", "90mg", true, "unit_space"));
        list.add(new LabeledPair("Alfoo 10 mg PR Tab", "Alfuzosin", "10mg", "Alfoo 10mg Tablet PR", "Alfuzosin", "10mg", true, "token_order"));
        list.add(new LabeledPair("Altraday SR Capsule", "Aceclofenac + Rabeprazole", "200mg+20mg", "Altraday Capsule SR", "Aceclofenac + Rabeprazole", "200mg + 20mg", true, "token_order"));
        list.add(new LabeledPair("Aldigesic-P Tablet", "Aceclofenac + Paracetamol", "100mg + 325mg", "Aldigesic P 100mg/325mg Tablet", "Aceclofenac + Paracetamol", "100mg + 325mg", true, "inline_strength"));
        list.add(new LabeledPair("Acivir 400 DT Tab", "Acyclovir", "400mg", "Acivir 400 DT Tablet", "Aciclovir", "400mg", true, "inn_spelling"));

        // --- 25 Confusable LASA / Phonetic / Typographic Pairs (Positive) ---
        list.add(new LabeledPair("Azithral 500 Tablet", "Azithromycin", "500mg", "Azithrol 500 Tablet", "Azithromycin", "500mg", true, "typo_lasa"));
        list.add(new LabeledPair("Augmentin 625 Duo", "Amoxicillin Clavulanate", "625mg", "Augmenten 625 Duo", "Amoxycillin Clavulanic Acid", "625mg", true, "phonetic_typo"));
        list.add(new LabeledPair("Albuterol 100mcg Inhaler", "Salbutamol", "100mcg", "Albuterol 100 Inhaler", "Salbutamol", "100mcg", true, "typo_lasa"));
        list.add(new LabeledPair("Cefixime 200 Tablet", "Cefixime", "200mg", "Cefixim 200 Tablet", "Cefixime", "200mg", true, "typo_drop_e"));
        list.add(new LabeledPair("Paracetmol 500 Tab", "Paracetamol", "500mg", "Paracetamol 500 Tablet", "Paracetamol", "500mg", true, "typo_drop_a"));
        list.add(new LabeledPair("Amoxcillin 500 Cap", "Amoxicillin", "500mg", "Amoxycillin 500 Capsule", "Amoxycillin", "500mg", true, "typo"));
        list.add(new LabeledPair("Ciprofloxcin 500", "Ciprofloxacin", "500mg", "Ciprofloxacin 500", "Ciprofloxacin", "500mg", true, "typo"));
        list.add(new LabeledPair("Levofloxcin 500 Tab", "Levofloxacin", "500mg", "Levofloxacin 500 Tablet", "Levofloxacin", "500mg", true, "typo"));
        list.add(new LabeledPair("Atorvastin 10mg Tab", "Atorvastatin", "10mg", "Atorvastatin 10mg Tablet", "Atorvastatin", "10mg", true, "typo"));
        list.add(new LabeledPair("Metformine 500 SR", "Metformin", "500mg", "Metformin 500 SR", "Metformin", "500mg", true, "typo"));
        list.add(new LabeledPair("Amlodepine 5 Tablet", "Amlodipine", "5mg", "Amlodipine 5 Tablet", "Amlodipine", "5mg", true, "phonetic_e_i"));
        list.add(new LabeledPair("Omez 20 Capsule", "Omeprazole", "20mg", "Omiz 20 Capsule", "Omeprazole", "20mg", true, "phonetic_e_i"));
        list.add(new LabeledPair("Pan 40 Tablet", "Pantoprazole", "40mg", "Pann 40 Tablet", "Pantoprazole", "40mg", true, "phonetic_double"));
        list.add(new LabeledPair("Rantac 150 Tablet", "Ranitidine", "150mg", "Rantec 150 Tablet", "Ranitidine", "150mg", true, "phonetic_a_e"));
        list.add(new LabeledPair("Montair LC Tablet", "Montelukast + Levocetirizine", "10mg + 5mg", "Monter LC Tablet", "Montelukast + Levocetirizine", "10mg + 5mg", true, "phonetic"));
        list.add(new LabeledPair("Taxim O 200 Tablet", "Cefixime", "200mg", "Taxim-O 200 Tab", "Cefixime", "200mg", true, "brand_variant"));
        list.add(new LabeledPair("Combiflam Tablet", "Ibuprofen + Paracetamol", "400mg + 325mg", "Combiflam Tab", "Ibuprofen + Paracetamol", "400mg+325mg", true, "brand_variant"));
        list.add(new LabeledPair("Shelcal 500 Tablet", "Calcium + Vitamin D3", "500mg + 250IU", "Shelcal-500 Tab", "Calcium + Vit D3", "500mg + 250IU", true, "abbrev"));
        list.add(new LabeledPair("Telma 40 Tablet", "Telmisartan", "40mg", "Telma-40 Tab", "Telmisartan", "40mg", true, "abbrev"));
        list.add(new LabeledPair("Glycomet 500 SR", "Metformin", "500mg", "Glycomet-500 SR Tab", "Metformin", "500mg", true, "abbrev"));
        list.add(new LabeledPair("Ecosprin 75 Tablet", "Aspirin", "75mg", "Ecosprin-75 Tab", "Aspirin", "75mg", true, "abbrev"));
        list.add(new LabeledPair("Rosuvas 10 Tablet", "Rosuvastatin", "10mg", "Rosuvast 10 Tablet", "Rosuvastatin", "10mg", true, "typo"));
        list.add(new LabeledPair("Pregabalin 300 Cap", "Pregabalin", "300mg", "Pregablin 300 Capsule", "Pregabalin", "300mg", true, "typo"));
        list.add(new LabeledPair("Clavum 625 Tablet", "Amoxycillin + Clavulanic Acid", "500mg + 125mg", "Clavam 625 Tablet", "Amoxycillin + Clavulanic Acid", "500mg + 125mg", true, "phonetic_u_a"));
        list.add(new LabeledPair("Zifi 200 Tablet", "Cefixime", "200mg", "Ziffy 200 Tablet", "Cefixime", "200mg", true, "phonetic"));

        // --- 50 Hard Negative Controls (Distinct Medicines / ISMP Confusable Different Drugs) ---
        list.add(new LabeledPair("Losec 20 Capsule", "Omeprazole", "20mg", "Lasix 40 Tablet", "Furosemide", "40mg", false, "ismp_lasa_diff"));
        list.add(new LabeledPair("Lamictal 25 Tablet", "Lamotrigine", "25mg", "Lamisil 250 Tablet", "Terbinafine", "250mg", false, "ismp_lasa_diff"));
        list.add(new LabeledPair("Celebrex 200 Capsule", "Celecoxib", "200mg", "Celexa 20 Tablet", "Citalopram", "20mg", false, "ismp_lasa_diff"));
        list.add(new LabeledPair("Zantac 150 Tablet", "Ranitidine", "150mg", "Zyrtec 10 Tablet", "Cetirizine", "10mg", false, "ismp_lasa_diff"));
        list.add(new LabeledPair("Hydroxyzine 25mg Tablet", "Hydroxyzine", "25mg", "Hydralazine 25mg Tablet", "Hydralazine", "25mg", false, "ismp_lasa_diff"));
        list.add(new LabeledPair("Metformin 500mg Tablet", "Metformin", "500mg", "Metronidazole 400mg Tablet", "Metronidazole", "400mg", false, "ismp_lasa_diff"));
        list.add(new LabeledPair("Clonidine 100mcg Tablet", "Clonidine", "100mcg", "Klonopin 0.5mg Tablet", "Clonazepam", "0.5mg", false, "ismp_lasa_diff"));
        list.add(new LabeledPair("Dopamine 200mg Injection", "Dopamine", "200mg", "Dobutamine 250mg Injection", "Dobutamine", "250mg", false, "ismp_lasa_diff"));
        list.add(new LabeledPair("Ephedrine 30mg Injection", "Ephedrine", "30mg", "Epinephrine 1mg Injection", "Epinephrine", "1mg", false, "ismp_lasa_diff"));
        list.add(new LabeledPair("Chlorpromazine 50 Tablet", "Chlorpromazine", "50mg", "Chlorpropamide 250 Tablet", "Chlorpropamide", "250mg", false, "ismp_lasa_diff"));
        list.add(new LabeledPair("Prednisone 10mg Tablet", "Prednisone", "10mg", "Prednisolone 10mg Tablet", "Prednisolone", "10mg", false, "ismp_lasa_diff"));
        list.add(new LabeledPair("Taxim 1g Injection", "Cefotaxime", "1g", "Taxim O 200 Tablet", "Cefixime", "200mg", false, "umbrella_brand_diff"));
        list.add(new LabeledPair("Azithral 500 Tablet", "Azithromycin", "500mg", "Atarax 25mg Tablet", "Hydroxyzine", "25mg", false, "diff_v13"));
        list.add(new LabeledPair("Alprax 0.25 Tablet", "Alprazolam", "0.25mg", "Aciloc 150 Tablet", "Ranitidine", "150mg", false, "diff_v13"));
        list.add(new LabeledPair("Augmentin 625 Duo Tablet", "Amoxycillin + Clavulanic Acid", "500mg + 125mg", "Atorlip CV Capsule", "Atorvastatin + Clopidogrel", "10mg + 75mg", false, "diff_v13"));
        list.add(new LabeledPair("Ascoril LS Syrup", "Ambroxol + Levosalbutamol", "30mg/5ml + 1mg/5ml", "Alex Syrup", "Phenylephrine + Chlorpheniramine Maleate", "5mg/5ml + 2mg/5ml", false, "diff_v13"));
        list.add(new LabeledPair("Ativan 2mg Tablet", "Lorazepam", "2mg", "Amlip 5 Tablet", "Amlodipine", "5mg", false, "diff_v13"));
        list.add(new LabeledPair("Azee 500 Tablet", "Azithromycin", "500mg", "Albendazole 400mg Tablet", "Albendazole", "400mg", false, "diff_v13"));
        list.add(new LabeledPair("Asthalin 100mcg Inhaler", "Salbutamol", "100mcg", "Aerocort Inhaler", "Levosalbutamol + Beclometasone", "50mcg + 50mcg", false, "diff_v13"));
        list.add(new LabeledPair("Aciloc 150 Tablet", "Ranitidine", "150mg", "Amlokind-AT Tablet", "Amlodipine + Atenolol", "5mg + 50mg", false, "diff_v13"));
        list.add(new LabeledPair("Amoxyclav 625 Tablet", "Amoxycillin + Clavulanic Acid", "500mg + 125mg", "Alfoo 10mg Tablet PR", "Alfuzosin", "10mg", false, "diff_v13"));
        list.add(new LabeledPair("Altraday Capsule SR", "Aceclofenac + Rabeprazole", "200mg + 20mg", "Almox 500 Capsule", "Amoxycillin", "500mg", false, "diff_v13"));
        list.add(new LabeledPair("Acivir 400 DT Tablet", "Acyclovir", "400mg", "Arkamin Tablet", "Clonidine", "100mcg", false, "diff_v13"));
        list.add(new LabeledPair("Alerid Syrup", "Cetirizine", "5mg/5ml", "Asthalin Syrup", "Salbutamol", "2mg/5ml", false, "diff_v13"));
        list.add(new LabeledPair("Anovate Cream", "Phenylephrine + Beclometasone", "0.10% + 0.025%", "Acnedap Plus Gel", "Dapsone + Adapalene", "5% + 0.1%", false, "diff_v13"));
        list.add(new LabeledPair("Dolo 650", "Paracetamol", "650mg", "Mox 500", "Amoxicillin Trihydrate", "500mg", false, "diff_v3"));
        list.add(new LabeledPair("Calpol 500", "Paracetamol", "500mg", "Alprax 0.5", "Alprazolam", "0.5mg", false, "diff_v3"));
        list.add(new LabeledPair("Axcer 90mg Tablet", "Ticagrelor", "90mg", "Atarax 10mg Tablet", "Hydroxyzine", "10mg", false, "diff_v13"));
        list.add(new LabeledPair("Avomine Tablet", "Promethazine", "25mg", "Amlopres 10 Tablet", "Amlodipine", "10mg", false, "diff_v13"));
        list.add(new LabeledPair("Aldigesic P 100mg/325mg Tablet", "Aceclofenac + Paracetamol", "100mg + 325mg", "Aciloc RD 20 Tablet", "Domperidone + Omeprazole", "10mg + 20mg", false, "diff_v13"));
        list.add(new LabeledPair("Ambrodil-S Syrup", "Ambroxol + Salbutamol", "15mg/5ml + 1mg/5ml", "Acivir 400mg Syrup", "Acyclovir", "400mg", false, "diff_v13"));
        list.add(new LabeledPair("Abixim 200mg Tablet", "Cefixime", "200mg", "Alciflox 500mg Tablet", "Ciprofloxacin", "500mg", false, "diff_v13"));
        list.add(new LabeledPair("Alevo 500 Tablet", "Levofloxacin", "500mg", "Azomycin 500 Tablet", "Azithromycin", "500mg", false, "diff_v13"));
        list.add(new LabeledPair("Anxit 0.5 Tablet", "Alprazolam", "0.5mg", "Alerid Tablet", "Cetirizine", "10mg", false, "diff_v13"));
        list.add(new LabeledPair("Aricef O 50mg/5ml Dry Syrup", "Cefixime", "50mg/5ml", "Azee 200mg Dry Syrup", "Azithromycin", "200mg/5ml", false, "diff_v13"));
        list.add(new LabeledPair("Asthakind-DX Syrup Sugar Free", "Phenylephrine + Chlorpheniramine Maleate", "5mg/5ml + 2mg/5ml", "Ascoril D Plus Syrup Sugar Free", "Phenylephrine + Dextromethorphan", "5mg + 10mg", false, "diff_v13"));
        list.add(new LabeledPair("Telma 40 Tablet", "Telmisartan", "40mg", "Tazloc 40 Tablet", "Telmisartan + Chlorthalidone", "40mg + 12.5mg", false, "diff_combo"));
        list.add(new LabeledPair("Glycomet 500 SR", "Metformin", "500mg", "Glucophage 850", "Metformin + Glimepiride", "850mg + 2mg", false, "diff_combo"));
        list.add(new LabeledPair("Pan 40 Tablet", "Pantoprazole", "40mg", "Pan D Capsule", "Pantoprazole + Domperidone", "40mg + 30mg", false, "diff_combo"));
        list.add(new LabeledPair("Omez 20 Capsule", "Omeprazole", "20mg", "Omez D Capsule", "Omeprazole + Domperidone", "20mg + 10mg", false, "diff_combo"));
        list.add(new LabeledPair("Atorva 20 Tablet", "Atorvastatin", "20mg", "Atorlip CV Capsule", "Atorvastatin + Clopidogrel", "10mg + 75mg", false, "diff_combo"));
        list.add(new LabeledPair("Ecosprin 75 Tablet", "Aspirin", "75mg", "Ecosprin AV 75 Capsule", "Aspirin + Atorvastatin", "75mg + 10mg", false, "diff_combo"));
        list.add(new LabeledPair("Augmentin 625 Duo Tablet", "Amoxycillin + Clavulanic Acid", "500mg + 125mg", "Azithral 500 Tablet", "Azithromycin", "500mg", false, "diff_antibiotic"));
        list.add(new LabeledPair("Ciprofloxacin 500 Tablet", "Ciprofloxacin", "500mg", "Cefpodoxime 200 Tablet", "Cefpodoxime", "200mg", false, "diff_antibiotic"));
        list.add(new LabeledPair("Diazepam 5mg Tablet", "Diazepam", "5mg", "Digoxin 0.25mg Tablet", "Digoxin", "0.25mg", false, "ismp_lasa_diff"));
        list.add(new LabeledPair("Carbamazepine 200 Tablet", "Carbamazepine", "200mg", "Oxcarbazepine 300 Tablet", "Oxcarbazepine", "300mg", false, "ismp_lasa_diff"));
        list.add(new LabeledPair("Tramadol 50mg Capsule", "Tramadol", "50mg", "Trazodone 50mg Tablet", "Trazodone", "50mg", false, "ismp_lasa_diff"));
        list.add(new LabeledPair("Sumatriptan 50mg Tablet", "Sumatriptan", "50mg", "Sitagliptin 50mg Tablet", "Sitagliptin", "50mg", false, "ismp_lasa_diff"));
        list.add(new LabeledPair("Rifampicin 450 Capsule", "Rifampicin", "450mg", "Rifaximin 400 Tablet", "Rifaximin", "400mg", false, "ismp_lasa_diff"));
        list.add(new LabeledPair("Cycloserine 250 Capsule", "Cycloserine", "250mg", "Cyclosporine 100 Capsule", "Cyclosporine", "100mg", false, "ismp_lasa_diff"));

        return list;
    }
}
