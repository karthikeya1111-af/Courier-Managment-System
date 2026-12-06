package com.cms.service;

import com.cms.dto.response.InvoiceResponse;

public interface InvoiceService {
    InvoiceResponse getInvoiceByCourierId(String username, Long courierId);
    InvoiceResponse generateInvoiceForCourier(Long courierId);
}
