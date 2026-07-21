package com.kyrpark.questionnaire.controller;

import com.kyrpark.questionnaire.entity.Doctor;
import com.kyrpark.questionnaire.dto.sync.ChangesResponse;
import com.kyrpark.questionnaire.dto.sync.SyncDtos.SyncRequest;
import com.kyrpark.questionnaire.dto.sync.SyncDtos.SyncResponse;
import com.kyrpark.questionnaire.facade.SyncFacade;
import java.time.Instant;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SyncController {

    private final SyncFacade syncService;

    public SyncController(SyncFacade syncService) {
        this.syncService = syncService;
    }

    /** One bulk push of everything collected offline. Idempotent by client_uuid. */
    @PostMapping("/sync")
    public SyncResponse sync(@AuthenticationPrincipal Doctor doctor, @RequestBody SyncRequest request) {
        return syncService.sync(doctor, request);
    }

    /** Pull server-side changes since a timestamp (ISO-8601 instant). */
    @GetMapping("/sync/changes")
    public ChangesResponse changes(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant since) {
        return syncService.changes(since);
    }
}
