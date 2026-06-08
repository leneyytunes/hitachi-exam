package com.hitachi.exam.controller;

import com.hitachi.exam.dto.ParkingActionRequest;
import com.hitachi.exam.dto.ParkingLotResponse;
import com.hitachi.exam.dto.ParkingSessionResponse;
import com.hitachi.exam.dto.RegisterParkingLotRequest;
import com.hitachi.exam.dto.RegisterVehicleRequest;
import com.hitachi.exam.dto.VehicleResponse;
import com.hitachi.exam.service.SmartParkService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/api")
public class ParkingController {

    private final SmartParkService smartParkService;

    public ParkingController(SmartParkService smartParkService) {
        this.smartParkService = smartParkService;
    }

    @PostMapping("/parking-lots")
    @ResponseStatus(HttpStatus.CREATED)
    public ParkingLotResponse registerParkingLot(@Valid @RequestBody RegisterParkingLotRequest request) {
        return ParkingLotResponse.from(smartParkService.registerParkingLot(request));
    }

    @PostMapping("/vehicles")
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleResponse registerVehicle(@Valid @RequestBody RegisterVehicleRequest request) {
        return VehicleResponse.from(smartParkService.registerVehicle(request));
    }

    @PostMapping("/parking-lots/{lotId}/check-ins")
    @ResponseStatus(HttpStatus.CREATED)
    public ParkingSessionResponse checkInVehicle(
            @PathVariable String lotId,
            @Valid @RequestBody ParkingActionRequest request
    ) {
        return ParkingSessionResponse.from(smartParkService.checkInVehicle(lotId, request));
    }

    @PostMapping("/parking-lots/{lotId}/check-outs")
    public ParkingSessionResponse checkOutVehicle(
            @PathVariable String lotId,
            @Valid @RequestBody ParkingActionRequest request
    ) {
        return ParkingSessionResponse.from(smartParkService.checkOutVehicle(lotId, request));
    }

    @GetMapping("/parking-lots/{lotId}/occupancy")
    public ParkingLotResponse getParkingLotOccupancy(@PathVariable String lotId) {
        return ParkingLotResponse.from(smartParkService.getParkingLotOccupancy(lotId));
    }

    @GetMapping("/parking-lots/{lotId}/vehicles")
    public List<VehicleResponse> getVehiclesCurrentlyParkedInLot(@PathVariable String lotId) {
        return smartParkService.getVehiclesCurrentlyParkedInLot(lotId)
                .stream()
                .map(VehicleResponse::from)
                .toList();
    }
}
