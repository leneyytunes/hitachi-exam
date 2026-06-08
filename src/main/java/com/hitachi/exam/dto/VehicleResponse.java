package com.hitachi.exam.dto;

import com.hitachi.exam.model.Vehicle;
import com.hitachi.exam.model.VehicleType;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Vehicle response.")
public record VehicleResponse(
        @Schema(example = "ABC-123")
        String licensePlate,

        @Schema(example = "CAR", allowableValues = {"CAR", "MOTORCYCLE", "TRUCK"})
        VehicleType type,

        @Schema(example = "Jane Doe")
        String ownerName
) {

    public static VehicleResponse from(Vehicle vehicle) {
        return new VehicleResponse(
                vehicle.getLicensePlate(),
                vehicle.getType(),
                vehicle.getOwnerName()
        );
    }
}
