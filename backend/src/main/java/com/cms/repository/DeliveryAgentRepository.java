package com.cms.repository;

import com.cms.entity.DeliveryAgent;
import com.cms.entity.enums.AgentAvailability;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeliveryAgentRepository extends JpaRepository<DeliveryAgent, Long> {
    Optional<DeliveryAgent> findByUserId(Long userId);
    Optional<DeliveryAgent> findByUserUsername(String username);
    List<DeliveryAgent> findByAvailability(AgentAvailability availability);
    Page<DeliveryAgent> findByFullNameContainingIgnoreCase(String name, Pageable pageable);
}
