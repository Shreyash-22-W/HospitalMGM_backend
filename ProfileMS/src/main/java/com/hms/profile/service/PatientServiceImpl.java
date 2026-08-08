package com.hms.profile.service;


import com.hms.profile.dto.DoctorDropdown;
import com.hms.profile.dto.PatientDTO;
import com.hms.profile.entity.Patient;
import com.hms.profile.exception.HMSUException;
import com.hms.profile.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PatientServiceImpl implements PatientService
{
    @Autowired
    private PatientRepository patientRepository;

    @Override
    public Long addPatient(PatientDTO patientDTO) throws HMSUException {

        if (patientDTO.getEmail() != null &&
                patientRepository.findByEmail(patientDTO.getEmail()).isPresent())
            throw new HMSUException("PATIENT_ALREADY_EXISTS");

        if (patientDTO.getAadharNo() != null &&
                patientRepository.findByAadharNo(patientDTO.getAadharNo()).isPresent())
            throw new HMSUException("PATIENT_ALREADY_EXISTS");

        return patientRepository.save(patientDTO.toEntity()).getId();
    }
    @Override
    public PatientDTO getPatientById(Long id) throws HMSUException {
        return  patientRepository.findById(id).orElseThrow(()->new HMSUException("PATIENT_NOT_FOUND")).toDTO();
    }

    @Override
    public PatientDTO updatePatient(PatientDTO patientDTO) throws HMSUException {

        patientRepository.findById(patientDTO.getId()).orElseThrow(()->new HMSUException("PATIENT_NOT_FOUND"));




        return patientRepository.save(patientDTO.toEntity()).toDTO();
    }

    @Override
    public Boolean patientExists(Long id) throws HMSUException {
        return patientRepository.existsById(id);
    }

    @Override
    public List<DoctorDropdown> getPatientById(List<Long> ids) throws HMSUException {
        return patientRepository.findAllPatientDropdownsByIds(ids);

    }

    @Override
    public List<PatientDTO> getAllPatients() throws HMSUException {

        return ((List<Patient>) patientRepository.findAll())
                .stream()
                .map(Patient::toDTO)
                .toList();
    }
}
