package com.github.stachu28.medical_clinic.dto;

import java.time.LocalDate;

public record PatientDto(String email, String firstName, String lastName, String phoneNumber, LocalDate birthday) {
}