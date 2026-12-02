package com.github.stachu28.medical_clinic.exception;

public class PatientAlreadyExistsException extends RuntimeException {
    public PatientAlreadyExistsException(String email) {
        super("patient with email " + email + " already exists");
    }
}