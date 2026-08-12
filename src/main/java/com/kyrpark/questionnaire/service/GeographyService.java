package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.entity.District;
import com.kyrpark.questionnaire.entity.Region;
import com.kyrpark.questionnaire.entity.Street;
import com.kyrpark.questionnaire.entity.Village;
import java.util.List;

public interface GeographyService {

    List<District> findAllDistricts();

    List<Region> findAllRegions();

    List<Village> findAllVillages();

    List<Street> findAllStreets();
}