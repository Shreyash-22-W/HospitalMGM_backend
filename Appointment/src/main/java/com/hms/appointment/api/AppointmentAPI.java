package com.hms.appointment.api;

import com.hms.appointment.dto.*;
import com.hms.appointment.exception.HMSUException;
import com.hms.appointment.service.AppointmentService;
import com.hms.appointment.service.PrescriptionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/appointment" )
@CrossOrigin
public class AppointmentAPI {

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private PrescriptionService prescriptionService;

    // Schedule AppointmentId
    @PostMapping("/schedule")
    public ResponseEntity<Long> scheduleAppointment(
            @RequestBody AppointmentDTO appointmentDTO)
            throws HMSUException {

        return new ResponseEntity<>(
                appointmentService.scheduleAppointment(appointmentDTO),
                HttpStatus.CREATED);
    }

    // Cancel AppointmentId
    @PutMapping("/cancel/{appointmentId}")
    public ResponseEntity<String> cancelAppointment(
            @PathVariable Long appointmentId) throws HMSUException {

        appointmentService.cancelAppointment(appointmentId);

        return new ResponseEntity<>(
                "AppointmentId Cancelled.",
                HttpStatus.OK);
    }

    // Get AppointmentId Details
    @GetMapping("/get/{appointmentId}")
    public ResponseEntity<AppointmentDTO> getAppointmentDetails(
            @PathVariable Long appointmentId) throws HMSUException {

        return new ResponseEntity<>(
                appointmentService.getAppointmentDetails(appointmentId),
                HttpStatus.OK);
    }

    @GetMapping("/get/details/{appointmentId}")
    public ResponseEntity<AppointmentDetails> getAppointmentDetailsWithName(
            @PathVariable Long appointmentId)
            throws HMSUException {

        return new ResponseEntity<>(
                appointmentService.getAppointmentDetailsWithName(appointmentId),
                HttpStatus.OK
        );
    }

    @GetMapping("/getAllByPatient/{patientId}")
    public ResponseEntity<List<AppointmentDetails>>
    getAllAppointmentsByPatientId(@PathVariable Long patientId)
            throws HMSUException {

        return new ResponseEntity<>(
                appointmentService.getAllAppointmentsByPatientId(patientId),
                HttpStatus.OK
        );
    }

    @GetMapping("/countByDoctor/{doctorId}")
    public ResponseEntity<List<MonthlyVisitDTO>> getAppointmentCountByDoctorId(
            @PathVariable Long doctorId) throws HMSUException {

        return new ResponseEntity<>(
                appointmentService.getAppointmentCountByDoctor(doctorId),
                HttpStatus.OK
        );
    }

    @GetMapping("/visitCount")
    public ResponseEntity<List<MonthlyVisitDTO>> getAppointmentCounts()
            throws HMSUException {

        return new ResponseEntity<>(
                appointmentService.getAppointmentCounts(),
                HttpStatus.OK
        );
    }

    @GetMapping("/getAllByDoctor/{doctorId}")
    public ResponseEntity<List<AppointmentDetails>> getAllAppointmentsByDoctorId(
            @PathVariable Long doctorId) throws HMSUException {

        return new ResponseEntity<>(
                appointmentService.getAllAppointmentsByDoctorId(doctorId),
                HttpStatus.OK
        );
    }

    @GetMapping("/countByPatient/{patientId}")
    public ResponseEntity<List<MonthlyVisitDTO>> getAppointmentCountByPatientId(
            @PathVariable Long patientId)
            throws HMSUException {

        return new ResponseEntity<>(
                appointmentService.getAppointmentCountByPatient(patientId),
                HttpStatus.OK
        );
    }

    @GetMapping("/countReasonsByDoctor/{doctorId}")
    public ResponseEntity<List<ReasonCountDTO>> getReasonsByDoctor(
            @PathVariable long doctorId) {

        return new ResponseEntity<>(
                appointmentService.getReasonCountByDoctor(doctorId),
                HttpStatus.OK
        );
    }

    @GetMapping("/getMedicinesByPatient/{patientId}")
    public ResponseEntity<List<MedicineDTO>> getMedicinesByPatientId(
            @PathVariable Long patientId) throws HMSUException {

        return new ResponseEntity<>(
                prescriptionService.getMedicineByPatientId(patientId),
                HttpStatus.OK
        );
    }

    @GetMapping("/countReasons")
    public ResponseEntity<List<ReasonCountDTO>> getReasons() {
        return new ResponseEntity<>(
                appointmentService.getReasonCount(),
                HttpStatus.OK
        );
    }


    @GetMapping("/today")
    public ResponseEntity<List<AppointmentDetails>> getTodaysAppointment()
            throws HMSUException {

        return new ResponseEntity<>(
                appointmentService.getTodaysAppointments(),
                HttpStatus.OK
        );
    }


    @GetMapping("/getAll")
    public ResponseEntity<List<AppointmentDetails>> getAllAppointments()
            throws HMSUException {

        return new ResponseEntity<>(
                appointmentService.getAllAppointments(),
                HttpStatus.OK
        );
    }

    @GetMapping("/getAvailableSlots")
    public ResponseEntity<List<LocalDateTime>> getAvailableSlots(
            @RequestParam Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date)
            throws HMSUException {

        return new ResponseEntity<>(
                appointmentService.getAvailableSlots(doctorId, date),
                HttpStatus.OK
        );
    }
}