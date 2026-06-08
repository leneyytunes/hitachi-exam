package com.hitachi.exam.dto;

import com.hitachi.exam.model.ParkingSession;

import java.time.LocalDateTime;

public record ParkingSessionResponse(
        Long id,
        String lotId,
        String licensePlate,
        LocalDateTime checkedInAt,
        LocalDateTime checkedOutAt
) {

    public static ParkingSessionResponse from(ParkingSession parkingSession) {
        return new ParkingSessionResponse(
                parkingSession.getId(),
                parkingSession.getParkingLot().getLotId(),
                parkingSession.getVehicle().getLicensePlate(),
                parkingSession.getCheckedInAt(),
                parkingSession.getCheckedOutAt()
        );
    }
}
