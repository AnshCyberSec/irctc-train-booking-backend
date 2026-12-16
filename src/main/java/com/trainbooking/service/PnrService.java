package com.trainbooking.service;

import com.trainbooking.dto.response.PnrStatusResponse;

public interface PnrService {
    PnrStatusResponse getPnrStatus(String pnr);
}
