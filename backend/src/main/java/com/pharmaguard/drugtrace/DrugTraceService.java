package com.pharmaguard.drugtrace;

import com.pharmaguard.common.exception.BusinessRuleViolationException;
import com.pharmaguard.drugtrace.dto.NoticeRequest;
import com.pharmaguard.drugtrace.dto.NoticeResponse;
import com.pharmaguard.inventory.InventoryBatch;
import com.pharmaguard.inventory.InventoryBatchRepository;
import com.pharmaguard.inventory.MovementType;
import com.pharmaguard.inventory.StockMovementLedgerService;
import com.pharmaguard.pharmacy.PharmacyContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DrugTraceService {

    private final RegulatoryNoticeRepository noticeRepository;
    private final RecalledBatchRepository recalledBatchRepository;
    private final InventoryBatchRepository batchRepository;
    private final StockMovementLedgerService ledgerService;

    public DrugTraceService(RegulatoryNoticeRepository noticeRepository,
                            RecalledBatchRepository recalledBatchRepository,
                            InventoryBatchRepository batchRepository,
                            StockMovementLedgerService ledgerService) {
        this.noticeRepository = noticeRepository;
        this.recalledBatchRepository = recalledBatchRepository;
        this.batchRepository = batchRepository;
        this.ledgerService = ledgerService;
    }

    @Transactional
    public NoticeResponse processNotice(NoticeRequest request, String createdBy) {
        if (noticeRepository.findByNoticeNumber(request.getNoticeNumber()).isPresent()) {
            throw new BusinessRuleViolationException(
                    "NOTICE_ALREADY_EXISTS",
                    "A regulatory notice with number '" + request.getNoticeNumber() + "' has already been recorded"
            );
        }

        String batchesString = String.join(",", request.getAffectedBatches());

        RegulatoryNotice notice = new RegulatoryNotice(
                request.getNoticeNumber(),
                request.getIssuingAuthority(),
                request.getTitle(),
                request.getDescription(),
                request.getIssueDate(),
                request.getMedicineName(),
                batchesString,
                request.getSeverity(),
                createdBy
        );
        notice = noticeRepository.save(notice);

        // Immediate Scan & Quarantine of Affected Batches across current Pharmacy
        UUID pharmacyId = PharmacyContextHolder.getPharmacyId();
        int matchedCount = 0;
        Set<UUID> quarantinedIds = new HashSet<>();

        for (String batchNum : request.getAffectedBatches()) {
            for (InventoryBatch matched : findMatchingBatches(pharmacyId, batchNum)) {
                if (quarantinedIds.add(matched.getId())) {
                    quarantineRecalledBatch(matched, notice, matched.getPharmacyId(), createdBy);
                    matchedCount++;
                }
            }
        }

        return mapToResponse(notice, matchedCount);
    }

    /**
     * Matches an affected batch token from a regulatory circular against inventory batches.
     * Attempts exact match first, then falls back to canonical alphanumeric matching after
     * stripping common notice prefixes (e.g., "Batch No:") and punctuation.
     */
    private List<InventoryBatch> findMatchingBatches(UUID pharmacyId, String rawBatchToken) {
        if (rawBatchToken == null || rawBatchToken.isBlank()) {
            return List.of();
        }
        String cleaned = cleanBatchToken(rawBatchToken);
        if (cleaned.isEmpty()) {
            return List.of();
        }

        if (pharmacyId != null) {
            Optional<InventoryBatch> exact = batchRepository.findByPharmacyIdAndBatchNumber(pharmacyId, cleaned);
            if (exact.isPresent()) {
                return List.of(exact.get());
            }
        } else {
            List<InventoryBatch> exactAll = batchRepository.findByBatchNumber(cleaned);
            if (!exactAll.isEmpty()) {
                return exactAll;
            }
        }

        String canonicalTarget = canonicalizeBatch(cleaned);
        if (canonicalTarget.length() < 4) {
            return List.of();
        }

        List<InventoryBatch> candidates = pharmacyId != null
                ? batchRepository.findByPharmacyId(pharmacyId)
                : batchRepository.findAll();

        List<InventoryBatch> matches = new ArrayList<>();
        for (InventoryBatch candidate : candidates) {
            if (canonicalTarget.equals(canonicalizeBatch(candidate.getBatchNumber()))) {
                matches.add(candidate);
            }
        }
        return matches;
    }

    private String cleanBatchToken(String raw) {
        return raw.trim()
                .replaceAll("(?i)^batch\\s*(no\\.?|number)?\\s*[:#-]?\\s*", "")
                .replaceAll("[.,;]+$", "")
                .trim();
    }

    private String canonicalizeBatch(String value) {
        if (value == null) return "";
        return value.replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
    }

    private void quarantineRecalledBatch(InventoryBatch batch, RegulatoryNotice notice, UUID pharmacyId, String performedBy) {
        int availableToQuarantine = batch.getQuantityAvailable();
        batch.setStatus("RECALLED");
        batch.setQuantityQuarantined(batch.getQuantityQuarantined() + availableToQuarantine);
        batch.setQuantityAvailable(0);
        batchRepository.save(batch);

        RecalledBatch recalledBatch = new RecalledBatch(
                notice.getId(),
                pharmacyId,
                batch.getId(),
                batch.getBatchNumber(),
                availableToQuarantine,
                "Quarantined via DrugTrace notice: " + notice.getNoticeNumber()
        );
        recalledBatchRepository.save(recalledBatch);

        // Record in immutable ledger
        ledgerService.recordMovement(
                pharmacyId,
                batch.getId(),
                batch.getMedicineId(),
                MovementType.RECALL_QUARANTINE,
                -availableToQuarantine,
                availableToQuarantine,
                0,
                "REGULATORY_RECALL",
                notice.getNoticeNumber(),
                "Regulatory Recall Quarantine by " + notice.getIssuingAuthority(),
                performedBy
        );
    }

    @Transactional(readOnly = true)
    public List<NoticeResponse> getAllNotices() {
        return noticeRepository.findAll().stream()
                .map(n -> mapToResponse(n, 0))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RecalledBatch> getRecalledBatchesForPharmacy() {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        return recalledBatchRepository.findByPharmacyId(pharmacyId);
    }

    private NoticeResponse mapToResponse(RegulatoryNotice n, int matchedCount) {
        List<String> batches = Arrays.asList(n.getAffectedBatches().split(","));
        return new NoticeResponse(
                n.getId(),
                n.getNoticeNumber(),
                n.getIssuingAuthority(),
                n.getTitle(),
                n.getDescription(),
                n.getIssueDate(),
                n.getMedicineName(),
                batches,
                n.getSeverity(),
                n.getStatus(),
                matchedCount,
                n.getCreatedAt()
        );
    }
}
