package com.github.stachu28.medical_clinic.service;

import com.github.stachu28.medical_clinic.exception.PatientAlreadyExistsException;
import com.github.stachu28.medical_clinic.model.Patient;
import com.github.stachu28.medical_clinic.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientService {
    private final PatientRepository patientRepository;

    public List<Patient> getAll() {
        return patientRepository.findAll();
    }

    public Patient add(Patient patient) {
        if (patientRepository.findByEmail(patient.getEmail()).isPresent()) {
            throw new PatientAlreadyExistsException(patient.getEmail());
        }
        return patientRepository.addNew(patient);
    }
}