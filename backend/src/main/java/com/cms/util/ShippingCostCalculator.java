package com.cms.util;

import com.cms.entity.enums.DeliveryType;
import com.cms.entity.enums.ProductType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/**
 * Shipping cost formula:
 *   Base Price          = Rs. 50
 *   Weight Charge        = Rs. 20 per kg
 *   Product Type Surcharge = varies by category (see PRODUCT_TYPE_SURCHARGE)
 *
 * NOTE: The original fragile/express based formula (calculate(weightKg, fragile,
 * deliveryType)) is kept for backward compatibility (e.g. demo data seeding),
 * but new bookings use calculate(weightKg, productType), which prices based on
 * product type and weight as required by the current booking workflow.
 */
@Component
public class ShippingCostCalculator {

    private static final BigDecimal BASE_PRICE = BigDecimal.valueOf(50);
    private static final BigDecimal WEIGHT_CHARGE_PER_KG = BigDecimal.valueOf(20);
    private static final BigDecimal EXPRESS_SURCHARGE = BigDecimal.valueOf(100);
    private static final BigDecimal FRAGILE_SURCHARGE = BigDecimal.valueOf(50);

    private static final Map<ProductType, BigDecimal> PRODUCT_TYPE_SURCHARGE = Map.of(
            ProductType.DOCUMENTS, BigDecimal.valueOf(0),
            ProductType.CLOTHING, BigDecimal.valueOf(20),
            ProductType.ELECTRONICS, BigDecimal.valueOf(75),
            ProductType.FOOD, BigDecimal.valueOf(30),
            ProductType.FRAGILE_GLASSWARE, BigDecimal.valueOf(50),
            ProductType.OTHER, BigDecimal.valueOf(15)
    );

    /**
     * Legacy formula kept for backward compatibility (used by demo data seeding).
     */
    public BigDecimal calculate(Double weightKg, boolean fragile, DeliveryType deliveryType) {
        BigDecimal total = BASE_PRICE;
        total = total.add(WEIGHT_CHARGE_PER_KG.multiply(BigDecimal.valueOf(weightKg)));

        if (deliveryType == DeliveryType.EXPRESS) {
            total = total.add(EXPRESS_SURCHARGE);
        }
        if (fragile) {
            total = total.add(FRAGILE_SURCHARGE);
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Current formula: price based on product type and weight.
     */
    public BigDecimal calculate(Double weightKg, ProductType productType) {
        BigDecimal total = BASE_PRICE;
        total = total.add(WEIGHT_CHARGE_PER_KG.multiply(BigDecimal.valueOf(weightKg)));
        total = total.add(PRODUCT_TYPE_SURCHARGE.getOrDefault(productType, BigDecimal.valueOf(15)));
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Realistic, affordable pricing formula (replaces the product-type-based
     * formula above for live customer bookings):
     *
     *   Total = Weight Charge + Location Charge + Delivery Type Charge
     *
     * Weight Charge:
     *   up to 500g -> Rs.4 | 500g-1kg -> Rs.8 | 1-3kg -> Rs.15 | 3-5kg -> Rs.25 | above 5kg -> Rs.40
     *
     * Location Charge: derived from pickup/delivery city + PIN code, since the
     * booking form does not separately collect state/district (kept out of
     * scope to avoid changing the booking process). Indian PIN codes are
     * structured by postal region, so PIN-code proximity is used as a
     * reasonable proxy for "same district" / "same state" when the cities
     * differ:
     *   same city -> Rs.5 | same first-3-digit PIN prefix (same district) -> Rs.10
     *   | same first digit (same state) -> Rs.20 | otherwise (different state) -> Rs.35
     *
     * Delivery Type Charge:
     *   Standard -> Rs.0 | Express -> Rs.20 | Same Day -> Rs.40
     */
    public BigDecimal calculateRealisticPricing(Double weightKg, String pickupCity, String pickupPincode,
                                                 String deliveryCity, String deliveryPincode, DeliveryType deliveryType) {
        BigDecimal weightCharge = weightChargeTier(weightKg);
        BigDecimal locationCharge = locationChargeTier(pickupCity, pickupPincode, deliveryCity, deliveryPincode);
        BigDecimal deliveryTypeCharge = deliveryTypeChargeTier(deliveryType);
        return weightCharge.add(locationCharge).add(deliveryTypeCharge).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal weightChargeTier(Double weightKg) {
        double w = weightKg == null ? 0 : weightKg;
        if (w <= 0.5) return BigDecimal.valueOf(4);
        if (w <= 1.0) return BigDecimal.valueOf(8);
        if (w <= 3.0) return BigDecimal.valueOf(15);
        if (w <= 5.0) return BigDecimal.valueOf(25);
        return BigDecimal.valueOf(40);
    }

    private BigDecimal locationChargeTier(String pickupCity, String pickupPincode, String deliveryCity, String deliveryPincode) {
        if (isBlank(pickupCity) == false && isBlank(deliveryCity) == false
                && pickupCity.trim().equalsIgnoreCase(deliveryCity.trim())) {
            return BigDecimal.valueOf(5); // same area / same city
        }

        String p1 = normalizePincode(pickupPincode);
        String p2 = normalizePincode(deliveryPincode);

        if (p1 != null && p2 != null && p1.length() >= 3 && p2.length() >= 3
                && p1.substring(0, 3).equals(p2.substring(0, 3))) {
            return BigDecimal.valueOf(10); // same district
        }
        if (p1 != null && p2 != null && p1.length() >= 1 && p2.length() >= 1
                && p1.substring(0, 1).equals(p2.substring(0, 1))) {
            return BigDecimal.valueOf(20); // same state
        }
        return BigDecimal.valueOf(35); // different state
    }

    private BigDecimal deliveryTypeChargeTier(DeliveryType deliveryType) {
        if (deliveryType == DeliveryType.EXPRESS) return BigDecimal.valueOf(20);
        if (deliveryType == DeliveryType.SAME_DAY) return BigDecimal.valueOf(40);
        return BigDecimal.ZERO; // STANDARD
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String normalizePincode(String pincode) {
        if (isBlank(pincode)) return null;
        return pincode.trim();
    }
}
