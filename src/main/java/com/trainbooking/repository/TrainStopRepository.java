package com.trainbooking.repository;

import com.trainbooking.dto.response.TrainSearchResponse;
import com.trainbooking.entity.TrainStop;
import com.trainbooking.repository.projection.TrainSearchProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TrainStopRepository extends JpaRepository<TrainStop,Long> {
    List<TrainStop> findByTrainIdOrderBySequenceNumberAsc(Long trainId);

    @Query("""
            SELECT ts FROM TrainStop ts
            WHERE ts.train.id = :trainId
              AND ts.station.code = :stationCode
            """)
    Optional<TrainStop> findByTrainIdAndStationCode(
            @Param("trainId") Long trainId,
            @Param("stationCode") String stationCode
    );

    @Query("""
            SELECT ts.train.id FROM TrainStop ts
            WHERE ts.station.code = :stationCode
              AND ts.train.active = true
            """)
    List<Long> findActiveTrainIdsByStationCode(@Param("stationCode") String stationCode);


    @Query(value = """
            SELECT new com.trainbooking.repository.projection.TrainSearchProjection(
                t.id, t.trainNumber, t.trainName,
                src.station.code, src.station.name,
                src.departureTime, src.sequenceNumber, src.dayOffset,
                dest.station.code, dest.station.name,
                dest.arrivalTime, dest.sequenceNumber, dest.dayOffset
            )
            FROM Train t
            JOIN TrainStop src ON src.train.id = t.id AND src.station.code = :sourceCode
            JOIN TrainStop dest ON dest.train.id = t.id AND dest.station.code = :destCode
            WHERE src.sequenceNumber < dest.sequenceNumber
              AND t.active = true
              AND EXISTS (
                  SELECT 1 FROM TrainSchedule sch
                  WHERE sch.train.id = t.id AND sch.journeyDate = :journeyDate
              )
              AND NOT EXISTS (
                  SELECT 1 FROM TrainStop earlierSrc
                  WHERE earlierSrc.train.id = t.id
                    AND earlierSrc.station.code = :sourceCode
                    AND earlierSrc.sequenceNumber < src.sequenceNumber
              )
              AND NOT EXISTS (
                  SELECT 1 FROM TrainStop earlierDest
                  WHERE earlierDest.train.id = t.id
                    AND earlierDest.station.code = :destCode
                    AND earlierDest.sequenceNumber > src.sequenceNumber
                    AND earlierDest.sequenceNumber < dest.sequenceNumber
              )
            ORDER BY src.departureTime ASC, t.trainNumber ASC
            """,
            countQuery = """
            SELECT COUNT(DISTINCT t.id)
            FROM Train t
            JOIN TrainStop src ON src.train.id = t.id AND src.station.code = :sourceCode
            JOIN TrainStop dest ON dest.train.id = t.id AND dest.station.code = :destCode
            WHERE src.sequenceNumber < dest.sequenceNumber
              AND t.active = true
              AND EXISTS (
                  SELECT 1 FROM TrainSchedule sch
                  WHERE sch.train.id = t.id AND sch.journeyDate = :journeyDate
              )
              AND NOT EXISTS (
                  SELECT 1 FROM TrainStop earlierSrc
                  WHERE earlierSrc.train.id = t.id
                    AND earlierSrc.station.code = :sourceCode
                    AND earlierSrc.sequenceNumber < src.sequenceNumber
              )
              AND NOT EXISTS (
                  SELECT 1 FROM TrainStop earlierDest
                  WHERE earlierDest.train.id = t.id
                    AND earlierDest.station.code = :destCode
                    AND earlierDest.sequenceNumber > src.sequenceNumber
                    AND earlierDest.sequenceNumber < dest.sequenceNumber
              )
            """)
    Page<TrainSearchProjection> searchTrains(
            @Param("sourceCode") String sourceCode,
            @Param("destCode") String destCode,
            @Param("journeyDate") LocalDate journeyDate,
            Pageable pageable
    );
}
