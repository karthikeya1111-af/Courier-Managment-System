package com.cms.service;

import com.cms.dto.request.CourierBookingRequest;
import com.cms.dto.request.UpdateStatusRequest;
import com.cms.dto.request.AdminEditCourierRequest;
import com.cms.dto.request.AssignAgentRequest;
import com.cms.dto.response.CourierResponse;
import com.cms.dto.response.TrackingResponse;
import com.cms.entity.enums.CourierStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CourierService {

    CourierResponse bookCourier(String username, CourierBookingRequest request);

    Page<CourierResponse> getCustomerBookings(String username, Pageable pageable);

    CourierResponse getCourierById(Long id);

    TrackingResponse trackByTrackingNumber(String trackingNumber);

    CourierResponse cancelBooking(String username, Long courierId);

    Page<CourierResponse> getAllCouriers(Pageable pageable);

    Page<CourierResponse> searchCouriers(String trackingNumber, CourierStatus status, String receiverName, Pageable pageable);

    CourierResponse assignAgent(Long courierId, AssignAgentRequest request);

    CourierResponse editCourier(Long courierId, AdminEditCourierRequest request);

    CourierResponse updateStatus(Long courierId, UpdateStatusRequest request, String updatedBy);

    CourierResponse confirmDelivery(Long courierId);

    Page<CourierResponse> getAgentDeliveries(String agentUsername, Pageable pageable);

    CourierResponse acceptDelivery(String agentUsername, Long courierId);

    void deleteCourier(Long courierId);
}
