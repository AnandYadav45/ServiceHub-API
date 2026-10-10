package com.servicehub.commerce.restClient;

import java.math.BigDecimal;

public record VendorSummary(Long id, String businessName, String phoneNumber,
                            String status, BigDecimal avgRating) {}
