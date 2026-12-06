package com.cms.service;

import com.cms.dto.request.UpdateProfileRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Map;

public interface CustomerService {
    Page<Map<String, Object>> getAllCustomers(Pageable pageable);
    Map<String, Object> getProfile(String username);
    Map<String, Object> updateProfile(String username, UpdateProfileRequest request);
    void deleteCustomer(Long customerId);
}
