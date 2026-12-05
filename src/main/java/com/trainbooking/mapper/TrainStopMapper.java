package com.trainbooking.mapper;

import com.trainbooking.dto.response.TrainStopResponse;
import com.trainbooking.entity.TrainStop;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TrainStopMapper {

    @Mapping(target = "stationCode", source = "station.code")
    @Mapping(target = "stationName", source = "station.name")
    TrainStopResponse toResponse(TrainStop trainStop);

    List<TrainStopResponse> toResponseList(List<TrainStop> trainStops);
}