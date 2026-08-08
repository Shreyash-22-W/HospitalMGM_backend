package com.hms.profile.service;

import com.hms.profile.dto.DoctorDTO;
import com.hms.profile.dto.DoctorDropdown;
import com.hms.profile.dto.PatientDTO;
import com.hms.profile.exception.HMSUException;

import java.util.List;

public interface
DoctorService
{
    public Long addDoctor(DoctorDTO doctorDTO) throws HMSUException;
    public DoctorDTO getDoctorById(Long id) throws HMSUException;
    public DoctorDTO updateDoctor(DoctorDTO doctorDTO) throws HMSUException;
    public  Boolean doctorExists (Long id ) throws HMSUException;

    public List<DoctorDropdown> getDoctorDropdowns() throws HMSUException;

    public List<DoctorDTO> getAllDoctors() throws HMSUException;

    public List<DoctorDropdown> getDoctorsById(List<Long>ids) throws HMSUException;
}
