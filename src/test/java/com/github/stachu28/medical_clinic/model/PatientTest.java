package com.github.stachu28.medical_clinic.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class PatientTest {

    private Patient anna() {
        return new Patient("anna.kowalska@example.com", "Haslo#2026", "ABC123456",
                "Anna", "Kowalska", "600100200", LocalDate.of(1990, 5, 12));
    }

    @Test
    void toStringShouldNotContainPasswordOrIdCardNo() {
        String text = anna().toString();

        assertThat(text)
                .doesNotContain("Haslo#2026")
                .doesNotContain("ABC123456")
                .doesNotContain("password")
                .doesNotContain("idCardNo");
    }

    @Test
    void toStringShouldContainPublicData() {
        assertThat(anna().toString())
                .contains("anna.kowalska@example.com", "Anna", "Kowalska", "600100200", "1990-05-12");
    }
}