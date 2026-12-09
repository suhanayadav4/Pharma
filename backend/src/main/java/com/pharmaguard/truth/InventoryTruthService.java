package com.pharmaguard.truth;

import com.pharmaguard.common.exception.ResourceNotFoundException;
import com.pharmaguard.pharmacy.PharmacyContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class InventoryTruthService {

    private final StockCountSessionRepository sessionRepo;
    private final StockCountItemRepository itemRepo;
    private final StockDiscrepancyRepository discrepancyRepo;

    public InventoryTruthService(StockCountSessionRepository sessionRepo,
                                  StockCountItemRepository itemRepo,
                                  StockDiscrepancyRepository discrepancyRepo) {
        this.sessionRepo = sessionRepo;
        this.itemRepo = itemRepo;
        this.discrepancyRepo = discrepancyRepo;
    }

    @Transactional
    public StockCountSession createSession(LocalDate sessionDate, String notes, String conductedBy) {
        UUID pharmacyId = PharmacyContextHolder.getPharmacyId();
        StockCountSession session = new StockCountSession();
        session.setPharmacyId(pharmacyId);
        session.setSessionDate(sessionDate != null ? sessionDate : LocalDate.now());
        session.setStatus(StockCountSession.SessionStatus.IN_PROGRESS);
        session.setNotes(notes);
        session.setConductedBy(conductedBy);
        return sessionRepo.save(session);
    }

    public List<StockCountSession> listSessions() {
        UUID pharmacyId = PharmacyContextHolder.getPharmacyId();
        if (pharmacyId == null) return sessionRepo.findAll();
        return sessionRepo.findByPharmacyIdOrderBySessionDateDesc(pharmacyId);
    }

    public StockCountSession getSession(UUID sessionId) {
        return sessionRepo.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("StockCountSession", "id", sessionId));
    }

    @Transactional
    public StockCountItem addCountItem(UUID sessionId, UUID batchId, int expected, int counted, String notes) {
        StockCountItem item = new StockCountItem();
        item.setSessionId(sessionId);
        item.setBatchId(batchId);
        item.setExpectedQuantity(expected);
        item.setCountedQuantity(counted);
        item.setNotes(notes);
        StockCountItem saved = itemRepo.save(item);

        int diff = counted - expected;
        if (diff != 0) {
            StockDiscrepancy disc = new StockDiscrepancy();
            disc.setSessionId(sessionId);
            disc.setBatchId(batchId);
            disc.setDiscrepancyQuantity(diff);
            disc.setResolutionStatus(StockDiscrepancy.ResolutionStatus.UNRESOLVED);
            discrepancyRepo.save(disc);
        }
        return saved;
    }

    public List<StockCountItem> getSessionItems(UUID sessionId) {
        return itemRepo.findBySessionId(sessionId);
    }

    public List<StockDiscrepancy> getDiscrepancies(UUID sessionId) {
        return discrepancyRepo.findBySessionId(sessionId);
    }

    public List<StockDiscrepancy> getUnresolved() {
        return discrepancyRepo.findByResolutionStatus(StockDiscrepancy.ResolutionStatus.UNRESOLVED);
    }

    @Transactional
    public StockDiscrepancy resolveDiscrepancy(UUID discrepancyId, String status, String resolutionNotes, String resolvedBy) {
        StockDiscrepancy disc = discrepancyRepo.findById(discrepancyId)
                .orElseThrow(() -> new ResourceNotFoundException("StockDiscrepancy", "id", discrepancyId));
        disc.setResolutionStatus(StockDiscrepancy.ResolutionStatus.valueOf(status));
        disc.setResolutionNotes(resolutionNotes);
        disc.setResolvedBy(resolvedBy);
        disc.setResolvedAt(LocalDateTime.now());
        return discrepancyRepo.save(disc);
    }

    @Transactional
    public StockCountSession completeSession(UUID sessionId) {
        StockCountSession session = sessionRepo.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("StockCountSession", "id", sessionId));
        session.setStatus(StockCountSession.SessionStatus.COMPLETED);
        return sessionRepo.save(session);
    }
}
