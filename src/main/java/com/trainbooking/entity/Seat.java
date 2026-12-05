package com.trainbooking.entity;

import com.trainbooking.enums.SeatClass;
import com.trainbooking.enums.SeatType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
        name = "seats",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"train_id","coach","seat_number"}
        ),
        indexes = @Index(name = "idx_seat_train_class",columnList = "train_id,seat_class")
)
public class Seat extends BaseEntity{
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "train_id",nullable = false)
    private Train train;

    @Column(name = "coach",nullable = false,length = 5)
    private String coach;

    @Column(name = "seat_number",nullable = false)
    private Integer seatNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "seat_class",nullable = false,length = 10)
    private SeatClass seatClass;

    @Enumerated(EnumType.STRING)
    @Column(name = "seat_type",nullable = false,length = 15)
    private SeatType seatType;
}
