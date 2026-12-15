package com.github.stachu28.medical_clinic.repository;

import com.github.stachu28.medical_clinic.model.Patient;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class InMemoryPatientRepository implements PatientRepository {
    private final Map<String, Patient> patients = new LinkedHashMap<>();

    @Override
    public synchronized List<Patient> findAll() {
        return List.copyOf(patients.values());
    }

    @Override
    public synchronized Optional<Patient> findByEmail(String email) {
        return Optional.ofNullable(patients.get(email));
    }

    @Override
    public synchronized Patient addNew(Patient patient) {
        patients.put(patient.getEmail(), patient);
        return patient;
    }

    @Override
    public synchronized void deleteByEmail(String email) {
        patients.remove(email);
    }

    @Override
    public synchronized Patient editByEmail(String email, Patient newData) {
        patients.replace(email, newData);
        return newData;
    }
}