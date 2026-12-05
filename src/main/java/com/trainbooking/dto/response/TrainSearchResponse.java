package com.trainbooking.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalTime;

@Getter
@Builder
public class TrainSearchResponse {

    private final Long trainId;
    private final String trainNumber;
    private final String trainName;
    private final String sourceCode;
    private final String sourceName;
    private final LocalTime departureTime;
    private final String destinationCode;
    private final String destinationName;
    private final LocalTime arrivalTime;
    private final Integer dayOffset;
    private final Integer sourceSeq;
    private final Integer destinationSeq;
    private final Long durationMinutes;
}