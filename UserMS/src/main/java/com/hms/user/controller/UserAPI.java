package com.hms.user.controller;


import com.hms.user.Exception.HMSUException;
import com.hms.user.clients.Profile;
import com.hms.user.dto.LoginDTO;
import com.hms.user.dto.RegistrationCountsDTO;
import com.hms.user.dto.ResponseDTO;
import com.hms.user.dto.UserDTO;
import com.hms.user.jwt.JwtUtil;
import com.hms.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@Validated
@CrossOrigin


public class UserAPI
{
    @Autowired
    private UserService userService;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    @PostMapping("/register")
    public ResponseEntity<ResponseDTO> registerUser(@RequestBody @Valid UserDTO userDTO) throws HMSUException
    {
        userService.registerUser(userDTO);
        return new ResponseEntity<>(new ResponseDTO("Account Created"), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<String> longinUser(@RequestBody @Valid LoginDTO loginDTO ) throws HMSUException
    {
        try
        {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginDTO.getEmail(),loginDTO.getPassword()));
        }
        catch (AuthenticationException e)
        {
            throw new HMSUException("INVALID_CREDENTIALS");
        }

        final UserDetails userDetails=userDetailsService.loadUserByUsername(loginDTO.getEmail());
        final String jwt=jwtUtil.generateToken(userDetails);
        return  new ResponseEntity<>(jwt,HttpStatus.OK);

    }

    @GetMapping("/getProfile/{id}")
    public ResponseEntity<Long> getProfile(@PathVariable Long id) throws HMSUException {
        return new ResponseEntity<>(userService.getProfile(id), HttpStatus.OK);
    }

    @GetMapping("/test")
    public  ResponseEntity<String> test(){
        return new ResponseEntity<>("Test",HttpStatus.OK);
    }


    @GetMapping("/getRegistrationCounts")
    public ResponseEntity<RegistrationCountsDTO> getMonthlyRegistrationCounts() {

        return new ResponseEntity<>(
                userService.getMonthlyRegistrationCounts(),
                HttpStatus.OK
        );
    }
}
