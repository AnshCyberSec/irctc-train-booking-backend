package com.trainbooking.service;

import com.trainbooking.enums.SeatClass;

import java.math.BigDecimal;

public interface FareCalculationService {
    BigDecimal calculateFare(SeatClass seatClass, int passengerCount);
}
