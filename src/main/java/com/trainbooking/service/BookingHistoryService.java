package com.trainbooking.service;

import com.trainbooking.dto.response.BookingResponse;
import com.trainbooking.enums.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BookingHistoryService {
    Page<BookingResponse> getUserBookings(BookingStatus status, Pageable pageable);
}
