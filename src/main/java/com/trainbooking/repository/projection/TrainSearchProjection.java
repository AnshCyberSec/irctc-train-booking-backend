package com.trainbooking.repository.projection;

import java.time.LocalTime;

public record TrainSearchProjection (
        Long trainId,
        String trainNumber,
        String trainName,
        String sourceCode,
        String sourceName,
        LocalTime departureTime,
        Integer sourceSeq,
        Integer sourceDayOffset,
        String destCode,
        String destName,
        LocalTime arrivalTime,
        Integer destSeq,
        Integer destDayOffset
){}