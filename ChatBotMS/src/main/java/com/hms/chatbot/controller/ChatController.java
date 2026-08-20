package com.hms.chatbot.controller;

import com.hms.chatbot.dto.AppointmentBookingRequest;
import com.hms.chatbot.dto.ChatRequest;
import com.hms.chatbot.dto.ChatResponse;
import com.hms.chatbot.service.AppointmentFeignService;
import com.hms.chatbot.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/chat")
public class ChatController {

    private final ChatService chatService;
    private final AppointmentFeignService appointmentFeignService;

    public ChatController(
            ChatService chatService,
            AppointmentFeignService appointmentFeignService) {

        this.chatService = chatService;
        this.appointmentFeignService = appointmentFeignService;
    }

    // ==========================================
    // Main Chat API
    // ==========================================
    @PostMapping
    public ResponseEntity<ChatResponse> chat(
            @Valid @RequestBody ChatRequest request,
            @RequestHeader(
                    value = "Authorization",
                    required = false
            ) String authorizationHeader) {

        String reply = chatService.processMessage(
                request.getMessage(),
                authorizationHeader
        );

        return new ResponseEntity<>(
                new ChatResponse(reply),
                HttpStatus.OK
        );
    }

    // ==========================================
    // My Appointments
    // ==========================================
    @GetMapping("/my-appointments")
    public ResponseEntity<?> getMyAppointments(
            @RequestHeader("Authorization")
            String authorizationHeader) {

        String token = authorizationHeader
                .replaceFirst("(?i)^Bearer\\s+", "")
                .trim();

        return ResponseEntity.ok(
                appointmentFeignService
                        .getMyAppointments(token)
        );
    }

    // ==========================================
    // Test Available Slots
    // ==========================================
    @GetMapping("/test-slots")
    public ResponseEntity<?> testSlots(
            @RequestParam("doctorId") Long doctorId,
            @RequestParam("date")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {

        return ResponseEntity.ok(
                appointmentFeignService
                        .getAvailableSlots(
                                doctorId,
                                date
                        )
        );
    }

    @PostMapping("/test-book")
    public ResponseEntity<?> testBook(
            @RequestHeader("Authorization")
            String authorizationHeader,
            @RequestBody AppointmentBookingRequest request) {

        String token = authorizationHeader
                .replaceFirst("(?i)^Bearer\\s+", "")
                .trim();

        Long appointmentId =
                appointmentFeignService.scheduleAppointment(
                        token,
                        request.getDoctorId(),
                        request.getAppointmentTime(),
                        request.getReason(),
                        request.getNotes()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(appointmentId);
    }
}