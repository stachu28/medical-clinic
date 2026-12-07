package com.github.stachu28.medical_clinic.service;

import com.github.stachu28.medical_clinic.exception.InvalidPasswordException;
import com.github.stachu28.medical_clinic.exception.PatientAlreadyExistsException;
import com.github.stachu28.medical_clinic.exception.PatientNotFoundException;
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

    public Patient getByEmail(String email) {
        return patientRepository.findByEmail(email)
                .orElseThrow(() -> new PatientNotFoundException(email));
    }

    public void deleteByEmail(String email) {
        getByEmail(email);
        patientRepository.deleteByEmail(email);
    }

    public Patient editByEmail(String email, Patient newData) {
        getByEmail(email);
        if (!email.equals(newData.getEmail()) && patientRepository.findByEmail(newData.getEmail()).isPresent()) {
            throw new PatientAlreadyExistsException(newData.getEmail());
        }
        patientRepository.deleteByEmail(email);
        return patientRepository.addNew(newData);
    }

    public Patient changePassword(String email, String newPassword) {
        if (newPassword == null || newPassword.isBlank()) {
            throw new InvalidPasswordException();
        }
        Patient patient = getByEmail(email);
        patient.setPassword(newPassword);
        return patient;
    }
}