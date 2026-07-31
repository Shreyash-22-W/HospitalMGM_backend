package com.hms.appointment.service;

import com.hms.appointment.dto.ApRecordDTO;
import com.hms.appointment.dto.RecordDetails;
import com.hms.appointment.exception.HMSUException;

import java.util.List;

public interface ApRecordService
{
    Long createApRecord(ApRecordDTO request)
            throws HMSUException;

    void updateApRecord(ApRecordDTO request)
            throws HMSUException;

    ApRecordDTO getApRecordByAppointmentId(Long appointmentId)
            throws HMSUException;

    public ApRecordDTO getApRecordDetailsByAppointmentId(Long appointmentId) throws HMSUException;

    ApRecordDTO getApRecordById(Long recordId)
            throws HMSUException;

    List<RecordDetails> getRecordsByPatientId(Long patientId) throws HMSUException;

    Boolean isRecordExists(Long appointmentId) throws  HMSUException;

}
