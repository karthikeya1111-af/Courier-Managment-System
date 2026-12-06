package com.cms.service.impl;

import com.cms.dto.request.UpdateProfileRequest;
import com.cms.entity.Customer;
import com.cms.exception.ResourceNotFoundException;
import com.cms.repository.CustomerRepository;
import com.cms.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    @Override
    public Page<Map<String, Object>> getAllCustomers(Pageable pageable) {
        return customerRepository.findAll(pageable).map(this::toMap);
    }

    @Override
    public Map<String, Object> getProfile(String username) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));
        return toMap(customer);
    }

    @Override
    public Map<String, Object> updateProfile(String username, UpdateProfileRequest request) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));

        if (request.getFullName() != null) customer.setFullName(request.getFullName());
        if (request.getAddress() != null) customer.setDefaultAddress(request.getAddress());
        if (request.getCity() != null) customer.setCity(request.getCity());
        if (request.getState() != null) customer.setState(request.getState());
        if (request.getPincode() != null) customer.setPincode(request.getPincode());
        if (request.getPhone() != null) customer.getUser().setPhone(request.getPhone());

        customer = customerRepository.save(customer);
        return toMap(customer);
    }

    @Override
    public void deleteCustomer(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found");
        }
        customerRepository.deleteById(customerId);
    }

    private Map<String, Object> toMap(Customer c) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", c.getId());
        map.put("userId", c.getUser().getId());
        map.put("username", c.getUser().getUsername());
        map.put("email", c.getUser().getEmail());
        map.put("phone", c.getUser().getPhone());
        map.put("fullName", c.getFullName());
        map.put("address", c.getDefaultAddress());
        map.put("city", c.getCity());
        map.put("state", c.getState());
        map.put("pincode", c.getPincode());
        map.put("createdAt", c.getCreatedAt());
        return map;
    }
}
