package com.cms.dto.response;

import com.cms.entity.enums.CourierStatus;
import com.cms.entity.enums.DeliveryType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourierResponse {
    private Long id;
    private String trackingNumber;
    private Long customerId;
    private String customerName;
    private Long agentId;
    private String agentName;
    private Long pickupAgentId;
    private String pickupAgentName;

    private String senderName;
    private String senderPhone;
    private String pickupAddress;
    private String pickupCity;
    private String pickupPincode;

    private String receiverName;
    private String receiverPhone;
    private String deliveryAddress;
    private String deliveryCity;
    private String deliveryPincode;

    private String parcelDescription;
    private String parcelImage;
    private com.cms.entity.enums.ProductType productType;
    private Double weightKg;
    private boolean fragile;
    private DeliveryType deliveryType;
    private BigDecimal shippingCost;
    private CourierStatus status;
    private String deliveryNotes;

    private LocalDateTime expectedDeliveryDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
