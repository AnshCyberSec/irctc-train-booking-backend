package com.trainbooking.controller;

import com.trainbooking.dto.response.ApiResponse;
import com.trainbooking.dto.response.PnrStatusResponse;
import com.trainbooking.service.PnrService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pnr")
@RequiredArgsConstructor
@Tag(name = "PNR Status",description = "Check PNR status")
public class PnrStatusController {

    private final PnrService pnrService;

    @GetMapping("/{pnr}")
    @Operation(summary = "Get PNR status by PNR number")
    public ResponseEntity<ApiResponse<PnrStatusResponse>> getPnrStatus(@PathVariable String pnr){
        PnrStatusResponse response = pnrService.getPnrStatus(pnr);
        return ResponseEntity.ok(ApiResponse.success("PNR status fetched",response));
    }
}
