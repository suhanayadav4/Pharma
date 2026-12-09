package com.pharmaguard.storage;

import com.pharmaguard.common.exception.ResourceNotFoundException;
import com.pharmaguard.pharmacy.PharmacyContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class StorageMonitoringService {

    private final TemperatureLogRepository tempLogRepo;
    private final StorageIncidentRepository incidentRepo;

    public StorageMonitoringService(TemperatureLogRepository tempLogRepo,
                                     StorageIncidentRepository incidentRepo) {
        this.tempLogRepo = tempLogRepo;
        this.incidentRepo = incidentRepo;
    }

    @Transactional
    public TemperatureLog logTemperature(String location, BigDecimal temp,
                                          BigDecimal minThreshold, BigDecimal maxThreshold,
                                          String loggedBy, String notes) {
        UUID pharmacyId = PharmacyContextHolder.getPharmacyId();
        boolean isExcursion = (minThreshold != null && temp.compareTo(minThreshold) < 0)
                || (maxThreshold != null && temp.compareTo(maxThreshold) > 0);

        TemperatureLog log = new TemperatureLog();
        log.setPharmacyId(pharmacyId);
        log.setLocationName(location);
        log.setTemperatureCelsius(temp);
        log.setMinThreshold(minThreshold);
        log.setMaxThreshold(maxThreshold);
        log.setExcursion(isExcursion);
        log.setLoggedAt(LocalDateTime.now());
        log.setLoggedBy(loggedBy);
        log.setNotes(notes);
        TemperatureLog saved = tempLogRepo.save(log);

        // Auto-create incident for excursion
        if (isExcursion) {
            StorageIncident incident = new StorageIncident();
            incident.setPharmacyId(pharmacyId);
            incident.setTemperatureLogId(saved.getId());
            incident.setDescription(String.format(
                    "Temperature excursion detected at %s: %.1f°C (threshold: %.1f–%.1f°C)",
                    location, temp.doubleValue(),
                    minThreshold != null ? minThreshold.doubleValue() : 0.0,
                    maxThreshold != null ? maxThreshold.doubleValue() : 999.0));
            incident.setSeverity(StorageIncident.Severity.HIGH);
            incident.setStatus(StorageIncident.IncidentStatus.OPEN);
            incidentRepo.save(incident);
        }
        return saved;
    }

    public List<TemperatureLog> getTemperatureLogs() {
        UUID pharmacyId = PharmacyContextHolder.getPharmacyId();
        if (pharmacyId == null) return tempLogRepo.findAll();
        return tempLogRepo.findByPharmacyIdOrderByLoggedAtDesc(pharmacyId);
    }

    public List<TemperatureLog> getExcursions() {
        UUID pharmacyId = PharmacyContextHolder.getPharmacyId();
        if (pharmacyId == null) return tempLogRepo.findAll().stream()
                .filter(TemperatureLog::isExcursion).toList();
        return tempLogRepo.findByPharmacyIdAndExcursionTrueOrderByLoggedAtDesc(pharmacyId);
    }

    public List<StorageIncident> getOpenIncidents() {
        UUID pharmacyId = PharmacyContextHolder.getPharmacyId();
        if (pharmacyId == null) return incidentRepo.findAll();
        return incidentRepo.findByPharmacyIdAndStatusOrderByCreatedAtDesc(pharmacyId, StorageIncident.IncidentStatus.OPEN);
    }

    @Transactional
    public StorageIncident resolveIncident(UUID incidentId, String correctiveAction, String resolvedBy) {
        StorageIncident incident = incidentRepo.findById(incidentId)
                .orElseThrow(() -> new ResourceNotFoundException("StorageIncident", "id", incidentId));
        incident.setCorrectiveAction(correctiveAction);
        incident.setStatus(StorageIncident.IncidentStatus.RESOLVED);
        incident.setResolvedBy(resolvedBy);
        incident.setResolvedAt(LocalDateTime.now());
        return incidentRepo.save(incident);
    }
}
