package com.cms.service.impl;

import com.cms.dto.request.CourierBookingRequest;
import com.cms.dto.request.UpdateStatusRequest;
import com.cms.dto.request.AdminEditCourierRequest;
import com.cms.dto.request.AssignAgentRequest;
import com.cms.dto.response.CourierResponse;
import com.cms.dto.response.TrackingHistoryResponse;
import com.cms.dto.response.TrackingResponse;
import com.cms.entity.Courier;
import com.cms.entity.Customer;
import com.cms.entity.DeliveryAgent;
import com.cms.entity.TrackingHistory;
import com.cms.entity.enums.CourierStatus;
import com.cms.exception.BadRequestException;
import com.cms.exception.ResourceNotFoundException;
import com.cms.exception.UnauthorizedActionException;
import com.cms.repository.CourierRepository;
import com.cms.repository.CustomerRepository;
import com.cms.repository.DeliveryAgentRepository;
import com.cms.repository.InvoiceRepository;
import com.cms.repository.PaymentRepository;
import com.cms.repository.TrackingHistoryRepository;
import com.cms.service.CourierService;
import com.cms.service.NotificationService;
import com.cms.util.ShippingCostCalculator;
import com.cms.util.TrackingNumberGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CourierServiceImpl implements CourierService {

    private final CourierRepository courierRepository;
    private final CustomerRepository customerRepository;
    private final DeliveryAgentRepository deliveryAgentRepository;
    private final TrackingHistoryRepository trackingHistoryRepository;
    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final ShippingCostCalculator shippingCostCalculator;
    private final TrackingNumberGenerator trackingNumberGenerator;
    private final NotificationService notificationService;

    private static final List<CourierStatus> ACTIVE_AGENT_STATUSES = List.of(
            CourierStatus.DELIVERED, CourierStatus.FAILED, CourierStatus.CANCELLED
    );

    @Override
    public CourierResponse bookCourier(String username, CourierBookingRequest request) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));

        var cost = shippingCostCalculator.calculateRealisticPricing(
                request.getWeightKg(),
                request.getPickupCity(), request.getPickupPincode(),
                request.getDeliveryCity(), request.getDeliveryPincode(),
                request.getDeliveryType());

        Courier courier = Courier.builder()
                .trackingNumber(trackingNumberGenerator.generate())
                .customer(customer)
                .senderName(request.getSenderName())
                .senderPhone(request.getSenderPhone())
                .pickupAddress(request.getPickupAddress())
                .pickupCity(request.getPickupCity())
                .pickupPincode(request.getPickupPincode())
                .receiverName(request.getReceiverName())
                .receiverPhone(request.getReceiverPhone())
                .deliveryAddress(request.getDeliveryAddress())
                .deliveryCity(request.getDeliveryCity())
                .deliveryPincode(request.getDeliveryPincode())
                .parcelDescription(request.getParcelDescription())
                .parcelImage(request.getParcelImage())
                .productType(request.getProductType())
                .weightKg(request.getWeightKg())
                .fragile(request.getProductType() == com.cms.entity.enums.ProductType.FRAGILE_GLASSWARE)
                .deliveryType(request.getDeliveryType() != null ? request.getDeliveryType() : com.cms.entity.enums.DeliveryType.STANDARD)
                .shippingCost(cost)
                .status(CourierStatus.BOOKED)
                .expectedDeliveryDate(request.getExpectedDeliveryDate().atTime(23, 59))
                .build();

        courier = courierRepository.save(courier);
        recordHistory(courier, CourierStatus.BOOKED, courier.getPickupCity(), "Booking created", "CUSTOMER");

        return toResponse(courier);
    }

    @Override
    public Page<CourierResponse> getCustomerBookings(String username, Pageable pageable) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));
        return courierRepository.findByCustomerId(customer.getId(), pageable).map(this::toResponse);
    }

    @Override
    public CourierResponse getCourierById(Long id) {
        return toResponse(findCourierOrThrow(id));
    }

    @Override
    public TrackingResponse trackByTrackingNumber(String trackingNumber) {
        Courier courier = courierRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResourceNotFoundException("No courier found with tracking number " + trackingNumber));

        List<TrackingHistoryResponse> history = trackingHistoryRepository
                .findByCourierIdOrderByCreatedAtAsc(courier.getId())
                .stream()
                .map(h -> TrackingHistoryResponse.builder()
                        .status(h.getStatus())
                        .location(h.getLocation())
                        .remarks(h.getRemarks())
                        .updatedBy(h.getUpdatedBy())
                        .createdAt(h.getCreatedAt())
                        .build())
                .toList();

        return TrackingResponse.builder()
                .courier(toResponse(courier))
                .history(history)
                .build();
    }

    @Override
    public CourierResponse cancelBooking(String username, Long courierId) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));

        Courier courier = findCourierOrThrow(courierId);

        if (!courier.getCustomer().getId().equals(customer.getId())) {
            throw new UnauthorizedActionException("You are not allowed to cancel this booking");
        }

        if (courier.getStatus() != CourierStatus.BOOKED) {
            throw new BadRequestException("Booking can only be cancelled before it is approved / dispatched");
        }

        courier.setStatus(CourierStatus.CANCELLED);
        courier = courierRepository.save(courier);
        recordHistory(courier, CourierStatus.CANCELLED, null, "Cancelled by customer", "CUSTOMER");

        return toResponse(courier);
    }

    @Override
    public Page<CourierResponse> getAllCouriers(Pageable pageable) {
        return courierRepository.findAll(pageable).map(this::toResponse);
    }

    @Override
    public Page<CourierResponse> searchCouriers(String trackingNumber, CourierStatus status, String receiverName, Pageable pageable) {
        return courierRepository.searchCouriers(
                blankToNull(trackingNumber), status, blankToNull(receiverName), pageable
        ).map(this::toResponse);
    }

    @Override
    public CourierResponse assignAgent(Long courierId, AssignAgentRequest request) {
        Courier courier = findCourierOrThrow(courierId);
        DeliveryAgent agent = deliveryAgentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException("Delivery agent not found"));

        courier.setDeliveryAgent(agent);

        String historyRemark;
        if (request.getPickupAgentId() != null) {
            DeliveryAgent pickupAgent = deliveryAgentRepository.findById(request.getPickupAgentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Pickup delivery person not found"));
            courier.setPickupAgent(pickupAgent);
            historyRemark = "Assigned - Pickup: " + pickupAgent.getFullName() + ", Final Delivery: " + agent.getFullName();
        } else {
            courier.setPickupAgent(null);
            historyRemark = "Assigned to delivery person " + agent.getFullName();
        }

        courier.setStatus(CourierStatus.APPROVED);
        courier = courierRepository.save(courier);

        recordHistory(courier, CourierStatus.APPROVED, null, historyRemark, "ADMIN");

        return toResponse(courier);
    }

    @Override
    public CourierResponse editCourier(Long courierId, AdminEditCourierRequest request) {
        Courier courier = findCourierOrThrow(courierId);

        StringBuilder remarks = new StringBuilder("Admin updated");
        if (request.getExpectedDeliveryDate() != null) {
            courier.setExpectedDeliveryDate(request.getExpectedDeliveryDate().atTime(23, 59));
            remarks.append(" expected delivery date");
        }
        if (request.getShippingCost() != null) {
            courier.setShippingCost(request.getShippingCost());
            remarks.append(remarks.toString().endsWith("updated") ? " shipping cost" : " and shipping cost");
        }

        courier = courierRepository.save(courier);
        recordHistory(courier, courier.getStatus(), null, remarks.toString(), "ADMIN");

        return toResponse(courier);
    }

    @Override
    public CourierResponse updateStatus(Long courierId, UpdateStatusRequest request, String updatedBy) {
        Courier courier = findCourierOrThrow(courierId);

        // When a Delivery Person marks a courier as "Delivered", hold it for Admin
        // verification instead of finalizing it immediately - the customer should
        // only be told it's Delivered once the Admin confirms.
        boolean isAgentMarkingDelivered = updatedBy != null && updatedBy.startsWith("AGENT:")
                && request.getStatus() == CourierStatus.DELIVERED;

        CourierStatus effectiveStatus = isAgentMarkingDelivered
                ? CourierStatus.AWAITING_ADMIN_CONFIRMATION
                : request.getStatus();

        courier.setStatus(effectiveStatus);
        if (request.getRemarks() != null) {
            courier.setDeliveryNotes(request.getRemarks());
        }
        courier = courierRepository.save(courier);

        recordHistory(courier, effectiveStatus, request.getLocation(), request.getRemarks(), updatedBy);

        // Let the customer know their courier's status just changed - except when it's
        // just been marked delivered by the agent and is still awaiting admin confirmation.
        if (!isAgentMarkingDelivered) {
            try {
                Long customerUserId = courier.getCustomer().getUser().getId();
                String message = "Your courier " + courier.getTrackingNumber() + " status has been updated to "
                        + effectiveStatus.name().replace("_", " ") + ".";
                notificationService.create(customerUserId, message, "STATUS_UPDATE");
            } catch (Exception ignored) {
                // Notification is a best-effort convenience; never let it block the status update itself
            }
        }

        return toResponse(courier);
    }

    @Override
    public CourierResponse confirmDelivery(Long courierId) {
        Courier courier = findCourierOrThrow(courierId);
        courier.setStatus(CourierStatus.DELIVERED);
        courier = courierRepository.save(courier);

        recordHistory(courier, CourierStatus.DELIVERED, null, "Delivery confirmed by admin", "ADMIN");

        try {
            Long customerUserId = courier.getCustomer().getUser().getId();
            String message = "Your courier " + courier.getTrackingNumber() + " has been delivered.";
            notificationService.create(customerUserId, message, "STATUS_UPDATE");
        } catch (Exception ignored) {
            // Notification is a best-effort convenience; never let it block the confirmation itself
        }

        return toResponse(courier);
    }

    @Override
    public Page<CourierResponse> getAgentDeliveries(String agentUsername, Pageable pageable) {
        DeliveryAgent agent = deliveryAgentRepository.findByUserUsername(agentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery agent profile not found"));
        return courierRepository.findAssignedToAgent(agent.getId(), CourierStatus.APPROVED, pageable).map(this::toResponse);
    }

    @Override
    public CourierResponse acceptDelivery(String agentUsername, Long courierId) {
        DeliveryAgent agent = deliveryAgentRepository.findByUserUsername(agentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery agent profile not found"));

        Courier courier = findCourierOrThrow(courierId);

        boolean isFinalAgent = courier.getDeliveryAgent() != null && courier.getDeliveryAgent().getId().equals(agent.getId());
        boolean isPickupAgent = courier.getPickupAgent() != null && courier.getPickupAgent().getId().equals(agent.getId());

        if (!isFinalAgent && !isPickupAgent) {
            throw new UnauthorizedActionException("This delivery is not assigned to you");
        }

        courier.setStatus(CourierStatus.PACKED);
        courier = courierRepository.save(courier);
        recordHistory(courier, CourierStatus.PACKED, null, "Accepted and packed by delivery person", "AGENT");

        return toResponse(courier);
    }

    @Override
    public void deleteCourier(Long courierId) {
        Courier courier = findCourierOrThrow(courierId);

        // Remove dependent records first to avoid foreign-key constraint failures
        trackingHistoryRepository.deleteAll(trackingHistoryRepository.findByCourierIdOrderByCreatedAtAsc(courierId));
        paymentRepository.findByCourierId(courierId).ifPresent(paymentRepository::delete);
        invoiceRepository.findByCourierId(courierId).ifPresent(invoiceRepository::delete);

        courierRepository.delete(courier);
    }

    private Courier findCourierOrThrow(Long id) {
        return courierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Courier not found with id " + id));
    }

    private void recordHistory(Courier courier, CourierStatus status, String location, String remarks, String updatedBy) {
        TrackingHistory history = TrackingHistory.builder()
                .courier(courier)
                .status(status)
                .location(location)
                .remarks(remarks)
                .updatedBy(updatedBy)
                .build();
        trackingHistoryRepository.save(history);
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }

    private CourierResponse toResponse(Courier c) {
        return CourierResponse.builder()
                .id(c.getId())
                .trackingNumber(c.getTrackingNumber())
                .customerId(c.getCustomer() != null ? c.getCustomer().getId() : null)
                .customerName(c.getCustomer() != null ? c.getCustomer().getFullName() : null)
                .agentId(c.getDeliveryAgent() != null ? c.getDeliveryAgent().getId() : null)
                .agentName(c.getDeliveryAgent() != null ? c.getDeliveryAgent().getFullName() : null)
                .pickupAgentId(c.getPickupAgent() != null ? c.getPickupAgent().getId() : null)
                .pickupAgentName(c.getPickupAgent() != null ? c.getPickupAgent().getFullName() : null)
                .senderName(c.getSenderName())
                .senderPhone(c.getSenderPhone())
                .pickupAddress(c.getPickupAddress())
                .pickupCity(c.getPickupCity())
                .pickupPincode(c.getPickupPincode())
                .receiverName(c.getReceiverName())
                .receiverPhone(c.getReceiverPhone())
                .deliveryAddress(c.getDeliveryAddress())
                .deliveryCity(c.getDeliveryCity())
                .deliveryPincode(c.getDeliveryPincode())
                .parcelDescription(c.getParcelDescription())
                .parcelImage(c.getParcelImage())
                .productType(c.getProductType())
                .weightKg(c.getWeightKg())
                .fragile(c.isFragile())
                .deliveryType(c.getDeliveryType())
                .shippingCost(c.getShippingCost())
                .status(c.getStatus())
                .deliveryNotes(c.getDeliveryNotes())
                .expectedDeliveryDate(c.getExpectedDeliveryDate())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}
