package com.github.stachu28.medical_clinic.controller;

import com.github.stachu28.medical_clinic.dto.PasswordChangeCommand;
import com.github.stachu28.medical_clinic.dto.PatientCreateCommand;
import com.github.stachu28.medical_clinic.dto.PatientDto;
import com.github.stachu28.medical_clinic.dto.PatientUpdateCommand;
import com.github.stachu28.medical_clinic.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/patients")
@RequiredArgsConstructor
public class PatientController {
    private final PatientService patientService;

    @GetMapping
    public List<PatientDto> getAll() {
        return patientService.getAll();
    }

    @GetMapping("/{email}")
    public PatientDto getByEmail(@PathVariable String email) {
        return patientService.getByEmail(email);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PatientDto add(@Valid @RequestBody PatientCreateCommand command) {
        return patientService.add(command);
    }

    @PutMapping("/{email}")
    public PatientDto edit(@PathVariable String email, @Valid @RequestBody PatientUpdateCommand command) {
        return patientService.editByEmail(email, command);
    }

    @DeleteMapping("/{email}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String email) {
        patientService.deleteByEmail(email);
    }

    @PatchMapping("/{email}/password")
    public PatientDto changePassword(@PathVariable String email, @Valid @RequestBody PasswordChangeCommand command) {
        return patientService.changePassword(email, command);
    }
}