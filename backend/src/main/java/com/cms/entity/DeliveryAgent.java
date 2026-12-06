package com.cms.entity;

import com.cms.entity.enums.AgentAvailability;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "delivery_agents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryAgent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(name = "vehicle_number", length = 20)
    private String vehicleNumber;

    @Column(name = "service_area", length = 100)
    private String serviceArea;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(length = 20)
    private AgentAvailability availability = AgentAvailability.AVAILABLE;

    @Column(name = "registration_message", length = 500)
    private String registrationMessage;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
