package com.kyrpark.questionnaire.validation;

import java.math.BigDecimal;

/** Number; {@code maxScale} caps the number of decimal places. */
public record NumericValidation(
        BigDecimal min,
        BigDecimal max,
        Boolean integerOnly,
        Integer maxScale) implements Validation {
}
