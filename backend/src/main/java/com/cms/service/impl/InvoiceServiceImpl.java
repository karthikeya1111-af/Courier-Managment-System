package com.cms.service.impl;

import com.cms.dto.response.CourierResponse;
import com.cms.dto.response.InvoiceResponse;
import com.cms.entity.Courier;
import com.cms.entity.Customer;
import com.cms.entity.Invoice;
import com.cms.entity.enums.CourierStatus;
import com.cms.exception.BadRequestException;
import com.cms.exception.ResourceNotFoundException;
import com.cms.exception.UnauthorizedActionException;
import com.cms.repository.CourierRepository;
import com.cms.repository.CustomerRepository;
import com.cms.repository.InvoiceRepository;
import com.cms.service.InvoiceService;
import com.cms.util.InvoiceNumberGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final CourierRepository courierRepository;
    private final CustomerRepository customerRepository;
    private final InvoiceNumberGenerator invoiceNumberGenerator;

    @Override
    public InvoiceResponse getInvoiceByCourierId(String username, Long courierId) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));

        Courier courier = courierRepository.findById(courierId)
                .orElseThrow(() -> new ResourceNotFoundException("Courier not found"));

        if (!courier.getCustomer().getId().equals(customer.getId())) {
            throw new UnauthorizedActionException("You do not have access to this invoice");
        }

        Invoice invoice = invoiceRepository.findByCourierId(courierId)
                .orElseGet(() -> createInvoice(courier));

        return toResponse(invoice, courier);
    }

    @Override
    public InvoiceResponse generateInvoiceForCourier(Long courierId) {
        Courier courier = courierRepository.findById(courierId)
                .orElseThrow(() -> new ResourceNotFoundException("Courier not found"));
        Invoice invoice = invoiceRepository.findByCourierId(courierId).orElseGet(() -> createInvoice(courier));
        return toResponse(invoice, courier);
    }

    private Invoice createInvoice(Courier courier) {
        Invoice invoice = Invoice.builder()
                .courier(courier)
                .invoiceNumber(invoiceNumberGenerator.generate())
                .amount(courier.getShippingCost())
                .build();
        return invoiceRepository.save(invoice);
    }

    private InvoiceResponse toResponse(Invoice invoice, Courier courier) {
        CourierResponse courierResponse = CourierResponse.builder()
                .id(courier.getId())
                .trackingNumber(courier.getTrackingNumber())
                .senderName(courier.getSenderName())
                .receiverName(courier.getReceiverName())
                .pickupAddress(courier.getPickupAddress())
                .deliveryAddress(courier.getDeliveryAddress())
                .weightKg(courier.getWeightKg())
                .fragile(courier.isFragile())
                .deliveryType(courier.getDeliveryType())
                .productType(courier.getProductType())
                .expectedDeliveryDate(courier.getExpectedDeliveryDate())
                .shippingCost(courier.getShippingCost())
                .status(courier.getStatus())
                .createdAt(courier.getCreatedAt())
                .build();

        return InvoiceResponse.builder()
                .invoiceNumber(invoice.getInvoiceNumber())
                .generatedAt(invoice.getGeneratedAt())
                .amount(invoice.getAmount())
                .courier(courierResponse)
                .customerName(courier.getCustomer().getFullName())
                .customerEmail(courier.getCustomer().getUser().getEmail())
                .build();
    }
}
