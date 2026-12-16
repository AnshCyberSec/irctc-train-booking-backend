package com.trainbooking.service;

import com.trainbooking.dto.request.TrainCreateRequest;
import com.trainbooking.entity.Train;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TrainService {
    Train CreateTrain(TrainCreateRequest request);
    Train getTrainById(Long trainId);

    Train getTrainByNumber(String trainNumber);

    Page<Train> getAllActiveTrains(Pageable pageable);


}
