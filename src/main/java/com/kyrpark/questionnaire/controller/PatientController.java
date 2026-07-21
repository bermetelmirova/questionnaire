package com.kyrpark.questionnaire.controller;

import com.kyrpark.questionnaire.entity.Doctor;
import com.kyrpark.questionnaire.dto.FormDtos.FormInstanceResponse;
import com.kyrpark.questionnaire.dto.FormDtos.StartFormRequest;
import com.kyrpark.questionnaire.dto.PatientDtos.CreatePatientRequest;
import com.kyrpark.questionnaire.dto.PatientDtos.PatientResponse;
import com.kyrpark.questionnaire.dto.SessionDtos.CreateUploadRequest;
import com.kyrpark.questionnaire.dto.SessionDtos.UploadResponse;
import com.kyrpark.questionnaire.facade.FormFacade;
import com.kyrpark.questionnaire.facade.PatientFacade;
import com.kyrpark.questionnaire.facade.SessionFacade;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PatientController {

    private final PatientFacade patientService;
    private final FormFacade formService;
    private final SessionFacade sessionService;

    public PatientController(PatientFacade patientService, FormFacade formService, SessionFacade sessionService) {
        this.patientService = patientService;
        this.formService = formService;
        this.sessionService = sessionService;
    }

    @PostMapping("/patients")
    @ResponseStatus(HttpStatus.CREATED)
    public PatientResponse create(@AuthenticationPrincipal Doctor doctor,
                                  @Valid @RequestBody CreatePatientRequest request) {
        return patientService.create(doctor, request);
    }

    @GetMapping("/patients/{id}")
    public PatientResponse get(@PathVariable UUID id) {
        return patientService.get(id);
    }

    @GetMapping("/patients")
    public Page<PatientResponse> list(@RequestParam(required = false) UUID clinicId, Pageable pageable) {
        return patientService.list(clinicId, pageable);
    }

    @PostMapping("/patients/{id}/forms/{testCode}")
    @ResponseStatus(HttpStatus.CREATED)
    public FormInstanceResponse startForm(@AuthenticationPrincipal Doctor doctor,
                                          @PathVariable UUID id,
                                          @PathVariable String testCode,
                                          @RequestBody(required = false) StartFormRequest request) {
        return formService.start(doctor, id, testCode,
                request != null ? request : new StartFormRequest(null, null, null));
    }

    @PostMapping("/patients/{id}/uploads")
    @ResponseStatus(HttpStatus.CREATED)
    public UploadResponse upload(@AuthenticationPrincipal Doctor doctor,
                                 @PathVariable UUID id,
                                 @Valid @RequestBody CreateUploadRequest request) {
        return sessionService.createUpload(doctor, id, request);
    }

    @GetMapping("/patients/{id}/uploads")
    public List<UploadResponse> uploads(@PathVariable UUID id) {
        return sessionService.listUploads(id);
    }
}
