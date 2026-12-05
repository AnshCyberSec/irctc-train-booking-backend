package com.trainbooking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
        name = "booking_seats",
        indexes = {
                @Index(name = "idx_booking_seat_seat",columnList = "seat_id"),
                @Index(name = "idx_booking_seat_booking",columnList = "booking_id")
        }
)
public class BookingSeat extends BaseEntity{
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "booking_id",nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "seat_id",nullable = false)
    private Seat seat;

    @Column(name = "from_seq",nullable = false)
    private Integer fromSeq;

    @Column(name = "to_seq",nullable = false)
    private Integer toSeq;
}
