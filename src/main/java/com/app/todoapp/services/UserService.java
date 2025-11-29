package com.app.todoapp.services;

import com.app.todoapp.dtos.LoginResponse;
import com.app.todoapp.models.User;
import com.app.todoapp.models.VerificationToken;
import com.app.todoapp.repositories.UserRepository;
import com.app.todoapp.repositories.VerificationTokenRepository;
import com.app.todoapp.security.CustomUserDetails;
import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.security.auth.login.LoginContext;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final VerificationTokenRepository verificationTokenRepository;
    private final MailService mailService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public User register(User user) throws MessagingException {
        Optional<User> newUser = userRepository.findByUsername(user.getUsername());
        if (newUser.isPresent()) {
            throw new IllegalArgumentException("User already exists");
        } else {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            String token = UUID.randomUUID().toString();
            VerificationToken verificationToken = VerificationToken.builder()
                    .token(token)
                    .user(user)
                    .build();
            userRepository.save(user);
            verificationTokenRepository.save(verificationToken);

            String link = "http://localhost:8080/auth/verify?token=" + token;
            mailService.sendHtmlMail(user.getEmail(),"Verify your Email",
                    "<h1>Email verification<h1/> " +
                            "<p>Hello " + user.getUsername() + ", your account " +
                            "has been created successfully, please verify your account " +
                            "using the link below<p/>" +
                            "<a href=\"" + link + "\" >Verify my email<a/>");
        }
        return user;
    }

    public LoginResponse login(String username, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
        );
        if (authentication.isAuthenticated()) {
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            return LoginResponse.builder().id(userDetails.getId())
                    .username(userDetails.getUsername())
                    .token(jwtService.generateToken(userDetails.getUsername()))
                    .build();
        }
        return null;
    }
}
