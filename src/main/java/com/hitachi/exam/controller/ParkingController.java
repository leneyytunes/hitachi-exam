package com.hitachi.exam.controller;

import com.hitachi.exam.dto.ParkingActionRequest;
import com.hitachi.exam.dto.ParkingLotResponse;
import com.hitachi.exam.dto.ParkingSessionResponse;
import com.hitachi.exam.dto.ErrorResponse;
import com.hitachi.exam.dto.RegisterParkingLotRequest;
import com.hitachi.exam.dto.RegisterVehicleRequest;
import com.hitachi.exam.dto.VehicleResponse;
import com.hitachi.exam.service.SmartParkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Parking Management", description = "SmartPark parking lot and vehicle operations")
public class ParkingController {

    private final SmartParkService smartParkService;

    public ParkingController(SmartParkService smartParkService) {
        this.smartParkService = smartParkService;
    }

    @PostMapping("/parking-lots")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Register a parking lot",
            description = "Creates a parking lot with an initial occupied space count of zero."
    )
    @ApiResponse(
            responseCode = "201",
            description = "Parking lot registered",
            content = @Content(schema = @Schema(implementation = ParkingLotResponse.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Invalid request body",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "409",
            description = "Parking lot already exists",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    public ParkingLotResponse registerParkingLot(@Valid @RequestBody RegisterParkingLotRequest request) {
        return ParkingLotResponse.from(smartParkService.registerParkingLot(request));
    }

    @PostMapping("/vehicles")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Register a vehicle",
            description = "Creates a vehicle record. License plates must contain only letters, numbers, and dashes."
    )
    @ApiResponse(
            responseCode = "201",
            description = "Vehicle registered",
            content = @Content(schema = @Schema(implementation = VehicleResponse.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Invalid request body",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "409",
            description = "Vehicle already exists",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    public VehicleResponse registerVehicle(@Valid @RequestBody RegisterVehicleRequest request) {
        return VehicleResponse.from(smartParkService.registerVehicle(request));
    }

    @PostMapping("/parking-lots/{lotId}/check-ins")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Check in a vehicle",
            description = "Parks a registered vehicle in a parking lot if the lot has capacity and the vehicle is not already parked."
    )
    @ApiResponse(
            responseCode = "201",
            description = "Vehicle checked in",
            content = @Content(schema = @Schema(implementation = ParkingSessionResponse.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Invalid request body",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Parking lot or vehicle not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "409",
            description = "Lot is full or vehicle is already parked",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    public ParkingSessionResponse checkInVehicle(
            @Parameter(description = "Parking lot ID", example = "LOT-001")
            @PathVariable String lotId,
            @Valid @RequestBody ParkingActionRequest request
    ) {
        return ParkingSessionResponse.from(smartParkService.checkInVehicle(lotId, request));
    }

    @PostMapping("/parking-lots/{lotId}/check-outs")
    @Operation(
            summary = "Check out a vehicle",
            description = "Completes the active parking session for a vehicle in the specified parking lot."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Vehicle checked out",
            content = @Content(schema = @Schema(implementation = ParkingSessionResponse.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Invalid request body",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Parking lot or active parking session not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "409",
            description = "Vehicle is not parked in the specified lot",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    public ParkingSessionResponse checkOutVehicle(
            @Parameter(description = "Parking lot ID", example = "LOT-001")
            @PathVariable String lotId,
            @Valid @RequestBody ParkingActionRequest request
    ) {
        return ParkingSessionResponse.from(smartParkService.checkOutVehicle(lotId, request));
    }

    @GetMapping("/parking-lots/{lotId}/occupancy")
    @Operation(
            summary = "View parking lot occupancy",
            description = "Returns capacity, occupied spaces, and available spaces for a parking lot."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Parking lot occupancy",
            content = @Content(schema = @Schema(implementation = ParkingLotResponse.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Parking lot not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    public ParkingLotResponse getParkingLotOccupancy(
            @Parameter(description = "Parking lot ID", example = "LOT-001")
            @PathVariable String lotId
    ) {
        return ParkingLotResponse.from(smartParkService.getParkingLotOccupancy(lotId));
    }

    @GetMapping("/parking-lots/{lotId}/vehicles")
    @Operation(
            summary = "View vehicles currently parked in a lot",
            description = "Returns all vehicles with active parking sessions in the parking lot."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Vehicles currently parked in the lot",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = VehicleResponse.class)))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Parking lot not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    public List<VehicleResponse> getVehiclesCurrentlyParkedInLot(
            @Parameter(description = "Parking lot ID", example = "LOT-001")
            @PathVariable String lotId
    ) {
        return smartParkService.getVehiclesCurrentlyParkedInLot(lotId)
                .stream()
                .map(VehicleResponse::from)
                .toList();
    }
}
