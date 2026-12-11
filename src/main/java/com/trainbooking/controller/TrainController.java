package com.trainbooking.controller;

import com.trainbooking.dto.request.TrainCreateRequest;
import com.trainbooking.dto.request.TrainUpdateRequest;
import com.trainbooking.dto.response.ApiResponse;
import com.trainbooking.dto.response.PageResponse;
import com.trainbooking.dto.response.TrainResponse;
import com.trainbooking.service.TrainService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

// ... imports same ...

@RestController
@RequestMapping("/api/admin/trains")
@RequiredArgsConstructor
@Tag(name = "Admin - Train Management", description = "Admin-only endpoints to create, update, and manage trains")
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasRole('ADMIN')")
public class TrainController {
    private final TrainService trainService;

    @PostMapping
    @Operation(summary = "Create a new train with route stops")
    public ResponseEntity<ApiResponse<TrainResponse>> createTrain(@Valid @RequestBody TrainCreateRequest request){
        TrainResponse response = trainService.createTrain(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Train created successfully",response));
    }

    @GetMapping("/{trainId}")
    @Operation(summary = "Get train details by ID (include route stops)")
    public ResponseEntity<ApiResponse<TrainResponse>> getTrainById(@PathVariable Long trainId){
        TrainResponse response = trainService.getTrainById(trainId);
        return ResponseEntity.ok(ApiResponse.success("Train fetched successfully",response));
    }

    @GetMapping
    @Operation(summary = "Get all trains(paginated, route stops not included)")
    public ResponseEntity<ApiResponse<PageResponse<TrainResponse>>> getAllTrains(@PageableDefault(size = 10,sort = "createdAt")Pageable pageable){
        Page<TrainResponse> page = trainService.getAllTrains(pageable);
        return ResponseEntity.ok(ApiResponse.success("Train fetched successfully",PageResponse.from(page)));
    }

    @PutMapping("/{trainId}") // <--- {trainId} add karo
    @Operation(summary = "Update train details (name, timings, active status)")
    public ResponseEntity<ApiResponse<TrainResponse>> updateTrain(@PathVariable Long trainId, @Valid @RequestBody TrainUpdateRequest request){
        TrainResponse response = trainService.updateTrain(trainId,request);
        return ResponseEntity.ok(ApiResponse.success("Train updated successfully",response));
    }

    @PatchMapping("/{trainId}/deactivate")
    @Operation(summary = "Deactivate a train (soft delete)")
    public ResponseEntity<ApiResponse<Void>> deactivateTrain(@PathVariable Long trainId){
        trainService.deactivateTrain(trainId);
        return ResponseEntity.ok(ApiResponse.success("Train deactivated successfully",null));
    }
}