package com.kyrpark.questionnaire.facade;

import com.kyrpark.questionnaire.dto.DictionaryDtos.ClinicDto;
import com.kyrpark.questionnaire.dto.DictionaryDtos.DictionaryResponse;
import com.kyrpark.questionnaire.dto.DictionaryDtos.DistrictDto;
import com.kyrpark.questionnaire.dto.DictionaryDtos.DoctorDirectoryDto;
import com.kyrpark.questionnaire.dto.DictionaryDtos.RegionDto;
import com.kyrpark.questionnaire.dto.DictionaryDtos.StreetDto;
import com.kyrpark.questionnaire.dto.DictionaryDtos.VillageDto;
import com.kyrpark.questionnaire.entity.Clinic;
import com.kyrpark.questionnaire.entity.District;
import com.kyrpark.questionnaire.entity.Region;
import com.kyrpark.questionnaire.entity.Street;
import com.kyrpark.questionnaire.entity.Village;
import com.kyrpark.questionnaire.service.ClinicService;
import com.kyrpark.questionnaire.service.DoctorService;
import com.kyrpark.questionnaire.service.GeographyService;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

/** Builds the geography tree + clinics + doctor directory for the client to sync. */
@Component
public class DictionaryFacade {

    private final GeographyService geographyService;
    private final ClinicService clinicService;
    private final DoctorService doctorService;
    private final ObjectMapper objectMapper;

    public DictionaryFacade(GeographyService geographyService, ClinicService clinicService,
                            DoctorService doctorService, ObjectMapper objectMapper) {
        this.geographyService = geographyService;
        this.clinicService = clinicService;
        this.doctorService = doctorService;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public DictionaryResponse buildDictionaries() {
        Map<UUID, List<Street>> streetsByVillage = geographyService.findAllStreets().stream()
                .collect(Collectors.groupingBy(s -> s.getVillage().getId()));
        Map<UUID, List<Village>> villagesByRegion = geographyService.findAllVillages().stream()
                .collect(Collectors.groupingBy(v -> v.getRegion().getId()));
        Map<UUID, List<Region>> regionsByDistrict = geographyService.findAllRegions().stream()
                .collect(Collectors.groupingBy(r -> r.getDistrict().getId()));

        List<DistrictDto> geography = geographyService.findAllDistricts().stream()
                .sorted(Comparator.comparing(District::getName))
                .map(d -> new DistrictDto(d.getId(), d.getName(),
                        regionsByDistrict.getOrDefault(d.getId(), List.of()).stream()
                                .sorted(Comparator.comparing(Region::getName))
                                .map(r -> new RegionDto(r.getId(), r.getName(),
                                        villagesByRegion.getOrDefault(r.getId(), List.of()).stream()
                                                .sorted(Comparator.comparing(Village::getName))
                                                .map(v -> new VillageDto(v.getId(), v.getName(),
                                                        streetsByVillage.getOrDefault(v.getId(), List.of()).stream()
                                                                .sorted(Comparator.comparing(Street::getName))
                                                                .map(s -> new StreetDto(s.getId(), s.getName()))
                                                                .toList()))
                                                .toList()))
                                .toList()))
                .toList();

        List<ClinicDto> clinics = clinicService.findAll().stream()
                .sorted(Comparator.comparing(Clinic::getName))
                .map(c -> new ClinicDto(c.getId(), c.getName(), c.getCode()))
                .toList();

        List<DoctorDirectoryDto> doctors = doctorService.findAll().stream()
                .map(d -> new DoctorDirectoryDto(d.getId(), d.getFullName(), d.getDoctorCode(),
                        d.getClinic() != null ? d.getClinic().getId() : null))
                .toList();

        DictionaryResponse withoutVersion = new DictionaryResponse("", geography, clinics, doctors);
        String version = EtagUtil.contentHash(objectMapper, withoutVersion);
        return new DictionaryResponse(version, geography, clinics, doctors);
    }
}
