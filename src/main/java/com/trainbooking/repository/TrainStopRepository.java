package com.trainbooking.repository;

import com.trainbooking.entity.TrainStop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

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
}
