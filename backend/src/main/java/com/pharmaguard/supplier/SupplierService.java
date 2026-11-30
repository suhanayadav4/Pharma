package com.pharmaguard.supplier;

import com.pharmaguard.common.exception.BusinessRuleViolationException;
import com.pharmaguard.common.exception.ResourceNotFoundException;
import com.pharmaguard.pharmacy.PharmacyContextHolder;
import com.pharmaguard.supplier.dto.SupplierRequest;
import com.pharmaguard.supplier.dto.SupplierResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierService(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    @Transactional
    public SupplierResponse createSupplier(SupplierRequest request) {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();

        if (supplierRepository.existsByPharmacyIdAndNameIgnoreCase(pharmacyId, request.getName())) {
            throw new BusinessRuleViolationException(
                    "SUPPLIER_ALREADY_EXISTS",
                    "A supplier with this name already exists in your pharmacy: " + request.getName()
            );
        }

        Supplier supplier = new Supplier(
                pharmacyId,
                request.getName(),
                request.getGstin(),
                request.getDrugLicenseNo(),
                request.getContactPerson(),
                request.getEmail(),
                request.getPhone(),
                request.getAddress(),
                request.getCreditPeriodDays()
        );

        supplier = supplierRepository.save(supplier);
        return mapToResponse(supplier);
    }

    @Transactional(readOnly = true)
    public List<SupplierResponse> getAllSuppliers() {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        return supplierRepository.findByPharmacyId(pharmacyId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SupplierResponse getSupplierById(UUID id) {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        Supplier supplier = supplierRepository.findByIdAndPharmacyId(id, pharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", "id", id));
        return mapToResponse(supplier);
    }

    private SupplierResponse mapToResponse(Supplier s) {
        return new SupplierResponse(
                s.getId(),
                s.getPharmacyId(),
                s.getName(),
                s.getGstin(),
                s.getDrugLicenseNo(),
                s.getContactPerson(),
                s.getEmail(),
                s.getPhone(),
                s.getAddress(),
                s.getCreditPeriodDays(),
                s.getStatus(),
                s.getCreatedAt()
        );
    }
}
