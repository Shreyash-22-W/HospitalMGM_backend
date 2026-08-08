package com.hms.profile.service;

import com.hms.profile.dto.DoctorDropdown;
import com.hms.profile.dto.PatientDTO;
import com.hms.profile.exception.HMSUException;

import java.util.List;

public interface PatientService {
    public Long addPatient(PatientDTO patientDTO) throws HMSUException;

    public PatientDTO getPatientById(Long id) throws HMSUException;

    public PatientDTO updatePatient(PatientDTO patientDTO) throws HMSUException;

    public Boolean patientExists(Long id) throws HMSUException;

    public  List<PatientDTO> getAllPatients() throws HMSUException;

    public List<DoctorDropdown> getPatientById(List<Long> ids) throws HMSUException;


}