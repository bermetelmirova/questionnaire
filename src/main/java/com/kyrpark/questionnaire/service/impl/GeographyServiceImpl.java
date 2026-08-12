package com.kyrpark.questionnaire.service.impl;

import com.kyrpark.questionnaire.entity.District;
import com.kyrpark.questionnaire.entity.Region;
import com.kyrpark.questionnaire.entity.Street;
import com.kyrpark.questionnaire.entity.Village;
import com.kyrpark.questionnaire.repository.DistrictRepository;
import com.kyrpark.questionnaire.repository.RegionRepository;
import com.kyrpark.questionnaire.repository.StreetRepository;
import com.kyrpark.questionnaire.repository.VillageRepository;
import java.util.List;

import com.kyrpark.questionnaire.service.GeographyService;
import org.springframework.stereotype.Service;

@Service
public class GeographyServiceImpl implements GeographyService {

    private final DistrictRepository districtRepository;
    private final RegionRepository regionRepository;
    private final VillageRepository villageRepository;
    private final StreetRepository streetRepository;

    public GeographyServiceImpl(DistrictRepository districtRepository, RegionRepository regionRepository,
                                VillageRepository villageRepository, StreetRepository streetRepository) {
        this.districtRepository = districtRepository;
        this.regionRepository = regionRepository;
        this.villageRepository = villageRepository;
        this.streetRepository = streetRepository;
    }

    @Override
    public List<District> findAllDistricts() {
        return districtRepository.findAll();
    }

    @Override
    public List<Region> findAllRegions() {
        return regionRepository.findAll();
    }

    @Override
    public List<Village> findAllVillages() {
        return villageRepository.findAll();
    }

    @Override
    public List<Street> findAllStreets() {
        return streetRepository.findAll();
    }
}