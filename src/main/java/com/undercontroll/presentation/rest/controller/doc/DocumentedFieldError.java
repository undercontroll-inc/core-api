package com.undercontroll.presentation.rest.controller.doc;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Field-level validation error")
public class DocumentedFieldError {
    @Schema(description = "Invalid field name", example = "item")
    private String field;

    @Schema(description = "Validation message", example = "must not be blank")
    private String message;
}
