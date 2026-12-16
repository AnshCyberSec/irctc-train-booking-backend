package com.trainbooking.service.impl;

import com.trainbooking.dto.response.BookingResponse;
import com.trainbooking.dto.response.PassengerResponse;
import com.trainbooking.entity.Booking;
import com.trainbooking.entity.Passenger;
import com.trainbooking.enums.BookingStatus;
import com.trainbooking.mapper.BookingMapper;
import com.trainbooking.repository.BookingRepository;
import com.trainbooking.repository.PassengerRepository;
import com.trainbooking.security.CustomUserDetails;
import com.trainbooking.service.BookingHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingHistoryServiceImpl implements BookingHistoryService {

    private final BookingRepository bookingRepository;
    private final PassengerRepository passengerRepository;
    private final BookingMapper bookingMapper;

    private static final Set<String> ALLOWED_SORT_PROPERTIES = Set.of("createdAt", "journeyDate", "status");

    @Override
    @Transactional(readOnly = true)
    public Page<BookingResponse> getUserBookings(BookingStatus status, Pageable pageable) {

        validatePageable(pageable);

        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        Page<Booking> bookings = bookingRepository.findUserBookings(
                userDetails.getId(),status,pageable
        );

        return bookings.map(booking -> {
            BookingResponse response = bookingMapper.toResponse(booking);

            List<Passenger> passengers = passengerRepository.findByBookingId(booking.getId());
            List<PassengerResponse> passengerResponses = passengers.stream()
                    .map(p -> {
                        String[] parts = p.getSeatNumber() != null
                                 ? p.getSeatNumber().split("-")
                                :new String[]{"",""};
                        return PassengerResponse.builder()
                                .name(p.getName())
                                .age(p.getAge())
                                .gender(p.getGender())
                                .seatNumber(parts.length > 1 ? parts[1] :"")
                                .coach(parts.length > 0 ? parts[0] : "")
                                .build();
                    })
                    .toList();
            return BookingResponse.builder()
                    .id(response.getId())
                    .pnr(response.getPnr())
                    .trainId(response.getTrainId())
                    .trainNumber(response.getTrainNumber())
                    .trainName(response.getTrainName())
                    .journeyDate(response.getJourneyDate())
                    .sourceCode(response.getSourceCode())
                    .destinationCode(response.getDestinationCode())
                    .status(response.getStatus())
                    .totalFare(response.getTotalFare())
                    .bookedAt(response.getBookedAt())
                    .passengers(passengerResponses)
                    .build();
        });
    }

    private void validatePageable(Pageable pageable){
        if (pageable == null){
            throw new IllegalArgumentException("Pageable cannot be null");
        }

        if (pageable.getPageSize() <= 0 || pageable.getPageSize() > 50){
            throw new IllegalArgumentException("Page size must be between 1 and 50");
        }

        pageable.getSort().forEach(order -> {
            if (!ALLOWED_SORT_PROPERTIES.contains(order.getProperty())){
                throw new IllegalArgumentException("Invalid sort property:" + order.getProperty());
            }
        });
    }
}
