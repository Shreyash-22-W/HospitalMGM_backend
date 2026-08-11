package com.hms.profile.controller;


import com.hms.profile.dto.DoctorDropdown;
import com.hms.profile.dto.PatientDTO;
import com.hms.profile.exception.HMSUException;
import com.hms.profile.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin  // remove at time of deployment
@RequestMapping("/profile/patient")
@Valid
public class PatientAPI
{
    @Autowired
    private PatientService patientService;


    @PostMapping("/add")
    public ResponseEntity<Long> addPatient (@RequestBody PatientDTO patientDTO) throws HMSUException {

        return new ResponseEntity<>(patientService.addPatient(patientDTO), HttpStatus.CREATED);

    }

    @GetMapping("/get/{id}")
    public ResponseEntity<PatientDTO> getPatientById (@PathVariable Long id) throws HMSUException {

        return new ResponseEntity<>(patientService.getPatientById(id), HttpStatus.CREATED);

    }

    @PutMapping("/update")
    public ResponseEntity<PatientDTO> updatePatient(@RequestBody PatientDTO patientDTO)
            throws HMSUException {

        return new ResponseEntity<>(
                patientService.updatePatient(patientDTO),
                HttpStatus.OK
        );
    }




    @GetMapping("/exists/{id}")
    public ResponseEntity<Boolean> patientExists(@PathVariable Long id) throws HMSUException {

        return new ResponseEntity<>(
                patientService.patientExists(id),
                HttpStatus.OK
        );
    }



    @GetMapping("/getPatientsById")
    public ResponseEntity<List<DoctorDropdown>> getPatientsById(
            @RequestParam List<Long> ids)
            throws HMSUException {

        return new ResponseEntity<>(
                patientService.getPatientById(ids),
                HttpStatus.OK
        );
    }

    @GetMapping("/getProfileId/{id}")
    public ResponseEntity<Long> getProfileId(@PathVariable Long id) throws HMSUException {
        return new ResponseEntity<>(
                patientService.getPatientById(id).getProfilePictureId(),
                HttpStatus.OK
        );
    }

    @GetMapping("/getAll")
    public ResponseEntity<List<PatientDTO>> getAllPatients()
            throws HMSUException {

        return new ResponseEntity<>(
                patientService.getAllPatients(),
                HttpStatus.OK
        );
    }


}
