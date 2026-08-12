package com.kyrpark.questionnaire.repository;

import com.kyrpark.questionnaire.entity.Translation;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TranslationRepository extends JpaRepository<Translation, UUID> {

    List<Translation> findByTypeAndCodeIn(String type, Collection<String> codes);
}