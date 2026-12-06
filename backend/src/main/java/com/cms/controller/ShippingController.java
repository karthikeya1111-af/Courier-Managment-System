package com.cms.controller;

import com.cms.dto.request.ShippingCostRequest;
import com.cms.dto.response.ApiResponse;
import com.cms.service.ShippingCostService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/shipping")
@RequiredArgsConstructor
@Tag(name = "Shipping Cost", description = "Calculate shipping cost")
public class ShippingController {

    private final ShippingCostService shippingCostService;

    @PostMapping("/calculate")
    public ResponseEntity<ApiResponse<BigDecimal>> calculate(@Valid @RequestBody ShippingCostRequest request) {
        BigDecimal cost = shippingCostService.calculateCost(request);
        return ResponseEntity.ok(ApiResponse.success("Shipping cost calculated", cost));
    }
}
