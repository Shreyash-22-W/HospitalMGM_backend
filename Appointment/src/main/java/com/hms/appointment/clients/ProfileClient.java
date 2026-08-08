package com.hms.appointment.clients;

import com.hms.appointment.config.FeignClientInterceptor;
import com.hms.appointment.dto.DoctorDTO;
import com.hms.appointment.dto.DoctorName;
import com.hms.appointment.dto.PatientDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(
        name = "ProfileMS",
        configuration = FeignClientInterceptor.class
)
public interface ProfileClient {

    @GetMapping("/profile/doctor/exists/{id}")
    Boolean doctorExists(@PathVariable("id") Long id);

    @GetMapping("/profile/patient/exists/{id}")
    Boolean patientExists(@PathVariable("id") Long id);

    @GetMapping("/profile/patient/get/{id}")
    PatientDTO getPatientById(@PathVariable("id") Long id);

    @GetMapping("/profile/doctor/get/{id}")
    DoctorDTO getDoctorById(@PathVariable("id") Long id);

    @GetMapping("/profile/doctor/getDoctorsById")
    List<DoctorName> getDoctorsById(@RequestParam List<Long> ids);


    @GetMapping("/profile/patient/getPatientsById")
    List<DoctorName> getPatientsById(@RequestParam List<Long> ids);
}



//package com.hms.appointment.clients;
//
//import com.hms.appointment.config.FeignClientInterceptor;
//import org.springframework.cloud.openfeign.FeignClient;
//
//
//
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PathVariable;
//
//@FeignClient(name="ProfileMS", configuration = FeignClientInterceptor.class)
//public interface ProfileClient
//{
//    @GetMapping("profile/doctor/exists/{id}")
//    Boolean doctorExists(@PathVariable("id") Long id);
//
//    @GetMapping("profile/patient/exists/{id}")
//    Boolean patientExists(@PathVariable("id") Long id);
//
//    @GetMapping("profile/patient/get/{id}")
//    Boolean getPatientById(@PathVariable("id") Long id);
//
//    @GetMapping("profile/doctor/get/{id}")
//    Boolean getDoctorById(@PathVariable("id") Long id);
//
//}