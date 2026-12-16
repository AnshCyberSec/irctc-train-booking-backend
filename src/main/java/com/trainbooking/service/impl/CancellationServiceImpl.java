package com.trainbooking.service.impl;

import com.trainbooking.dto.response.BookingResponse;
import com.trainbooking.dto.response.PassengerResponse;
import com.trainbooking.entity.Booking;
import com.trainbooking.entity.BookingSeat;
import com.trainbooking.entity.Passenger;
import com.trainbooking.enums.BookingStatus;
import com.trainbooking.exception.BookingAlreadyCancelledException;
import com.trainbooking.exception.ResourceNotFoundException;
import com.trainbooking.exception.UnauthorizedBookingAccessException;
import com.trainbooking.repository.BookingRepository;
import com.trainbooking.repository.BookingSeatRepository;
import com.trainbooking.repository.PassengerRepository;
import com.trainbooking.security.CustomUserDetails;
import com.trainbooking.service.CancellationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CancellationServiceImpl implements CancellationService {

    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final PassengerRepository passengerRepository;

    @Override
    @Transactional
    public BookingResponse cancelBooking(String pnr) {
        if (pnr == null || pnr.isBlank()) {
            throw new ResourceNotFoundException("Booking", "pnr", pnr);
        }

        Booking booking = bookingRepository.findPnrWithDetails(pnr)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "pnr", pnr));

        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!booking.getUser().getId().equals(userDetails.getId())) {
            throw new UnauthorizedBookingAccessException("You are not authorized to cancel this booking");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BookingAlreadyCancelledException("Booking with PNR " + pnr + " is already cancelled");
        }

        List<BookingSeat> bookingSeats = bookingSeatRepository.findByBookingId(booking.getId());
        bookingSeatRepository.deleteAll(bookingSeats);
        bookingSeatRepository.flush();

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.saveAndFlush(booking);

        log.info("Booking cancelled. PNR: {}, Seats released: {}", pnr, bookingSeats.size());

        return buildResponse(booking);
    }

    private BookingResponse buildResponse(Booking booking) {
        List<Passenger> passengers = passengerRepository.findByBookingId(booking.getId());

        List<PassengerResponse> passengerResponses = passengers.stream()
                .map(p -> {
                    String[] parts = p.getSeatNumber() != null
                            ? p.getSeatNumber().split("-")
                            : new String[]{"", ""};
                    return PassengerResponse.builder()
                            .name(p.getName())
                            .age(p.getAge())
                            .gender(p.getGender())
                            .seatNumber(parts.length > 1 ? parts[1] : "")
                            .coach(parts.length > 0 ? parts[0] : "")
                            .build();
                })
                .toList();

        return BookingResponse.builder()
                .id(booking.getId())
                .pnr(booking.getPnr())
                .trainId(booking.getTrain().getId())
                .trainNumber(booking.getTrain().getTrainNumber())
                .trainName(booking.getTrain().getTrainName())
                .journeyDate(booking.getJourneyDate())
                .sourceCode(booking.getSourceCode())
                .destinationCode(booking.getDestinationCode())
                .status(booking.getStatus())
                .totalFare(booking.getTotalFare())
                .bookedAt(booking.getCreatedAt())
                .passengers(passengerResponses)
                .build();
    }
}