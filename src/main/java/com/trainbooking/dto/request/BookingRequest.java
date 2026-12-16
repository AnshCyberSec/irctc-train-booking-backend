package com.trainbooking.dto.request;

import com.trainbooking.enums.SeatClass;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class BookingRequest {

    @NotNull(message = "Train ID is required")
    @Positive(message = "Train ID must be positive")
    private Long trainId;

    @NotBlank(message = "Source station code is required")
    @Size(max = 10)
    private String source;

    @NotBlank(message = "Destination station code is required")
    @Size(max = 10)
    private String destination;

    @NotNull(message = "Journey date is required")
    @FutureOrPresent(message = "Journey date cannot be in the past")
    private LocalDate journeyDate;

    @NotNull(message = "Seat class is required")
    private SeatClass seatClass;

    @NotEmpty(message = "At least one passenger is required")
    @Size(max = 6, message = "Maximum 6 passengers per booking")
    @Valid
    private List<PassengerRequest> passengers;

    @NotBlank(message = "Idempotency key is required")
    @Size(min = 10, max = 64, message = "Idempotency key must be 10-64 characters")
    private String idempotencyKey;
}