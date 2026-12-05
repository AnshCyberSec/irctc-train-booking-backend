package com.trainbooking.dto.response;

import com.trainbooking.enums.SeatClass;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SeatAvailabilityResponse {

    private final Long trainId;
    private final SeatClass seatClass;
    private final long totalSeats;
    private final long availableSeats;
}