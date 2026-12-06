package com.trainbooking.service.impl;

import com.trainbooking.dto.request.TrainCreateRequest;
import com.trainbooking.entity.Train;
import com.trainbooking.service.TrainService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public class TrainServiceImpl implements TrainService {
    @Override
    public Train CreateTrain(TrainCreateRequest request) {

        return null;
    }


    @Override
    public Train getTrainById(Long trainId) {
        return null;
    }

    @Override
    public Train getTrainByNumber(String trainNumber) {
        return null;
    }

    @Override
    public Page<Train> getAllActiveTrains(Pageable pageable) {
        return null;
    }
}
