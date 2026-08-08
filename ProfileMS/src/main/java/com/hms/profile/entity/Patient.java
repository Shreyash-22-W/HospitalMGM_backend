package com.hms.profile.entity;


import com.hms.profile.dto.PatientDTO;
import com.hms.profile.entity.Patient;
import com.hms.profile.dto.BloodGroup;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity

public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @Column(unique = true)
    private String email;
    private LocalDate dob;
    private Long profilePictureId;
    private String phone;
    private String address;

    @Column(unique = true)
    private String aadharNo;
    private BloodGroup bloodGroup;
    private String allergies;
    private String chronicDisease;



    public PatientDTO toDTO() {

        return new PatientDTO(
                this.id,
                this.name,
                this.email,
                this.profilePictureId,
                this.dob,
                this.phone,
                this.address,
                this.aadharNo,
                this.bloodGroup,
                this.allergies,
                this.chronicDisease
        );
    }









}
