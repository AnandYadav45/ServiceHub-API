package com.servicehub.commerce.restClient;


import com.servicehub.common.restClient.ApiEnvelope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;

public interface CrmRestClient {

    @GetExchange("/api/v1/admin/vendors/{id}")
    ApiEnvelope<VendorSummary> getVendor(@PathVariable("id") Long id);
}