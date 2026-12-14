package com.github.stachu28.medical_clinic.repository;

import com.github.stachu28.medical_clinic.model.Patient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InMemoryPatientRepositoryTest {

    private InMemoryPatientRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryPatientRepository();
    }

    private Patient patient(String email) {
        Patient p = new Patient();
        p.setEmail(email);
        return p;
    }

    @Test
    void findAllShouldReturnEmptyListWhenNoPatients() {
        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    void addNewShouldStoreAndReturnPatient() {
        Patient anna = patient("anna@example.com");

        Patient result = repository.addNew(anna);

        assertThat(result).isSameAs(anna);
        assertThat(repository.findAll()).containsExactly(anna);
    }

    @Test
    void findByEmailShouldReturnPatientWhenExists() {
        Patient anna = repository.addNew(patient("anna@example.com"));

        assertThat(repository.findByEmail("anna@example.com")).contains(anna);
    }

    @Test
    void findByEmailShouldReturnEmptyWhenNotExists() {
        assertThat(repository.findByEmail("nobody@example.com")).isEmpty();
    }

    @Test
    void findAllShouldKeepInsertionOrder() {
        Patient anna = repository.addNew(patient("anna@example.com"));
        Patient jan = repository.addNew(patient("jan@example.com"));

        assertThat(repository.findAll()).containsExactly(anna, jan);
    }

    @Test
    void findAllShouldReturnUnmodifiableCopy() {
        repository.addNew(patient("anna@example.com"));
        List<Patient> all = repository.findAll();

        assertThatThrownBy(() -> all.add(patient("x@example.com")))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThat(repository.findAll()).hasSize(1);
    }
}