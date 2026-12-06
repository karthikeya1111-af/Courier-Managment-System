package com.cms.dto.request;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDate;
import java.math.BigDecimal;

/**
 * Fields an Admin is allowed to directly edit on a courier booking.
 * Tracking ID, customer account, and sender/receiver details are intentionally
 * NOT included here - admins cannot modify those.
 */
@Data
public class AdminEditCourierRequest {

    @FutureOrPresent(message = "Expected delivery date cannot be in the past")
    private LocalDate expectedDeliveryDate;

    @Positive(message = "Shipping cost must be positive")
    private BigDecimal shippingCost;
}
