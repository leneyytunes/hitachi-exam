package com.hitachi.exam.dto;

import com.hitachi.exam.model.VehicleType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Request body for registering a vehicle.")
public record RegisterVehicleRequest(
        @NotBlank
        @Size(max = 32)
        @Pattern(regexp = "^[A-Za-z0-9-]+$")
        @Schema(description = "Unique license plate. Only letters, numbers, and dashes are allowed.", example = "ABC-123", maxLength = 32)
        String licensePlate,

        @NotNull
        @Schema(description = "Vehicle type.", example = "CAR", allowableValues = {"CAR", "MOTORCYCLE", "TRUCK"})
        VehicleType type,

        @NotBlank
        @Size(max = 100)
        @Pattern(regexp = "^[A-Za-z ]+$")
        @Schema(description = "Vehicle owner name. Only letters and spaces are allowed.", example = "Jane Doe", maxLength = 100)
        String ownerName
) {
}
