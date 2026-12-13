package com.github.stachu28.medical_clinic.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record PatientCreateCommand(
        @NotBlank(message = "email is required")
        @Email(message = "email must be a valid address")
        String email,
        @NotBlank(message = "password is required")
        @Size(min = 8, message = "password must be at least 8 characters long")
        String password,
        @NotBlank(message = "id card number is required")
        @Pattern(regexp = "[A-Z]{3}\\d{6}", message = "id card number must be 3 letters and 6 digits")
        String idCardNo,
        @NotBlank(message = "first name is required")
        String firstName,
        @NotBlank(message = "last name is required")
        String lastName,
        @NotBlank(message = "phone number is required")
        @Pattern(regexp = "\\d{9}", message = "phone number must have 9 digits")
        String phoneNumber,
        @NotNull(message = "birthday is required")
        @Past(message = "birthday must be in the past")
        LocalDate birthday) {
    @Override
    public String toString() {
        return "PatientCreateCommand[email=" + email + ", firstName=" + firstName
                + ", lastName=" + lastName + ", phoneNumber=" + phoneNumber
                + ", birthday=" + birthday + "]";
    }
}