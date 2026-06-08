package com.hitachi.exam.dto;

import com.hitachi.exam.model.ParkingLot;

public record ParkingLotResponse(
        String lotId,
        String location,
        int capacity,
        int occupiedSpaces,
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
