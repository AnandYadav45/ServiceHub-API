package com.servicehub.amc.service;

import com.servicehub.amc.dto.AmcSubscriptionResponse;
import com.servicehub.amc.dto.AmcSubscriptionSaveRequest;
import com.servicehub.amc.entity.AmcPlan;
import com.servicehub.amc.entity.AmcSubscription;
import com.servicehub.amc.enums.AmcStatus;
import com.servicehub.amc.mapper.AmcSubscriptionMapper;
import com.servicehub.amc.repository.AmcPlanRepository;
import com.servicehub.amc.repository.AmcSubscriptionRepository;
import com.servicehub.common.exception.UnauthorizedException;
import com.servicehub.common.security.CurrentUser;
import com.servicehub.common.util.CodeGeneratorUtil;
import com.servicehub.common.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AmcSubscriptionServiceImpl implements AmcSubscriptionService {

    private final AmcSubscriptionRepository subscriptionRepository;
    private final AmcPlanRepository amcPlanRepository;
    private final AmcSubscriptionMapper subscriptionMapper;

    public AmcSubscriptionServiceImpl(AmcSubscriptionRepository subscriptionRepository, AmcPlanRepository amcPlanRepository, AmcSubscriptionMapper subscriptionMapper) {
        this.subscriptionRepository = subscriptionRepository;
        this.amcPlanRepository = amcPlanRepository;
        this.subscriptionMapper = subscriptionMapper;
    }


    @Override
    @Transactional(readOnly = true)
    public Page<AmcSubscriptionResponse> findAll(Pageable pageable) {
        boolean admin = "ROLE_ADMIN".equals(CurrentUser.getRole());
        Page<AmcSubscription> page =
                admin
                ? subscriptionRepository.findAll(pageable)
                : subscriptionRepository.findByCustomerId(CurrentUser.getUserId(),pageable);
        return page.map(subscriptionMapper::toResponse);
    }

    @Override
    @Transactional
    public AmcSubscriptionResponse save(AmcSubscriptionSaveRequest request) {
        Long currentUserId =  CurrentUser.getUserId();
        if (currentUserId == null) {
            throw new UnauthorizedException(
                    HttpStatus.UNAUTHORIZED,
                    "SECURITY-401-003",
                    "Authentication required"
            );
        }

        AmcPlan plan = amcPlanRepository.findById(request.amcPlanId())
                .orElseThrow(() -> new ResourceNotFoundException(HttpStatus.NOT_FOUND, "AMC-404-002", "AMC plan not found: " + request.amcPlanId()));

        AmcSubscription subscription;

        if (request.id() == null) {
            subscription = new AmcSubscription();
            subscription.setCustomerId(currentUserId);
            subscription.setSubscriptionCode(CodeGeneratorUtil.generate("AMC"));
            subscription.setVisitsUsed(0);
            subscription.setStatus(AmcStatus.ACTIVE);
            subscription.setStartDate(LocalDate.now());
        } else {
            if (!"ADMIN".equals(CurrentUser.getRole())) {
                throw new org.springframework.security.access.AccessDeniedException("Only admin can change a subscription");
            }
            subscription = subscriptionRepository.findById(request.id())
                    .orElseThrow(() -> new ResourceNotFoundException(HttpStatus.NOT_FOUND, "AMC-404-003", "Subscription not found: " + request.id()));

        }

        subscription.setAmcPlan(plan);
        subscription.setEndDate(subscription.getStartDate().plusMonths(plan.getDurationMonths()));

        AmcSubscription saved = subscriptionRepository.save(subscription);
        return subscriptionMapper.toResponse(saved);
    }
}
