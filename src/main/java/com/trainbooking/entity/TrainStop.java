package com.trainbooking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
@Entity
@Table(
        name = "train_stops",
        uniqueConstraints = @UniqueConstraint(columnNames = {"train_id","sequence_number"}),
        indexes = {
                @Index(name = "idx_train_stop_train_station",columnList = "train_id,station_id"),
                @Index(name = "idx_train_stop_train_seq",columnList = "train_id,sequence_number")
        }
)
public class TrainStop extends BaseEntity{
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "train_id",nullable = false)
    private Train train;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "station_id",nullable = false)
    private Station station;

    @Column(name = "sequence_number",nullable = false)
    private Integer sequenceNumber;

    @Column(name = "arrival_time")
    private LocalTime arrivalTime;

    @Column(name = "departure_time")
    private LocalTime departureTime;

    @Column(name = "day_offset",nullable = false)
    private Integer dayOffset = 0;
}
