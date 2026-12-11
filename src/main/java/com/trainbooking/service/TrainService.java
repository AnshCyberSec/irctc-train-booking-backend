package com.trainbooking.service;

import com.trainbooking.dto.request.TrainCreateRequest;
import com.trainbooking.dto.request.TrainUpdateRequest;
import com.trainbooking.dto.response.TrainResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TrainService {
    TrainResponse createTrain(TrainCreateRequest request);

    TrainResponse getTrainById(Long trainId);

    Page<TrainResponse> getAllTrains(Pageable pageable);

    TrainResponse updateTrain(Long trainId, TrainUpdateRequest request);

    void deactivateTrain(Long trainId);

}
