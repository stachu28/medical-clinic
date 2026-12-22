package com.github.stachu28.medical_clinic.service;

import com.github.stachu28.medical_clinic.dto.PasswordChangeCommand;
import com.github.stachu28.medical_clinic.dto.PatientCreateCommand;
import com.github.stachu28.medical_clinic.dto.PatientDto;
import com.github.stachu28.medical_clinic.dto.PatientUpdateCommand;
import com.github.stachu28.medical_clinic.exception.MedicalClinicError;
import com.github.stachu28.medical_clinic.exception.MedicalClinicException;
import com.github.stachu28.medical_clinic.mapper.PatientMapper;
import com.github.stachu28.medical_clinic.mapper.PatientMapperImpl;
import com.github.stachu28.medical_clinic.model.Patient;
import com.github.stachu28.medical_clinic.repository.PatientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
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
    @Spy
    private PatientMapper patientMapper = new PatientMapperImpl();

    @InjectMocks
    private PatientService patientService;

    private Patient anna() {
        return new Patient("anna@example.com", "Tajne#2026", "ABC123456",
                "Anna", "Nowak", "600100200", LocalDate.of(1990, 5, 12));
    }

    private PatientCreateCommand annaCommand(String password) {
        return new PatientCreateCommand("anna@example.com", password, "ABC123456",
                "Anna", "Nowak", "600100200", LocalDate.of(1990, 5, 12));
    }

    @Test
    void getAllShouldReturnPatientsAsDto() {
        when(patientRepository.findAll()).thenReturn(List.of(anna()));

        assertThat(patientService.getAll()).containsExactly(
                new PatientDto("anna@example.com", "Anna", "Nowak", "600100200", LocalDate.of(1990, 5, 12)));
    }

    @Test
    void addShouldSavePatientWhenEmailIsFree() {
        when(patientRepository.existsByEmail("anna@example.com")).thenReturn(false);
        when(patientRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        PatientDto result = patientService.add(annaCommand("Tajne#2026"));

        assertThat(result.email()).isEqualTo("anna@example.com");
        verify(patientRepository).save(any());
    }

    @Test
    void addShouldThrowAndNotSaveWhenEmailAlreadyExists() {
        when(patientRepository.existsByEmail("anna@example.com")).thenReturn(true);

        assertThatThrownBy(() -> patientService.add(annaCommand("Tajne#2026")))
                .isInstanceOf(MedicalClinicException.class)
                .hasFieldOrPropertyWithValue("error", MedicalClinicError.PATIENT_ALREADY_EXISTS)
                .hasMessage("patient with email anna@example.com already exists");

        verify(patientRepository, never()).save(any());
    }

    @Test
    void addShouldThrowAndNotSaveWhenPasswordIsBlank() {
        when(patientRepository.existsByEmail("anna@example.com")).thenReturn(false);

        assertThatThrownBy(() -> patientService.add(annaCommand("   ")))
                .isInstanceOf(MedicalClinicException.class)
                .hasFieldOrPropertyWithValue("error", MedicalClinicError.INVALID_PASSWORD);

        verify(patientRepository, never()).save(any());
    }

    @Test
    void getByEmailShouldReturnDtoWhenExists() {
        when(patientRepository.findByEmail("anna@example.com")).thenReturn(Optional.of(anna()));

        assertThat(patientService.getByEmail("anna@example.com").lastName()).isEqualTo("Nowak");
    }

    @Test
    void getByEmailShouldThrowWhenPatientDoesNotExist() {
        when(patientRepository.findByEmail("nikt@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> patientService.getByEmail("nikt@example.com"))
                .isInstanceOf(MedicalClinicException.class)
                .hasFieldOrPropertyWithValue("error", MedicalClinicError.PATIENT_NOT_FOUND)
                .hasMessage("patient with email nikt@example.com does not exist");
    }

    @Test
    void deleteByEmailShouldDeleteWhenPatientExists() {
        Patient anna = anna();
        when(patientRepository.findByEmail("anna@example.com")).thenReturn(Optional.of(anna));

        patientService.deleteByEmail("anna@example.com");

        verify(patientRepository).delete(anna);
    }

    @Test
    void deleteByEmailShouldThrowAndNotDeleteWhenPatientDoesNotExist() {
        when(patientRepository.findByEmail("nikt@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> patientService.deleteByEmail("nikt@example.com"))
                .isInstanceOf(MedicalClinicException.class)
                .hasFieldOrPropertyWithValue("error", MedicalClinicError.PATIENT_NOT_FOUND);

        verify(patientRepository, never()).delete(any());
    }

    @Test
    void editByEmailShouldChangeDataAndKeepPassword() {
        Patient anna = anna();
        when(patientRepository.findByEmail("anna@example.com")).thenReturn(Optional.of(anna));
        when(patientRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        PatientUpdateCommand command = new PatientUpdateCommand("Anna", "Kowalska",
                "700800900", LocalDate.of(1991, 1, 1));

        PatientDto result = patientService.editByEmail("anna@example.com", command);

        assertThat(result.lastName()).isEqualTo("Kowalska");
        assertThat(result.phoneNumber()).isEqualTo("700800900");
        assertThat(anna.getPassword()).isEqualTo("Tajne#2026");
        assertThat(anna.getIdCardNo()).isEqualTo("ABC123456");
        verify(patientRepository).save(anna);
    }

    @Test
    void editByEmailShouldThrowWhenPatientDoesNotExist() {
        when(patientRepository.findByEmail("nikt@example.com")).thenReturn(Optional.empty());
        PatientUpdateCommand command = new PatientUpdateCommand("Jan", "Nikt", "1", LocalDate.of(2000, 1, 1));

        assertThatThrownBy(() -> patientService.editByEmail("nikt@example.com", command))
                .isInstanceOf(MedicalClinicException.class)
                .hasFieldOrPropertyWithValue("error", MedicalClinicError.PATIENT_NOT_FOUND);
    }

    @Test
    void changePasswordShouldChangeOnlyPassword() {
        Patient anna = anna();
        when(patientRepository.findByEmail("anna@example.com")).thenReturn(Optional.of(anna));

        patientService.changePassword("anna@example.com", new PasswordChangeCommand("Nowe#Haslo2026"));

        assertThat(anna.getPassword()).isEqualTo("Nowe#Haslo2026");
        assertThat(anna.getIdCardNo()).isEqualTo("ABC123456");
        assertThat(anna.getLastName()).isEqualTo("Nowak");
        verify(patientRepository).save(anna);
    }

    @Test
    void changePasswordShouldThrowWhenPasswordIsNull() {
        when(patientRepository.findByEmail("anna@example.com")).thenReturn(Optional.of(anna()));

        assertThatThrownBy(() -> patientService.changePassword("anna@example.com", new PasswordChangeCommand(null)))
                .isInstanceOf(MedicalClinicException.class)
                .hasFieldOrPropertyWithValue("error", MedicalClinicError.INVALID_PASSWORD);
    }

    @Test
    void changePasswordShouldThrowWhenPasswordIsBlank() {
        when(patientRepository.findByEmail("anna@example.com")).thenReturn(Optional.of(anna()));

        assertThatThrownBy(() -> patientService.changePassword("anna@example.com", new PasswordChangeCommand("   ")))
                .isInstanceOf(MedicalClinicException.class)
                .hasFieldOrPropertyWithValue("error", MedicalClinicError.INVALID_PASSWORD);
    }

    @Test
    void changePasswordShouldThrowWhenPatientDoesNotExist() {
        when(patientRepository.findByEmail("nikt@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> patientService.changePassword("nikt@example.com", new PasswordChangeCommand("Nowe#Haslo2026")))
                .isInstanceOf(MedicalClinicException.class)
                .hasFieldOrPropertyWithValue("error", MedicalClinicError.PATIENT_NOT_FOUND);
    }
}