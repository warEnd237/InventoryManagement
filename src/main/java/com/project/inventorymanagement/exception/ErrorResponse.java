package com.project.inventorymanagement.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Error response object")
public class ErrorResponse {

    @Schema(description = "HTTP status code", example = "404")
    private int status;

    @Schema(description = "Error message", example = "Product with id 1 not found")
    private String message;

    @Schema(description = "Timestamp of the error", example = "2025-10-04T05:46:43")
    private LocalDateTime timestamp;

    @Schema(description = "Request path", example = "/api/v1/products/1")
    private String path;

    @Schema(description = "Validation errors (field: error message)")
    private Map<String, String> validationErrors;
}
