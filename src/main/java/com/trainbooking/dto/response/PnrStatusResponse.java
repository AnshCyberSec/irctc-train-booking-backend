package com.trainbooking.dto.response;

import com.trainbooking.enums.BookingStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
public class PnrStatusResponse {

    private final String pnr;
    private final String trainNumber;
    private final String trainName;
    private final LocalDate journeyDate;
    private final String sourceCode;
    private final String destinationCode;
    private final BookingStatus status;
    private final List<PassengerResponse> passengers;
    private final BigDecimal totalFare;
}