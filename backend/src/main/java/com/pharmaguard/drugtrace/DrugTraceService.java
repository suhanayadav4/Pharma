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

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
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

        for (String batchNum : request.getAffectedBatches()) {
            String trimmedBatch = batchNum.trim();
            if (pharmacyId != null) {
                Optional<InventoryBatch> batchOpt = batchRepository.findByPharmacyIdAndBatchNumber(pharmacyId, trimmedBatch);
                if (batchOpt.isPresent()) {
                    quarantineRecalledBatch(batchOpt.get(), notice, pharmacyId, createdBy);
                    matchedCount++;
                }
            } else {
                // System-wide scan if no specific pharmacy context
                List<InventoryBatch> systemBatches = batchRepository.findByBatchNumber(trimmedBatch);
                for (InventoryBatch b : systemBatches) {
                    quarantineRecalledBatch(b, notice, b.getPharmacyId(), createdBy);
                    matchedCount++;
                }
            }
        }

        return mapToResponse(notice, matchedCount);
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
