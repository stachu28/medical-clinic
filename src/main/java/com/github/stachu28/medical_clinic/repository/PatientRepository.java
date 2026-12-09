package com.github.stachu28.medical_clinic.repository;

import com.github.stachu28.medical_clinic.model.Patient;

import java.util.List;
import java.util.Optional;

public interface PatientRepository {
    List<Patient> findAll();

    Optional<Patient> findByEmail(String email);

    Patient addNew(Patient patient);

    void deleteByEmail(String email);

    Patient editByEmail(String email, Patient newData);
}