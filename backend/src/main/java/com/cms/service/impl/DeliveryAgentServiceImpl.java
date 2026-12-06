package com.cms.service.impl;

import com.cms.dto.request.UpdateAgentProfileRequest;
import com.cms.entity.DeliveryAgent;
import com.cms.entity.enums.AgentAvailability;
import com.cms.exception.ResourceNotFoundException;
import com.cms.repository.CourierRepository;
import com.cms.repository.DeliveryAgentRepository;
import com.cms.service.DeliveryAgentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class DeliveryAgentServiceImpl implements DeliveryAgentService {

    private final DeliveryAgentRepository deliveryAgentRepository;
    private final CourierRepository courierRepository;

    @Override
    public Page<Map<String, Object>> getAllAgents(Pageable pageable) {
        return deliveryAgentRepository.findAll(pageable).map(this::toMap);
    }

    @Override
    public List<Map<String, Object>> getAvailableAgents() {
        return deliveryAgentRepository.findByAvailability(AgentAvailability.AVAILABLE)
                .stream().map(this::toMap).toList();
    }

    @Override
    public void deleteAgent(Long agentId) {
        if (!deliveryAgentRepository.existsById(agentId)) {
            throw new ResourceNotFoundException("Delivery agent not found");
        }
        deliveryAgentRepository.deleteById(agentId);
    }

    @Override
    public Map<String, Object> getProfile(String username) {
        DeliveryAgent agent = deliveryAgentRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery agent profile not found"));
        return toMap(agent);
    }

    @Override
    public Map<String, Object> updateProfile(String username, UpdateAgentProfileRequest request) {
        DeliveryAgent agent = deliveryAgentRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery agent profile not found"));

        if (request.getFullName() != null) agent.setFullName(request.getFullName());
        if (request.getVehicleNumber() != null) agent.setVehicleNumber(request.getVehicleNumber());
        if (request.getServiceArea() != null) agent.setServiceArea(request.getServiceArea());
        if (request.getPhone() != null) agent.getUser().setPhone(request.getPhone());

        agent = deliveryAgentRepository.save(agent);
        return toMap(agent);
    }

    private Map<String, Object> toMap(DeliveryAgent a) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", a.getId());
        map.put("userId", a.getUser().getId());
        map.put("username", a.getUser().getUsername());
        map.put("email", a.getUser().getEmail());
        map.put("phone", a.getUser().getPhone());
        map.put("fullName", a.getFullName());
        map.put("vehicleNumber", a.getVehicleNumber());
        map.put("serviceArea", a.getServiceArea());
        map.put("availability", a.getAvailability());
        map.put("registrationMessage", a.getRegistrationMessage());
        map.put("assignedCourierCount", courierRepository.countByDeliveryAgentId(a.getId()));
        map.put("createdAt", a.getCreatedAt());
        return map;
    }
}
