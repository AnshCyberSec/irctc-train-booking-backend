package com.trainbooking.controller;

import com.trainbooking.dto.response.ApiResponse;
import com.trainbooking.dto.response.BookingResponse;
import com.trainbooking.service.CancellationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Tag(name = "Cancellation", description = "Cancel train ticket bookings")
@SecurityRequirement(name = "Bearer Authentication")
public class CancellationController {

    private final CancellationService cancellationService;

    @PostMapping("/{pnr}/cancel")
    @Operation(summary = "Cancel a booking by PNR")
    public ResponseEntity<ApiResponse<BookingResponse>> cancelBooking(@PathVariable String pnr) {
        BookingResponse response = cancellationService.cancelBooking(pnr);
        return ResponseEntity.ok(ApiResponse.success("Booking cancelled successfully", response));
    }

}
