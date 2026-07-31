package com.hms.appointment.api;

import com.hms.appointment.dto.AppointmentDTO;
import com.hms.appointment.dto.AppointmentDetails;
import com.hms.appointment.exception.HMSUException;
import com.hms.appointment.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/appointment/report" )
@CrossOrigin   // Remove in production
public class AppointmentAPI {

    @Autowired
    private AppointmentService appointmentService;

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

    @GetMapping("/getAllByDoctor/{doctorId}")
    public ResponseEntity<List<AppointmentDetails>> getAllAppointmentsByDoctorId(
            @PathVariable Long doctorId) throws HMSUException {

        return new ResponseEntity<>(
                appointmentService.getAllAppointmentsByDoctorId(doctorId),
                HttpStatus.OK
        );
    }
}