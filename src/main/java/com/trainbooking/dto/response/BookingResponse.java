package com.trainbooking.dto.response;

import com.trainbooking.enums.BookingStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class BookingResponse {

    private final Long id;
    private final String pnr;
    private final Long trainId;
    private final String trainNumber;
    private final String trainName;
    private final LocalDate journeyDate;
    private final String sourceCode;
    private final String destinationCode;
    private final BookingStatus status;
    private final BigDecimal totalFare;
    private final LocalDateTime bookedAt;
    private final List<PassengerResponse> passengers;
}