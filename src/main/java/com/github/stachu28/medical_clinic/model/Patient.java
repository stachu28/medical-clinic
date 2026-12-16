package com.github.stachu28.medical_clinic.model;

import com.github.stachu28.medical_clinic.exception.MedicalClinicError;
import com.github.stachu28.medical_clinic.exception.MedicalClinicException;
import lombok.*;

import java.time.LocalDate;

@Getter
@NoArgsConstructor
@ToString
public class Patient {
    @Setter
    private String email;
    @ToString.Exclude
    private String password;
    @Setter
    @ToString.Exclude
    private String idCardNo;
    @Setter
    private String firstName;
    @Setter
    private String lastName;
    @Setter
    private String phoneNumber;
    @Setter
    private LocalDate birthday;

    @Builder
    public Patient(String email, String password, String idCardNo, String firstName, String lastName,
                   String phoneNumber, LocalDate birthday) {
        requireValidPassword(password);
        this.email = email;
        this.password = password;
        this.idCardNo = idCardNo;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.birthday = birthday;
    }

    public void changePassword(String newPassword) {
        requireValidPassword(newPassword);
        this.password = newPassword;
    }

    private static void requireValidPassword(String password) {
        if (password == null || password.isBlank()) {
            throw new MedicalClinicException(MedicalClinicError.INVALID_PASSWORD, "password cannot be empty");
        }
    }
}