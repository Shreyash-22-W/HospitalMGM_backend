package com.hms.chatbot.client;

import com.hms.chatbot.config.FeignClientInterceptor;
import com.hms.chatbot.dto.AppointmentDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@FeignClient(
        name = "Appointment",
        configuration = FeignClientInterceptor.class
)
public interface AppointmentClient {

    @GetMapping("/appointment/getAllByPatient/{patientId}")
    List<Map<String, Object>> getAllAppointmentsByPatient(
            @PathVariable("patientId") Long patientId
    );

    @GetMapping("/appointment/get/{appointmentId}")
    Map<String, Object> getAppointment(
            @PathVariable("appointmentId") Long appointmentId
    );

    @GetMapping("/appointment/get/details/{appointmentId}")
    Map<String, Object> getAppointmentDetails(
            @PathVariable("appointmentId") Long appointmentId
    );

    @GetMapping("/appointment/getAvailableSlots")
    List<LocalDateTime> getAvailableSlots(
            @RequestParam("doctorId") Long doctorId,
            @RequestParam("date") String date
    );

    @PostMapping("/appointment/schedule")
    Long scheduleAppointment(
            @RequestBody AppointmentDTO appointmentDTO
    );

    @PutMapping("/appointment/cancel/{appointmentId}")
    String cancelAppointment(
            @PathVariable("appointmentId") Long appointmentId
    );
}