package com.trainbooking.entity;

import com.trainbooking.enums.BookingStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(
        name = "bookings",
        uniqueConstraints ={
                @UniqueConstraint(columnNames = "pnr"),
                @UniqueConstraint(columnNames = "idempotency_key")
        },
        indexes = {
                @Index(name = "idx_booking_user_created",columnList = "user_id,created_at"),
                @Index(name = "idx_booking_train_date_status",columnList = "train_id,journey_date,status")
        }
)
public class Booking extends BaseEntity{
    @Column(name = "pnr",nullable = false,length = 10)
    private String pnr;

    @Column(name = "idempotency_key",nullable = false,length = 64)
    private String idempotencyKey;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "user_id",nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "train_id",nullable = false)
    private Train train;

    @Column(name = "journey_date",nullable = false)
    private LocalDate journeyDate;

    @Column(name = "source_seq",nullable = false)
    private Integer sourceSeq;

    @Column(name = "destination_seq",nullable = false)
    private Integer destinationSeq;

    @Column(name = "source_code",nullable = false,length = 10)
    private String sourceCode;

    @Column(name = "destination_code",nullable = false,length = 10)
    private String destinationCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "status",nullable = false,length = 20)
    private BookingStatus status;

    @Column(name = "total_fare",nullable = false)
    private java.math.BigDecimal totalFare;

    @OneToMany(mappedBy = "booking",cascade = CascadeType.ALL,orphanRemoval = true,fetch = FetchType.LAZY)
    private List<Passenger> passengers = new ArrayList<>();

    @OneToMany(mappedBy = "booking",cascade = CascadeType.ALL,orphanRemoval = true,fetch = FetchType.LAZY)
    private List<BookingSeat> bookingSeats = new ArrayList<>();
}
