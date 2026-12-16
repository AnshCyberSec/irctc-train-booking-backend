package com.trainbooking.service.impl;

import com.trainbooking.dto.request.BookingRequest;
import com.trainbooking.dto.request.PassengerRequest;
import com.trainbooking.dto.response.BookingResponse;
import com.trainbooking.dto.response.PassengerResponse;
import com.trainbooking.entity.*;
import com.trainbooking.enums.BookingStatus;
import com.trainbooking.exception.InvalidBookingException;
import com.trainbooking.exception.ResourceNotFoundException;
import com.trainbooking.exception.SeatNotAvailableException;
import com.trainbooking.repository.*;
import com.trainbooking.security.CustomUserDetails;
import com.trainbooking.service.BookingService;
import com.trainbooking.service.FareCalculationService;
import com.trainbooking.service.PnrGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final TrainRepository trainRepository;
    private final TrainStopRepository trainStopRepository;
    private final SeatRepository seatRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final PassengerRepository passengerRepository;
    private final PnrGenerator pnrGenerator;
    private final FareCalculationService fareCalculationService;

    @Override
    @Transactional
    public BookingResponse bookTicket(BookingRequest request) {
        Optional<Booking> existsBooking = bookingRepository.findByIdempotencyKey(request.getIdempotencyKey());

        if (existsBooking.isPresent()){
            log.info("Idempotency hit for key: {}. Returning existing booking.", request.getIdempotencyKey());

            Booking b = existsBooking.get();
            return buildExistingResponse(b);
        }

        validateBookingRequest(request);

        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(()-> new ResourceNotFoundException("User","id",userDetails.getId()));

        Train train = trainRepository.findById(request.getTrainId())
                .orElseThrow(()-> new ResourceNotFoundException("Train","id",request.getTrainId()));

        if (!train.isActive()){
            throw new InvalidBookingException("Train is inactive");
        }

        String sourceCode = request.getSource().trim().toUpperCase(Locale.ROOT);
        String destCode = request.getDestination().trim().toUpperCase(Locale.ROOT);

        if (sourceCode.equals(destCode)){
            throw new InvalidBookingException("Source and destination cannot be same");
        }

        TrainStop sourceStop = trainStopRepository.findByTrainIdAndStationCode(train.getId(),sourceCode)
                .orElseThrow(()-> new ResourceNotFoundException("Source station not found"));

        TrainStop destStop = trainStopRepository.findByTrainIdAndStationCode(train.getId(),destCode)
                .orElseThrow(()-> new ResourceNotFoundException("Destination station not found"));

        if (sourceStop.getSequenceNumber() >= destStop.getSequenceNumber()){
            throw new InvalidBookingException("Source must come before destination");
        }

        String pnr = pnrGenerator.generatePnr();

        List<Seat> lockedSeats = seatRepository.findAvailableSeatsForSegmentWithLock(
                train.getId(),request.getSeatClass(),request.getJourneyDate(),
                sourceStop.getSequenceNumber(),destStop.getSequenceNumber()
        );

        int requiredSeats = request.getPassengers().size();

        if (lockedSeats.size() < requiredSeats){
            throw new SeatNotAvailableException("Only " +lockedSeats.size() + " seats available");
        }

        List<Seat> allocatedSeats = lockedSeats.subList(0,requiredSeats);

        for (Seat seat : allocatedSeats){
            if (seatRepository.isSeatBookedForSegment(seat.getId(),request.getJourneyDate(),sourceStop.getSequenceNumber(),destStop.getSequenceNumber())){
                throw new SeatNotAvailableException("Seat booked concurrently. Please retry.");
            }
        }

        BigDecimal totalFare = fareCalculationService.calculateFare(request.getSeatClass(),requiredSeats);

        Booking booking = new Booking();

        booking.setPnr(pnr);
        booking.setIdempotencyKey(request.getIdempotencyKey());
        booking.setUser(user);
        booking.setTrain(train);
        booking.setJourneyDate(request.getJourneyDate());
        booking.setSourceSeq(sourceStop.getSequenceNumber());
        booking.setDestinationSeq(destStop.getSequenceNumber());
        booking.setSourceCode(sourceCode);
        booking.setDestinationCode(destCode);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setTotalFare(totalFare);

        try{
            booking = bookingRepository.saveAndFlush(booking);
        }catch (org.springframework.dao.DataIntegrityViolationException e){
            log.error("Constraint violation while saving booking",e);

            throw new InvalidBookingException("Booking failed due to concurrent duplicate request or PNR conflict.");
        }

        List<PassengerResponse> passengerResponses = savePassengersAndSeats(booking,allocatedSeats,request.getPassengers(),sourceStop,destStop);

        log.info("Booking confirmed. PNR: {}",booking.getPnr());
        return buildResponse(booking,train,sourceCode,destCode,passengerResponses);
    }

    private List<PassengerResponse> savePassengersAndSeats(Booking booking, List<Seat> seats, List<PassengerRequest> requests,TrainStop sourceStop, TrainStop destStop){
        List<Passenger> passengers = new ArrayList<>();
        List<BookingSeat> bookingSeats = new ArrayList<>();
        List<PassengerResponse> responses = new ArrayList<>();

        for (int i = 0;i < seats.size();i++){
            Seat seat = seats.get(i);
            PassengerRequest pReq = requests.get(i);

            Passenger p = new Passenger();
            p.setBooking(booking);
            p.setName(pReq.getName());
            p.setAge(pReq.getAge());
            p.setGender(pReq.getGender());
            p.setSeatNumber(seat.getCoach() + "-" + seat.getSeatNumber());
            passengers.add(p);

            BookingSeat bs = new BookingSeat();
            bs.setBooking(booking);
            bs.setSeat(seat);
            bs.setFromSeq(sourceStop.getSequenceNumber());
            bs.setToSeq(destStop.getSequenceNumber());
            bookingSeats.add(bs);

            responses.add(PassengerResponse.builder()
                    .name(pReq.getName())
                    .age(pReq.getAge())
                    .gender(pReq.getGender())
                    .seatNumber(seat.getSeatNumber().toString())
                    .coach(seat.getCoach())
                    .build()
            );
        }
        passengerRepository.saveAll(passengers);
        bookingSeatRepository.saveAll(bookingSeats);

        return responses;
    }

    private BookingResponse buildResponse(Booking booking, Train train, String src, String dst, List<PassengerResponse> passengers){
        return BookingResponse.builder()
                .id(booking.getId()).pnr(booking.getPnr())
                .trainId(train.getId()).trainNumber(train.getTrainNumber()).trainName(train.getTrainName())
                .journeyDate(booking.getJourneyDate()).sourceCode(src).destinationCode(dst)
                .status(booking.getStatus()).totalFare(booking.getTotalFare()).bookedAt(booking.getCreatedAt())
                .passengers(passengers).build();
    }

    private BookingResponse buildExistingResponse(Booking b){
        List<Passenger> passengers = passengerRepository.findByBookingId(b.getId());

        List<PassengerResponse> passengerResponses = passengers.stream()
                .map(p -> {
                    String[] parts = p.getSeatNumber().split("-");
                    return PassengerResponse.builder()
                            .name(p.getName()).age(p.getAge()).gender(p.getGender())
                            .seatNumber(parts[1]).coach(parts[0])
                            .build();
                }).toList();
        return buildResponse(b,b.getTrain(),b.getSourceCode(),b.getDestinationCode(),passengerResponses);
    }

    private void validateBookingRequest(BookingRequest request){
        if (request == null) throw new InvalidBookingException("Request cannot be null");

        if (request.getPassengers() == null || request.getPassengers().isEmpty()){
            throw new InvalidBookingException("At least one passenger is required");
        }
        if (request.getPassengers().size() > 6){
            throw new InvalidBookingException("Maximum 6 passengers allowed");
        }

        if (request.getJourneyDate() == null || request.getJourneyDate().isBefore(LocalDate.now())){
            throw new InvalidBookingException("Journey date cannot be in the past");
        }
    }

}
