package com.pharmaguard.demand;

import com.pharmaguard.inventory.MovementType;
import com.pharmaguard.inventory.StockMovement;
import com.pharmaguard.inventory.StockMovementRepository;
import com.pharmaguard.pharmacy.PharmacyContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DemandAnalyticsService {

    private final StockMovementRepository movementRepo;

    public DemandAnalyticsService(StockMovementRepository movementRepo) {
        this.movementRepo = movementRepo;
    }

    public static class ReorderRecommendation {
        private UUID medicineId;
        private double avgDailyDemand;
        private int supplierLeadTimeDays;
        private int safetyStock;
        private int reorderPoint;
        private int currentStock;
        private boolean requiresReorder;
        private int analysisWindowDays;

        public ReorderRecommendation(UUID medicineId, double avgDailyDemand, int leadTimeDays,
                                     int safetyStock, int reorderPoint, int currentStock,
                                     boolean requiresReorder, int analysisWindowDays) {
            this.medicineId = medicineId;
            this.avgDailyDemand = avgDailyDemand;
            this.supplierLeadTimeDays = leadTimeDays;
            this.safetyStock = safetyStock;
            this.reorderPoint = reorderPoint;
            this.currentStock = currentStock;
            this.requiresReorder = requiresReorder;
            this.analysisWindowDays = analysisWindowDays;
        }

        public UUID getMedicineId() { return medicineId; }
        public double getAvgDailyDemand() { return avgDailyDemand; }
        public int getSupplierLeadTimeDays() { return supplierLeadTimeDays; }
        public int getSafetyStock() { return safetyStock; }
        public int getReorderPoint() { return reorderPoint; }
        public int getCurrentStock() { return currentStock; }
        public boolean isRequiresReorder() { return requiresReorder; }
        public int getAnalysisWindowDays() { return analysisWindowDays; }
    }

    /**
     * ROP = Average Daily Demand × Supplier Lead Time + Safety Stock
     */
    public ReorderRecommendation calculateReorderPoint(UUID medicineId, int leadTimeDays,
                                                        int safetyStock, int analysisWindowDays) {
        UUID pharmacyId = PharmacyContextHolder.getPharmacyId();
        LocalDateTime from = LocalDateTime.now().minusDays(analysisWindowDays);

        List<StockMovement> movements = (pharmacyId != null)
                ? movementRepo.findByPharmacyIdAndMedicineIdOrderByCreatedAtDesc(pharmacyId, medicineId)
                : movementRepo.findAll().stream()
                    .filter(m -> medicineId.equals(m.getMedicineId()))
                    .collect(Collectors.toList());

        // Filter to SALE_DEDUCT only within window
        int totalSold = movements.stream()
                .filter(m -> m.getMovementType() == MovementType.SALE_DEDUCT
                        && m.getCreatedAt().isAfter(from))
                .mapToInt(StockMovement::getQuantity)
                .sum();

        double addPerDay = analysisWindowDays > 0 ? (double) totalSold / analysisWindowDays : 0;
        int rop = (int) Math.ceil(addPerDay * leadTimeDays) + safetyStock;

        // Current stock = sum of all movements (positive for intake, negative for sale)
        int currentStock = movements.stream()
                .mapToInt(m -> {
                    if (m.getMovementType() == MovementType.PURCHASE_INTAKE
                            || m.getMovementType() == MovementType.SALE_RETURN
                            || m.getMovementType() == MovementType.TRANSFER_IN) {
                        return m.getQuantity();
                    } else if (m.getMovementType() == MovementType.SALE_DEDUCT
                            || m.getMovementType() == MovementType.TRANSFER_OUT
                            || m.getMovementType() == MovementType.WRITE_OFF
                            || m.getMovementType() == MovementType.RECALL_QUARANTINE) {
                        return -m.getQuantity();
                    }
                    return 0;
                })
                .sum();
        currentStock = Math.max(0, currentStock);

        return new ReorderRecommendation(medicineId, Math.round(addPerDay * 100.0) / 100.0,
                leadTimeDays, safetyStock, rop, currentStock, currentStock <= rop, analysisWindowDays);
    }

    /**
     * Returns daily sales trend for a medicine over the last N days.
     */
    public List<Map<String, Object>> getSalesTrend(UUID medicineId, int days) {
        UUID pharmacyId = PharmacyContextHolder.getPharmacyId();
        LocalDateTime from = LocalDateTime.now().minusDays(days);

        List<StockMovement> movements = (pharmacyId != null)
                ? movementRepo.findByPharmacyIdAndMedicineIdOrderByCreatedAtDesc(pharmacyId, medicineId)
                : movementRepo.findAll().stream()
                    .filter(m -> medicineId.equals(m.getMedicineId()))
                    .collect(Collectors.toList());

        // Group by date string
        Map<String, Integer> byDay = new TreeMap<>();
        movements.stream()
                .filter(m -> m.getMovementType() == MovementType.SALE_DEDUCT
                        && m.getCreatedAt().isAfter(from))
                .forEach(m -> {
                    String date = m.getCreatedAt().toLocalDate().toString();
                    byDay.merge(date, m.getQuantity(), Integer::sum);
                });

        return byDay.entrySet().stream()
                .map(e -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("date", e.getKey());
                    row.put("unitsSold", e.getValue());
                    return row;
                })
                .collect(Collectors.toList());
    }
}
