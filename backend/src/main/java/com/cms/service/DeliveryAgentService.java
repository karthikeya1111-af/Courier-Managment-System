package com.cms.service;

import com.cms.dto.request.UpdateAgentProfileRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface DeliveryAgentService {
    Page<Map<String, Object>> getAllAgents(Pageable pageable);
    List<Map<String, Object>> getAvailableAgents();
    void deleteAgent(Long agentId);
    Map<String, Object> getProfile(String username);
    Map<String, Object> updateProfile(String username, UpdateAgentProfileRequest request);
}
