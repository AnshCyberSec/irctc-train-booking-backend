package com.trainbooking.service.impl;

import com.trainbooking.dto.request.SeatAvailabilityRequest;
import com.trainbooking.dto.response.SeatAvailabilityResponse;
import com.trainbooking.entity.Seat;
import com.trainbooking.entity.Train;
import com.trainbooking.entity.TrainStop;
import com.trainbooking.enums.SeatClass;
import com.trainbooking.exception.InvalidBookingException;
import com.trainbooking.exception.ResourceNotFoundException;
import com.trainbooking.repository.SeatRepository;
import com.trainbooking.repository.TrainRepository;
import com.trainbooking.repository.TrainStopRepository;
import com.trainbooking.service.SeatAvailabilityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class SeatAvailabilityServiceImpl implements SeatAvailabilityService {


    private final SeatRepository seatRepository;
    private final TrainStopRepository trainStopRepository;
    private final TrainRepository trainRepository;

    @Override
    @Transactional(readOnly = true)
    public SeatAvailabilityResponse getSeatAvailability(SeatAvailabilityRequest request) {
        validateRequest(request);

        Train train = trainRepository.findById(request.getTrainId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Train","id",request.getTrainId()
                ));

        if(!train.isActive()){
            throw new InvalidBookingException(
                    "Train is currently inactive. Availability cannot be checked."
            );
        }

        RouteSegment segment = resolveRouteSegment(
                request.getTrainId(),
                request.getSource(),
                request.getDestination()
        );

        long totalSeats = seatRepository.countByTrainIdAndSeatClass(
                request.getTrainId(),
                request.getSeatClass()
        );

        List<Seat> availableSeats = seatRepository.findAvailableSeatsForSegment(
                request.getTrainId(),
                request.getSeatClass(),
                request.getJourneyDate(),
                segment.sourceSeq(),
                segment.destSeq()
        );

        long availableCount = availableSeats.size();
        log.info(
                "Seat availability checked for trainId={}, class={}, totalSeats={}, availableSeats={}",
                train.getId(),
                request.getSeatClass(),
                totalSeats,
                availableCount
        );

        return SeatAvailabilityResponse.builder()
                .trainId(train.getId())
                .seatClass(request.getSeatClass())
                .totalSeats(totalSeats)
                .availableSeats(availableCount)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SeatAvailabilityResponse> getAvailabilityForAllClasses(Long trainId, String source, String destination, LocalDate journeyDate) {
        if(trainId == null || trainId <= 0){
            throw new InvalidBookingException("Train ID must be a positive number");
        }

        if (journeyDate == null){
            throw new InvalidBookingException("Journey date is required");
        }

        if (journeyDate.isBefore(LocalDate.now())){
            throw new InvalidBookingException("Journey date cannot be in the past");
        }

        Train train = trainRepository.findById(trainId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Train","id",trainId
                ));

        if(!train.isActive()){
            throw new InvalidBookingException(
                    "Train is currently inactive. Availability cannot be checked."
            );
        }

        RouteSegment segment = resolveRouteSegment(
                trainId,
                source,
                destination
        );

        List<SeatAvailabilityResponse> results = new ArrayList<>();

        for(SeatClass seatClass : SeatClass.values()){
            long totalSeats = seatRepository.countByTrainIdAndSeatClass(
                    trainId,seatClass
            );
            if (totalSeats == 0){
                continue;
            }

            List<Seat> availableSeats = seatRepository.findAvailableSeatsForSegment(
                    trainId,seatClass,journeyDate, segment.sourceSeq(),segment.destSeq()
            );

            SeatAvailabilityResponse response = SeatAvailabilityResponse.builder()
                    .trainId(train.getId())
                    .seatClass(seatClass)
                    .totalSeats(totalSeats)
                    .availableSeats(availableSeats.size())
                    .build();

            results.add(response);

        }
        log.info(
                "Availability checked for all classes: trainId={}, source={}, destination={}, journeyDate={}, classesFound={}",
                trainId,
                segment.sourceCode(),
                segment.destCode(),
                journeyDate,
                results.size()
        );
        return results;
    }

    private void validateRequest(SeatAvailabilityRequest request){
        if (request == null){
            throw new InvalidBookingException(
                    "Seat availability request cannot be null"
            );
        }

        if (request.getTrainId() == null || request.getTrainId() <= 0) {
            throw new InvalidBookingException("Train ID must be a positive number");
        }

        if (request.getJourneyDate() == null){
            throw new InvalidBookingException("Journey date is required");
        }

        if (request.getJourneyDate().isBefore(LocalDate.now())){
            throw new InvalidBookingException(
                    "Journey date cannot be in the past"
            );
        }

        if(request.getSeatClass() == null){
            throw new InvalidBookingException("Seat class is required");
        }
    }

    private RouteSegment resolveRouteSegment(
            Long trainId,
            String source,
            String destination
    ){
        String sourceCode = normalize(source, "Source");
        String destCode = normalize(destination, "Destination");

        if (sourceCode.equals(destCode)){
            throw new InvalidBookingException(
                    "Source and destination cannot be same"
            );
        }

        TrainStop sourceStop = trainStopRepository
                .findByTrainIdAndStationCode(trainId, sourceCode)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Source station " + sourceCode + " not found in train route"
                ));

        TrainStop destStop = trainStopRepository.findByTrainIdAndStationCode(trainId,destCode)
                .orElseThrow(()-> new ResourceNotFoundException(
                        "Destination station " + destCode + " not found in train route"
                ));

        if (sourceStop.getSequenceNumber() >= destStop.getSequenceNumber()){
            throw new InvalidBookingException(
                    "Destination station must come after source station in train route"
            );
        }

        return new RouteSegment(
                sourceCode,
                destCode,
                sourceStop.getSequenceNumber(),
                destStop.getSequenceNumber()
        );

    }

    private String normalize(String code, String field){
        if (code == null || code.isBlank()){
            throw new InvalidBookingException(field + " station code is required.");
        }
        return code.trim().toUpperCase(Locale.ROOT);
    }

    private record RouteSegment(String sourceCode, String destCode, Integer sourceSeq, Integer destSeq) {}
}
