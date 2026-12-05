package com.trainbooking.entity;

import com.trainbooking.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(
        name = "payments",
        uniqueConstraints = @UniqueConstraint(columnNames = "idempotency_key")
)
public class Payment extends BaseEntity{
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "booking_id",nullable = false)
    private Booking booking;

    @Column(name = "idempotency_key",nullable = false,length = 64)
    private String idempotencyKey;

    @Column(name = "amount",nullable = false,precision = 10,scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status",nullable = false,length = 20)
    private PaymentStatus status;

    @Column(name = "failure_reason",length = 255)
    private String failureReason;
}
