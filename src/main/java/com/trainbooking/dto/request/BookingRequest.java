package com.trainbooking.dto.request;

import com.trainbooking.enums.SeatClass;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class BookingRequest {

    @NotNull(message = "Train ID is required")
    private Long trainId;

    @NotBlank(message = "Source station code is required")
    private String source;

    @NotBlank(message = "Destination station code is required")
    private String destination;

    @NotNull(message = "Journey date is required")
    private LocalDate journeyDate;

    @NotNull(message = "Seat class is required")
    private SeatClass seatClass;

    @NotEmpty(message = "At least one passenger is required")
    @Size(max = 6, message = "Maximum 6 passengers per booking")
    @Valid
    private List<PassengerRequest> passengers;

    @NotBlank(message = "Idempotency key is required")
    private String idempotencyKey;
}