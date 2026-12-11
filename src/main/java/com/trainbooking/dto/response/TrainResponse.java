package com.trainbooking.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalTime;
import java.util.List;

@Getter
@Builder
@JsonPropertyOrder({
        "id",
        "trainNumber",
        "trainName",
        "source",
        "destination",
        "departureTime",
        "arrivalTime",
        "totalSeats",
        "active",
        "stops"
})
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