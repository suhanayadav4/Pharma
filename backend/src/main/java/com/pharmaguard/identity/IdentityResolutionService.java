package com.pharmaguard.identity;

import com.pharmaguard.common.exception.ResourceNotFoundException;
import com.pharmaguard.identity.dto.ResolutionRequest;
import com.pharmaguard.identity.dto.ResolutionResponse;
import com.pharmaguard.identity.dto.ReviewDecisionRequest;
import com.pharmaguard.medicine.Medicine;
import com.pharmaguard.medicine.MedicineAlias;
import com.pharmaguard.medicine.MedicineAliasRepository;
import com.pharmaguard.medicine.MedicineRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class IdentityResolutionService {

    private final MedicineRepository medicineRepository;
    private final MedicineAliasRepository medicineAliasRepository;
    private final MedicineReviewItemRepository reviewItemRepository;
    private final FuzzyStringMatcher fuzzyMatcher;

    public IdentityResolutionService(MedicineRepository medicineRepository,
                                     MedicineAliasRepository medicineAliasRepository,
                                     MedicineReviewItemRepository reviewItemRepository,
                                     FuzzyStringMatcher fuzzyMatcher) {
        this.medicineRepository = medicineRepository;
        this.medicineAliasRepository = medicineAliasRepository;
        this.reviewItemRepository = reviewItemRepository;
        this.fuzzyMatcher = fuzzyMatcher;
    }

    @Transactional
    public ResolutionResponse resolveMedicine(ResolutionRequest request) {
        String candidateName = request.getCandidateName();
        String candidateGeneric = request.getCandidateGeneric();
        String candidateStrength = request.getCandidateStrength();

        List<Medicine> allMedicines = medicineRepository.findAll();

        Medicine bestMatch = null;
        double bestScore = 0.0;
        String matchReason = "No matching catalogue entry found";

        for (Medicine master : allMedicines) {
            double score = fuzzyMatcher.calculateCompositeScore(
                    candidateName, candidateGeneric, candidateStrength, master
            );

            if (score > bestScore) {
                bestScore = score;
                bestMatch = master;
            }
        }

        // Decision Tiers
        String resolutionStatus;
        UUID reviewQueueId = null;

        if (bestScore >= 0.98) {
            resolutionStatus = "EXACT_MATCH";
            matchReason = String.format("Exact/High-fidelity match with %s (%s)", bestMatch.getBrandName(), bestMatch.getStrength());
        } else if (bestScore >= 0.85) {
            resolutionStatus = "PROBABLE_MATCH";
            matchReason = String.format("High similarity (%.1f%%) with catalogue medicine %s", bestScore * 100, bestMatch.getBrandName());
        } else if (bestScore >= 0.60) {
            resolutionStatus = "NEEDS_REVIEW";
            matchReason = String.format("Moderate similarity (%.1f%%) with %s. Flagged for pharmacist verification", bestScore * 100, bestMatch.getBrandName());

            MedicineReviewItem reviewItem = new MedicineReviewItem(
                    candidateName,
                    candidateGeneric,
                    candidateStrength,
                    bestMatch.getId(),
                    bestScore,
                    matchReason
            );
            reviewItem = reviewItemRepository.save(reviewItem);
            reviewQueueId = reviewItem.getId();
        } else {
            resolutionStatus = "NEW_MEDICINE";
            matchReason = "Similarity below 60% threshold. Candidate eligible for new catalogue entry.";
            bestMatch = null;
        }

        return new ResolutionResponse(
                candidateName,
                resolutionStatus,
                bestScore,
                bestMatch != null ? bestMatch.getId() : null,
                bestMatch != null ? bestMatch.getBrandName() : null,
                bestMatch != null ? bestMatch.getGenericName() : null,
                matchReason,
                reviewQueueId
        );
    }

    @Transactional(readOnly = true)
    public List<MedicineReviewItem> getPendingReviewQueue() {
        return reviewItemRepository.findByStatus("PENDING");
    }

    @Transactional
    public MedicineReviewItem decideReviewItem(UUID reviewId, ReviewDecisionRequest decision, String reviewerEmail) {
        MedicineReviewItem item = reviewItemRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("MedicineReviewItem", "id", reviewId));

        if ("APPROVE_MERGE".equalsIgnoreCase(decision.getDecision())) {
            item.setStatus("APPROVED_MERGE");
            UUID targetId = decision.getTargetMedicineId() != null ? decision.getTargetMedicineId() : item.getMatchedMedicineId();
            if (targetId != null) {
                // Register candidate name as alias of the target medicine
                MedicineAlias alias = new MedicineAlias(targetId, item.getIncomingName(), "REVIEW_MERGE");
                medicineAliasRepository.save(alias);
            }
        } else {
            item.setStatus("REJECTED_AS_NEW");
        }

        item.setReviewedBy(reviewerEmail);
        item.setReviewedAt(LocalDateTime.now());
        if (decision.getNotes() != null) {
            item.setMatchReason(item.getMatchReason() + " | Pharmacist Note: " + decision.getNotes());
        }

        return reviewItemRepository.save(item);
    }
}
