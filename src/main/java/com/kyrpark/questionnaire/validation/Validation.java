package com.kyrpark.questionnaire.validation;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "kind")
@JsonSubTypes({
        @JsonSubTypes.Type(value = TextValidation.class, name = "TEXT"),
        @JsonSubTypes.Type(value = StringValidation.class, name = "STRING"),
        @JsonSubTypes.Type(value = YearValidation.class, name = "YEAR"),
        @JsonSubTypes.Type(value = NumericValidation.class, name = "NUMERIC"),
        @JsonSubTypes.Type(value = DateValidation.class, name = "DATE"),
        @JsonSubTypes.Type(value = PhotoValidation.class, name = "PHOTO"),
        @JsonSubTypes.Type(value = VideoValidation.class, name = "VIDEO"),
        @JsonSubTypes.Type(value = AudioValidation.class, name = "AUDIO"),
})
public sealed interface Validation permits
        TextValidation, StringValidation, YearValidation, NumericValidation,
        DateValidation, MediaValidation {
}
