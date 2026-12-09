package com.pharmaguard.expiry;

import com.pharmaguard.inventory.InventoryBatch;
import com.pharmaguard.inventory.InventoryBatchRepository;
import com.pharmaguard.pharmacy.PharmacyContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExpiryRiskService {

    private final InventoryBatchRepository batchRepo;

    public ExpiryRiskService(InventoryBatchRepository batchRepo) {
        this.batchRepo = batchRepo;
    }

    public static class ExpiryAlert {
        private UUID batchId;
        private UUID medicineId;
        private String batchNumber;
        private LocalDate expiryDate;
        private long daysToExpiry;
        private int quantity;
        private double purchasePrice;
        private double financialExposure;
        private String riskTier;

        public ExpiryAlert(UUID batchId, UUID medicineId, String batchNumber, LocalDate expiryDate,
                           long daysToExpiry, int quantity, double purchasePrice,
                           double financialExposure, String riskTier) {
            this.batchId = batchId;
            this.medicineId = medicineId;
            this.batchNumber = batchNumber;
            this.expiryDate = expiryDate;
            this.daysToExpiry = daysToExpiry;
            this.quantity = quantity;
            this.purchasePrice = purchasePrice;
            this.financialExposure = financialExposure;
            this.riskTier = riskTier;
        }

        public UUID getBatchId() { return batchId; }
        public UUID getMedicineId() { return medicineId; }
        public String getBatchNumber() { return batchNumber; }
        public LocalDate getExpiryDate() { return expiryDate; }
        public long getDaysToExpiry() { return daysToExpiry; }
        public int getQuantity() { return quantity; }
        public double getPurchasePrice() { return purchasePrice; }
        public double getFinancialExposure() { return financialExposure; }
        public String getRiskTier() { return riskTier; }
    }

    public List<ExpiryAlert> getExpiryAlerts(int withinDays) {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        LocalDate today = LocalDate.now();
        LocalDate cutoff = today.plusDays(withinDays);

        List<InventoryBatch> batches = batchRepo.findByPharmacyIdAndExpiryDateBetween(pharmacyId, today, cutoff);

        return batches.stream()
                .filter(b -> "ACTIVE".equalsIgnoreCase(b.getStatus()) && b.getQuantityAvailable() > 0)
                .map(b -> {
                    long days = ChronoUnit.DAYS.between(today, b.getExpiryDate());
                    String tier = days <= 30 ? "CRITICAL" : days <= 60 ? "HIGH" : "MEDIUM";
                    double exposure = b.getPurchasePrice() * b.getQuantityAvailable();
                    return new ExpiryAlert(b.getId(), b.getMedicineId(), b.getBatchNumber(),
                            b.getExpiryDate(), days, b.getQuantityAvailable(),
                            b.getPurchasePrice(), exposure, tier);
                })
                .sorted(Comparator.comparingLong(ExpiryAlert::getDaysToExpiry))
                .collect(Collectors.toList());
    }

    public Map<String, Object> getFinancialExposureSummary(int withinDays) {
        List<ExpiryAlert> alerts = getExpiryAlerts(withinDays);
        double total = alerts.stream().mapToDouble(ExpiryAlert::getFinancialExposure).sum();
        Map<String, Double> byTier = new LinkedHashMap<>();
        for (ExpiryAlert a : alerts) {
            byTier.merge(a.getRiskTier(), a.getFinancialExposure(), Double::sum);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalExposureRupees", total);
        result.put("byRiskTier", byTier);
        result.put("affectedBatches", alerts.size());
        result.put("withinDays", withinDays);
        result.put("asOfDate", LocalDate.now().toString());
        return result;
    }
}
