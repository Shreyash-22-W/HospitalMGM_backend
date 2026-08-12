package com.hms.appointment.service;

import com.hms.appointment.dto.MedicineDTO;
import com.hms.appointment.dto.PrescriptionDTO;
import com.hms.appointment.dto.PrescriptionDetails;
import com.hms.appointment.exception.HMSUException;

import java.util.List;

public interface PrescriptionService
{
    public Long savePrescription(PrescriptionDTO request) throws HMSUException;

    public PrescriptionDTO getPrescriptionByAppointmentId(Long appointmentId) throws HMSUException;

    public PrescriptionDTO getPrescriptionById(Long prescriptionId) throws  HMSUException;

    public List<PrescriptionDetails> getPrescriptionByPatientId(Long patientId) throws  HMSUException;

    public List<PrescriptionDetails> getPrescriptions() throws HMSUException;

    List<MedicineDTO>getMedicineByPatientId(Long patientId) throws HMSUException;

}
