package com.trainbooking.controller;

import com.trainbooking.dto.request.SeatAvailabilityRequest;
import com.trainbooking.dto.response.ApiResponse;
import com.trainbooking.dto.response.SeatAvailabilityResponse;
import com.trainbooking.service.SeatAvailabilityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seats")
@RequiredArgsConstructor
@Tag(name = "Seat Availability", description = "Endpoints to check seat availability for train segments")
public class SeatAvailabilityController {

    private final SeatAvailabilityService seatAvailabilityService;

    @PostMapping("/availability")
    @Operation(summary = "Check availability for a specific seat class")
    public ResponseEntity<ApiResponse<SeatAvailabilityResponse>> getSeatAvailability(@Valid @RequestBody SeatAvailabilityRequest request){
        SeatAvailabilityResponse response = seatAvailabilityService.getSeatAvailability(request);

        return ResponseEntity.ok(ApiResponse.success("Seat availability fetched successfully",response));
    }

    @GetMapping("/availability/all-classes")
    @Operation(summary = "Check availability for all seat classes in one call")
    public ResponseEntity<ApiResponse<List<SeatAvailabilityResponse>>> getAllClassesAvailability(
            @RequestParam Long trainId,
            @RequestParam String source,
            @RequestParam String destination,
            @RequestParam @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate journeyDate) {

        List<SeatAvailabilityResponse> response = seatAvailabilityService.getAvailabilityForAllClasses(trainId,source,destination,journeyDate);

        return ResponseEntity.ok(ApiResponse.success("Availability for all classes fetched",response));
    }
}
