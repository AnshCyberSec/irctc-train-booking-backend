package com.trainbooking.repository;

import com.trainbooking.entity.Booking;
import com.trainbooking.enums.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.swing.text.html.Option;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByPnr(String pnr);

    @Query("""
            SELECT b FROM Booking b
            JOIN FETCH b.train
            WHERE b.user.id = :userId
              AND (:status IS NULL OR b.status = :status)
            """)
    Page<Booking> findUserBookings(
            @Param("userId") Long userId,
            @Param("status") BookingStatus status,
            Pageable pageable
    );


    @Query("""
            SELECT b FROM Booking b
            JOIN FETCH b.train
            JOIN FETCH b.user
            WHERE b.pnr = :pnr
            """)
    Optional<Booking> findPnrWithDetails(@Param("pnr") String pnr);

    boolean existsByPnr(String pnr);


    Optional<Booking> findByIdempotencyKey(String idempotencyKey);
}
