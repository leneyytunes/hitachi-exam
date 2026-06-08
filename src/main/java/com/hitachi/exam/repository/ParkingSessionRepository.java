package com.hitachi.exam.repository;

import com.hitachi.exam.model.ParkingSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ParkingSessionRepository extends JpaRepository<ParkingSession, Long> {

    Optional<ParkingSession> findByVehicle_LicensePlateAndCheckedOutAtIsNull(String licensePlate);

    List<ParkingSession> findByParkingLot_LotIdAndCheckedOutAtIsNullOrderByCheckedInAtAsc(String lotId);
}
