package com.cms.controller;

import com.cms.dto.request.UpdateStatusRequest;
import com.cms.dto.request.IssueReportRequest;
import com.cms.dto.request.UpdateAgentProfileRequest;
import com.cms.dto.response.ApiResponse;
import com.cms.dto.response.CourierResponse;
import com.cms.dto.response.IssueReportResponse;
import com.cms.service.CourierService;
import com.cms.service.DeliveryAgentService;
import com.cms.service.IssueReportService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/agent")
@RequiredArgsConstructor
@Tag(name = "Delivery Agent", description = "Delivery-agent-only endpoints")
public class AgentController {

    private final CourierService courierService;
    private final DeliveryAgentService deliveryAgentService;
    private final IssueReportService issueReportService;

    @GetMapping("/deliveries")
    public ResponseEntity<ApiResponse<Page<CourierResponse>>> myDeliveries(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ApiResponse.success("Assigned deliveries retrieved",
                courierService.getAgentDeliveries(authentication.getName(), pageable)));
    }

    @PutMapping("/deliveries/{id}/accept")
    public ResponseEntity<ApiResponse<CourierResponse>> accept(Authentication authentication, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Delivery accepted",
                courierService.acceptDelivery(authentication.getName(), id)));
    }

    @PutMapping("/deliveries/{id}/status")
    public ResponseEntity<ApiResponse<CourierResponse>> updateStatus(Authentication authentication,
                                                                      @PathVariable Long id,
                                                                      @Valid @RequestBody UpdateStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Delivery status updated",
                courierService.updateStatus(id, request, "AGENT:" + authentication.getName())));
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProfile(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved",
                deliveryAgentService.getProfile(authentication.getName())));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateProfile(Authentication authentication,
                                                                           @RequestBody UpdateAgentProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully",
                deliveryAgentService.updateProfile(authentication.getName(), request)));
    }

    @PostMapping("/issues")
    public ResponseEntity<ApiResponse<IssueReportResponse>> reportIssue(Authentication authentication,
                                                                         @Valid @RequestBody IssueReportRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Issue reported successfully",
                issueReportService.reportIssue(authentication.getName(), request)));
    }
}
