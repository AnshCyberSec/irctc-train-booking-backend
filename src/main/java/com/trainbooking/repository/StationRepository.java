package com.trainbooking.repository;

import com.trainbooking.entity.Station;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StationRepository extends JpaRepository<Station, Long> {
    Optional<Station> findByCode(String code);
    boolean existsByCode(String code);

    @Query("SELECT s FROM Station s WHERE s.code IN :codes")
    List<Station> findByCodeIn(@Param("codes") List<String> codes);
}
