package com.cms.service;

import com.cms.dto.request.ShippingCostRequest;

import java.math.BigDecimal;

public interface ShippingCostService {
    BigDecimal calculateCost(ShippingCostRequest request);
}
