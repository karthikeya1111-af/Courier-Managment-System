package com.cms.dto.request;

import com.cms.entity.enums.DeliveryType;
import com.cms.entity.enums.ProductType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CourierBookingRequest {

    @NotBlank(message = "Sender name is required")
    private String senderName;

    @NotBlank(message = "Sender phone is required")
    private String senderPhone;

    @NotBlank(message = "Pickup address is required")
    private String pickupAddress;

    @NotBlank(message = "Pickup city is required")
    private String pickupCity;

    @NotBlank(message = "Pickup pincode is required")
    private String pickupPincode;

    @NotBlank(message = "Receiver name is required")
    private String receiverName;

    @NotBlank(message = "Receiver phone is required")
    private String receiverPhone;

    @NotBlank(message = "Delivery address is required")
    private String deliveryAddress;

    @NotBlank(message = "Delivery city is required")
    private String deliveryCity;

    @NotBlank(message = "Delivery pincode is required")
    private String deliveryPincode;

    private String parcelDescription;

    // Package image is mandatory: a booking cannot be created without a photo.
    @NotBlank(message = "Package image is required")
    private String parcelImage;

    @NotNull(message = "Weight is required")
    @Positive(message = "Weight must be positive")
    private Double weightKg;

    @NotNull(message = "Product type is required")
    private ProductType productType;

    // Kept for backward compatibility / optional display purposes.
    private boolean fragile;

    // Pricing is now driven by weight + pickup/delivery location + deliveryType
    // (see ShippingCostCalculator.calculateRealisticPricing).
    @NotNull(message = "Delivery type is required")
    private DeliveryType deliveryType;

    @NotNull(message = "Expected delivery date is required")
    @FutureOrPresent(message = "Expected delivery date cannot be in the past")
    private LocalDate expectedDeliveryDate;
}
