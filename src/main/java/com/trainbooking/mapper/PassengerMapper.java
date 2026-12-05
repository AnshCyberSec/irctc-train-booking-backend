package com.trainbooking.mapper;

import com.trainbooking.dto.response.PassengerResponse;
import com.trainbooking.entity.Passenger;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PassengerMapper {

    @Mapping(target = "coach" , ignore = true)
    PassengerResponse toResponse(Passenger passenger);

    List<PassengerResponse> toResponseList(List<Passenger> passengers);
}