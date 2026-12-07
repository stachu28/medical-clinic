package com.github.stachu28.medical_clinic.service;

import com.github.stachu28.medical_clinic.exception.InvalidPasswordException;
import com.github.stachu28.medical_clinic.exception.PatientAlreadyExistsException;
import com.github.stachu28.medical_clinic.exception.PatientNotFoundException;
import com.github.stachu28.medical_clinic.model.Patient;
import com.github.stachu28.medical_clinic.repository.PatientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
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

    @Test
    void getByEmailShouldReturnPatientWhenExists() {
        Patient anna = patient("anna@example.com");
        when(patientRepository.findByEmail("anna@example.com")).thenReturn(Optional.of(anna));

        assertThat(patientService.getByEmail("anna@example.com")).isSameAs(anna);
    }

    @Test
    void getByEmailShouldThrowWhenPatientDoesNotExist() {
        when(patientRepository.findByEmail("nikt@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> patientService.getByEmail("nikt@example.com"))
                .isInstanceOf(PatientNotFoundException.class)
                .hasMessage("patient with email nikt@example.com does not exist");
    }

    @Test
    void deleteByEmailShouldDeleteWhenPatientExists() {
        when(patientRepository.findByEmail("anna@example.com"))
                .thenReturn(Optional.of(patient("anna@example.com")));

        patientService.deleteByEmail("anna@example.com");

        verify(patientRepository).deleteByEmail("anna@example.com");
    }

    @Test
    void deleteByEmailShouldThrowAndNotDeleteWhenPatientDoesNotExist() {
        when(patientRepository.findByEmail("nikt@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> patientService.deleteByEmail("nikt@example.com"))
                .isInstanceOf(PatientNotFoundException.class);

        verify(patientRepository, never()).deleteByEmail(any());
    }

    @Test
    void editByEmailShouldReplacePatientWhenEmailIsUnchanged() {
        Patient newData = patient("anna@example.com");
        newData.setLastName("Kowalska");
        when(patientRepository.findByEmail("anna@example.com"))
                .thenReturn(Optional.of(patient("anna@example.com")));
        when(patientRepository.addNew(newData)).thenReturn(newData);

        assertThat(patientService.editByEmail("anna@example.com", newData)).isSameAs(newData);

        verify(patientRepository).deleteByEmail("anna@example.com");
        verify(patientRepository).addNew(newData);
    }

    @Test
    void editByEmailShouldMovePatientWhenNewEmailIsFree() {
        Patient newData = patient("anna.nowak@example.com");
        when(patientRepository.findByEmail("anna@example.com"))
                .thenReturn(Optional.of(patient("anna@example.com")));
        when(patientRepository.findByEmail("anna.nowak@example.com")).thenReturn(Optional.empty());
        when(patientRepository.addNew(newData)).thenReturn(newData);

        assertThat(patientService.editByEmail("anna@example.com", newData)).isSameAs(newData);

        verify(patientRepository).deleteByEmail("anna@example.com");
        verify(patientRepository).addNew(newData);
    }

    @Test
    void editByEmailShouldThrowAndChangeNothingWhenNewEmailBelongsToAnotherPatient() {
        Patient newData = patient("jan@example.com");
        when(patientRepository.findByEmail("anna@example.com"))
                .thenReturn(Optional.of(patient("anna@example.com")));
        when(patientRepository.findByEmail("jan@example.com"))
                .thenReturn(Optional.of(patient("jan@example.com")));

        assertThatThrownBy(() -> patientService.editByEmail("anna@example.com", newData))
                .isInstanceOf(PatientAlreadyExistsException.class);

        verify(patientRepository, never()).deleteByEmail(any());
        verify(patientRepository, never()).addNew(any());
    }

    @Test
    void editByEmailShouldThrowWhenPatientDoesNotExist() {
        when(patientRepository.findByEmail("nikt@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> patientService.editByEmail("nikt@example.com", patient("nikt@example.com")))
                .isInstanceOf(PatientNotFoundException.class);

        verify(patientRepository, never()).deleteByEmail(any());
        verify(patientRepository, never()).addNew(any());
    }

    @Test
    void changePasswordShouldChangeOnlyPassword() {
        Patient anna = new Patient("anna@example.com", "Tajne#2026", "ABC123456",
                "Anna", "Nowak", "600100200", LocalDate.of(1990, 5, 12));
        when(patientRepository.findByEmail("anna@example.com")).thenReturn(Optional.of(anna));

        Patient result = patientService.changePassword("anna@example.com", "Nowe#Haslo2026");

        assertThat(result).isSameAs(anna);
        assertThat(anna.getPassword()).isEqualTo("Nowe#Haslo2026");
        assertThat(anna.getEmail()).isEqualTo("anna@example.com");
        assertThat(anna.getIdCardNo()).isEqualTo("ABC123456");
        assertThat(anna.getFirstName()).isEqualTo("Anna");
        assertThat(anna.getLastName()).isEqualTo("Nowak");
        assertThat(anna.getPhoneNumber()).isEqualTo("600100200");
        assertThat(anna.getBirthday()).isEqualTo(LocalDate.of(1990, 5, 12));
    }

    @Test
    void changePasswordShouldThrowWhenPasswordIsNull() {
        when(patientRepository.findByEmail("anna@example.com"))
                .thenReturn(Optional.of(patient("anna@example.com")));

        assertThatThrownBy(() -> patientService.changePassword("anna@example.com", null))
                .isInstanceOf(InvalidPasswordException.class);
    }

    @Test
    void changePasswordShouldThrowWhenPasswordIsBlank() {
        when(patientRepository.findByEmail("anna@example.com"))
                .thenReturn(Optional.of(patient("anna@example.com")));

        assertThatThrownBy(() -> patientService.changePassword("anna@example.com", "   "))
                .isInstanceOf(InvalidPasswordException.class);
    }

    @Test
    void changePasswordShouldThrowWhenPatientDoesNotExist() {
        when(patientRepository.findByEmail("nikt@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> patientService.changePassword("nikt@example.com", "Nowe#Haslo2026"))
                .isInstanceOf(PatientNotFoundException.class);
    }
}