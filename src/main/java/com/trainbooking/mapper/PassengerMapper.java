package com.trainbooking.mapper;

import com.trainbooking.dto.response.PassengerResponse;
import com.trainbooking.entity.Passenger;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PassengerMapper {

    PassengerResponse toResponse(Passenger passenger);

    List<PassengerResponse> toResponseList(List<Passenger> passengers);
}