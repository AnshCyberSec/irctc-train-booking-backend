package com.trainbooking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(
        name = "train_schedules",
        uniqueConstraints = @UniqueConstraint(columnNames = {"train_id","journey_date"}),
        indexes = @Index(name = "idx_train_schedule_train_date",columnList = "train_id,journey_date")
)
public class TrainSchedule extends BaseEntity{
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "train_id",nullable = false)
    private Train train;

    @Column(name = "journey_date",nullable = false)
    private LocalDate journeyDate;
}
