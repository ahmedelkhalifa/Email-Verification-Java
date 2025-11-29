package com.app.todoapp.dtos;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RegisterResponse {
    public Long id;
    public String username;
    public String email;
    public String password;
    public boolean enabled;
    public LocalDateTime createdAt;
}
