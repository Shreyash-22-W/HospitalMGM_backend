package com.hms.user.service;


import com.hms.user.Exception.HMSUException;
import com.hms.user.clients.Profile;
import com.hms.user.clients.ProfileClient;
import com.hms.user.dto.MonthlyRoleCountDTO;
import com.hms.user.dto.RegistrationCountsDTO;
import com.hms.user.dto.Roles;
import com.hms.user.dto.UserDTO;
import com.hms.user.entity.User;
import com.hms.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service("userService")
@Transactional
public class UserServiceImpl implements UserService
{
    @Autowired
    private UserRepository userRepository;


    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ProfileClient profileClient;

    @Override
    public void registerUser(UserDTO userDTO) throws HMSUException {

        Optional<User> opt = userRepository.findByEmail(userDTO.getEmail());

        if (opt.isPresent()) {
            throw new HMSUException("USER_ALREADY_EXISTS");
        }

        userDTO.setPassword(passwordEncoder.encode(userDTO.getPassword()));

        Long profileId = null;

        if(userDTO.getRole().equals(Roles.DOCTOR))
        {
            profileId=profileClient.addDoctor(userDTO);
        }
        else if (userDTO.getRole().equals(Roles.PATIENT))
            profileId=profileClient.addPatient(userDTO);

        userDTO.setProfileId(profileId);

        userRepository.save(userDTO.toEntity());
    }


    @Override
    public UserDTO loginUser(UserDTO userDTO) throws HMSUException {
        User user = userRepository.findByEmail(userDTO.getEmail()).orElseThrow(()->new HMSUException("USER_NOT_FOUND"));

        if(!passwordEncoder.matches(userDTO.getPassword(),user.getPassword()))
        {
            throw  new HMSUException("INVALID_CREDENTIALS");
        }
          user.setPassword(null);
        return  user.toDTO();
    }

    @Override
    public UserDTO getUserById(Long id) throws HMSUException {
        return  userRepository.findById(id).orElseThrow(()->new HMSUException("USER_NOT_FOUND")).toDTO();
    }

    @Override
    public void updateUser(UserDTO userDTO)
    {

    }


    @Override
    public UserDTO getUser(String email) throws HMSUException  {
        return userRepository.findByEmail(email).orElseThrow(()->new HMSUException("USER_NOT_FOUND")).toDTO();
    }

//    @Override
//    public Long getProfile(Long id) throws HMSUException {
//
//        User user = userRepository.findById(id)
//                .orElseThrow(() -> new HMSUException("USER_NOT_FOUND"));
//
//        if (user.getRole().equals(Roles.DOCTOR)) {
//            return profileClient.getDoctor(id);
//        } else if (user.getRole().equals(Roles.PATIENT)) {
//            return profileClient.getPatient(id);
//        }
//
//        throw new HMSUException("INVALID_USER_ROLE");
//    }


    @Override
    public Long getProfile(Long id) throws HMSUException {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new HMSUException("USER_NOT_FOUND"));

        if (user.getRole().equals(Roles.DOCTOR)) {
            return profileClient.getDoctor(user.getProfileId());

        } else if (user.getRole().equals(Roles.PATIENT)) {
            return profileClient.getPatient(user.getProfileId());
        }

        throw new HMSUException("INVALID_USER_ROLE");
    }

    @Override
    public RegistrationCountsDTO getMonthlyRegistrationCounts() {

        List<MonthlyRoleCountDTO> doctorCounts =
                userRepository.countRegistrationsByRoleGroupedByMonth(Roles.DOCTOR);

        List<MonthlyRoleCountDTO> patientCounts =
                userRepository.countRegistrationsByRoleGroupedByMonth(Roles.PATIENT);

        return new RegistrationCountsDTO(
                doctorCounts,
                patientCounts
        );
    }
}
