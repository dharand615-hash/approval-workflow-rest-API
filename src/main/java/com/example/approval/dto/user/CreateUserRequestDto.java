package com.example.approval.dto.user;
import com.example.approval.model.enums.Role;
import jakarta.validation.constraints.*;
public record CreateUserRequestDto(@NotBlank @Size(max=100) String name, @NotBlank @Email @Size(max=180) String email, @NotNull Role role) {}