package com.github.stachu28.medical_clinic.service;

import com.github.stachu28.medical_clinic.dto.PasswordChangeCommand;
import com.github.stachu28.medical_clinic.dto.PatientCreateCommand;
import com.github.stachu28.medical_clinic.dto.PatientDto;
import com.github.stachu28.medical_clinic.dto.PatientUpdateCommand;
import com.github.stachu28.medical_clinic.exception.PatientAlreadyExistsException;
import com.github.stachu28.medical_clinic.exception.PatientNotFoundException;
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

    public PatientDto add(PatientCreateCommand command) {
        if (patientRepository.findByEmail(command.email()).isPresent()) {
            throw new PatientAlreadyExistsException(command.email());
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
        return patientMapper.toDto(patientRepository.addNew(patient));
    }

    public PatientDto getByEmail(String email) {
        return patientMapper.toDto(findPatient(email));
    }

    public void deleteByEmail(String email) {
        findPatient(email);
        patientRepository.deleteByEmail(email);
    }

    public PatientDto editByEmail(String email, PatientUpdateCommand command) {
        Patient patient = findPatient(email);
        patientMapper.update(command, patient);
        return patientMapper.toDto(patient);
    }

    public PatientDto changePassword(String email, PasswordChangeCommand command) {
        Patient patient = findPatient(email);
        patient.changePassword(command.password());
        return patientMapper.toDto(patient);
    }

    private Patient findPatient(String email) {
        return patientRepository.findByEmail(email)
                .orElseThrow(() -> new PatientNotFoundException(email));
    }
}