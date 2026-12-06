package com.cms.util;

import com.cms.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Year;
import java.util.concurrent.ThreadLocalRandom;

@Component
@RequiredArgsConstructor
public class InvoiceNumberGenerator {

    private final InvoiceRepository invoiceRepository;
    private static final String PREFIX = "INV";

    public synchronized String generate() {
        String year = String.valueOf(Year.now().getValue());
        String invoiceNumber;
        do {
            long sequence = ThreadLocalRandom.current().nextLong(1, 999_999);
            String padded = String.format("%06d", sequence);
            invoiceNumber = PREFIX + year + padded;
        } while (invoiceRepository.existsByInvoiceNumber(invoiceNumber));

        return invoiceNumber;
    }
}
