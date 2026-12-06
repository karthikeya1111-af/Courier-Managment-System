package com.cms.controller;

import com.cms.dto.response.ApiResponse;
import com.cms.dto.response.TrackingResponse;
import com.cms.service.CourierService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tracking")
@RequiredArgsConstructor
@Tag(name = "Tracking", description = "Public courier tracking by tracking number")
public class TrackingController {

    private final CourierService courierService;

    @GetMapping("/{trackingNumber}")
    public ResponseEntity<ApiResponse<TrackingResponse>> track(@PathVariable String trackingNumber) {
        TrackingResponse response = courierService.trackByTrackingNumber(trackingNumber);
        return ResponseEntity.ok(ApiResponse.success("Tracking details retrieved", response));
    }
}
