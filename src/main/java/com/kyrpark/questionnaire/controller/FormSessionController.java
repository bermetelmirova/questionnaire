package com.kyrpark.questionnaire.controller;

import com.kyrpark.questionnaire.entity.Doctor;
import com.kyrpark.questionnaire.dto.SessionDtos.AttachAudioRequest;
import com.kyrpark.questionnaire.dto.SessionDtos.CreateSessionRequest;
import com.kyrpark.questionnaire.dto.SessionDtos.SessionResponse;
import com.kyrpark.questionnaire.facade.SessionFacade;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/form-sessions")
public class FormSessionController {

    private final SessionFacade sessionService;

    public FormSessionController(SessionFacade sessionService) {
        this.sessionService = sessionService;
    }

    /** Register a form session (the mic recording of administering a form). */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SessionResponse create(@AuthenticationPrincipal Doctor doctor,
                                  @Valid @RequestBody CreateSessionRequest request) {
        return sessionService.createSession(doctor, request);
    }

    /** Attach the resulting audio recording to the session. */
    @PostMapping("/{id}/audio")
    public SessionResponse attachAudio(@AuthenticationPrincipal Doctor doctor,
                                       @PathVariable UUID id,
                                       @Valid @RequestBody AttachAudioRequest request) {
        return sessionService.attachAudio(doctor, id, request);
    }
}
