package com.servicehub.amc.service;

import com.servicehub.amc.dto.AmcSubscriptionResponse;
import com.servicehub.amc.dto.AmcSubscriptionSaveRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AmcSubscriptionService {

    Page<AmcSubscriptionResponse> findAll(Pageable pageable);
    AmcSubscriptionResponse save(AmcSubscriptionSaveRequest request);
}
