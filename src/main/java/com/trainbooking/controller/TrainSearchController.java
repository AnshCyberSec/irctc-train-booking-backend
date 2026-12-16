package com.trainbooking.controller;

import com.trainbooking.dto.request.TrainSearchRequest;
import com.trainbooking.dto.response.ApiResponse;
import com.trainbooking.dto.response.PageResponse;
import com.trainbooking.dto.response.TrainSearchResponse;
import com.trainbooking.service.TrainSearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trains")
@RequiredArgsConstructor
@Tag(name = "Train Search", description = "Public endpoint to search trains between stations")
public class TrainSearchController {

    private final TrainSearchService trainSearchService;

    @PostMapping("/search")
    @Operation(summary = "Search trains by source, destination and journey date")
    public ResponseEntity<ApiResponse<PageResponse<TrainSearchResponse>>> searchTrains(
            @Valid @RequestBody TrainSearchRequest request,
            @PageableDefault(size = 10)Pageable pageable
            ){
        Page<TrainSearchResponse> page = trainSearchService.searchTrains(request,pageable);

        return ResponseEntity.ok(ApiResponse.success("Search results fetched",PageResponse.from(page)));
    }
}
