package com.trainbooking.service.impl;

import com.trainbooking.dto.response.PassengerResponse;
import com.trainbooking.dto.response.PnrStatusResponse;
import com.trainbooking.entity.Booking;
import com.trainbooking.entity.BookingSeat;
import com.trainbooking.entity.Passenger;
import com.trainbooking.exception.ResourceNotFoundException;
import com.trainbooking.mapper.BookingMapper;
import com.trainbooking.repository.BookingRepository;
import com.trainbooking.repository.BookingSeatRepository;
import com.trainbooking.repository.PassengerRepository;
import com.trainbooking.service.PnrService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Service
public class PnrStatusServiceImpl implements PnrService {

    private final BookingRepository bookingRepository;
    private final PassengerRepository passengerRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final BookingMapper bookingMapper;

    @Override
    @Transactional(readOnly = true)
    public PnrStatusResponse getPnrStatus(String pnr) {
        if (pnr == null || pnr.isBlank()){
            throw new ResourceNotFoundException("PNR", "pnr",pnr);
        }

        Booking booking = bookingRepository.findPnrWithDetails(pnr)
                .orElseThrow(()-> new ResourceNotFoundException("Booking","pnr",pnr));

        List<Passenger> passengers = passengerRepository.findByBookingId(booking.getId());

        List<BookingSeat> bookingSeats = bookingSeatRepository.findByBookingId(booking.getId());

        List<PassengerResponse> passengerResponses = buildPassengerResponses(passengers,bookingSeats);

        PnrStatusResponse response = bookingMapper.toPnrStatusResponse(booking);

        return PnrStatusResponse.builder()
                .pnr(response.getPnr())
                .trainNumber(response.getTrainNumber())
                .trainName(response.getTrainName())
                .journeyDate(response.getJourneyDate())
                .sourceCode(response.getSourceCode())
                .destinationCode(response.getDestinationCode())
                .status(response.getStatus())
                .totalFare(booking.getTotalFare())
                .passengers(passengerResponses)
                .build();
    }

    private List<PassengerResponse> buildPassengerResponses(List<Passenger> passengers, List<BookingSeat> bookingSeats){
        return java.util.stream.IntStream.range(0,passengers.size())
                .mapToObj(i -> {
                    Passenger p = passengers.get(i);
                    BookingSeat bs = (i < bookingSeats.size()) ? bookingSeats.get(i) : null;

                    return PassengerResponse.builder()
                            .name(p.getName())
                            .age(p.getAge())
                            .gender(p.getGender())
                            .seatNumber(p.getSeatNumber() != null ? p.getSeatNumber().split("-")[1] : null)
                            .coach(bs != null ? bs.getSeat().getCoach() :
                                    p.getSeatNumber() != null ? p.getSeatNumber().split("-")[0] : null)
                            .build();

                })
                .toList();
    }
}
