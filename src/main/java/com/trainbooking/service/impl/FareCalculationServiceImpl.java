package com.trainbooking.service.impl;

import com.trainbooking.enums.SeatClass;
import com.trainbooking.service.FareCalculationService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class FareCalculationServiceImpl implements FareCalculationService {

    @Override
    public BigDecimal calculateFare(SeatClass seatClass, int passengerCount) {
        if (passengerCount <= 0){
            throw new IllegalArgumentException("Passenger count must be positive");
        }

        BigDecimal baseFare = switch (seatClass){
            case SL -> new BigDecimal("500");
            case _3A -> new BigDecimal("1500");
            case _2A -> new BigDecimal("2000");
            case _1A -> new BigDecimal("3000");
            case CC -> new BigDecimal("1200");
            case EC -> new BigDecimal("3500");
        };
        return baseFare.multiply(new BigDecimal(passengerCount));
    }
}
