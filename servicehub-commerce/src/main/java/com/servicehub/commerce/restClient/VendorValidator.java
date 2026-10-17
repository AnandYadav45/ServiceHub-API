package com.servicehub.commerce.restClient;

import com.servicehub.common.exception.BusinessValidationException;
import com.servicehub.common.exception.DownstreamServiceException;
import com.servicehub.common.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class VendorValidator {

    private static final String ACTIVE = "ACTIVE";

    private final CrmRestClient crmRestClient;

    public VendorValidator(CrmRestClient crmRestClient) {
        this.crmRestClient = crmRestClient;
    }

    public void assertActiveVendor(Long vendorId) {
        log.info("assertActiveVendor for vendor id: {}", vendorId);
        VendorSummary vendor;
        try {
            vendor = crmRestClient.getVendor(vendorId).requireData();
            log.info("Vendor response from Crm module: {}", vendor.toString());
        } catch (DownstreamServiceException ex) {
            if (ex.getHttpStatus() == HttpStatus.NOT_FOUND) {
                throw new ResourceNotFoundException(HttpStatus.NOT_FOUND,
                        "COMMERCE-404-003", "Vendor not found: " + vendorId);
            }
            throw ex;
        }
        if (!ACTIVE.equals(vendor.status())) {
            throw new BusinessValidationException(HttpStatus.BAD_REQUEST,
                    "COMMERCE-400-002", "Vendor is not active: " + vendorId);
        }
    }
}