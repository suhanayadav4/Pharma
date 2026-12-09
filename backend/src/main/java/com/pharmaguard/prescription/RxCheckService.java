package com.pharmaguard.prescription;

import com.pharmaguard.auth.UserPrincipal;
import com.pharmaguard.common.exception.ResourceNotFoundException;
import com.pharmaguard.medicine.Medicine;
import com.pharmaguard.medicine.MedicineRepository;
import com.pharmaguard.pharmacy.PharmacyContextHolder;
import com.pharmaguard.prescription.dto.PrescriptionItemDto;
import com.pharmaguard.prescription.dto.PrescriptionRequest;
import com.pharmaguard.prescription.dto.PrescriptionResponse;
import com.pharmaguard.prescription.dto.VerificationRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RxCheckService {

    private final PrescriptionRepository prescriptionRepository;
    private final MedicineRepository medicineRepository;
    private final H1RegisterRepository h1RegisterRepository;
    private final PrescriptionVerificationRepository verificationRepository;

    public RxCheckService(PrescriptionRepository prescriptionRepository,
                          MedicineRepository medicineRepository,
                          H1RegisterRepository h1RegisterRepository,
                          PrescriptionVerificationRepository verificationRepository) {
        this.prescriptionRepository = prescriptionRepository;
        this.medicineRepository = medicineRepository;
        this.h1RegisterRepository = h1RegisterRepository;
        this.verificationRepository = verificationRepository;
    }

    @Transactional
    public PrescriptionResponse createPrescription(PrescriptionRequest request) {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();

        Prescription prescription = new Prescription(
                pharmacyId,
                request.getPatientName(),
                request.getPatientPhone(),
                request.getPatientAddress(),
                request.getDoctorName(),
                request.getDoctorRegNo(),
                request.getDoctorClinic(),
                request.getPrescriptionDate(),
                request.getFileUrl()
        );

        for (PrescriptionItemDto itemDto : request.getItems()) {
            Medicine medicine = medicineRepository.findById(itemDto.getMedicineId())
                    .orElseThrow(() -> new ResourceNotFoundException("Medicine", "id", itemDto.getMedicineId()));

            PrescriptionItem item = new PrescriptionItem(
                    medicine.getId(),
                    itemDto.getDosageInstructions(),
                    itemDto.getQuantityPrescribed()
            );
            prescription.addItem(item);
        }

        prescription = prescriptionRepository.save(prescription);
        return mapToResponse(prescription);
    }

    @Transactional
    public PrescriptionResponse verifyPrescription(UUID prescriptionId, VerificationRequest verification, UserPrincipal pharmacist) {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        Prescription prescription = prescriptionRepository.findByIdAndPharmacyId(prescriptionId, pharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription", "id", prescriptionId));

        prescription.setStatus(verification.getStatus().toUpperCase());
        prescription = prescriptionRepository.save(prescription);

        PrescriptionVerification pVerification = new PrescriptionVerification(
                prescription.getId(),
                pharmacist.getId(),
                pharmacist.getFullName(),
                verification.getStatus().toUpperCase(),
                verification.getNotes()
        );
        verificationRepository.save(pVerification);

        return mapToResponse(prescription);
    }

    @Transactional
    public H1DispensingRecord logH1Dispensing(UUID prescriptionId, UUID medicineId, UUID batchId,
                                            String batchNumber, int quantity, String dispensedBy) {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        Prescription prescription = prescriptionRepository.findByIdAndPharmacyId(prescriptionId, pharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription", "id", prescriptionId));

        Medicine medicine = medicineRepository.findById(medicineId)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", "id", medicineId));

        H1DispensingRecord record = new H1DispensingRecord(
                pharmacyId,
                prescription.getId(),
                medicine.getId(),
                batchId,
                prescription.getPatientName(),
                prescription.getPatientAddress() != null ? prescription.getPatientAddress() : "N/A",
                prescription.getDoctorName(),
                prescription.getDoctorClinic() != null ? prescription.getDoctorClinic() : "N/A",
                medicine.getBrandName(),
                batchNumber,
                quantity,
                LocalDate.now(),
                dispensedBy
        );

        return h1RegisterRepository.save(record);
    }

    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getPrescriptions() {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        return prescriptionRepository.findByPharmacyIdOrderByPrescriptionDateDesc(pharmacyId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<H1DispensingRecord> getH1RegisterEntries() {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        return h1RegisterRepository.findByPharmacyIdOrderByDispensingDateDesc(pharmacyId);
    }

    private PrescriptionResponse mapToResponse(Prescription p) {
        List<PrescriptionItemDto> items = p.getItems().stream()
                .map(i -> new PrescriptionItemDto(i.getMedicineId(), i.getDosageInstructions(), i.getQuantityPrescribed()))
                .collect(Collectors.toList());

        return new PrescriptionResponse(
                p.getId(),
                p.getPharmacyId(),
                p.getPatientName(),
                p.getPatientPhone(),
                p.getPatientAddress(),
                p.getDoctorName(),
                p.getDoctorRegNo(),
                p.getDoctorClinic(),
                p.getPrescriptionDate(),
                p.getFileUrl(),
                p.getStatus(),
                items,
                p.getCreatedAt()
        );
    }
}
