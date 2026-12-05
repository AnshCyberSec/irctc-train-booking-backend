package com.trainbooking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class TrainSearchRequest {

    @NotBlank(message = "Source station code is required")
    private String source;

    @NotBlank(message = "Destination station code is required")
    private String destination;

    @NotNull(message = "Journey date is required")
    private LocalDate journeyDate;
}