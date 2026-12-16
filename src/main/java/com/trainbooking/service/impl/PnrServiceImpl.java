package com.trainbooking.service.impl;

import com.trainbooking.repository.BookingRepository;
import com.trainbooking.service.PnrGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Slf4j
@Service@RequiredArgsConstructor
public class PnrServiceImpl implements PnrGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int MAX_ATTEMPTS = 10;

    private final BookingRepository bookingRepository;

    @Override
    public String generatePnr() {
        for(int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++){
            long number  = RANDOM.nextLong(9_000_000_000L);

            String pnr = String.format("%010d",number);

            if (!bookingRepository.existsByPnr(pnr)){
                log.debug("Generated PNR :{} (attempt {})", pnr, attempt);
                return pnr;
            }
            log.warn("PNR collision detected: {}. Retrying (attempt {}/{})", pnr, attempt, MAX_ATTEMPTS);
        }
        throw new IllegalStateException("Failed to generate unique PNR after " + MAX_ATTEMPTS + " attempts");
    }
}
