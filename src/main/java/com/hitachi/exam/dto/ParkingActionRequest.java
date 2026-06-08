package com.hitachi.exam.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Request body for checking a vehicle in or out of a parking lot.")
public record ParkingActionRequest(
        @NotBlank
        @Size(max = 32)
        @Pattern(regexp = "^[A-Za-z0-9-]+$")
        @Schema(description = "Registered vehicle license plate.", example = "ABC-123", maxLength = 32)
        String licensePlate
) {
}
