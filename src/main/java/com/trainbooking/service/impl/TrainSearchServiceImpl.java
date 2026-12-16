package com.trainbooking.service.impl;

import com.trainbooking.dto.request.TrainSearchRequest;
import com.trainbooking.dto.response.TrainSearchResponse;
import com.trainbooking.entity.Station;
import com.trainbooking.exception.InvalidBookingException;
import com.trainbooking.exception.ResourceNotFoundException;
import com.trainbooking.repository.StationRepository;
import com.trainbooking.repository.TrainStopRepository;
import com.trainbooking.repository.projection.TrainSearchProjection;
import com.trainbooking.service.TrainSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainSearchServiceImpl implements TrainSearchService {

    private final TrainStopRepository trainStopRepository;
    private final StationRepository stationRepository;

    private static final int MAX_PAGE_SIZE = 50;

    @Override
    @Transactional(readOnly = true)
    public Page<TrainSearchResponse> searchTrains(TrainSearchRequest request, Pageable pageable) {
        validateRequest(request);
        validatePageable(pageable);

        String sourceCode = normalize(request.getSource(), "Source");
        String destCode = normalize(request.getDestination(), "Destination");

        if (sourceCode.equals(destCode)){
            throw new InvalidBookingException(
                    "Source and destination cannot be same"
            );
        }

        stationRepository.findByCode(sourceCode)
                .orElseThrow(()-> new ResourceNotFoundException(
                        "Station","code",sourceCode
                ));

        stationRepository.findByCode(destCode)
                .orElseThrow(()-> new ResourceNotFoundException(
                        "Station","code",destCode
                ));

        Page<TrainSearchProjection> page = trainStopRepository.searchTrains(
                sourceCode,
                destCode,
                request.getJourneyDate(),
                pageable
        );

        List<TrainSearchResponse> responses = new ArrayList<>(page.getContent().size());

        for (TrainSearchProjection row : page.getContent()){
            responses.add(buildResponse(row));
        }

        log.info("Search {}→{} on {}: {} results (page {}/{})",
                sourceCode, destCode, request.getJourneyDate(),
                responses.size(), page.getNumber(), page.getTotalPages());

        return new PageImpl<>(responses,pageable,page.getTotalElements());
    }

    private void validateRequest(TrainSearchRequest request){
        if (request == null){
            throw new InvalidBookingException("Search request cannot be null.");
        }

        if (request.getJourneyDate() == null){
            throw new InvalidBookingException("Journey date is required");
        }

        if (request.getJourneyDate().isBefore(LocalDate.now())){
            throw new InvalidBookingException("Journey date cannot be in the past.");
        }

    }

    private void validatePageable(Pageable pageable){
        if(pageable == null){
            throw new InvalidBookingException("Pageable cannot be null.");
        }
        if (pageable.getPageSize() <= 0 || pageable.getPageSize() > 50){
            throw new InvalidBookingException(
                    "Page size must be between 1 and 50"
            );
        }
        if (pageable.getSort().isSorted()){
            throw new InvalidBookingException(
                    "Custom sorting is not supported. Results are ordered by departure time."
            );
        }
    }

    private String normalize(String code, String field){
        if(code == null || code.isBlank()){
            throw new InvalidBookingException(
                    field + " station code cannot be empty"
            );
        }
        return code.trim().toUpperCase(Locale.ROOT);
    }

    private TrainSearchResponse buildResponse(TrainSearchProjection row){
        if (row.departureTime() == null || row.arrivalTime() == null){
            throw new InvalidBookingException(
                    "Incomplete schedule for train " + row.trainNumber()
            );
        }

        if (row.sourceDayOffset() == null || row.destDayOffset() == null){
            throw new InvalidBookingException(
                    "Missing day offset data for train " + row.trainNumber()
            );
        }
        long durationMinutes = calculateDuration(
                row.departureTime(),
                row.arrivalTime(),
                row.sourceDayOffset(),
                row.destDayOffset(),
                row.trainNumber()
        );

        return TrainSearchResponse.builder()
                .trainId(row.trainId())
                .trainNumber(row.trainNumber())
                .trainName(row.trainName())
                .sourceCode(row.sourceCode())
                .sourceName(row.sourceName())
                .departureTime(row.departureTime())
                .destinationCode(row.destCode())
                .destinationName(row.destName())
                .arrivalTime(row.arrivalTime())
                .dayOffset(row.destDayOffset())
                .sourceSeq(row.sourceSeq())
                .destinationSeq(row.destSeq())
                .durationMinutes(durationMinutes)
                .build();
    }

    private long calculateDuration(
            LocalTime departure,
            LocalTime arrival,
            int srcDayOffset,
            int destDayOffset,
            String trainNumber
    ){
        int dayOffsetDiff = destDayOffset - srcDayOffset;

        if (dayOffsetDiff < 0){
            throw new InvalidBookingException(
                    "Negative day offset difference for train " + trainNumber
            );
        }

        int deptMin = departure.getHour() * 60 + departure.getMinute();

        int arrMin = arrival.getHour() * 60 + arrival.getMinute() + (dayOffsetDiff * 24 * 60);

        long duration = (long) arrMin - deptMin;

        if (duration <= 0){
            throw new InvalidBookingException(
                    "Invalid non-positive duration for train " + trainNumber
            );
        }

        return duration;

    }
}
