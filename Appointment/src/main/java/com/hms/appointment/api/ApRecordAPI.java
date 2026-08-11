package com.hms.appointment.api;


import com.hms.appointment.dto.ApRecordDTO;
import com.hms.appointment.dto.MedicineDTO;
import com.hms.appointment.dto.PrescriptionDetails;
import com.hms.appointment.dto.RecordDetails;
import com.hms.appointment.exception.HMSUException;
import com.hms.appointment.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/appointment/report")
@Validated
@RequiredArgsConstructor
public class ApRecordAPI {

    private final ApRecordService apRecordService;

    private final PrescriptionService prescriptionService;

    private final MedicineService medicineService;

    private final ReportPDFService reportPDFService;

    private final PrescriptionPDFService prescriptionPDFService;

    @PostMapping("/create")
    public ResponseEntity<Long> createAppointmentReport(
            @RequestBody ApRecordDTO request) throws HMSUException {

        return new ResponseEntity<>(
                apRecordService.createApRecord(request),
                HttpStatus.CREATED
        );
    }

    @PutMapping("/update")
    public ResponseEntity<String> updateAppointmentReport(
            @RequestBody ApRecordDTO request) throws HMSUException {

        apRecordService.updateApRecord(request);

        return new ResponseEntity<>(
                "Appointment Report Updated.",
                HttpStatus.OK
        );
    }

    @GetMapping("/getbyappointmentId/{appointmentId}")
    public ResponseEntity<ApRecordDTO> getAppointmentReportByAppointmentId(
            @PathVariable Long appointmentId) throws HMSUException {

        return new ResponseEntity<>(
                apRecordService.getApRecordByAppointmentId(appointmentId),
                HttpStatus.OK
        );
    }

    @GetMapping("/getDetailsByAppointmentId/{appointmentId}")
    public ResponseEntity<ApRecordDTO> getAppointmentReportDetailsByAppointmentId(
            @PathVariable Long appointmentId)
            throws HMSUException {

        return new ResponseEntity<>(
                apRecordService.getApRecordDetailsByAppointmentId(appointmentId),
                HttpStatus.OK);
    }

    @GetMapping("/getById/{recordId}")
    public ResponseEntity<ApRecordDTO> getAppointmentReportById(
            @PathVariable Long recordId) throws HMSUException {

        return new ResponseEntity<>(
                apRecordService.getApRecordById(recordId),
                HttpStatus.OK
        );
    }

    @GetMapping("/getRecordsByPatientId/{patientId}")
    public ResponseEntity<List<RecordDetails>> getRecordsByPatientId(
            @PathVariable Long patientId) throws HMSUException {

        return new ResponseEntity<>(
                apRecordService.getRecordsByPatientId(patientId),
                HttpStatus.OK
        );
    }

    @GetMapping("/isRecordExists/{appointmentId}")
    public ResponseEntity<Boolean> isRecordExists(
            @PathVariable Long appointmentId)
            throws HMSUException {

        return new ResponseEntity<>(
                apRecordService.isRecordExists(appointmentId),
                HttpStatus.OK
        );
    }

    @GetMapping("/getPrescriptionsByPatientId/{patientId}")
    public ResponseEntity<List<PrescriptionDetails>>
    getPrescriptionsByPatientId(@PathVariable Long patientId)
            throws HMSUException {

        return new ResponseEntity<>(
                prescriptionService.getPrescriptionByPatientId(patientId),
                HttpStatus.OK
        );
    }

    @GetMapping("/getAllPrescriptions")
    public ResponseEntity<List<PrescriptionDetails>> getAllPrescriptions() throws HMSUException {
        return new ResponseEntity<>(prescriptionService.getPrescriptions(), HttpStatus.OK);
    }

    @GetMapping("/getMedicinesByPrescriptionId/{prescriptionId}")
    public ResponseEntity<List<MedicineDTO>> getMedicinesByPrescriptionId(
            @PathVariable Long prescriptionId) {

        return new ResponseEntity<>(
                medicineService.getAllMedicinesByPrescriptionId(prescriptionId),
                HttpStatus.OK
        );
    }

    @GetMapping("/download/{recordId}")
    public ResponseEntity<byte[]> downloadReport(
            @PathVariable Long recordId)
            throws HMSUException {

        byte[] pdf =
                reportPDFService.generateReport(recordId);

        return ResponseEntity.ok()
                .header(
                        "Content-Disposition",
                        "attachment; filename=medical-report-" + recordId + ".pdf"
                )
                .header(
                        "Content-Type",
                        "application/pdf"
                )
                .body(pdf);
    }


    @GetMapping("/downloadPrescription/{prescriptionId}")
    public ResponseEntity<byte[]> downloadPrescription(
            @PathVariable Long prescriptionId)
            throws HMSUException {

        byte[] pdf =
                prescriptionPDFService.generatePrescription(
                        prescriptionId
                );

        return ResponseEntity.ok()
                .header(
                        "Content-Disposition",
                        "attachment; filename=prescription-"
                                + prescriptionId
                                + ".pdf"
                )
                .header(
                        "Content-Type",
                        "application/pdf"
                )
                .body(pdf);
    }

}