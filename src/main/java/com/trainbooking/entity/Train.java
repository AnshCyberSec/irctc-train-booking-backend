package com.trainbooking.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
@Entity
@Table(name = "trains",uniqueConstraints = @UniqueConstraint(columnNames = "train_number"))
public class Train extends BaseEntity{

    @Column(name = "train_number", nullable = false,length = 10)
    private String trainNumber;

    @Column(name = "train_name",nullable = false, length = 150)
    private String trainName;

    @Column(name = "source",nullable = false,length = 100)
    private String source;

    @Column(name = "destination",nullable = false,length = 100)
    private String destination;

    @Column(name = "departure_time",nullable = false)
    private LocalTime departureTime;

    @Column(name = "arrival_time",nullable = false)
    private LocalTime arrivalTime;

    @Column(name = "total_seats",nullable = false)
    private Integer totalSeats;

    @Column(name = "active",nullable = false)
    private boolean active = true;
}
