package com.hms.appointment.service;

import com.hms.appointment.AppointmentApplication;
import com.hms.appointment.dto.AppointmentDTO;
import com.hms.appointment.dto.AppointmentDetails;
import com.hms.appointment.exception.HMSUException;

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
}
