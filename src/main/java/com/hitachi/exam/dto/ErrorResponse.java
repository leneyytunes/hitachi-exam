package com.hitachi.exam.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Error response.")
public record ErrorResponse(
        @Schema(example = "Parking lot is full: LOT-001")
        String message
) {
}
