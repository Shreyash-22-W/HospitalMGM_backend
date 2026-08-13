package com.hms.appointment.service;

import com.hms.appointment.AppointmentApplication;
import com.hms.appointment.dto.AppointmentDTO;
import com.hms.appointment.dto.AppointmentDetails;
import com.hms.appointment.dto.MonthlyVisitDTO;
import com.hms.appointment.dto.ReasonCountDTO;
import com.hms.appointment.exception.HMSUException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentService
{
    Long scheduleAppointment(AppointmentDTO appointmentDTO) throws HMSUException;

    void cancelAppointment(Long appointmentId) throws HMSUException;

    void completeAppointment(Long appointmentId) throws HMSUException;

    void rescheduleAppointment(Long appointmentId, String newDateTime) throws HMSUException;

    AppointmentDTO getAppointmentDetails(Long appointmentId) throws HMSUException;


    AppointmentDetails getAppointmentDetailsWithName(Long appointmentId) throws HMSUException;

    List<AppointmentDetails> getAllAppointmentsByPatientId(Long patientId) throws HMSUException;

    List<AppointmentDetails> getAllAppointmentsByDoctorId(Long doctorId) throws HMSUException;

    List<MonthlyVisitDTO> getAppointmentCountByPatient(Long patientId) throws  HMSUException;

    List<MonthlyVisitDTO> getAppointmentCountByDoctor(Long doctorId) throws  HMSUException;

    List<MonthlyVisitDTO> getAppointmentCounts() throws  HMSUException;

    List<ReasonCountDTO>getReasonCountByPatient (Long patientId) ;

    List<ReasonCountDTO>getReasonCountByDoctor (Long doctorId) ;

    List<ReasonCountDTO>getReasonCount () ;

    List<AppointmentDetails>getTodaysAppointments();

    List<AppointmentDetails> getAllAppointments() throws HMSUException;

    List<LocalDateTime> getAvailableSlots(Long doctorId, LocalDate date) throws HMSUException;
}
