package com.cms.repository;

import com.cms.entity.Courier;
import com.cms.entity.enums.CourierStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CourierRepository extends JpaRepository<Courier, Long> {

    Optional<Courier> findByTrackingNumber(String trackingNumber);

    boolean existsByTrackingNumber(String trackingNumber);

    Page<Courier> findByCustomerId(Long customerId, Pageable pageable);

    Page<Courier> findByDeliveryAgentId(Long agentId, Pageable pageable);

    // Used for the "My Assigned Deliveries" dashboard: shows couriers where this agent
    // is the final delivery person (any status), OR where this agent is the pickup
    // delivery person and pickup hasn't been completed yet (still APPROVED, i.e. not
    // yet packed/handed off). Once the pickup agent completes their pickup task
    // (status moves past APPROVED), it naturally drops out of their list here while
    // remaining visible to the final delivery person via the first condition.
    @Query("SELECT c FROM Courier c WHERE c.deliveryAgent.id = :agentId " +
           "OR (c.pickupAgent.id = :agentId AND c.status = :pickupPendingStatus)")
    Page<Courier> findAssignedToAgent(@Param("agentId") Long agentId,
                                       @Param("pickupPendingStatus") CourierStatus pickupPendingStatus,
                                       Pageable pageable);

    Page<Courier> findByStatus(CourierStatus status, Pageable pageable);

    List<Courier> findByDeliveryAgentIdAndStatusNotIn(Long agentId, List<CourierStatus> statuses);

    long countByDeliveryAgentId(Long agentId);

    @Query("SELECT c FROM Courier c WHERE " +
           "(:trackingNumber IS NULL OR LOWER(c.trackingNumber) LIKE LOWER(CONCAT('%', :trackingNumber, '%'))) AND " +
           "(:status IS NULL OR c.status = :status) AND " +
           "(:receiverName IS NULL OR LOWER(c.receiverName) LIKE LOWER(CONCAT('%', :receiverName, '%')))")
    Page<Courier> searchCouriers(@Param("trackingNumber") String trackingNumber,
                                  @Param("status") CourierStatus status,
                                  @Param("receiverName") String receiverName,
                                  Pageable pageable);

    long countByStatus(CourierStatus status);

    @Query("SELECT COUNT(c) FROM Courier c")
    long countAllCouriers();

    @Query("SELECT COALESCE(SUM(c.shippingCost), 0) FROM Courier c WHERE c.status = 'DELIVERED'")
    Double sumRevenueFromDelivered();

    @Query("SELECT COALESCE(SUM(c.shippingCost), 0) FROM Courier c WHERE c.createdAt BETWEEN :start AND :end")
    Double sumRevenueBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT FUNCTION('DATE_FORMAT', c.createdAt, '%Y-%m') as month, COUNT(c) as total " +
           "FROM Courier c GROUP BY FUNCTION('DATE_FORMAT', c.createdAt, '%Y-%m') ORDER BY month")
    List<Object[]> countBookingsGroupedByMonth();

    @Query("SELECT FUNCTION('DATE_FORMAT', c.createdAt, '%Y-%m') as month, COALESCE(SUM(c.shippingCost), 0) as revenue " +
           "FROM Courier c WHERE c.status = 'DELIVERED' " +
           "GROUP BY FUNCTION('DATE_FORMAT', c.createdAt, '%Y-%m') ORDER BY month")
    List<Object[]> sumRevenueGroupedByMonth();
}
