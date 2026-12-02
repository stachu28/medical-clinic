package com.github.stachu28.medical_clinic.service;

import com.github.stachu28.medical_clinic.exception.PatientAlreadyExistsException;
import com.github.stachu28.medical_clinic.model.Patient;
import com.github.stachu28.medical_clinic.repository.PatientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private PatientService patientService;

    private Patient patient(String email) {
        Patient p = new Patient();
        p.setEmail(email);
        return p;
    }

    @Test
    void getAllShouldReturnPatientsFromRepository() {
        List<Patient> patients = List.of(patient("anna@example.com"), patient("jan@example.com"));
        when(patientRepository.findAll()).thenReturn(patients);

        assertThat(patientService.getAll()).isEqualTo(patients);
    }

    @Test
    void addShouldSavePatientWhenEmailIsFree() {
        Patient anna = patient("anna@example.com");
        when(patientRepository.findByEmail("anna@example.com")).thenReturn(Optional.empty());
        when(patientRepository.addNew(anna)).thenReturn(anna);

        assertThat(patientService.add(anna)).isSameAs(anna);
        verify(patientRepository).addNew(anna);
    }

    @Test
    void addShouldThrowAndNotSaveWhenEmailAlreadyExists() {
        Patient duplicate = patient("anna@example.com");
        when(patientRepository.findByEmail("anna@example.com"))
                .thenReturn(Optional.of(patient("anna@example.com")));

        assertThatThrownBy(() -> patientService.add(duplicate))
                .isInstanceOf(PatientAlreadyExistsException.class)
                .hasMessage("patient with email anna@example.com already exists");

        verify(patientRepository, never()).addNew(any());
    }
}