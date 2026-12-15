package com.github.stachu28.medical_clinic.exception;

import lombok.Getter;

@Getter
public class MedicalClinicException extends RuntimeException {
    private final MedicalClinicError error;

    public MedicalClinicException(MedicalClinicError error, String message) {
        super(message);
        this.error = error;
    }
}