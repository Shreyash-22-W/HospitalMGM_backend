package com.hms.user.service;

import com.hms.user.Exception.HMSUException;
import com.hms.user.dto.UserDTO;

public interface UserService
{

    public void registerUser(UserDTO userDTO) throws HMSUException;
    public UserDTO loginUser(UserDTO userDTO) throws HMSUException;
    public UserDTO getUserById(Long id) throws HMSUException;
    public void updateUser(UserDTO userDTO);

    public UserDTO getUser (String email) throws HMSUException;


}
