package com.trainbooking.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;
import java.util.List;

@Getter
@Setter
public class TrainCreateRequest {

    @NotBlank
    @Size(max = 10)
    private String trainNumber;

    @NotBlank
    @Size(max = 150)
    private String trainName;

    @NotBlank
    private String source;

    @NotBlank
    private String destination;

    @NotNull
    private LocalTime departureTime;

    @NotNull
    private LocalTime arrivalTime;

    @NotNull
    @Min(1)
    private Integer totalSeats;

    @NotEmpty(message = "At least one stop is required")
    @Valid
    private List<TrainStopRequest> stops;
}