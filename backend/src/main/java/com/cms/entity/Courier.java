package com.cms.entity;

import com.cms.entity.enums.CourierStatus;
import com.cms.entity.enums.DeliveryType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a courier/parcel shipment booking made by a customer.
 * Combines the "Booking" and "Courier" concepts into a single rich entity:
 * a booking IS the act of creating a courier shipment record.
 */
@Entity
@Table(name = "couriers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Courier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tracking_number", nullable = false, unique = true, length = 20)
    private String trackingNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id")
    private DeliveryAgent deliveryAgent;

    // Optional: only set when Admin uses the "Two Delivery Persons" workflow.
    // The pickup agent collects the parcel from the sender; `deliveryAgent`
    // above then acts as the final delivery person who hands it to the receiver.
    // When this is null, `deliveryAgent` alone handles both pickup and delivery.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pickup_agent_id")
    private DeliveryAgent pickupAgent;

    // Sender / receiver snapshot details (captured at booking time)
    @Column(name = "sender_name", nullable = false, length = 100)
    private String senderName;

    @Column(name = "sender_phone", nullable = false, length = 15)
    private String senderPhone;

    @Column(name = "pickup_address", nullable = false, length = 255)
    private String pickupAddress;

    @Column(name = "pickup_city", nullable = false, length = 100)
    private String pickupCity;

    @Column(name = "pickup_pincode", nullable = false, length = 10)
    private String pickupPincode;

    @Column(name = "receiver_name", nullable = false, length = 100)
    private String receiverName;

    @Column(name = "receiver_phone", nullable = false, length = 15)
    private String receiverPhone;

    @Column(name = "delivery_address", nullable = false, length = 255)
    private String deliveryAddress;

    @Column(name = "delivery_city", nullable = false, length = 100)
    private String deliveryCity;

    @Column(name = "delivery_pincode", nullable = false, length = 10)
    private String deliveryPincode;

    // Parcel details
    @Column(name = "parcel_description", length = 255)
    private String parcelDescription;

    @Lob
    @Column(name = "parcel_image", columnDefinition = "LONGTEXT")
    private String parcelImage;

    @Enumerated(EnumType.STRING)
    @Column(name = "product_type", length = 30)
    private com.cms.entity.enums.ProductType productType;

    @Column(nullable = false)
    private Double weightKg;

    @Builder.Default
    @Column(nullable = false)
    private boolean fragile = false;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(name = "delivery_type", nullable = false, length = 20)
    private DeliveryType deliveryType = DeliveryType.STANDARD;

    @Column(name = "shipping_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal shippingCost;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false, length = 20)
    private CourierStatus status = CourierStatus.BOOKED;

    @Column(name = "delivery_notes", length = 500)
    private String deliveryNotes;

    @Column(name = "expected_delivery_date")
    private LocalDateTime expectedDeliveryDate;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
