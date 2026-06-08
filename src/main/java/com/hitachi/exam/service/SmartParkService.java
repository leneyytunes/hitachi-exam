package com.hitachi.exam.service;

import com.hitachi.exam.dto.ParkingActionRequest;
import com.hitachi.exam.dto.RegisterParkingLotRequest;
import com.hitachi.exam.dto.RegisterVehicleRequest;
import com.hitachi.exam.exception.ConflictException;
import com.hitachi.exam.exception.ResourceNotFoundException;
import com.hitachi.exam.model.ParkingLot;
import com.hitachi.exam.model.ParkingSession;
import com.hitachi.exam.model.Vehicle;
import com.hitachi.exam.repository.ParkingLotRepository;
import com.hitachi.exam.repository.ParkingSessionRepository;
import com.hitachi.exam.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SmartParkService {

    private final ParkingLotRepository parkingLotRepository;
    private final VehicleRepository vehicleRepository;
    private final ParkingSessionRepository parkingSessionRepository;

    public SmartParkService(
            ParkingLotRepository parkingLotRepository,
            VehicleRepository vehicleRepository,
            ParkingSessionRepository parkingSessionRepository
    ) {
        this.parkingLotRepository = parkingLotRepository;
        this.vehicleRepository = vehicleRepository;
        this.parkingSessionRepository = parkingSessionRepository;
    }

    @Transactional
    public ParkingLot registerParkingLot(RegisterParkingLotRequest request) {
        if (parkingLotRepository.existsById(request.lotId())) {
            throw new ConflictException("Parking lot already exists: " + request.lotId());
        }

        return parkingLotRepository.save(new ParkingLot(
                request.lotId(),
                request.location(),
                request.capacity()
        ));
    }

    @Transactional
    public Vehicle registerVehicle(RegisterVehicleRequest request) {
        if (vehicleRepository.existsById(request.licensePlate())) {
            throw new ConflictException("Vehicle already exists: " + request.licensePlate());
        }

        return vehicleRepository.save(new Vehicle(
                request.licensePlate(),
                request.type(),
                request.ownerName()
        ));
    }

    @Transactional
    public ParkingSession checkInVehicle(String lotId, ParkingActionRequest request) {
        ParkingLot parkingLot = findParkingLot(lotId);
        Vehicle vehicle = findVehicle(request.licensePlate());

        if (parkingLot.isFull()) {
            throw new ConflictException("Parking lot is full: " + lotId);
        }

        parkingSessionRepository.findByVehicle_LicensePlateAndCheckedOutAtIsNull(vehicle.getLicensePlate())
                .ifPresent(session -> {
                    throw new ConflictException("Vehicle is already parked: " + vehicle.getLicensePlate());
                });

        parkingLot.occupySpace();
        ParkingSession parkingSession = new ParkingSession(parkingLot, vehicle);

        return parkingSessionRepository.save(parkingSession);
    }

    @Transactional
    public ParkingSession checkOutVehicle(String lotId, ParkingActionRequest request) {
        ParkingLot parkingLot = findParkingLot(lotId);
        ParkingSession parkingSession = parkingSessionRepository
                .findByVehicle_LicensePlateAndCheckedOutAtIsNull(request.licensePlate())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Active parking session not found for vehicle: " + request.licensePlate()
                ));

        if (!parkingSession.getParkingLot().getLotId().equals(lotId)) {
            throw new ConflictException("Vehicle is not parked in lot: " + lotId);
        }

        parkingSession.checkOut();
        parkingLot.releaseSpace();

        return parkingSession;
    }

    @Transactional(readOnly = true)
    public ParkingLot getParkingLotOccupancy(String lotId) {
        return findParkingLot(lotId);
    }

    @Transactional(readOnly = true)
    public List<Vehicle> getVehiclesCurrentlyParkedInLot(String lotId) {
        findParkingLot(lotId);

        return parkingSessionRepository
                .findByParkingLot_LotIdAndCheckedOutAtIsNullOrderByCheckedInAtAsc(lotId)
                .stream()
                .map(ParkingSession::getVehicle)
                .toList();
    }

    private ParkingLot findParkingLot(String lotId) {
        return parkingLotRepository.findById(lotId)
                .orElseThrow(() -> new ResourceNotFoundException("Parking lot not found: " + lotId));
    }

    private Vehicle findVehicle(String licensePlate) {
        return vehicleRepository.findById(licensePlate)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found: " + licensePlate));
    }
}
