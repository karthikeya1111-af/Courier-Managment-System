package com.cms.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsResponse {
    private long totalCustomers;
    private long totalAgents;
    private long totalCouriers;
    private long deliveredCount;
    private long pendingCount;
    private long inTransitCount;
    private long failedCount;
    private double totalRevenue;
    private List<Map<String, Object>> monthlyBookings;
    private List<Map<String, Object>> statusDistribution;
    private List<Map<String, Object>> couriersPerAgent;
    private List<Map<String, Object>> revenueTrend;
}
