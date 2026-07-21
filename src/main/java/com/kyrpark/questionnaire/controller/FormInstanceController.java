package com.kyrpark.questionnaire.controller;

import com.kyrpark.questionnaire.entity.Doctor;
import com.kyrpark.questionnaire.dto.FormDtos.CompleteFormRequest;
import com.kyrpark.questionnaire.dto.FormDtos.FormInstanceResponse;
import com.kyrpark.questionnaire.dto.FormDtos.HandoffRequest;
import com.kyrpark.questionnaire.dto.FormDtos.SubmitAnswersRequest;
import com.kyrpark.questionnaire.facade.FormFacade;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/form-instances")
public class FormInstanceController {

    private final FormFacade formService;

    public FormInstanceController(FormFacade formService) {
        this.formService = formService;
    }

    @GetMapping("/{id}")
    public FormInstanceResponse get(@PathVariable UUID id) {
        return formService.get(id);
    }

    @PostMapping("/{id}/answers")
    public FormInstanceResponse answers(@AuthenticationPrincipal Doctor doctor,
                                        @PathVariable UUID id,
                                        @Valid @RequestBody SubmitAnswersRequest request) {
        return formService.submitAnswers(doctor, id, request);
    }

    @PostMapping("/{id}/complete")
    public FormInstanceResponse complete(@AuthenticationPrincipal Doctor doctor,
                                         @PathVariable UUID id,
                                         @RequestBody(required = false) CompleteFormRequest request) {
        return formService.complete(doctor, id, request);
    }

    @PostMapping("/{id}/handoff")
    public FormInstanceResponse handoff(@AuthenticationPrincipal Doctor doctor,
                                        @PathVariable UUID id,
                                        @Valid @RequestBody HandoffRequest request) {
        return formService.handoff(doctor, id, request);
    }
}
