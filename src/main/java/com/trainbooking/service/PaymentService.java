package com.trainbooking.service;

import com.trainbooking.dto.request.PaymentRequest;
import com.trainbooking.dto.response.PaymentResponse;

public interface PaymentService {
    PaymentResponse processPayment(PaymentRequest request);
}
