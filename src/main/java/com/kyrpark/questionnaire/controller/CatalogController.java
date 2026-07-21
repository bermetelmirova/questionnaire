package com.kyrpark.questionnaire.controller;

import com.kyrpark.questionnaire.dto.CatalogDtos.CatalogResponse;
import com.kyrpark.questionnaire.facade.CatalogFacade;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CatalogController {

    private final CatalogFacade catalogService;

    public CatalogController(CatalogFacade catalogService) {
        this.catalogService = catalogService;
    }

    /** Returns all test definitions + questions + translations, with a content ETag. */
    @GetMapping("/catalog")
    public ResponseEntity<CatalogResponse> catalog(
            @RequestHeader(value = HttpHeaders.IF_NONE_MATCH, required = false) String ifNoneMatch) {
        CatalogResponse catalog = catalogService.buildCatalog();
        if (ifNoneMatch != null && ifNoneMatch.replace("\"", "").equals(catalog.version())) {
            return ResponseEntity.status(HttpStatus.NOT_MODIFIED).eTag(catalog.version()).build();
        }
        return ResponseEntity.ok().eTag(catalog.version()).body(catalog);
    }
}
