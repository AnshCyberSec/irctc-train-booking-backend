package com.trainbooking.service;

import com.trainbooking.dto.request.TrainSearchRequest;
import com.trainbooking.dto.response.TrainSearchResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TrainSearchService {
    Page<TrainSearchResponse> searchTrains(TrainSearchRequest request, Pageable pageable);
}
