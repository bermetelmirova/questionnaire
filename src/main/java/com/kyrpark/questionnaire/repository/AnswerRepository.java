package com.kyrpark.questionnaire.repository;

import com.kyrpark.questionnaire.entity.Answer;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnswerRepository extends JpaRepository<Answer, UUID> {

    Optional<Answer> findByClientUuid(UUID clientUuid);

    Optional<Answer> findByFormInstanceIdAndQuestionId(UUID formInstanceId, UUID questionId);

    List<Answer> findByFormInstanceId(UUID formInstanceId);
}
