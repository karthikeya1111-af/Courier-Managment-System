package com.cms.controller;

import com.cms.dto.request.AssignAgentRequest;
import com.cms.dto.request.UpdateStatusRequest;
import com.cms.dto.request.AdminEditCourierRequest;
import com.cms.dto.request.UpdateAdminProfileRequest;
import com.cms.dto.response.ApiResponse;
import com.cms.dto.response.CourierResponse;
import com.cms.dto.response.DashboardStatsResponse;
import com.cms.dto.response.IssueReportResponse;
import com.cms.entity.User;
import com.cms.entity.enums.CourierStatus;
import com.cms.exception.ResourceNotFoundException;
import com.cms.repository.UserRepository;
import com.cms.service.CourierService;
import com.cms.service.CustomerService;
import com.cms.service.DashboardService;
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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Admin-only management endpoints")
public class AdminController {

    private final CourierService courierService;
    private final CustomerService customerService;
    private final DeliveryAgentService deliveryAgentService;
    private final DashboardService dashboardService;
    private final IssueReportService issueReportService;
    private final UserRepository userRepository;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> dashboard() {
        return ResponseEntity.ok(ApiResponse.success("Dashboard stats retrieved", dashboardService.getAdminDashboardStats()));
    }

    // ---------- Customers ----------
    @GetMapping("/customers")
    public ResponseEntity<ApiResponse<Page<Map<String, Object>>>> getCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        Pageable pageable = buildPageable(page, size, sortBy, direction);
        return ResponseEntity.ok(ApiResponse.success("Customers retrieved", customerService.getAllCustomers(pageable)));
    }

    @DeleteMapping("/customers/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.ok(ApiResponse.success("Customer removed", null));
    }

    // ---------- Delivery Agents ----------
    @GetMapping("/agents")
    public ResponseEntity<ApiResponse<Page<Map<String, Object>>>> getAgents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        Pageable pageable = buildPageable(page, size, sortBy, direction);
        return ResponseEntity.ok(ApiResponse.success("Delivery agents retrieved", deliveryAgentService.getAllAgents(pageable)));
    }

    @GetMapping("/agents/available")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAvailableAgents() {
        return ResponseEntity.ok(ApiResponse.success("Available agents retrieved", deliveryAgentService.getAvailableAgents()));
    }

    @DeleteMapping("/agents/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAgent(@PathVariable Long id) {
        deliveryAgentService.deleteAgent(id);
        return ResponseEntity.ok(ApiResponse.success("Delivery agent removed", null));
    }

    // ---------- Couriers ----------
    @GetMapping("/couriers")
    public ResponseEntity<ApiResponse<Page<CourierResponse>>> getAllCouriers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        Pageable pageable = buildPageable(page, size, sortBy, direction);
        return ResponseEntity.ok(ApiResponse.success("Couriers retrieved", courierService.getAllCouriers(pageable)));
    }

    @GetMapping("/couriers/search")
    public ResponseEntity<ApiResponse<Page<CourierResponse>>> searchCouriers(
            @RequestParam(required = false) String trackingNumber,
            @RequestParam(required = false) CourierStatus status,
            @RequestParam(required = false) String receiverName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ApiResponse.success("Search results",
                courierService.searchCouriers(trackingNumber, status, receiverName, pageable)));
    }

    @GetMapping("/couriers/{id}")
    public ResponseEntity<ApiResponse<CourierResponse>> getCourier(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Courier retrieved", courierService.getCourierById(id)));
    }

    @DeleteMapping("/couriers/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCourier(@PathVariable Long id) {
        courierService.deleteCourier(id);
        return ResponseEntity.ok(ApiResponse.success("Courier booking deleted successfully", null));
    }

    @PutMapping("/couriers/{id}/assign")
    public ResponseEntity<ApiResponse<CourierResponse>> assignAgent(@PathVariable Long id,
                                                                     @Valid @RequestBody AssignAgentRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Agent assigned successfully",
                courierService.assignAgent(id, request)));
    }

    @PutMapping("/couriers/{id}/status")
    public ResponseEntity<ApiResponse<CourierResponse>> updateStatus(@PathVariable Long id,
                                                                      @Valid @RequestBody UpdateStatusRequest request,
                                                                      Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Status updated successfully",
                courierService.updateStatus(id, request, "ADMIN:" + authentication.getName())));
    }

    @PutMapping("/couriers/{id}/confirm-delivery")
    public ResponseEntity<ApiResponse<CourierResponse>> confirmDelivery(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Delivery confirmed. Customer has been notified.",
                courierService.confirmDelivery(id)));
    }

    @PutMapping("/couriers/{id}/edit")
    public ResponseEntity<ApiResponse<CourierResponse>> editCourier(@PathVariable Long id,
                                                                     @Valid @RequestBody AdminEditCourierRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Courier updated successfully",
                courierService.editCourier(id, request)));
    }

    // ---------- Issue Reports ----------
    @GetMapping("/issues")
    public ResponseEntity<ApiResponse<List<IssueReportResponse>>> getAllIssues() {
        return ResponseEntity.ok(ApiResponse.success("Issue reports retrieved", issueReportService.getAllIssues()));
    }

    @PutMapping("/issues/{id}/resolve")
    public ResponseEntity<ApiResponse<IssueReportResponse>> resolveIssue(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Issue marked as resolved", issueReportService.markResolved(id)));
    }

    @PutMapping("/issues/{id}/notify-customer")
    public ResponseEntity<ApiResponse<IssueReportResponse>> notifyCustomer(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Customer notified and courier placed on hold",
                issueReportService.notifyCustomer(id)));
    }

    @PutMapping("/issues/{id}/reject")
    public ResponseEntity<ApiResponse<IssueReportResponse>> rejectIssue(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Issue report rejected", issueReportService.rejectReport(id)));
    }

    // ---------- Admin's own profile ----------
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMyProfile(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved", buildAdminProfileMap(authentication.getName())));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateMyProfile(Authentication authentication,
                                                                             @RequestBody UpdateAdminProfileRequest request) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
            userRepository.save(user);
        }
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", buildAdminProfileMap(authentication.getName())));
    }

    private Map<String, Object> buildAdminProfileMap(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("username", user.getUsername());
        map.put("email", user.getEmail());
        map.put("phone", user.getPhone());
        map.put("fullName", "Administrator");
        return map;
    }

    private Pageable buildPageable(int page, int size, String sortBy, String direction) {
        Sort.Direction dir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return PageRequest.of(page, size, Sort.by(dir, sortBy));
    }
}
