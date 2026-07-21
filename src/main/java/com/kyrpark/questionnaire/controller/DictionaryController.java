package com.kyrpark.questionnaire.controller;

import com.kyrpark.questionnaire.dto.DictionaryDtos.DictionaryResponse;
import com.kyrpark.questionnaire.facade.DictionaryFacade;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DictionaryController {

    private final DictionaryFacade dictionaryService;

    public DictionaryController(DictionaryFacade dictionaryService) {
        this.dictionaryService = dictionaryService;
    }

    /** Geography tree + clinics + doctor directory, with a content ETag. */
    @GetMapping("/dictionaries")
    public ResponseEntity<DictionaryResponse> dictionaries(
            @RequestHeader(value = HttpHeaders.IF_NONE_MATCH, required = false) String ifNoneMatch) {
        DictionaryResponse dictionaries = dictionaryService.buildDictionaries();
        if (ifNoneMatch != null && ifNoneMatch.replace("\"", "").equals(dictionaries.version())) {
            return ResponseEntity.status(HttpStatus.NOT_MODIFIED).eTag(dictionaries.version()).build();
        }
        return ResponseEntity.ok().eTag(dictionaries.version()).body(dictionaries);
    }
}
