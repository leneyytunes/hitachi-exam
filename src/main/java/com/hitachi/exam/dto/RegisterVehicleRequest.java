package com.hitachi.exam.dto;

import com.hitachi.exam.model.VehicleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterVehicleRequest(
        @NotBlank
        @Size(max = 32)
        @Pattern(regexp = "^[A-Za-z0-9-]+$")
        String licensePlate,

        @NotNull
        VehicleType type,

        @NotBlank
        @Size(max = 100)
        @Pattern(regexp = "^[A-Za-z ]+$")
        String ownerName
) {
}
