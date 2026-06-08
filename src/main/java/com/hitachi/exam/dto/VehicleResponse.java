package com.hitachi.exam.dto;

import com.hitachi.exam.model.Vehicle;
import com.hitachi.exam.model.VehicleType;

public record VehicleResponse(
        String licensePlate,
        VehicleType type,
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
