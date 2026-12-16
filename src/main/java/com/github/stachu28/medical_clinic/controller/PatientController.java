package com.github.stachu28.medical_clinic.controller;

import com.github.stachu28.medical_clinic.dto.PasswordChangeCommand;
import com.github.stachu28.medical_clinic.dto.PatientCreateCommand;
import com.github.stachu28.medical_clinic.dto.PatientDto;
import com.github.stachu28.medical_clinic.dto.PatientUpdateCommand;
import com.github.stachu28.medical_clinic.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Patients", description = "Clinic patients: register, browse, edit, remove, change password")
@RestController
@RequestMapping("/patients")
@RequiredArgsConstructor
public class PatientController {
    private final PatientService patientService;

    @Operation(summary = "List all patients")
    @ApiResponse(responseCode = "200", description = "List of patients")
    @GetMapping
    public List<PatientDto> getAll() {
        return patientService.getAll();
    }

    @Operation(summary = "Get patient by email")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Patient found"),
            @ApiResponse(responseCode = "404", description = "Patient not found (code PATIENT_NOT_FOUND)",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{email}")
    public PatientDto getByEmail(@PathVariable String email) {
        return patientService.getByEmail(email);
    }

    @Operation(summary = "Register new patient")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Patient created"),
            @ApiResponse(responseCode = "400", description = "Invalid data (field list in errors)",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Email already taken (code PATIENT_ALREADY_EXISTS)",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PatientDto add(@Valid @RequestBody PatientCreateCommand command) {
        return patientService.add(command);
    }

    @Operation(summary = "Edit patient data")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Patient updated"),
            @ApiResponse(responseCode = "400", description = "Invalid data (field list in errors)",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Patient not found (code PATIENT_NOT_FOUND)",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("/{email}")
    public PatientDto edit(@PathVariable String email, @Valid @RequestBody PatientUpdateCommand command) {
        return patientService.editByEmail(email, command);
    }

    @Operation(summary = "Remove patient")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Patient removed"),
            @ApiResponse(responseCode = "404", description = "Patient not found (code PATIENT_NOT_FOUND)",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @DeleteMapping("/{email}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String email) {
        patientService.deleteByEmail(email);
    }

    @Operation(summary = "Change patient password")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Password changed"),
            @ApiResponse(responseCode = "400", description = "Invalid password (field list in errors or code INVALID_PASSWORD)",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Patient not found (code PATIENT_NOT_FOUND)",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PatchMapping("/{email}/password")
    public PatientDto changePassword(@PathVariable String email, @Valid @RequestBody PasswordChangeCommand command) {
        return patientService.changePassword(email, command);
    }
}