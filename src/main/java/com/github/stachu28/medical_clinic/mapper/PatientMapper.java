package com.github.stachu28.medical_clinic.mapper;

import com.github.stachu28.medical_clinic.dto.PatientDto;
import com.github.stachu28.medical_clinic.dto.PatientUpdateCommand;
import com.github.stachu28.medical_clinic.model.Patient;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.Mapper;
import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface PatientMapper {
    PatientDto toDto(Patient patient);
    List<PatientDto> toDto(List<Patient> patient);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "email", ignore = true)
    @Mapping(target = "idCardNo", ignore = true)
    void update(PatientUpdateCommand command, @MappingTarget Patient patient);
}