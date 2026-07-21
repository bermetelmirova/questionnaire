package com.kyrpark.questionnaire.dto;

import java.util.List;
import java.util.UUID;

public final class DictionaryDtos {

    private DictionaryDtos() {
    }

    public record DictionaryResponse(
            String version,
            List<DistrictDto> geography,
            List<ClinicDto> clinics,
            List<DoctorDirectoryDto> doctors) {
    }

    public record DistrictDto(UUID id, String name, List<RegionDto> regions) {
    }

    public record RegionDto(UUID id, String name, List<VillageDto> villages) {
    }

    public record VillageDto(UUID id, String name, List<StreetDto> streets) {
    }

    public record StreetDto(UUID id, String name) {
    }

    public record ClinicDto(UUID id, String name, String code) {
    }

    public record DoctorDirectoryDto(UUID id, String fullName, String doctorCode, UUID clinicId) {
    }
}
