package com.hms.appointment.service;


import com.hms.appointment.clients.ProfileClient;
import com.hms.appointment.dto.DoctorName;
import com.hms.appointment.dto.MedicineDTO;
import com.hms.appointment.dto.PrescriptionDTO;
import com.hms.appointment.dto.PrescriptionDetails;
import com.hms.appointment.entity.Prescription;
import com.hms.appointment.exception.HMSUException;
import com.hms.appointment.repository.PrescriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PrescriptionServiceImpl implements PrescriptionService {
    private final PrescriptionRepository prescriptionRepository;

    private final MedicineService medicineService;

    private final ProfileClient profileClient;

    @Override
    public Long savePrescription(PrescriptionDTO request) {
        request.setPrescriptionDate(LocalDate.now());
        Long prescriptionId = prescriptionRepository
                .save(request.toEntity())
                .getId();

        request.getMedicines().forEach(medicine -> {
            medicine.setPrescriptionId(prescriptionId);
        });

        medicineService.saveAllMedicines(request.getMedicines());

        return prescriptionId;
    }

    @Override
    public PrescriptionDTO getPrescriptionByAppointmentId(Long appointmentId)
            throws HMSUException {

        PrescriptionDTO prescriptionDTO = prescriptionRepository
                .findByAppointment_Id(appointmentId)
                .orElseThrow(() ->
                        new HMSUException("PRESCRIPTION_NOT_FOUND"))
                .toDTO();

        prescriptionDTO.setMedicines(
                medicineService.getAllMedicinesByPrescriptionId(
                        prescriptionDTO.getId()
                )
        );

        return prescriptionDTO;
    }


    @Override
    public PrescriptionDTO getPrescriptionById(Long prescriptionId)
            throws HMSUException {

        PrescriptionDTO dto = prescriptionRepository
                .findById(prescriptionId)
                .orElseThrow(() ->
                        new HMSUException("PRESCRIPTION_NOT_FOUND"))
                .toDTO();

        dto.setMedicines(
                medicineService.getAllMedicinesByPrescriptionId(dto.getId())
        );

        return dto;
    }

    //ADDED METHOD

    @Override
    public List<PrescriptionDetails> getPrescriptionByPatientId(Long patientId) throws HMSUException {

        List<Prescription> prescriptions = prescriptionRepository.findAllByPatientId(patientId);

        List<PrescriptionDetails> prescriptionDetails = prescriptions.stream()
                .map(Prescription::toDetails)
                .toList();

        prescriptionDetails.forEach(details -> {
            details.setMedicines(medicineService.getAllMedicinesByPrescriptionId(details.getId()));
        });

        List<Long> doctorIds = prescriptionDetails.stream()
                .map(PrescriptionDetails::getDoctorId)
                .distinct()
                .toList();

        List<DoctorName> doctorNames = profileClient.getDoctorsById(doctorIds);
        Map<Long, String> doctorMap = doctorNames.stream()
                .collect(Collectors.toMap(DoctorName::getId, DoctorName::getName));

        prescriptionDetails.forEach(details -> {
            String doctorName = doctorMap.get(details.getDoctorId());
            if (doctorName != null) {
                details.setDoctorName(doctorName);
            } else {
                details.setDoctorName("Unknown Doctor");
            }
        });

        return prescriptionDetails;
    }


    @Override
    public List<PrescriptionDetails> getPrescriptions() throws HMSUException {

        List<Prescription> prescriptions =
                (List<Prescription>) prescriptionRepository.findAll();

        List<PrescriptionDetails> prescriptionDetails =
                prescriptions.stream()
                        .map(Prescription::toDetails)
                        .toList();

        List<Long> doctorIds =
                prescriptionDetails.stream()
                        .map(PrescriptionDetails::getDoctorId)
                        .distinct()
                        .toList();

        List<Long> patientIds =
                prescriptionDetails.stream()
                        .map(PrescriptionDetails::getPatientId)
                        .distinct()
                        .toList();

        List<DoctorName> doctorNames =
                profileClient.getDoctorsById(doctorIds);

        List<DoctorName> patientNames =
                profileClient.getPatientsById(patientIds);

        Map<Long, String> doctorMap =
                doctorNames.stream()
                        .collect(Collectors.toMap(
                                DoctorName::getId,
                                DoctorName::getName
                        ));

        // was never built — patientNames was fetched but never converted to a map
        Map<Long, String> patientMap =
                patientNames.stream()
                        .collect(Collectors.toMap(
                                DoctorName::getId,
                                DoctorName::getName
                        ));

        prescriptionDetails.forEach(details -> {

            String doctorName =
                    doctorMap.get(details.getDoctorId());

            // removed the wrong re-declaration of patientIds inside forEach
            String patientName =
                    patientMap.get(details.getPatientId());

            if (doctorName != null) {
                details.setDoctorName(doctorName);
            } else {
                details.setDoctorName("Unknown Doctor");
            }

            if (patientName != null) {
                details.setPatientName(patientName);
            } else {
                details.setPatientName("Unknown Patient");
            }

        });

        return prescriptionDetails;
    }


    @Override
    public List<MedicineDTO> getMedicineByPatientId(Long patientId)
            throws HMSUException {

        List<Long> pIds =
                prescriptionRepository.findAllPreIdsByPatient(patientId);

        return medicineService.getMedicinesByPrescriptionIds(pIds);
    }
}






