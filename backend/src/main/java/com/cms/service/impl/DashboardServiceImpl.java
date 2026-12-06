package com.cms.service.impl;

import com.cms.dto.response.DashboardStatsResponse;
import com.cms.entity.DeliveryAgent;
import com.cms.entity.enums.CourierStatus;
import com.cms.entity.enums.Role;
import com.cms.repository.CourierRepository;
import com.cms.repository.DeliveryAgentRepository;
import com.cms.repository.UserRepository;
import com.cms.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final CourierRepository courierRepository;
    private final UserRepository userRepository;
    private final DeliveryAgentRepository deliveryAgentRepository;

    @Override
    public DashboardStatsResponse getAdminDashboardStats() {
        long totalCustomers = userRepository.findByRole(Role.CUSTOMER).size();
        long totalAgents = userRepository.findByRole(Role.AGENT).size();
        long totalCouriers = courierRepository.countAllCouriers();
        long delivered = courierRepository.countByStatus(CourierStatus.DELIVERED);
        long pending = courierRepository.countByStatus(CourierStatus.BOOKED);
        long inTransit = courierRepository.countByStatus(CourierStatus.APPROVED)
                + courierRepository.countByStatus(CourierStatus.PACKED)
                + courierRepository.countByStatus(CourierStatus.OUT_FOR_DELIVERY);
        long failed = courierRepository.countByStatus(CourierStatus.FAILED);
        double revenue = courierRepository.sumRevenueFromDelivered();

        List<Map<String, Object>> monthly = courierRepository.countBookingsGroupedByMonth().stream()
                .map(row -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("month", row[0]);
                    m.put("count", row[1]);
                    return m;
                }).toList();

        List<Map<String, Object>> statusDistribution = List.of(CourierStatus.values()).stream()
                .map(status -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("status", status.name());
                    m.put("count", courierRepository.countByStatus(status));
                    return m;
                }).toList();

        List<Map<String, Object>> couriersPerAgent = deliveryAgentRepository.findAll().stream()
                .map(agent -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("name", agent.getFullName());
                    m.put("count", courierRepository.countByDeliveryAgentId(agent.getId()));
                    return m;
                }).toList();

        List<Map<String, Object>> revenueTrend = courierRepository.sumRevenueGroupedByMonth().stream()
                .map(row -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("month", row[0]);
                    m.put("revenue", row[1]);
                    return m;
                }).toList();

        return DashboardStatsResponse.builder()
                .totalCustomers(totalCustomers)
                .totalAgents(totalAgents)
                .totalCouriers(totalCouriers)
                .deliveredCount(delivered)
                .pendingCount(pending)
                .inTransitCount(inTransit)
                .failedCount(failed)
                .totalRevenue(revenue)
                .monthlyBookings(monthly)
                .statusDistribution(statusDistribution)
                .couriersPerAgent(couriersPerAgent)
                .revenueTrend(revenueTrend)
                .build();
    }
}
