
package com.trainbooking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
public class TrainUpdateRequest {

    @NotBlank(message = "Train name cannot be blank")
    @Size(
            min = 3,
            max = 150,
            message = "Train name must be between 3 and 150 characters"
    )
    private String trainName;

    private LocalTime departureTime;

    private LocalTime arrivalTime;

    private Boolean active;
}
