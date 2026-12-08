package com.github.stachu28.medical_clinic.service;

import com.github.stachu28.medical_clinic.dto.PasswordChangeCommand;
import com.github.stachu28.medical_clinic.dto.PatientCreateCommand;
import com.github.stachu28.medical_clinic.dto.PatientDto;
import com.github.stachu28.medical_clinic.dto.PatientUpdateCommand;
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

    public List<PatientDto> getAll() {
        return patientRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    public PatientDto add(PatientCreateCommand command) {
        if (patientRepository.findByEmail(command.email()).isPresent()) {
            throw new PatientAlreadyExistsException(command.email());
        }
        Patient patient = new Patient(command.email(), command.password(), command.idCardNo(),
                command.firstName(), command.lastName(), command.phoneNumber(), command.birthday());
        return toDto(patientRepository.addNew(patient));
    }

    public PatientDto getByEmail(String email) {
        return toDto(findPatient(email));
    }

    public void deleteByEmail(String email) {
        findPatient(email);
        patientRepository.deleteByEmail(email);
    }

    public PatientDto editByEmail(String email, PatientUpdateCommand command) {
        Patient patient = findPatient(email);
        patient.setFirstName(command.firstName());
        patient.setLastName(command.lastName());
        patient.setPhoneNumber(command.phoneNumber());
        patient.setBirthday(command.birthday());
        return toDto(patient);
    }

    public PatientDto changePassword(String email, PasswordChangeCommand command) {
        Patient patient = findPatient(email);
        patient.changePassword(command.password());
        return toDto(patient);
    }

    private Patient findPatient(String email) {
        return patientRepository.findByEmail(email)
                .orElseThrow(() -> new PatientNotFoundException(email));
    }

    private PatientDto toDto(Patient patient) {
        return new PatientDto(patient.getEmail(), patient.getFirstName(), patient.getLastName(),
                patient.getPhoneNumber(), patient.getBirthday());
    }
}