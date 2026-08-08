package com.hms.profile.service;

import com.hms.profile.dto.DoctorDTO;
import com.hms.profile.dto.DoctorDropdown;
import com.hms.profile.entity.Doctor;
import com.hms.profile.exception.HMSUException;
import com.hms.profile.repository.DoctorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class DoctorServiceImpl implements DoctorService
{


    @Override
    public Long addDoctor(DoctorDTO doctorDTO) throws HMSUException {

        if (doctorDTO.getEmail() != null &&
                doctorRepository.findByEmail(doctorDTO.getEmail()).isPresent())
            throw new HMSUException("DOCTOR_ALREADY_EXISTS");

        if (doctorDTO.getLicenseNo() != null &&
                doctorRepository.findByLicenseNo(doctorDTO.getLicenseNo()).isPresent())
            throw new HMSUException("DOCTOR_ALREADY_EXISTS");

        return doctorRepository.save(doctorDTO.toEntity()).getId();
    }

    @Autowired
    private DoctorRepository doctorRepository;

    @Override
    public DoctorDTO getDoctorById(Long id) throws HMSUException {
        return doctorRepository.findById(id).orElseThrow(()->new HMSUException("DOCTOR_NOT_FOUND")).toDTO();
    }


    @Override
    public DoctorDTO updateDoctor(DoctorDTO doctorDTO) throws HMSUException {

        doctorRepository.findById(doctorDTO.getId()).orElseThrow(()->new HMSUException("DOCTOR_NOT_FOUND"));




        return doctorRepository.save(doctorDTO.toEntity()).toDTO();
    }

    @Override
    public Boolean doctorExists(Long id) throws HMSUException {
        return doctorRepository.existsById(id);
    }

    @Override
    public List<DoctorDropdown> getDoctorDropdowns() throws HMSUException {
        return doctorRepository.findAllDoctorDropdowns();
    }

    @Override
    public List<DoctorDropdown> getDoctorsById(List<Long> ids) throws HMSUException {
        return doctorRepository.findAllDoctorDropdownsByIds(ids);
    }

    @Override
    public List<DoctorDTO> getAllDoctors() throws HMSUException {

        return ((List<Doctor>) doctorRepository.findAll())
                .stream()
                .map(doctor -> doctor.toDTO())
                .toList();
    }




}

