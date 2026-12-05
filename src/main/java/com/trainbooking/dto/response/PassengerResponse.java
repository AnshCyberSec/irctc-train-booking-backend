package com.trainbooking.dto.response;

import com.trainbooking.enums.Gender;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PassengerResponse {

    private final String name;
    private final Integer age;
    private final Gender gender;
    private final String seatNumber;
    private final String coach;
}