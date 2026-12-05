package com.trainbooking.entity;

import com.trainbooking.enums.Gender;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "passengers")
public class Passenger extends BaseEntity{
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "booking_id",nullable = false)
    private Booking booking;

    @Column(name = "name",nullable = false,length = 100)
    private String name;

    @Column(name = "age",nullable = false)
    private Integer age;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender",nullable = false,length = 10)
    private Gender gender;

    @Column(name = "seat_number",length = 10)
    private String seatNumber;
}
