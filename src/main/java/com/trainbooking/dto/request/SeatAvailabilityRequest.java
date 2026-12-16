package com.trainbooking.dto.request;

import com.trainbooking.enums.SeatClass;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Getter
@Setter
public class SeatAvailabilityRequest {

    @NotNull(message = "Train data is required")
    private Long trainId;

    @NotNull(message = "Journey data is required")
    private LocalDate journeyDate;

    @NotBlank(message = "Source station code is required")
    private String source;

    @NotBlank(message = "Destination station code is required")
    private String destination;

    @NotNull(message = "Seat class is required")
    private SeatClass seatClass;
}
