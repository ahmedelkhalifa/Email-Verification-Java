package com.app.todoapp.controllers;

import com.app.todoapp.dtos.LoginRequest;
import com.app.todoapp.dtos.LoginResponse;
import com.app.todoapp.dtos.RegisterRequest;
import com.app.todoapp.dtos.RegisterResponse;
import com.app.todoapp.mappers.UserMapper;
import com.app.todoapp.models.User;
import com.app.todoapp.models.VerificationToken;
import com.app.todoapp.repositories.UserRepository;
import com.app.todoapp.repositories.VerificationTokenRepository;
import com.app.todoapp.security.CustomUserDetails;
import com.app.todoapp.services.UserService;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserMapper userMapper;
    private final UserService userService;
    private final UserRepository userRepository;
    private final VerificationTokenRepository verificationTokenRepository;

    @PostMapping("/signup")
    public ResponseEntity<RegisterResponse> register(@RequestBody RegisterRequest registerRequest) throws MessagingException {
        User user = userMapper.toEntity(registerRequest);
        System.out.println("Registering user: " + user.getUsername() + " with email: " + user.getEmail());
        User registeredUser = userService.register(user);
        return new ResponseEntity(userMapper.toRegisterResponse(registeredUser), HttpStatus.CREATED);
    }

    @GetMapping("/verify")
    public ResponseEntity<String> verifyEmail(@RequestParam String token) throws MessagingException {
        VerificationToken verificationToken = verificationTokenRepository.findByToken(token);
        if (verificationToken == null) {
            return new ResponseEntity("Token is not valid",HttpStatus.BAD_REQUEST);
        }
        if (verificationToken.expired()) {
            return new ResponseEntity("Token has expired",HttpStatus.BAD_REQUEST);
        }

        User user = verificationToken.getUser();
        user.setEnabled(true);
        userRepository.save(user);
        verificationTokenRepository.delete(verificationToken);
        return new ResponseEntity("Token has been verified",HttpStatus.OK);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        LoginResponse loginResponse = userService.login(loginRequest.getUsername(), loginRequest.getPassword());
        return new ResponseEntity(loginResponse, HttpStatus.OK);
    }

}
