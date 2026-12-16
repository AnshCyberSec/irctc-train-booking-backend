package com.trainbooking.service;

import com.trainbooking.dto.request.BookingRequest;
import com.trainbooking.dto.response.BookingResponse;

public interface BookingService {
    BookingResponse bookTicket(BookingRequest request);
}
