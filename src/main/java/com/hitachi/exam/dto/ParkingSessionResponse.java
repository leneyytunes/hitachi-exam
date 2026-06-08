package com.hitachi.exam.dto;

import com.hitachi.exam.model.ParkingSession;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Parking session response.")
public record ParkingSessionResponse(
        @Schema(example = "1")
        Long id,

        @Schema(example = "LOT-001")
        String lotId,

        @Schema(example = "ABC-123")
        String licensePlate,

        @Schema(example = "2026-06-08T20:30:00")
        LocalDateTime checkedInAt,

        @Schema(example = "2026-06-08T21:30:00", nullable = true)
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
