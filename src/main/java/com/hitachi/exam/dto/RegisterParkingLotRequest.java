package com.hitachi.exam.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Request body for registering a parking lot.")
public record RegisterParkingLotRequest(
        @NotBlank
        @Size(max = 50)
        @Schema(description = "Unique parking lot identifier.", example = "LOT-001", maxLength = 50)
        String lotId,

        @NotBlank
        @Schema(description = "Parking lot location.", example = "Makati")
        String location,

        @Positive
        @Schema(description = "Total number of spaces in the parking lot.", example = "2")
        int capacity
) {
}
