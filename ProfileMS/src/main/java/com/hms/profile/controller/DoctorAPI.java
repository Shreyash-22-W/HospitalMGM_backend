package com.hms.profile.controller;


import com.hms.profile.dto.DoctorDTO;
import com.hms.profile.dto.DoctorDropdown;
import com.hms.profile.exception.HMSUException;
import com.hms.profile.service.DoctorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin  // remove at time of deployment
@RequestMapping("/profile/doctor")
@Valid
public class DoctorAPI
{
    @Autowired
    private DoctorService doctorService ;


    @PostMapping("/add")
    public ResponseEntity<Long> addDoctor (@RequestBody DoctorDTO doctorDTO) throws HMSUException {

        return new ResponseEntity<>(doctorService.addDoctor(doctorDTO), HttpStatus.CREATED);
    }


    @GetMapping("/get/{id}")
    public ResponseEntity<DoctorDTO> getPatientById(@PathVariable Long id)
            throws HMSUException {

        return ResponseEntity.ok(
                doctorService.getDoctorById(id)
        );
    }

    @PutMapping("/update")
    public ResponseEntity<DoctorDTO> updateDoctor(@RequestBody DoctorDTO doctorDTO)
            throws HMSUException {

        return new ResponseEntity<>(
                doctorService.updateDoctor(doctorDTO),
                HttpStatus.OK
        );

    }
    @GetMapping("/exists/{id}")
    public ResponseEntity<Boolean> doctorExists(@PathVariable Long id) throws HMSUException {

        return new ResponseEntity<>(
                doctorService.doctorExists(id),
                HttpStatus.OK
        );
    }

    @GetMapping("/dropdowns")
    public ResponseEntity<List<DoctorDropdown>>
    getDoctorDropdowns() throws HMSUException {
        return new ResponseEntity<>(
                doctorService.getDoctorDropdowns(),
                HttpStatus.OK
        );
    }

    @GetMapping("/getAll")
    public ResponseEntity<List<DoctorDTO>> getAllDoctors() throws HMSUException {
        return new ResponseEntity<>(doctorService.getAllDoctors(), HttpStatus.OK);
    }




    @GetMapping("/getDoctorsById")
    public ResponseEntity<List<DoctorDropdown>> getDoctorsById(
            @RequestParam List<Long> ids) throws HMSUException {

        return new ResponseEntity<>(
                doctorService.getDoctorsById(ids),
                HttpStatus.OK
        );
    }

    @GetMapping("/getProfileId/{id}")
    public ResponseEntity<Long> getProfileId(@PathVariable Long id) throws HMSUException {
        return new ResponseEntity<>(
                doctorService.getDoctorById(id).getProfilePictureId(),
                HttpStatus.OK
        );
    }
}

