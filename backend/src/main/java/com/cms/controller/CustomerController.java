package com.cms.controller;

import com.cms.dto.request.CourierBookingRequest;
import com.cms.dto.request.UpdateProfileRequest;
import com.cms.dto.response.ApiResponse;
import com.cms.dto.response.CourierResponse;
import com.cms.dto.response.InvoiceResponse;
import com.cms.dto.response.NotificationResponse;
import com.cms.service.CourierService;
import com.cms.service.CustomerService;
import com.cms.service.InvoiceService;
import com.cms.service.NotificationService;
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

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customer")
@RequiredArgsConstructor
@Tag(name = "Customer", description = "Customer-only endpoints for booking, tracking and profile management")
public class CustomerController {

    private final CourierService courierService;
    private final CustomerService customerService;
    private final InvoiceService invoiceService;
    private final NotificationService notificationService;

    @PostMapping("/couriers/book")
    public ResponseEntity<ApiResponse<CourierResponse>> book(Authentication authentication,
                                                              @Valid @RequestBody CourierBookingRequest request) {
        CourierResponse response = courierService.bookCourier(authentication.getName(), request);
        return ResponseEntity.ok(ApiResponse.success("Courier booked successfully", response));
    }

    @GetMapping("/couriers")
    public ResponseEntity<ApiResponse<Page<CourierResponse>>> myBookings(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        Sort.Direction dir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(dir, sortBy));
        return ResponseEntity.ok(ApiResponse.success("Booking history retrieved",
                courierService.getCustomerBookings(authentication.getName(), pageable)));
    }

    @GetMapping("/couriers/{id}")
    public ResponseEntity<ApiResponse<CourierResponse>> getCourier(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Courier details retrieved", courierService.getCourierById(id)));
    }

    @PutMapping("/couriers/{id}/cancel")
    public ResponseEntity<ApiResponse<CourierResponse>> cancel(Authentication authentication, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Booking cancelled successfully",
                courierService.cancelBooking(authentication.getName(), id)));
    }

    @GetMapping("/couriers/{id}/invoice")
    public ResponseEntity<ApiResponse<InvoiceResponse>> getInvoice(Authentication authentication, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Invoice retrieved",
                invoiceService.getInvoiceByCourierId(authentication.getName(), id)));
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProfile(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved", customerService.getProfile(authentication.getName())));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateProfile(Authentication authentication,
                                                                           @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully",
                customerService.updateProfile(authentication.getName(), request)));
    }

    @GetMapping("/notifications")
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getNotifications(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Notifications retrieved",
                notificationService.getForUser(authentication.getName())));
    }

    @PutMapping("/notifications/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllNotificationsRead(Authentication authentication) {
        notificationService.markAllAsRead(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Notifications marked as read", null));
    }
}
