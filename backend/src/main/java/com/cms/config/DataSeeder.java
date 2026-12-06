package com.cms.config;

import com.cms.entity.*;
import com.cms.entity.enums.*;
import com.cms.repository.*;
import com.cms.util.ShippingCostCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Seeds the database with demo Admin, Customer, Delivery Agent and sample
 * Courier records on first application run (only if the users table is empty).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final DeliveryAgentRepository deliveryAgentRepository;
    private final CourierRepository courierRepository;
    private final TrackingHistoryRepository trackingHistoryRepository;
    private final PasswordEncoder passwordEncoder;
    private final ShippingCostCalculator shippingCostCalculator;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Database already seeded. Skipping demo data insertion.");
            return;
        }

        log.info("Seeding demo data ...");

        // ---- Admin ----
        User admin = userRepository.save(User.builder()
                .username("admin")
                .email("admin@cms.com")
                .password(passwordEncoder.encode("Admin@123"))
                .phone("9999900000")
                .role(Role.ADMIN)
                .enabled(true)
                .build());

        // ---- Customer ----
        User customerUser = userRepository.save(User.builder()
                .username("customer1")
                .email("customer1@cms.com")
                .password(passwordEncoder.encode("Customer@123"))
                .phone("9876543210")
                .role(Role.CUSTOMER)
                .enabled(true)
                .build());

        Customer customer = customerRepository.save(Customer.builder()
                .user(customerUser)
                .fullName("Rahul Sharma")
                .defaultAddress("12, MG Road")
                .city("Bengaluru")
                .state("Karnataka")
                .pincode("560001")
                .build());

        // ---- Delivery Agent ----
        User agentUser = userRepository.save(User.builder()
                .username("agent1")
                .email("agent1@cms.com")
                .password(passwordEncoder.encode("Agent@123"))
                .phone("9123456780")
                .role(Role.AGENT)
                .enabled(true)
                .build());

        DeliveryAgent agent = deliveryAgentRepository.save(DeliveryAgent.builder()
                .user(agentUser)
                .fullName("Suresh Kumar")
                .vehicleNumber("KA-01-AB-1234")
                .serviceArea("Bengaluru")
                .availability(AgentAvailability.AVAILABLE)
                .build());

        // ---- Sample Couriers ----
        createSampleCourier(customer, agent, "CMS2026000001", CourierStatus.DELIVERED,
                5.0, ProductType.DOCUMENTS, "Books and stationery");

        createSampleCourier(customer, agent, "CMS2026000002", CourierStatus.PACKED,
                2.5, ProductType.FRAGILE_GLASSWARE, "Glassware - handle with care");

        createSampleCourier(customer, null, "CMS2026000003", CourierStatus.BOOKED,
                1.0, ProductType.DOCUMENTS, "Documents");

        log.info("Demo data seeded successfully.");
        log.info("Login credentials -> Admin: admin / Admin@123 | Customer: customer1 / Customer@123 | Agent: agent1 / Agent@123");
    }

    private void createSampleCourier(Customer customer, DeliveryAgent agent, String trackingNumber,
                                      CourierStatus status, double weight, ProductType productType, String description) {

        var cost = shippingCostCalculator.calculateRealisticPricing(
                weight, customer.getCity(), customer.getPincode(), "Chennai", "600002", DeliveryType.STANDARD);

        Courier courier = Courier.builder()
                .trackingNumber(trackingNumber)
                .customer(customer)
                .deliveryAgent(agent)
                .senderName(customer.getFullName())
                .senderPhone(customer.getUser().getPhone())
                .pickupAddress(customer.getDefaultAddress())
                .pickupCity(customer.getCity())
                .pickupPincode(customer.getPincode())
                .receiverName("Demo Receiver")
                .receiverPhone("9000011111")
                .deliveryAddress("45, Anna Salai")
                .deliveryCity("Chennai")
                .deliveryPincode("600002")
                .parcelDescription(description)
                .productType(productType)
                .weightKg(weight)
                .fragile(productType == ProductType.FRAGILE_GLASSWARE)
                .deliveryType(DeliveryType.STANDARD)
                .shippingCost(cost)
                .status(status)
                .expectedDeliveryDate(LocalDateTime.now().plusDays(5))
                .build();

        courier = courierRepository.save(courier);

        trackingHistoryRepository.save(TrackingHistory.builder()
                .courier(courier)
                .status(CourierStatus.BOOKED)
                .location(courier.getPickupCity())
                .remarks("Booking created")
                .updatedBy("SYSTEM")
                .build());

        if (status != CourierStatus.BOOKED) {
            trackingHistoryRepository.save(TrackingHistory.builder()
                    .courier(courier)
                    .status(status)
                    .location(status == CourierStatus.DELIVERED ? courier.getDeliveryCity() : "In transit hub")
                    .remarks("Status updated to " + status)
                    .updatedBy("SYSTEM")
                    .build());
        }
    }
}
