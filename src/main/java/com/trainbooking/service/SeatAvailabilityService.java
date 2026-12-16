package com.trainbooking.service;

import com.trainbooking.dto.request.SeatAvailabilityRequest;
import com.trainbooking.dto.response.SeatAvailabilityResponse;

import java.time.LocalDate;
import java.util.List;

public interface SeatAvailabilityService {
    SeatAvailabilityResponse getSeatAvailability(SeatAvailabilityRequest request);

    List<SeatAvailabilityResponse> getAvailabilityForAllClasses(
            Long trainId,
            String source,
            String destination,
            LocalDate journeyDate
    );
}
