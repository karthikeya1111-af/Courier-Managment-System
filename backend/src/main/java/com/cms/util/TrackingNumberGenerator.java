package com.cms.util;

import com.cms.repository.CourierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Year;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Generates unique tracking numbers in the format: CMS<year><6-digit-sequence>
 * Example: CMS2026000001
 */
@Component
@RequiredArgsConstructor
public class TrackingNumberGenerator {

    private final CourierRepository courierRepository;
    private static final String PREFIX = "CMS";

    public synchronized String generate() {
        String year = String.valueOf(Year.now().getValue());
        String trackingNumber;
        do {
            long sequence = ThreadLocalRandom.current().nextLong(1, 999_999);
            String padded = String.format("%06d", sequence);
            trackingNumber = PREFIX + year + padded;
        } while (courierRepository.existsByTrackingNumber(trackingNumber));

        return trackingNumber;
    }
}
