package com.hms.chatbot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentDTO {

    private Long id;

    private Long patientId;

    private Long doctorId;

    private LocalDateTime appointmentTime;

    private String status;

    private String reason;

    private String notes;
}