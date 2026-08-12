package com.hms.appointment.service;




import com.hms.appointment.clients.ProfileClient;
import com.hms.appointment.dto.*;
import com.hms.appointment.entity.Appointment;
import com.hms.appointment.exception.HMSUException;
import com.hms.appointment.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;


    @Autowired
    private  ApiService apiService;


    @Autowired
    private ProfileClient profileClient;



    @Override
    public void rescheduleAppointment(Long appointmentId, String newDateTime) throws HMSUException {

    }

    @Override
    public Long scheduleAppointment(AppointmentDTO appointmentDTO) throws HMSUException {

        Boolean doctorExists =
                profileClient.doctorExists(appointmentDTO.getDoctorId());

        if (doctorExists == null || !doctorExists) {
            throw new HMSUException("DOCTOR_NOT_FOUND");
        }

        Boolean patientExists =
                profileClient.patientExists(appointmentDTO.getPatientId());

        if (patientExists == null || !patientExists) {
            throw new HMSUException("PATIENT_NOT_FOUND");
        }

        appointmentDTO.setStatus(Status.SCHEDULED);

        return appointmentRepository
                .save(appointmentDTO.toEntity())
                .getId();
    }

    @Override
    public void cancelAppointment(Long appointmentId) throws HMSUException {

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new HMSUException("APPOINTMENT_NOT_FOUND"));

        if (appointment.getStatus().equals(Status.CANCELLED)) {
            throw new HMSUException("APPOINTMENT_ALREADY_CANCELLED");
        }

        appointment.setStatus(Status.CANCELLED);

        appointmentRepository.save(appointment);
    }

    @Override
    public void completeAppointment(Long appointmentId) throws HMSUException {

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new HMSUException("APPOINTMENT_NOT_FOUND"));

        appointment.setStatus(Status.COMPLETED);

        appointmentRepository.save(appointment);
    }

    @Override
    public AppointmentDTO getAppointmentDetails(Long appointmentId) throws HMSUException {

        return appointmentRepository
                .findById(appointmentId)
                .orElseThrow(() -> new HMSUException("APPOINTMENT_NOT_FOUND"))
                .toDTO();
    }

    @Override
    public AppointmentDetails getAppointmentDetailsWithName(Long appointmentId)
            throws HMSUException {

        AppointmentDTO appointmentDTO = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new HMSUException("APPOINTMENT_NOT_FOUND"))
                .toDTO();

        DoctorDTO doctorDTO = apiService
                .getDoctorById(appointmentDTO.getDoctorId())
                .block();

        PatientDTO patientDTO = apiService
                .getPatientById(appointmentDTO.getPatientId())
                .block();

        return new AppointmentDetails(
                appointmentDTO.getId(),
                appointmentDTO.getPatientId(),
                patientDTO.getName(),
                patientDTO.getEmail(),
                patientDTO.getPhone(),
                appointmentDTO.getDoctorId(),
                doctorDTO.getName(),
                appointmentDTO.getAppointmentTime(),
                appointmentDTO.getStatus(),
                appointmentDTO.getReason(),
                appointmentDTO.getNotes()
        );
    }

    @Override
    public List<AppointmentDetails> getAllAppointmentsByPatientId(Long patientId)
            throws HMSUException{

        return appointmentRepository.findAllByPatientId(patientId)
                .stream()
                .map(appointment -> {

                    DoctorDTO doctorDTO =
                            profileClient.getDoctorById(appointment.getDoctorId());

                    appointment.setDoctorName(doctorDTO.getName());

                    return appointment;
                })
                .toList();
    }

    @Override
    public List<AppointmentDetails> getAllAppointmentsByDoctorId(Long doctorId)
            throws HMSUException {

        return appointmentRepository.findAllByDoctorId(doctorId)
                .stream()
                .map(appointment -> {

                    PatientDTO patientDTO =
                            profileClient.getPatientById(appointment.getPatientId());

                    appointment.setPatientName(patientDTO.getName());
                    appointment.setPatientEmail(patientDTO.getEmail());
                    appointment.setPatientPhone(patientDTO.getPhone());

                    return appointment;
                })
                .toList();
    }

    @Override
    public List<MonthlyVisitDTO> getAppointmentCountByPatient(Long patientId) throws HMSUException {
        return appointmentRepository.countCurrentYearVisitsByPatient(patientId);
    }

    @Override
    public List<ReasonCountDTO> getReasonCountByPatient(Long patientId) {
        return appointmentRepository.countReasonsByPatientId(patientId);

    }

    @Override
    public List<MonthlyVisitDTO> getAppointmentCountByDoctor(Long doctorId)
            throws HMSUException {

        return appointmentRepository.countCurrentYearVisitsByDoctor(doctorId);
    }

    @Override
    public List<MonthlyVisitDTO> getAppointmentCounts()
            throws HMSUException {

        return appointmentRepository.countCurrentYearVisits();
    }



    @Override
    public List<ReasonCountDTO> getReasonCountByDoctor(Long doctorId) {
        return appointmentRepository.countReasonsByDoctorId(doctorId);
    }


    @Override
    public List<ReasonCountDTO> getReasonCount() {
        return appointmentRepository.countReasons();
    }





    @Override
    public List<AppointmentDetails> getTodaysAppointments() {

        LocalDate today = LocalDate.now();

        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);

        return appointmentRepository
                .findByAppointmentTimeBetween(startOfDay, endOfDay)
                .stream()
                .map(appointment -> {

                    DoctorDTO doctorDTO =
                            profileClient.getDoctorById(appointment.getDoctorId());

                    PatientDTO patientDTO =
                            profileClient.getPatientById(appointment.getPatientId());

                    return new AppointmentDetails(
                            appointment.getId(),
                            appointment.getPatientId(),
                            patientDTO.getName(),
                            patientDTO.getEmail(),
                            patientDTO.getPhone(),
                            appointment.getDoctorId(),
                            doctorDTO.getName(),
                            appointment.getAppointmentTime(),
                            appointment.getStatus(),
                            appointment.getReason(),
                            appointment.getNotes()
                    );
                })
                .toList();
    }

    @Override
    public List<AppointmentDetails> getAllAppointments() throws HMSUException {

        return appointmentRepository.findAll()
                .stream()
                .map(appointment -> {

                    DoctorDTO doctorDTO;
                    PatientDTO patientDTO;

                    try {
                        doctorDTO = profileClient.getDoctorById(appointment.getDoctorId());
                    } catch (Exception e) {
                        doctorDTO = new DoctorDTO();
                        doctorDTO.setName("Unknown Doctor");
                    }

                    try {
                        patientDTO = profileClient.getPatientById(appointment.getPatientId());
                    } catch (Exception e) {
                        patientDTO = new PatientDTO();
                        patientDTO.setName("Unknown Patient");
                    }

                    return new AppointmentDetails(
                            appointment.getId(),
                            appointment.getPatientId(),
                            patientDTO.getName(),
                            patientDTO.getEmail(),
                            patientDTO.getPhone(),
                            appointment.getDoctorId(),
                            doctorDTO.getName(),
                            appointment.getAppointmentTime(),
                            appointment.getStatus(),
                            appointment.getReason(),
                            appointment.getNotes()
                    );
                })
                .toList();
    }


}

