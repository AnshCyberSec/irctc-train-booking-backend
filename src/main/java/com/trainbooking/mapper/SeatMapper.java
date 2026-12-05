package com.trainbooking.mapper;

import com.trainbooking.dto.response.PassengerResponse;
import com.trainbooking.entity.BookingSeat;
import com.trainbooking.entity.Passenger;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SeatMapper {

    @Mapping(target = "name", source = "passenger.name")
    @Mapping(target = "age", source = "passenger.age")
    @Mapping(target = "gender", source = "passenger.gender")
    @Mapping(target = "seatNumber", source = "bookingSeat.seat.seatNumber")
    @Mapping(target = "coach", source = "bookingSeat.seat.coach")
    PassengerResponse toPassengerResponse(Passenger passenger, BookingSeat bookingSeat);
}

