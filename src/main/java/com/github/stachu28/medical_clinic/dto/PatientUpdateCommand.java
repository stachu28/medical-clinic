package com.github.stachu28.medical_clinic.dto;

import java.time.LocalDate;

public record PatientUpdateCommand(String firstName, String lastName,
                                   String phoneNumber, LocalDate birthday) {
}