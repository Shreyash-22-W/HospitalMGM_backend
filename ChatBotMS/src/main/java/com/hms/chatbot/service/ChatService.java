package com.hms.chatbot.service;

import com.hms.chatbot.dto.BookingSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ChatService {

    private final GeminiService geminiService;
    private final AppointmentFeignService appointmentFeignService;
    private final JwtService jwtService;
    private final ProfileFeignService profileFeignService;

    @Value("${hospital.contact.number}")
    private String hospitalContactNumber;

    /*
     * Temporary in-memory conversation state.
     *
     * Key   = patient profileId
     * Value = current booking/cancellation session
     *
     * For production, move this to Redis.
     */
    private final Map<Long, BookingSession> sessions =
            new ConcurrentHashMap<>();

    public ChatService(
            GeminiService geminiService,
            AppointmentFeignService appointmentFeignService,
            JwtService jwtService,
            ProfileFeignService profileFeignService) {

        this.geminiService = geminiService;
        this.appointmentFeignService = appointmentFeignService;
        this.jwtService = jwtService;
        this.profileFeignService = profileFeignService;
    }

    // =========================================================
    // MAIN MESSAGE PROCESSOR
    // =========================================================
    public String processMessage(
            String message,
            String authorizationHeader) {

        if (message == null || message.isBlank()) {
            return "Please enter a message.";
        }

        String normalizedMessage =
                message.trim().toLowerCase();

        String token = null;
        Long profileId = null;

        // =====================================================
        // JWT
        // =====================================================
        if (authorizationHeader != null
                && !authorizationHeader.isBlank()) {

            token = authorizationHeader
                    .replaceFirst("(?i)^Bearer\\s+", "")
                    .trim();

            try {

                profileId =
                        jwtService.extractProfileId(token);

            } catch (Exception e) {

                return "Your login session is invalid or expired. "
                        + "Please login again.";
            }
        }

        // =====================================================
        // EXIT / RESET CURRENT CONVERSATION
        // =====================================================
        if (profileId != null
                && isExitConversation(normalizedMessage)
                && sessions.containsKey(profileId)) {

            sessions.remove(profileId);

            return "Okay, I stopped the current process. "
                    + "You can start again whenever you're ready.";
        }

        // =====================================================
        // CONTACT / HOSPITAL NUMBER
        // =====================================================
        if (isContactRequest(normalizedMessage)) {
            return hospitalContactResponse();
        }

        // =====================================================
        // CONTINUE EXISTING BOOKING/CANCELLATION SESSION
        // =====================================================
        if (profileId != null
                && sessions.containsKey(profileId)) {

            BookingSession session =
                    sessions.get(profileId);

            if (session.isCancellingAppointment()) {

                return processCancellationConfirmation(
                        profileId,
                        token,
                        message,
                        session
                );
            }

            if (session.isAwaitingConfirmation()) {

                return processBookingConfirmation(
                        profileId,
                        token,
                        message,
                        session
                );
            }

            return continueBooking(
                    profileId,
                    token,
                    message,
                    session
            );
        }

        // =====================================================
        // CANCEL APPOINTMENT
        // =====================================================
        if (isCancelAppointmentRequest(normalizedMessage)) {

            if (profileId == null || token == null) {
                return loginRequiredResponse();
            }

            return startCancellation(
                    profileId,
                    token
            );
        }

        // =====================================================
        // AVAILABLE SLOTS
        // =====================================================
        if (isAvailableSlotRequest(normalizedMessage)) {

            if (profileId == null || token == null) {

                return loginRequiredResponse();
            }

            /*
             * If the user didn't give a doctor,
             * ask for one.
             */
            Long doctorId =
                    extractDoctorId(message);

            if (doctorId == null) {

                String doctorName =
                        extractDoctorName(message);

                if (doctorName != null
                        && !doctorName.isBlank()) {

                    doctorId =
                            findDoctorIdByName(
                                    doctorName
                            );
                }
            }

            if (doctorId == null) {

                return "Sure. I can check the available slots.\n\n"
                        + "Which doctor would you like to check?\n"
                        + "You can provide the doctor's name or doctor ID.";
            }

            /*
             * Try to extract date.
             */
            LocalDateTime requestedTime =
                    extractAppointmentTime(message);

            /*
             * For now, if no date is provided,
             * use today.
             */
            java.time.LocalDate date;

            if (requestedTime != null) {

                date = requestedTime.toLocalDate();

            } else {

                date = java.time.LocalDate.now();
            }

            try {

                List<LocalDateTime> slots =
                        appointmentFeignService
                                .getAvailableSlots(
                                        doctorId,
                                        date
                                );

                if (slots == null
                        || slots.isEmpty()) {

                    return "There are no available slots for doctor "
                            + doctorId
                            + " on "
                            + date
                            + ".";
                }

                return buildSlotsResponse(
                        doctorId,
                        date,
                        slots
                );

            } catch (Exception e) {

                return "I couldn't check the available slots right now.\n\n"
                        + hospitalContactResponse();
            }
        }

        // =====================================================
        // BOOK APPOINTMENT
        // =====================================================
        if (isBookingRequest(normalizedMessage)) {

            if (profileId == null || token == null) {

                return loginRequiredResponse();
            }

            return startBooking(
                    profileId,
                    message
            );
        }

        // =====================================================
        // MY APPOINTMENTS
        // =====================================================
        if (isMyAppointmentRequest(normalizedMessage)) {

            if (token == null) {

                return loginRequiredResponse();
            }

            return getMyAppointments(token);
        }

        // =====================================================
        // GENERAL GEMINI CHAT
        // =====================================================
        return geminiService
                .generateResponse(message)
                .getReply();
    }

    // =========================================================
    // START BOOKING
    // =========================================================
    private String startBooking(
            Long profileId,
            String message) {

        BookingSession session =
                new BookingSession();

        String doctorName =
                extractDoctorName(message);

        Long doctorId =
                extractDoctorId(message);

        /*
         * Prefer explicit doctor ID if provided.
         */
        if (doctorId != null) {

            session.setDoctorId(doctorId);

            sessions.put(
                    profileId,
                    session
            );

            return "Great. Doctor ID "
                    + doctorId
                    + " selected.\n\n"
                    + "What date and time would you prefer?\n"
                    + "Please use:\n"
                    + "2026-08-20 10:00";
        }

        /*
         * Otherwise try doctor name.
         */
        if (doctorName != null
                && !doctorName.isBlank()) {

            doctorId =
                    findDoctorIdByName(
                            doctorName
                    );

            if (doctorId == null) {

                sessions.put(
                        profileId,
                        session
                );

                return "I couldn't find doctor \""
                        + doctorName
                        + "\".\n\n"
                        + "Please provide another doctor name "
                        + "or doctor ID.";
            }

            session.setDoctorId(doctorId);

            sessions.put(
                    profileId,
                    session
            );

            return "I found Dr. "
                    + doctorName
                    + ".\n\n"
                    + "What date and time would you prefer?\n"
                    + "Please use:\n"
                    + "2026-08-20 10:00";
        }

        /*
         * No doctor provided.
         */
        sessions.put(
                profileId,
                session
        );

        return "Sure! I can help you book an appointment.\n\n"
                + "Which doctor would you like to see?\n"
                + "You can provide the doctor's name or doctor ID.";
    }

    // =========================================================
    // CONTINUE BOOKING
    // =========================================================
    private String continueBooking(
            Long profileId,
            String token,
            String message,
            BookingSession session) {

        // -----------------------------------------------------
        // STEP 1: DOCTOR
        // -----------------------------------------------------
        if (session.getDoctorId() == null) {

            Long doctorId =
                    extractDoctorId(message);

            if (doctorId == null) {

                String doctorName =
                        extractDoctorName(message);

                if (doctorName != null
                        && !doctorName.isBlank()) {

                    doctorId =
                            findDoctorIdByName(
                                    doctorName
                            );
                }
            }

            if (doctorId == null) {

                return "I couldn't find that doctor.\n\n"
                        + "Please provide the doctor ID "
                        + "or doctor's name.";
            }

            session.setDoctorId(
                    doctorId
            );

            return "Great. Doctor selected.\n\n"
                    + "What date and time would you prefer?\n"
                    + "Please use:\n"
                    + "2026-08-20 10:00";
        }

        // -----------------------------------------------------
        // STEP 2: DATE + TIME
        // -----------------------------------------------------
        if (session.getAppointmentTime() == null) {

            LocalDateTime appointmentTime =
                    extractAppointmentTime(message);

            if (appointmentTime == null) {

                return "I couldn't understand the date and time.\n\n"
                        + "Please use:\n"
                        + "2026-08-20 10:00";
            }

            if (appointmentTime.isBefore(
                    LocalDateTime.now())) {

                return "The selected date and time is in the past.\n"
                        + "Please provide a future date and time.";
            }

            List<LocalDateTime> slots;

            try {

                slots =
                        appointmentFeignService
                                .getAvailableSlots(
                                        session.getDoctorId(),
                                        appointmentTime.toLocalDate()
                                );

            } catch (Exception e) {

                return "I couldn't check the doctor's available "
                        + "slots right now.\n\n"
                        + hospitalContactResponse();
            }

            if (slots == null || slots.isEmpty()) {

                return "There are no available slots for doctor "
                        + session.getDoctorId()
                        + " on "
                        + appointmentTime.toLocalDate()
                        + ".\n\n"
                        + "Please choose another date.";
            }

            boolean slotAvailable =
                    slots.stream()
                            .anyMatch(slot ->
                                    slot.equals(
                                            appointmentTime
                                    )
                            );

            if (!slotAvailable) {

                return buildSlotsResponse(
                        session.getDoctorId(),
                        appointmentTime.toLocalDate(),
                        slots
                )
                        + "\n\nPlease choose one of these slots.";
            }

            session.setAppointmentTime(
                    appointmentTime
            );

            return "Perfect. "
                    + appointmentTime
                    + " is available.\n\n"
                    + "What is the reason for your visit?";
        }

        // -----------------------------------------------------
        // STEP 3: REASON
        // -----------------------------------------------------
        if (session.getReason() == null
                || session.getReason().isBlank()) {

            session.setReason(
                    message.trim()
            );

            return "Got it.\n\n"
                    + "Do you have any additional notes?\n"
                    + "Type \"none\" if there are no notes.";
        }

        // -----------------------------------------------------
        // STEP 4: NOTES
        // -----------------------------------------------------
        if (session.getNotes() == null) {

            if ("none".equalsIgnoreCase(
                    message.trim())) {

                session.setNotes(null);

            } else {

                session.setNotes(
                        message.trim()
                );
            }

            session.setAwaitingConfirmation(true);

            return buildBookingConfirmation(
                    session
            );
        }

        return "Please reply YES to confirm the appointment "
                + "or NO to cancel.";
    }

    // =========================================================
    // BOOKING YES / NO
    // =========================================================
    private String processBookingConfirmation(
            Long profileId,
            String token,
            String message,
            BookingSession session) {

        if (isYes(message)) {

            try {

                Long appointmentId =
                        appointmentFeignService
                                .scheduleAppointment(
                                        token,
                                        session.getDoctorId(),
                                        session.getAppointmentTime(),
                                        session.getReason(),
                                        session.getNotes()
                                );

                sessions.remove(profileId);

                return "✅ Appointment booked successfully!\n\n"
                        + "Appointment ID: "
                        + appointmentId
                        + "\n"
                        + "Doctor ID: "
                        + session.getDoctorId()
                        + "\n"
                        + "Appointment Time: "
                        + session.getAppointmentTime()
                        + "\n"
                        + "Reason: "
                        + session.getReason()
                        + "\n"
                        + "Notes: "
                        + (
                        session.getNotes() == null
                                ? "None"
                                : session.getNotes()
                );

            } catch (Exception e) {

                sessions.remove(profileId);

                return "I couldn't book the appointment right now.\n\n"
                        + hospitalContactResponse();
            }
        }

        if (isNo(message)) {

            sessions.remove(profileId);

            return "Okay, I did not book the appointment.\n"
                    + "You can start a new booking whenever you're ready.";
        }

        return "Please reply YES to confirm the appointment "
                + "or NO to cancel.";
    }

    // =========================================================
    // START CANCELLATION
    // =========================================================
    private String startCancellation(
            Long profileId,
            String token) {

        List<Map<String, Object>> appointments;

        try {

            appointments =
                    appointmentFeignService
                            .getMyAppointments(
                                    token
                            );

        } catch (Exception e) {

            return "I couldn't retrieve your appointments right now.\n\n"
                    + hospitalContactResponse();
        }

        if (appointments == null
                || appointments.isEmpty()) {

            return "You don't have any appointments.";
        }

        List<Map<String, Object>> scheduled =
                new ArrayList<>();

        for (Map<String, Object> appointment :
                appointments) {

            if (isScheduledAppointment(
                    appointment
            )) {

                scheduled.add(
                        appointment
                );
            }
        }

        if (scheduled.isEmpty()) {

            return "You don't have any scheduled appointments "
                    + "available for cancellation.";
        }

        // One appointment
        if (scheduled.size() == 1) {

            Map<String, Object> appointment =
                    scheduled.get(0);

            Long appointmentId =
                    extractLong(
                            appointment.get("id")
                    );

            if (appointmentId == null) {

                return "I couldn't identify the appointment ID.";
            }

            BookingSession session =
                    new BookingSession();

            session.setCancellingAppointment(true);
            session.setAppointmentId(appointmentId);
            session.setAppointmentToCancel(appointment);

            sessions.put(
                    profileId,
                    session
            );

            return buildCancellationConfirmation(
                    appointment
            );
        }

        // Multiple appointments
        BookingSession session =
                new BookingSession();

        session.setCancellingAppointment(true);
        session.setCancellationOptions(scheduled);

        sessions.put(
                profileId,
                session
        );

        return buildAppointmentSelection(
                scheduled
        );
    }

    // =========================================================
    // CANCEL YES / NO
    // =========================================================
    private String processCancellationConfirmation(
            Long profileId,
            String token,
            String message,
            BookingSession session) {

        /*
         * Multiple appointment selection.
         */
        if (session.getAppointmentId() == null
                && session.getCancellationOptions() != null) {

            Long selectedAppointmentId =
                    selectCancellationAppointment(
                            session,
                            message
                    );

            if (selectedAppointmentId == null) {

                return "Please reply with the appointment number "
                        + "you want to cancel.";
            }

            session.setAppointmentId(
                    selectedAppointmentId
            );

            Map<String, Object> selected =
                    findAppointmentById(
                            session.getCancellationOptions(),
                            selectedAppointmentId
                    );

            session.setAppointmentToCancel(
                    selected
            );

            return buildCancellationConfirmation(
                    selected
            );
        }

        if (isYes(message)) {

            Long appointmentId =
                    session.getAppointmentId();

            if (appointmentId == null) {

                sessions.remove(profileId);

                return "I couldn't identify the appointment to cancel.";
            }

            try {

                appointmentFeignService
                        .cancelAppointment(
                                appointmentId
                        );

                sessions.remove(profileId);

                return "✅ Appointment cancelled successfully.\n\n"
                        + "Appointment ID: "
                        + appointmentId;

            } catch (Exception e) {

                sessions.remove(profileId);

                return "I couldn't cancel the appointment right now.\n\n"
                        + hospitalContactResponse();
            }
        }

        if (isNo(message)) {

            sessions.remove(profileId);

            return "Okay, I did not cancel the appointment.";
        }

        return "Please reply YES to confirm cancellation "
                + "or NO to keep the appointment.";
    }

    // =========================================================
    // AVAILABLE SLOTS RESPONSE
    // =========================================================
    private String buildSlotsResponse(
            Long doctorId,
            java.time.LocalDate date,
            List<LocalDateTime> slots) {

        StringBuilder response =
                new StringBuilder();

        response.append(
                        "Available slots for doctor "
                )
                .append(doctorId)
                .append(" on ")
                .append(date)
                .append(":\n\n");

        for (LocalDateTime slot : slots) {

            response.append("- ")
                    .append(slot)
                    .append("\n");
        }

        return response.toString();
    }

    // =========================================================
    // BOOKING CONFIRMATION
    // =========================================================
    private String buildBookingConfirmation(
            BookingSession session) {

        String notes =
                session.getNotes() == null
                        ? "None"
                        : session.getNotes();

        return "Please confirm your appointment:\n\n"
                + "Doctor ID: "
                + session.getDoctorId()
                + "\n"
                + "Date: "
                + session.getAppointmentTime().toLocalDate()
                + "\n"
                + "Time: "
                + session.getAppointmentTime().toLocalTime()
                + "\n"
                + "Reason: "
                + session.getReason()
                + "\n"
                + "Notes: "
                + notes
                + "\n\n"
                + "Reply YES to confirm or NO to cancel.";
    }

    // =========================================================
    // CANCELLATION CONFIRMATION
    // =========================================================
    private String buildCancellationConfirmation(
            Map<String, Object> appointment) {

        return "I found this appointment:\n\n"
                + "Appointment ID: "
                + valueOrDefault(
                appointment.get("id"),
                "Not available"
        )
                + "\n"
                + "Doctor: "
                + valueOrDefault(
                appointment.get("doctorName"),
                "Not available"
        )
                + "\n"
                + "Date & Time: "
                + valueOrDefault(
                appointment.get("appointmentTime"),
                "Not available"
        )
                + "\n"
                + "Reason: "
                + valueOrDefault(
                appointment.get("reason"),
                "Not available"
        )
                + "\n\n"
                + "Are you sure you want to cancel "
                + "this appointment?\n"
                + "Reply YES to confirm or NO to keep it.";
    }

    // =========================================================
    // MULTIPLE APPOINTMENT SELECTION
    // =========================================================
    private String buildAppointmentSelection(
            List<Map<String, Object>> appointments) {

        StringBuilder response =
                new StringBuilder();

        response.append(
                "You have multiple scheduled appointments:\n\n"
        );

        for (int i = 0;
             i < appointments.size();
             i++) {

            Map<String, Object> appointment =
                    appointments.get(i);

            response.append(i + 1)
                    .append(". Appointment ID: ")
                    .append(
                            valueOrDefault(
                                    appointment.get("id"),
                                    "N/A"
                            )
                    )
                    .append("\n");

            response.append("   Doctor: ")
                    .append(
                            valueOrDefault(
                                    appointment.get("doctorName"),
                                    "N/A"
                            )
                    )
                    .append("\n");

            response.append("   Date & Time: ")
                    .append(
                            valueOrDefault(
                                    appointment.get("appointmentTime"),
                                    "N/A"
                            )
                    )
                    .append("\n\n");
        }

        response.append(
                "Please reply with the appointment number "
                        + "you want to cancel."
        );

        return response.toString();
    }

    // =========================================================
    // MY APPOINTMENTS
    // =========================================================
    private String getMyAppointments(
            String token) {

        List<Map<String, Object>> appointments;

        try {

            appointments =
                    appointmentFeignService
                            .getMyAppointments(token);

        } catch (Exception e) {

            return "I couldn't retrieve your appointments right now.\n\n"
                    + hospitalContactResponse();
        }

        if (appointments == null
                || appointments.isEmpty()) {

            return "You do not have any appointments.";
        }

        String prompt =
                buildAppointmentPrompt(
                        appointments
                );

        return geminiService
                .generateResponse(prompt)
                .getReply();
    }

    // =========================================================
    // FIND DOCTOR ID BY NAME
    // =========================================================
    private Long findDoctorIdByName(
            String requestedName) {

        try {

            List<Map<String, Object>> doctors =
                    profileFeignService.getAllDoctors();

            if (doctors == null
                    || doctors.isEmpty()) {

                return null;
            }

            String requested =
                    requestedName
                            .replaceFirst(
                                    "(?i)^dr\\.?\\s*",
                                    ""
                            )
                            .trim()
                            .toLowerCase();

            for (Map<String, Object> doctor :
                    doctors) {

                Object idObject =
                        doctor.get("id");

                Object nameObject =
                        doctor.get("name");

                if (nameObject == null) {
                    nameObject =
                            doctor.get("doctorName");
                }

                if (nameObject == null) {
                    nameObject =
                            doctor.get("fullName");
                }

                if (idObject == null
                        || nameObject == null) {
                    continue;
                }

                String actualName =
                        nameObject.toString()
                                .trim()
                                .toLowerCase();

                if (actualName.equals(requested)
                        || actualName.contains(requested)) {

                    return extractLong(
                            idObject
                    );
                }
            }

        } catch (Exception ignored) {
            return null;
        }

        return null;
    }

    // =========================================================
    // BOOK REQUEST
    // =========================================================
    private boolean isBookingRequest(
            String message) {

        return message.contains("book appointment")
                || message.contains("book an appointment")
                || message.contains("booking appointment")
                || message.contains("booking an appointment")
                || message.contains("want to book")
                || message.contains("want to schedule")
                || message.contains("schedule appointment")
                || message.contains("schedule an appointment")
                || message.contains("make an appointment")
                || message.contains("want an appointment")
                || message.equals("book")
                || message.equals("appointment");
    }

    // =========================================================
    // MY APPOINTMENTS REQUEST
    // =========================================================
    private boolean isMyAppointmentRequest(
            String message) {

        return message.contains("my appointment")
                || message.contains("my appointments")
                || message.contains("show my appointment")
                || message.contains("show my appointments")
                || message.contains("my booked appointment")
                || message.contains("my booked appointments")
                || message.contains("what appointments do i have")
                || message.contains("what are my appointments");
    }

    // =========================================================
    // AVAILABLE SLOTS REQUEST
    // =========================================================
    private boolean isAvailableSlotRequest(
            String message) {

        return message.contains("available slot")
                || message.contains("available slots")
                || message.contains("appointment slots")
                || message.contains("appointment slot")
                || message.contains("free slots")
                || message.contains("free appointment")
                || message.contains("today slots")
                || message.contains("today appointment slots")
                || message.contains("today appointments slots");
    }

    // =========================================================
    // CANCEL APPOINTMENT REQUEST
    // =========================================================
    private boolean isCancelAppointmentRequest(
            String message) {

        return message.equals("cancel appointment")
                || message.equals("cancel my appointment")
                || message.contains("cancel my appointment")
                || message.contains("cancel an appointment")
                || message.contains("i want to cancel");
    }

    // =========================================================
    // CONTACT REQUEST
    // =========================================================
    private boolean isContactRequest(
            String message) {

        return message.equals("contact")
                || message.contains("hospital contact")
                || message.contains("hospital number")
                || message.contains("contact number")
                || message.contains("phone number")
                || message.contains("hospital phone")
                || message.contains("contact hospital");
    }

    // =========================================================
    // YES
    // =========================================================
    private boolean isYes(
            String message) {

        String normalized =
                message.trim().toLowerCase();

        return normalized.equals("yes")
                || normalized.equals("y")
                || normalized.equals("confirm")
                || normalized.equals("confirmed")
                || normalized.equals("okay")
                || normalized.equals("ok")
                || normalized.equals("proceed");
    }

    // =========================================================
    // NO
    // =========================================================
    private boolean isNo(
            String message) {

        String normalized =
                message.trim().toLowerCase();

        return normalized.equals("no")
                || normalized.equals("n")
                || normalized.equals("cancel")
                || normalized.equals("cancel it")
                || normalized.equals("don't book")
                || normalized.equals("do not book");
    }

    // =========================================================
    // EXIT
    // =========================================================
    private boolean isExitConversation(
            String message) {

        return message.equals("exit")
                || message.equals("quit")
                || message.equals("stop")
                || message.equals("start over")
                || message.equals("reset");
    }

    // =========================================================
    // DOCTOR ID
    // =========================================================
    private Long extractDoctorId(
            String message) {

        Pattern pattern =
                Pattern.compile(
                        "\\b(?:doctor|dr\\.?)?\\s*(\\d+)\\b",
                        Pattern.CASE_INSENSITIVE
                );

        Matcher matcher =
                pattern.matcher(message);

        if (matcher.find()) {

            try {

                return Long.parseLong(
                        matcher.group(1)
                );

            } catch (NumberFormatException ignored) {
                return null;
            }
        }

        return null;
    }

    // =========================================================
    // DOCTOR NAME
    // =========================================================
    private String extractDoctorName(
            String message) {

        String lower =
                message.toLowerCase();

        int doctorIndex =
                lower.indexOf("dr.");

        if (doctorIndex < 0) {
            doctorIndex =
                    lower.indexOf("dr ");
        }

        if (doctorIndex >= 0) {

            String name =
                    message.substring(
                            doctorIndex + 3
                    ).trim();

            return cleanDoctorName(name);
        }

        int withIndex =
                lower.indexOf("with ");

        if (withIndex >= 0) {

            String name =
                    message.substring(
                            withIndex + 5
                    ).trim();

            return cleanDoctorName(name);
        }

        return null;
    }

    // =========================================================
    // CLEAN DOCTOR NAME
    // =========================================================
    private String cleanDoctorName(
            String name) {

        String lower =
                name.toLowerCase();

        String[] separators = {
                " on ",
                " at ",
                " tomorrow",
                " today",
                " for ",
                " appointment",
                " please"
        };

        for (String separator :
                separators) {

            int index =
                    lower.indexOf(
                            separator
                    );

            if (index > 0) {

                name =
                        name.substring(
                                0,
                                index
                        ).trim();

                break;
            }
        }

        return name.trim();
    }

    // =========================================================
    // DATE + TIME
    // =========================================================
    private LocalDateTime extractAppointmentTime(
            String message) {

        String input =
                message.trim();

        String[] formats = {
                "yyyy-MM-dd HH:mm",
                "yyyy-MM-dd'T'HH:mm",
                "yyyy-MM-dd HH:mm:ss",
                "dd-MM-yyyy HH:mm",
                "dd/MM/yyyy HH:mm"
        };

        for (String format : formats) {

            try {

                return LocalDateTime.parse(
                        input,
                        DateTimeFormatter.ofPattern(
                                format
                        )
                );

            } catch (DateTimeParseException ignored) {
            }
        }

        return null;
    }

    // =========================================================
    // SCHEDULED APPOINTMENT
    // =========================================================
    private boolean isScheduledAppointment(
            Map<String, Object> appointment) {

        if (appointment == null) {
            return false;
        }

        Object status =
                appointment.get("status");

        return status != null
                && "SCHEDULED".equalsIgnoreCase(
                status.toString()
        );
    }

    // =========================================================
    // SELECT CANCELLATION APPOINTMENT
    // =========================================================
    private Long selectCancellationAppointment(
            BookingSession session,
            String message) {

        int selection;

        try {

            selection =
                    Integer.parseInt(
                            message.trim()
                    );

        } catch (NumberFormatException e) {

            return null;
        }

        List<Map<String, Object>> options =
                session.getCancellationOptions();

        if (options == null
                || selection < 1
                || selection > options.size()) {

            return null;
        }

        return extractLong(
                options
                        .get(selection - 1)
                        .get("id")
        );
    }

    // =========================================================
    // FIND APPOINTMENT BY ID
    // =========================================================
    private Map<String, Object> findAppointmentById(
            List<Map<String, Object>> appointments,
            Long appointmentId) {

        if (appointments == null) {
            return null;
        }

        for (Map<String, Object> appointment :
                appointments) {

            Long id =
                    extractLong(
                            appointment.get("id")
                    );

            if (id != null
                    && id.equals(appointmentId)) {

                return appointment;
            }
        }

        return null;
    }

    // =========================================================
    // LONG CONVERSION
    // =========================================================
    private Long extractLong(
            Object value) {

        if (value instanceof Number number) {
            return number.longValue();
        }

        if (value != null) {

            try {

                return Long.parseLong(
                        value.toString()
                );

            } catch (NumberFormatException ignored) {
                return null;
            }
        }

        return null;
    }

    // =========================================================
    // DEFAULT VALUE
    // =========================================================
    private String valueOrDefault(
            Object value,
            String defaultValue) {

        if (value == null) {
            return defaultValue;
        }

        String text =
                value.toString().trim();

        return text.isBlank()
                ? defaultValue
                : text;
    }

    // =========================================================
    // LOGIN REQUIRED
    // =========================================================
    private String loginRequiredResponse() {

        return "Please login first to perform this action.";
    }

    // =========================================================
    // HOSPITAL CONTACT
    // =========================================================
    private String hospitalContactResponse() {

        return "For assistance, please contact the hospital:\n"
                + "📞 "
                + hospitalContactNumber;
    }

    // =========================================================
    // APPOINTMENT PROMPT
    // =========================================================
    private String buildAppointmentPrompt(
            List<Map<String, Object>> appointments) {

        return """
                You are an AI assistant for a Hospital Management System.

                The user asked to see their appointments.

                Below is actual appointment data retrieved
                from the HMS Appointment microservice.

                Appointment data:
                %s

                Give the user a clear and friendly summary.

                For each appointment, show:
                - Doctor name
                - Appointment date and time
                - Status
                - Reason
                - Notes, if available

                Do not invent any information.
                Do not change appointment status.
                Do not create information that is not present.

                Keep the response concise and easy to read.
                """.formatted(
                appointments
        );
    }
}