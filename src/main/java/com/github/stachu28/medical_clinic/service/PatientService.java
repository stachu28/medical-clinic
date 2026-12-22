package com.github.stachu28.medical_clinic.service;

import com.github.stachu28.medical_clinic.dto.PasswordChangeCommand;
import com.github.stachu28.medical_clinic.dto.PatientCreateCommand;
import com.github.stachu28.medical_clinic.dto.PatientDto;
import com.github.stachu28.medical_clinic.dto.PatientUpdateCommand;
import com.github.stachu28.medical_clinic.exception.MedicalClinicError;
import com.github.stachu28.medical_clinic.exception.MedicalClinicException;
import com.github.stachu28.medical_clinic.mapper.PatientMapper;
import com.github.stachu28.medical_clinic.model.Patient;
import com.github.stachu28.medical_clinic.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientService {
    private final PatientRepository patientRepository;
    private final PatientMapper patientMapper;

    public List<PatientDto> getAll() {
        return patientMapper.toDto(patientRepository.findAll());
    }

    public synchronized PatientDto add(PatientCreateCommand command) {
        if (patientRepository.existsByEmail(command.email())) {
            throw new MedicalClinicException(MedicalClinicError.PATIENT_ALREADY_EXISTS, "patient with email "
                    + command.email() + " already exists");
        }
        Patient patient = Patient.builder()
                .email(command.email())
                .password(command.password())
                .idCardNo(command.idCardNo())
                .firstName(command.firstName())
                .lastName(command.lastName())
                .phoneNumber(command.phoneNumber())
                .birthday(command.birthday())
                .build();
        return patientMapper.toDto(patientRepository.save(patient));
    }

    public synchronized PatientDto getByEmail(String email) {
        return patientMapper.toDto(findPatient(email));
    }

    public synchronized void deleteByEmail(String email) {
        Patient patient = findPatient(email);
        patientRepository.delete(patient);
    }

    public synchronized PatientDto editByEmail(String email, PatientUpdateCommand command) {
        Patient patient = findPatient(email);
        patientMapper.update(command, patient);
        return patientMapper.toDto(patientRepository.save(patient));
    }

    public synchronized PatientDto changePassword(String email, PasswordChangeCommand command) {
        Patient patient = findPatient(email);
        patient.changePassword(command.password());
        return patientMapper.toDto(patientRepository.save(patient));
    }

    private synchronized Patient findPatient(String email) {
        return patientRepository.findByEmail(email)
                .orElseThrow(() -> new MedicalClinicException(MedicalClinicError.PATIENT_NOT_FOUND, "patient with " +
                        "email " + email + " does not exist"));
    }
}