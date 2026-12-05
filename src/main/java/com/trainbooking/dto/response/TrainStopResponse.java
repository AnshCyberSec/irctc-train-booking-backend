package com.trainbooking.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalTime;

@Getter
@Builder
public class TrainStopResponse {

    private final String stationCode;
    private final String stationName;
    private final Integer sequenceNumber;
    private final LocalTime arrivalTime;
    private final LocalTime departureTime;
    private final Integer dayOffset;
}