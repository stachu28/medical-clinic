package com.github.stachu28.medical_clinic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasswordChangeCommand(
        @NotBlank(message = "password is required")
        @Size(min = 8, message = "password must be at least 8 characters long")
        String password
) {

    @Override
    public String toString() {
        return "PasswordChangeCommand[password=***]";
    }
}