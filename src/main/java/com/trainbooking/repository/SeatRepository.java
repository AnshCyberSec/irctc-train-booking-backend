package com.trainbooking.repository;

import com.trainbooking.entity.Seat;
import com.trainbooking.enums.SeatClass;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByTrainIdAndSeatClass(Long trainId, SeatClass seatClass);

    long countByTrainIdAndSeatClass(Long trainId, SeatClass seatClass);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT s FROM Seat s
            WHERE s.train.id = :trainId
              AND s.seatClass = :seatClass
              AND NOT EXISTS (
                  SELECT 1 FROM BookingSeat bs
                  JOIN bs.booking b
                  WHERE bs.seat = s
                    AND b.journeyDate = :journeyDate
                    AND b.status = 'CONFIRMED'
                    AND bs.fromSeq < :destSeq
                    AND bs.toSeq > :sourceSeq
              )
            ORDER BY s.coach ASC, s.seatNumber ASC
            """)
    List<Seat> findAvailableSeatsForSegmentWithLock(
            @Param("trainId") Long trainId,
            @Param("seatClass") SeatClass seatClass,
            @Param("journeyDate") LocalDate journeyDate,
            @Param("sourceSeq") Integer sourceSeq,
            @Param("destSeq") Integer destSeq
    );

    @Query("""
            SELECT s FROM Seat s
            WHERE s.train.id = :trainId
              AND s.seatClass = :seatClass
              AND NOT EXISTS (
                  SELECT 1 FROM BookingSeat bs
                  JOIN bs.booking b
                  WHERE bs.seat = s
                    AND b.journeyDate = :journeyDate
                    AND b.status = 'CONFIRMED'
                    AND bs.fromSeq < :destSeq
                    AND bs.toSeq > :sourceSeq
              )
            """)
    List<Seat> findAvailableSeatsForSegment(
            @Param("trainId") Long trainId,
            @Param("seatClass") SeatClass seatClass,
            @Param("journeyDate") LocalDate journeyDate,
            @Param("sourceSeq") Integer sourceSeq,
            @Param("destSeq") Integer destSeq
    );


    @Query("""
            SELECT COUNT(bs) > 0 FROM BookingSeat bs
            JOIN bs.booking b
            WHERE bs.seat.id = :seatId
              AND b.journeyDate = :journeyDate
              AND b.status = 'CONFIRMED'
              AND bs.fromSeq < :destSeq
              AND bs.toSeq > :sourceSeq
            """)
    boolean isSeatBookedForSegment(
            @Param("seatId") Long seatId,
            @Param("journeyDate") LocalDate journeyDate,
            @Param("sourceSeq") Integer sourceSeq,
            @Param("destSeq") Integer destSeq
    );


}
