package com.trainbooking.repository;

import com.trainbooking.entity.TrainSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.swing.text.html.Option;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TrainScheduleRepository extends JpaRepository<TrainSchedule, Long> {
    Optional<TrainSchedule> findByTrainIdAndJourneyDate(Long trainId, LocalDate journeyDate);

    @Query("""
            SELECT ts.train.id FROM TrainSchedule ts
            WHERE ts.journeyDate = :journeyDate
            """)
    List<Long> findTrainIdsByJourneyDate(@Param("journeyDate") LocalDate journeyDate);

    boolean existsByTrainIdAndJourneyDate(Long trainId, LocalDate journeyDate);
}
