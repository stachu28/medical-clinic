package com.github.stachu28.medical_clinic.exception;

public class PatientNotFoundException extends RuntimeException {
    public PatientNotFoundException(String email) {
        super("patient with email " + email + " does not exists");
    }
}