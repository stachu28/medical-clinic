package com.github.stachu28.medical_clinic.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum MedicalClinicError {
    PATIENT_NOT_FOUND(HttpStatus.NOT_FOUND),
    PATIENT_ALREADY_EXISTS(HttpStatus.CONFLICT),
    INVALID_PASSWORD(HttpStatus.BAD_REQUEST);

    private final HttpStatus status;
}