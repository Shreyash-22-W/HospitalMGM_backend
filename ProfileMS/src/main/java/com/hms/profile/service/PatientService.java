package com.hms.profile.service;

import com.hms.profile.dto.PatientDTO;
import com.hms.profile.exception.HMSUException;

public interface PatientService {
    public Long addPatient(PatientDTO patientDTO) throws HMSUException;

    public PatientDTO getPatientById(Long id) throws HMSUException;

    public PatientDTO updatePatient(PatientDTO patientDTO) throws HMSUException;

    public Boolean patientExists(Long id) throws HMSUException;


}