package com.trainbooking.service.impl;

import com.trainbooking.dto.request.TrainCreateRequest;
import com.trainbooking.dto.request.TrainStopRequest;
import com.trainbooking.dto.request.TrainUpdateRequest;
import com.trainbooking.dto.response.TrainResponse;
import com.trainbooking.dto.response.TrainStopResponse;
import com.trainbooking.entity.Station;
import com.trainbooking.entity.Train;
import com.trainbooking.entity.TrainStop;
import com.trainbooking.exception.DuplicateResourceException;
import com.trainbooking.exception.InvalidBookingException;
import com.trainbooking.exception.ResourceNotFoundException;
import com.trainbooking.mapper.TrainMapper;
import com.trainbooking.mapper.TrainStopMapper;
import com.trainbooking.repository.StationRepository;
import com.trainbooking.repository.TrainRepository;
import com.trainbooking.repository.TrainStopRepository;
import com.trainbooking.service.TrainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;
import org.postgresql.util.PSQLException;


@Slf4j
@Service
@RequiredArgsConstructor
public class TrainServiceImpl implements TrainService {

    private final TrainRepository trainRepository;
    private final StationRepository stationRepository;
    private final TrainStopRepository trainStopRepository;
    private final TrainMapper trainMapper;
    private final TrainStopMapper trainStopMapper;


    private static final Set<String> ALLOWED_SORT_PROPERTIES = Set.of("trainName","trainNumber","createdAt","updatedAt");
    private static final String UNIQUE_CONSTRAINT_TRAIN_NUMBER = "uk_train_number";
    private record NormalizedStop(String stationCode, Integer sequenceNumber, LocalTime arrivalTime, LocalTime departureTime, Integer dayOffSet){}

    @Override
    @Transactional
    public TrainResponse createTrain(TrainCreateRequest request) {
        if (request == null){
            throw new InvalidBookingException("Train create request cannot be null.");
        }

        if (request.getStops() == null || request.getStops().isEmpty()){
            throw new InvalidBookingException("At least one station stop is required to create a train.");
        }

        if (trainRepository.existsByTrainNumber(request.getTrainNumber())){
            throw new DuplicateResourceException("Train number " + request.getTrainNumber() + " is already in use");
        }

        validateSequenceNumbers(request.getStops());

        List<NormalizedStop> normalizedStops = request.getStops().stream()
                .map(stop -> {
                    if (stop.getStationCode() == null || stop.getStationCode().isBlank()){
                        throw new InvalidBookingException("Station code cannot be empty in stops");
                    }
                    return new NormalizedStop(
                            stop.getStationCode().trim().toUpperCase(Locale.ROOT),
                            stop.getSequenceNumber(),
                            stop.getArrivalTime(),
                            stop.getDepartureTime(),
                            stop.getDayOffset()
                    );
                })
                .sorted(Comparator.comparing(NormalizedStop::sequenceNumber))
                .toList();

        String sourceCode = normalizeStationCode(request.getSource());
        String destCode = normalizeStationCode(request.getDestination());

        validateSourceDestinationMatch(sourceCode, destCode, normalizedStops);

        List<String> stationCode = normalizedStops.stream()
                .map(NormalizedStop::stationCode)
                .distinct()
                .toList();

        Map<String, Station> stationMap = stationRepository.findByCodeIn(stationCode).stream()
                .collect(Collectors.toMap(Station::getCode,s -> s));

        for (NormalizedStop stop : normalizedStops){
            if (!stationMap.containsKey(stop.stationCode)){
                throw new ResourceNotFoundException("Station", "code", stop.stationCode());
            }
        }
        Train train = trainMapper.toEntity(request);
        train.setSource(sourceCode);
        train.setDestination(destCode);

        try {
            train = trainRepository.saveAndFlush(train);
        } catch (DataIntegrityViolationException e) {
            handleConstraintViolation(e);
            throw e;
        }

        List<TrainStop> trainStops = new ArrayList<>();
        for (NormalizedStop stop : normalizedStops) {
            TrainStop trainStop = new TrainStop();
            trainStop.setTrain(train);
            trainStop.setStation(stationMap.get(stop.stationCode()));
            trainStop.setSequenceNumber(stop.sequenceNumber());
            trainStop.setArrivalTime(stop.arrivalTime());
            trainStop.setDepartureTime(stop.departureTime());
            trainStop.setDayOffset(stop.dayOffSet);
            trainStops.add(trainStop);
        }

        trainStopRepository.saveAll(trainStops);
        log.info("Successfully created train: {} with {} stops", train.getTrainNumber(), trainStops.size());

        return buildTrainResponse(train, trainStops);
    }

    private String normalizeStationCode(String code){
        if (code == null || code.isBlank()){
            throw new InvalidBookingException("Station code cannot be empty");
        }
        return code.trim().toUpperCase(Locale.ROOT);
    }


    private void validateSequenceNumbers(List<TrainStopRequest> stops){
        if (stops.isEmpty()){
            throw new InvalidBookingException("Stops cannot be empty");
        }

        Set<Integer> seen = new HashSet<>();

        for (TrainStopRequest stop : stops){
            Integer seq = stop.getSequenceNumber();
            if (seq == null){
                throw new InvalidBookingException("All stops must have a sequence number.");
            }
            if (seq <= 0){
                throw new InvalidBookingException("Sequence number must be positive.");
            }
            if (!seen.add(seq)){
                throw new InvalidBookingException("Duplicate sequence number found: " + seq);
            }
        }

        int expected = 1;
        for (Integer seq : seen.stream().sorted().toList()){
            if (seq != expected){
                throw new InvalidBookingException("Route sequence numbers must be continuous (1, 2, 3,...).");
            }
            expected++;
        }
    }

    private void validateSourceDestinationMatch(String sourceCode, String destCode, List<NormalizedStop> sortedStops){
        String firstStation = sortedStops.get(0).stationCode();
        String lastStation = sortedStops.get(sortedStops.size() - 1).stationCode();

        if (!sourceCode.equals(firstStation) || !destCode.equals(lastStation)){
            throw new InvalidBookingException("Train source and destination must match the first and last stops");
        }
    }

    private void handleConstraintViolation(DataIntegrityViolationException e){
        Throwable cause = e;

        while (cause != null){
            if (cause instanceof PSQLException psqlException){
                String sqlState = psqlException.getSQLState();
                String constraintName = psqlException.getServerErrorMessage() != null
                        ? psqlException.getServerErrorMessage().getConstraint()
                        : null;

                if ("23505".equals(sqlState) && UNIQUE_CONSTRAINT_TRAIN_NUMBER.equals(constraintName)){
                    throw new DuplicateResourceException("Train number already exists due to concurrent request.");
                }
            }

            cause = cause.getCause();
        }
    }


    private TrainResponse buildTrainResponse(Train train, List<TrainStop> stops){
        List<TrainStopResponse> stopResponses = stops.stream()
                .map(trainStopMapper :: toResponse)
                .toList();

        return TrainResponse.builder()
                .id(train.getId())
                .trainNumber(train.getTrainNumber())
                .trainName(train.getTrainName())
                .source(train.getSource())
                .destination(train.getDestination())
                .departureTime(train.getDepartureTime())
                .arrivalTime(train.getArrivalTime())
                .totalSeats(train.getTotalSeats())
                .active(train.isActive())
                .stops(stopResponses)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public TrainResponse getTrainById(Long trainId) {
        Train train = trainRepository.findById(trainId)
                .orElseThrow(()-> new ResourceNotFoundException("Train","id",trainId));

        List<TrainStop> stops = trainStopRepository.findByTrainIdOrderBySequenceNumberAsc(trainId);
        return buildTrainResponse(train,stops);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TrainResponse> getAllTrains(Pageable pageable) {
        validatePageable(pageable);
        Page<Train> trains = trainRepository.findAll(pageable);

        return trains.map(train -> buildTrainResponse(train, List.of()));
    }

    private void validatePageable(Pageable pageable){
        if (pageable == null){
            throw new InvalidBookingException("Pageable cannot be null");
        }

        if (pageable.getPageSize() <= 0 || pageable.getPageSize() > 50){
            throw new InvalidBookingException("Page size must be between 1 and 50");
        }

        if (pageable.getPageNumber() < 0){
            throw new InvalidBookingException("Page number cannot be negative");
        }

        pageable.getSort().forEach(order -> {
            if (!ALLOWED_SORT_PROPERTIES.contains(order.getProperty())){
                throw new InvalidBookingException("Invalid sort property: " + order.getProperty());
            }
        });
    }

    @Override
    @Transactional
    public TrainResponse updateTrain(Long trainId, TrainUpdateRequest request) {
        if (request == null){
            throw new InvalidBookingException("Train update request cannot be null.");
        }

        Train train = trainRepository.findById(trainId)
                .orElseThrow(()-> new ResourceNotFoundException("Train","id",trainId));


        if (request.getTrainName() != null){
            String trimmedName = request.getTrainName().trim();

            if (trimmedName.isBlank()) throw new InvalidBookingException("Train name cannot be blank");
            train.setTrainName(trimmedName);
        }
        if (request.getDepartureTime() != null) train.setDepartureTime(request.getDepartureTime());

        if (request.getArrivalTime() != null) train.setArrivalTime(request.getArrivalTime());

        if (request.getActive() != null) train.setActive(request.getActive());

        List<TrainStop> stops = trainStopRepository.findByTrainIdOrderBySequenceNumberAsc(trainId);

        log.info("Updated train: {}", train.getTrainNumber());
        return buildTrainResponse(train,stops);

    }

    @Override
    @Transactional
    public void deactivateTrain(Long trainId) {
        Train train = trainRepository.findById(trainId)
                .orElseThrow(() -> new ResourceNotFoundException("Train","id",trainId));

        if (!train.isActive()){
            log.info("Train {} is already inactive", train.getTrainNumber());
            return;
        }
        train.setActive(false);
        log.info("Deactivated train: {}",train.getTrainNumber());
    }
}
