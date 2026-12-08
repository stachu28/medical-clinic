package com.github.stachu28.medical_clinic.dto;

import java.time.LocalDate;

public record PatientCreateCommand(String email, String password, String idCardNo,
                                   String firstName, String lastName,
                                   String phoneNumber, LocalDate birthday) {
    @Override
    public String toString() {
        return "PatientCreateCommand[email=" + email + ", firstName=" + firstName
                + ", lastName=" + lastName + ", phoneNumber=" + phoneNumber
                + ", birthday=" + birthday + "]";
    }
}