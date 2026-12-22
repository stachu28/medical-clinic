package com.github.stachu28.medical_clinic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record PatientUpdateCommand(@NotBlank(message = "first name is required")
                                   String firstName,
                                   @NotBlank(message = "last name is required")
                                   String lastName,
                                   @NotBlank(message = "phone number is required")
                                   @Pattern(regexp = "\\d{9}", message = "phone number must have 9 digits")
                                   String phoneNumber,
                                   @NotNull(message = "birthday is required")
                                   @Past(message = "birthday must be in the past")
                                   LocalDate birthday
) {
}