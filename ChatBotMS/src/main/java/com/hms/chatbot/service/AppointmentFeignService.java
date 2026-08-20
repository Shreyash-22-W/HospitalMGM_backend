package com.hms.chatbot.service;

import com.hms.chatbot.client.AppointmentClient;
import com.hms.chatbot.dto.AppointmentDTO;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class AppointmentFeignService {

    private final AppointmentClient appointmentClient;
    private final JwtService jwtService;

    public AppointmentFeignService(
            AppointmentClient appointmentClient,
            JwtService jwtService) {

        this.appointmentClient = appointmentClient;
        this.jwtService = jwtService;
    }

    // ==================================================
    // Get appointments by patient ID
    // ==================================================
    public List<Map<String, Object>> getPatientAppointments(
            Long patientId) {

        return appointmentClient
                .getAllAppointmentsByPatient(patientId);
    }

    // ==================================================
    // Get logged-in patient's appointments
    // ==================================================
    public List<Map<String, Object>> getMyAppointments(
            String token) {

        Long profileId =
                jwtService.extractProfileId(token);

        return appointmentClient
                .getAllAppointmentsByPatient(profileId);
    }

    // ==================================================
    // Get appointment
    // ==================================================
    public Map<String, Object> getAppointment(
            Long appointmentId) {

        return appointmentClient
                .getAppointment(appointmentId);
    }

    // ==================================================
    // Get appointment details
    // ==================================================
    public Map<String, Object> getAppointmentDetails(
            Long appointmentId) {

        return appointmentClient
                .getAppointmentDetails(appointmentId);
    }

    // ==================================================
    // Get available slots
    // ==================================================
    public List<LocalDateTime> getAvailableSlots(
            Long doctorId,
            LocalDate date) {

        return appointmentClient.getAvailableSlots(
                doctorId,
                date.toString()
        );
    }

    // ==================================================
    // Book appointment
    // ==================================================
    public Long scheduleAppointment(
            String token,
            Long doctorId,
            LocalDateTime appointmentTime,
            String reason,
            String notes) {

        Long patientId =
                jwtService.extractProfileId(token);

        AppointmentDTO appointmentDTO =
                new AppointmentDTO();

        appointmentDTO.setPatientId(patientId);
        appointmentDTO.setDoctorId(doctorId);
        appointmentDTO.setAppointmentTime(
                appointmentTime
        );
        appointmentDTO.setStatus("SCHEDULED");
        appointmentDTO.setReason(reason);
        appointmentDTO.setNotes(notes);

        return appointmentClient.scheduleAppointment(
                appointmentDTO
        );
    }

    // ==================================================
    // Cancel appointment
    // ==================================================
    public String cancelAppointment(
            Long appointmentId) {

        return appointmentClient.cancelAppointment(
                appointmentId
        );
    }
}