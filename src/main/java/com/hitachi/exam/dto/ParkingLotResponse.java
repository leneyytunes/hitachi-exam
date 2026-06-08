package com.hitachi.exam.dto;

import com.hitachi.exam.model.ParkingLot;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Parking lot occupancy and availability response.")
public record ParkingLotResponse(
        @Schema(example = "LOT-001")
        String lotId,

        @Schema(example = "Makati")
        String location,

        @Schema(example = "2")
        int capacity,

        @Schema(example = "1")
        int occupiedSpaces,

        @Schema(example = "1")
        int availableSpaces
) {

    public static ParkingLotResponse from(ParkingLot parkingLot) {
        return new ParkingLotResponse(
                parkingLot.getLotId(),
                parkingLot.getLocation(),
                parkingLot.getCapacity(),
                parkingLot.getOccupiedSpaces(),
                parkingLot.getAvailableSpaces()
        );
    }
}
