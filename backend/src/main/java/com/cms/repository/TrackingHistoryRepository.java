package com.cms.repository;

import com.cms.entity.TrackingHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrackingHistoryRepository extends JpaRepository<TrackingHistory, Long> {
    List<TrackingHistory> findByCourierIdOrderByCreatedAtAsc(Long courierId);
}
