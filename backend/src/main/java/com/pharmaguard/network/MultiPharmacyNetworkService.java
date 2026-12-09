package com.pharmaguard.network;

import com.pharmaguard.common.exception.ResourceNotFoundException;
import com.pharmaguard.pharmacy.PharmacyContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class MultiPharmacyNetworkService {

    private final NetworkStockListingRepository listingRepo;
    private final TransferRequestRepository transferRepo;

    public MultiPharmacyNetworkService(NetworkStockListingRepository listingRepo,
                                        TransferRequestRepository transferRepo) {
        this.listingRepo = listingRepo;
        this.transferRepo = transferRepo;
    }

    // ── Stock Listings ────────────────────────────────────────────────────────

    @Transactional
    public NetworkStockListing createListing(UUID medicineId, int quantity, BigDecimal price, String notes) {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        NetworkStockListing listing = new NetworkStockListing();
        listing.setPharmacyId(pharmacyId);
        listing.setMedicineId(medicineId);
        listing.setAvailableQuantity(quantity);
        listing.setAskingPrice(price);
        listing.setNotes(notes);
        listing.setActive(true);
        return listingRepo.save(listing);
    }

    public List<NetworkStockListing> searchListings(UUID medicineId) {
        // Returns ALL active listings for the medicine across the network
        return medicineId != null
                ? listingRepo.findByMedicineIdAndActiveTrue(medicineId)
                : listingRepo.findByActiveTrue();
    }

    public List<NetworkStockListing> myListings() {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        return listingRepo.findByPharmacyIdAndActiveTrue(pharmacyId);
    }

    @Transactional
    public NetworkStockListing deactivateListing(UUID listingId) {
        NetworkStockListing listing = listingRepo.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("NetworkStockListing", "id", listingId));
        listing.setActive(false);
        return listingRepo.save(listing);
    }

    // ── Transfer Requests ─────────────────────────────────────────────────────

    @Transactional
    public TransferRequest requestTransfer(UUID sourcePharmacyId, UUID medicineId,
                                            int quantity, String notes, String requestedBy) {
        UUID destinationPharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        TransferRequest tr = new TransferRequest();
        tr.setSourcePharmacyId(sourcePharmacyId);
        tr.setDestinationPharmacyId(destinationPharmacyId);
        tr.setMedicineId(medicineId);
        tr.setRequestedQuantity(quantity);
        tr.setStatus(TransferRequest.TransferStatus.REQUESTED);
        tr.setRequestNotes(notes);
        tr.setRequestedBy(requestedBy);
        return transferRepo.save(tr);
    }

    public List<TransferRequest> incomingRequests() {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        return transferRepo.findBySourcePharmacyIdOrderByCreatedAtDesc(pharmacyId);
    }

    public List<TransferRequest> outgoingRequests() {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        return transferRepo.findByDestinationPharmacyIdOrderByCreatedAtDesc(pharmacyId);
    }

    @Transactional
    public TransferRequest updateTransferStatus(UUID transferId, TransferRequest.TransferStatus newStatus,
                                                 Integer approvedQty, String notes, String actionBy) {
        TransferRequest tr = transferRepo.findById(transferId)
                .orElseThrow(() -> new ResourceNotFoundException("TransferRequest", "id", transferId));
        tr.setStatus(newStatus);
        switch (newStatus) {
            case APPROVED -> { tr.setApprovedQuantity(approvedQty); tr.setApprovalNotes(notes); tr.setApprovedBy(actionBy); }
            case REJECTED -> { tr.setApprovalNotes(notes); tr.setApprovedBy(actionBy); }
            case DISPATCHED -> { tr.setDispatchNotes(notes); tr.setDispatchedBy(actionBy); }
            case RECEIVED -> { tr.setReceivedNotes(notes); tr.setReceivedBy(actionBy); }
            default -> {}
        }
        return transferRepo.save(tr);
    }
}
