package com.trainbooking.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalTime;
import java.util.List;

@Getter
@Builder
public class TrainResponse {

    private final Long id;
    private final String trainNumber;
    private final String trainName;
    private final String source;
    private final String destination;
    private final LocalTime departureTime;
    private final LocalTime arrivalTime;
    private final Integer totalSeats;
    private final boolean active;
    private final List<TrainStopResponse> stops;
}