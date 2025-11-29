package com.app.todoapp.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RegisterRequest {
    @NotBlank(message = "Username is required")
    @Size(min = 2, max = 50, message = "username should be between {min} and {max} characters")
    private String username;
    @NotBlank(message = "Email is required")
    private String email;
    @Size(min = 8, message = "password should be minimun {min} characters")
    private String password;
}
