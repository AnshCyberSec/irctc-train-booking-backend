package com.trainbooking.service;

import com.trainbooking.dto.response.BookingResponse;

public interface CancellationService {
    BookingResponse cancelBooking(String pnr);
}
