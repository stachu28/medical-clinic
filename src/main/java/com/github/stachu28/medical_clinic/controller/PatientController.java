package com.github.stachu28.medical_clinic.controller;

import com.github.stachu28.medical_clinic.model.Patient;
import com.github.stachu28.medical_clinic.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/patients")
@RequiredArgsConstructor
public class PatientController {
    private final PatientService patientService;

    @GetMapping
    public List<Patient> getAll() {
        return patientService.getAll();
    }

    @GetMapping("/{email}")
    public Patient getByEmail(@PathVariable String email) {
        return patientService.getByEmail(email);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Patient add(@RequestBody Patient patient) {
        return patientService.add(patient);
    }

    @PutMapping("/{email}")
    public Patient edit(@PathVariable String email, @RequestBody Patient newData) {
        return patientService.editByEmail(email, newData);
    }

    @DeleteMapping("/{email}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String email) {
        patientService.deleteByEmail(email);
    }

    @PatchMapping("/{email}/password")
    public Patient changePassword(@PathVariable String email, @RequestBody Map<String, String> body) {
        return patientService.changePassword(email, body.get("password"));
    }
}