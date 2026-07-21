package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.District;
import com.kyrpark.questionnaire.entity.Region;
import com.kyrpark.questionnaire.entity.Street;
import com.kyrpark.questionnaire.entity.Village;
import com.kyrpark.questionnaire.repository.DistrictRepository;
import com.kyrpark.questionnaire.repository.RegionRepository;
import com.kyrpark.questionnaire.repository.StreetRepository;
import com.kyrpark.questionnaire.repository.VillageRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/** Repository operations for the geography tree (District -> Region -> Village -> Street). */
@Service
public class GeographyService {

    private final DistrictRepository districtRepository;
    private final RegionRepository regionRepository;
    private final VillageRepository villageRepository;
    private final StreetRepository streetRepository;

    public GeographyService(DistrictRepository districtRepository, RegionRepository regionRepository,
                            VillageRepository villageRepository, StreetRepository streetRepository) {
        this.districtRepository = districtRepository;
        this.regionRepository = regionRepository;
        this.villageRepository = villageRepository;
        this.streetRepository = streetRepository;
    }

    public List<District> findAllDistricts() {
        return districtRepository.findAll();
    }

    public List<Region> findAllRegions() {
        return regionRepository.findAll();
    }

    public List<Village> findAllVillages() {
        return villageRepository.findAll();
    }

    public List<Street> findAllStreets() {
        return streetRepository.findAll();
    }
}
