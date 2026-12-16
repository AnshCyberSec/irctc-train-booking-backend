package com.trainbooking.controller;

import com.trainbooking.dto.response.ApiResponse;
import com.trainbooking.dto.response.BookingResponse;
import com.trainbooking.dto.response.PageResponse;
import com.trainbooking.enums.BookingStatus;
import com.trainbooking.service.BookingHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Tag(name = "Booking History", description = "User's booking history")
@SecurityRequirement(name = "Bearer Authentication")
public class BookingHistoryController {

    private final BookingHistoryService bookingHistoryService;

    @GetMapping("/me")
    @Operation(summary = "Get logged-in user's bookings (paginated, filter by status)")
    public ResponseEntity<ApiResponse<PageResponse<BookingResponse>>> getMyBookings(
            @RequestParam(required = false) BookingStatus status,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        Page<BookingResponse> page = bookingHistoryService.getUserBookings(status, pageable);
        return ResponseEntity.ok(ApiResponse.success("Bookings fetched successfully", PageResponse.from(page)));
    }
}