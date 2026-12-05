package com.trainbooking.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
public class TrainStopRequest {

    @NotBlank(message = "Station code is required")
    private String stationCode;

    @NotNull(message = "Sequence number is required")
    @Min(value = 1, message = "Sequence must start from 1")
    private Integer sequenceNumber;

    private LocalTime arrivalTime;

    private LocalTime departureTime;

    @NotNull
    @Min(0)
    private Integer dayOffset = 0;
}