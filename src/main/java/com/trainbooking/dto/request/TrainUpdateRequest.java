package com.trainbooking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
public class TrainUpdateRequest {

    @NotBlank
    @Size(max = 150)
    private String trainName;

    @NotBlank
    private String source;

    @NotBlank
    private String destination;

    private LocalTime departureTime;

    private LocalTime arrivalTime;

    private Boolean active;
}