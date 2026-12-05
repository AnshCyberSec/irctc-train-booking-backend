package com.trainbooking.dto.response;

import com.trainbooking.enums.PaymentStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class PaymentResponse {

    private final Long paymentId;
    private final String pnr;
    private final BigDecimal amount;
    private final PaymentStatus status;
    private final String failureReason;
}