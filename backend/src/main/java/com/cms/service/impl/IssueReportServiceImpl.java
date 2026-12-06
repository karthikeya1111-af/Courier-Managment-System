package com.cms.service.impl;

import com.cms.dto.request.IssueReportRequest;
import com.cms.dto.response.IssueReportResponse;
import com.cms.entity.Courier;
import com.cms.entity.DeliveryAgent;
import com.cms.entity.IssueReport;
import com.cms.entity.TrackingHistory;
import com.cms.entity.enums.CourierStatus;
import com.cms.entity.enums.IssueStatus;
import com.cms.exception.ResourceNotFoundException;
import com.cms.exception.UnauthorizedActionException;
import com.cms.repository.CourierRepository;
import com.cms.repository.DeliveryAgentRepository;
import com.cms.repository.IssueReportRepository;
import com.cms.repository.TrackingHistoryRepository;
import com.cms.service.IssueReportService;
import com.cms.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class IssueReportServiceImpl implements IssueReportService {

    private final IssueReportRepository issueReportRepository;
    private final CourierRepository courierRepository;
    private final DeliveryAgentRepository deliveryAgentRepository;
    private final TrackingHistoryRepository trackingHistoryRepository;
    private final NotificationService notificationService;

    @Override
    public IssueReportResponse reportIssue(String agentUsername, IssueReportRequest request) {
        DeliveryAgent agent = deliveryAgentRepository.findByUserUsername(agentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery agent profile not found"));

        Courier courier = courierRepository.findById(request.getCourierId())
                .orElseThrow(() -> new ResourceNotFoundException("Courier not found"));

        if (courier.getDeliveryAgent() == null || !courier.getDeliveryAgent().getId().equals(agent.getId())) {
            throw new UnauthorizedActionException("This courier is not assigned to you");
        }

        IssueReport issue = IssueReport.builder()
                .courier(courier)
                .deliveryAgent(agent)
                .issueType(request.getIssueType())
                .description(request.getDescription())
                .status(IssueStatus.REPORTED)
                .build();

        issue = issueReportRepository.save(issue);
        return toResponse(issue);
    }

    @Override
    public List<IssueReportResponse> getAllIssues() {
        return issueReportRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(this::toResponse).toList();
    }

    @Override
    public IssueReportResponse markResolved(Long issueId) {
        IssueReport issue = issueReportRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue report not found"));
        issue.setStatus(IssueStatus.RESOLVED);
        issue = issueReportRepository.save(issue);
        return toResponse(issue);
    }

    @Override
    public IssueReportResponse notifyCustomer(Long issueId) {
        IssueReport issue = issueReportRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue report not found"));

        Courier courier = issue.getCourier();

        // Put the courier on hold pending verification
        courier.setStatus(CourierStatus.ON_HOLD);
        courier = courierRepository.save(courier);

        trackingHistoryRepository.save(TrackingHistory.builder()
                .courier(courier)
                .status(CourierStatus.ON_HOLD)
                .remarks("Verification required: " + issue.getIssueType().name().replace("_", " ")
                        + " reported by delivery person. " + issue.getDescription())
                .updatedBy("ADMIN")
                .build());

        // Send a warning notification to the customer who booked the courier
        String warningMessage = "Warning: An issue (" + issue.getIssueType().name().replace("_", " ")
                + ") was reported for your courier " + courier.getTrackingNumber()
                + ". Your shipment is on hold pending verification. Details: " + issue.getDescription();
        notificationService.create(courier.getCustomer().getUser().getId(), warningMessage, "WARNING");

        issue.setStatus(IssueStatus.CUSTOMER_NOTIFIED);
        issue = issueReportRepository.save(issue);

        return toResponse(issue);
    }

    @Override
    public IssueReportResponse rejectReport(Long issueId) {
        IssueReport issue = issueReportRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue report not found"));
        issue.setStatus(IssueStatus.REJECTED);
        issue = issueReportRepository.save(issue);
        return toResponse(issue);
    }

    private IssueReportResponse toResponse(IssueReport issue) {
        return IssueReportResponse.builder()
                .id(issue.getId())
                .trackingNumber(issue.getCourier().getTrackingNumber())
                .deliveryPersonName(issue.getDeliveryAgent().getFullName())
                .issueType(issue.getIssueType())
                .description(issue.getDescription())
                .status(issue.getStatus())
                .createdAt(issue.getCreatedAt())
                .build();
    }
}
