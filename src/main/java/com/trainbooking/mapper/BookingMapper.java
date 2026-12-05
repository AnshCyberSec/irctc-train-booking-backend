package com.trainbooking.mapper;

import com.trainbooking.dto.response.BookingResponse;
import com.trainbooking.dto.response.PnrStatusResponse;
import com.trainbooking.entity.Booking;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BookingMapper {

    @Mapping(target = "trainId", source = "booking.train.id")
    @Mapping(target = "trainNumber", source = "booking.train.trainNumber")
    @Mapping(target = "trainName", source = "booking.train.trainName")
    @Mapping(target = "bookedAt", source = "booking.createdAt")
    @Mapping(target = "passengers", ignore = true)
    BookingResponse toResponse(Booking booking);

    @Mapping(target = "trainNumber", source = "booking.train.trainNumber")
    @Mapping(target = "trainName", source = "booking.train.trainName")
    @Mapping(target = "passengers", ignore = true)
    PnrStatusResponse toPnrStatusResponse(Booking booking);
}