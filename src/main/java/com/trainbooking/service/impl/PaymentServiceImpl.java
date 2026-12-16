package com.trainbooking.service.impl;

import com.trainbooking.dto.request.PaymentRequest;
import com.trainbooking.dto.response.PaymentResponse;
import com.trainbooking.entity.Booking;
import com.trainbooking.entity.Payment;
import com.trainbooking.enums.PaymentStatus;
import com.trainbooking.exception.PaymentFailedException;
import com.trainbooking.exception.ResourceNotFoundException;
import com.trainbooking.repository.BookingRepository;
import com.trainbooking.repository.PaymentRepository;
import com.trainbooking.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;

    @Override
    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {

        Optional<Payment> existingPayment = paymentRepository.findByIdempotencyKey(request.getIdempotencyKey());
        if (existingPayment.isPresent()) {
            log.info("Idempotency hit for payment key: {}", request.getIdempotencyKey());
            return buildResponse(existingPayment.get());
        }


        Booking booking = bookingRepository.findByPnr(request.getPnr())
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "pnr", request.getPnr()));


        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setIdempotencyKey(request.getIdempotencyKey());
        payment.setAmount(request.getAmount());

        if (Boolean.TRUE.equals(request.getSimulateSuccess())) {
            payment.setStatus(PaymentStatus.SUCCESS);
            payment = paymentRepository.saveAndFlush(payment);
            log.info("Payment success for PNR: {}", request.getPnr());
            return buildResponse(payment);
        } else {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason("Simulated payment failure");
            payment = paymentRepository.saveAndFlush(payment);
            log.warn("Payment failed for PNR: {}", request.getPnr());
            throw new PaymentFailedException("Payment failed for PNR: " + request.getPnr());
        }
    }

    private PaymentResponse buildResponse(Payment payment) {
        return PaymentResponse.builder()
                .paymentId(payment.getId())
                .pnr(payment.getBooking().getPnr())
                .amount(payment.getAmount())
                .status(payment.getStatus())
                .failureReason(payment.getFailureReason())
                .build();
    }
}