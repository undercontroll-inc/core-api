package com.undercontroll.presentation.rest.controller.doc;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "ErrorResponse", description = "Standard error response body")
public class DocumentedErrorResponse {
    @Schema(description = "Error timestamp", example = "2025-11-23T14:30:00")
    private String timestamp;

    @Schema(description = "HTTP status code", example = "400")
    private Integer status;

    @Schema(description = "HTTP reason phrase", example = "Bad Request")
    private String error;

    @Schema(description = "Human-readable error message", example = "Request validation failed")
    private String message;

    @Schema(description = "Request path that caused the error", example = "/v1/api/components")
    private String path;

    @Schema(description = "Stable machine-readable error code", example = "VALIDATION_ERROR")
    private String code;

    @Schema(description = "Field-level validation errors, present only for validation failures")
    private java.util.List<DocumentedFieldError> errors;

}
