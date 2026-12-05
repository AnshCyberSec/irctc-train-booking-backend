package com.trainbooking.mapper;

import com.trainbooking.dto.request.TrainCreateRequest;
import com.trainbooking.dto.response.TrainResponse;
import com.trainbooking.dto.response.TrainStopResponse;
import com.trainbooking.entity.Train;
import com.trainbooking.entity.TrainStop;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TrainMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", constant = "true")
    @Mapping(target = "stops", ignore = true)
    @Mapping(target = "totalSeats", source = "totalSeats")
    Train toEntity(TrainCreateRequest request);

    @Mapping(target = "stops", source = "stops")
    TrainResponse toResponse(Train train, List<TrainStop> stops);

    @Mapping(target = "stationCode", source = "station.code")
    @Mapping(target = "stationName", source = "station.name")
    TrainStopResponse toStopResponse(TrainStop trainStop);
}