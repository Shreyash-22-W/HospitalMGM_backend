package com.hms.user.entity;

import com.hms.user.dto.Roles;
import com.hms.user.dto.UserDTO;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @Column(unique = true)
    private String email;
    private String password;

    private Roles role;
    private Long profileId;

    @Column(updatable = false)
    private LocalDateTime createdAt;
    private LocalDateTime updateAt;


    public UserDTO toDTO()
    {
        return  new UserDTO(this.id,this.name,this.email,this.password,this.role,this.profileId,this.createdAt, this.updateAt);
    }

    @PrePersist
    protected void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updateAt = now;
    }

    @PreUpdate
    protected void preUpdate() {
        this.updateAt = LocalDateTime.now();
    }




}
