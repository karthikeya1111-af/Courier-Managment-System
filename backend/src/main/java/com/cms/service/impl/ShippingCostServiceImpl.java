package com.cms.service.impl;

import com.cms.dto.request.ShippingCostRequest;
import com.cms.service.ShippingCostService;
import com.cms.util.ShippingCostCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ShippingCostServiceImpl implements ShippingCostService {

    private final ShippingCostCalculator calculator;

    @Override
    public BigDecimal calculateCost(ShippingCostRequest request) {
        return calculator.calculateRealisticPricing(
                request.getWeightKg(),
                request.getPickupCity(), request.getPickupPincode(),
                request.getDeliveryCity(), request.getDeliveryPincode(),
                request.getDeliveryType());
    }
}
