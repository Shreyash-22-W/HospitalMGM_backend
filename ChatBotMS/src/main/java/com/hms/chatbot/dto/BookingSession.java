package com.hms.chatbot.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class BookingSession {

    // ==========================================
    // Booking Information
    // ==========================================

    private Long doctorId;

    private LocalDateTime appointmentTime;

    private String reason;

    private String notes;

    // ==========================================
    // Booking Confirmation
    // ==========================================

    private boolean awaitingConfirmation;

    // ==========================================
    // Cancellation Information
    // ==========================================

    private boolean cancellingAppointment;

    private Long appointmentId;

    private Map<String, Object> appointmentToCancel;

    /*
     * When patient has multiple scheduled appointments,
     * store them here so the patient can choose 1, 2, 3...
     */
    private List<Map<String, Object>> cancellationOptions;
}