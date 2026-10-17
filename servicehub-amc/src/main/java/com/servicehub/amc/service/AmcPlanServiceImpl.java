package com.servicehub.amc.service;

import com.servicehub.amc.dto.AmcPlanResponse;
import com.servicehub.amc.dto.AmcPlanSaveRequest;
import com.servicehub.amc.entity.AmcPlan;
import com.servicehub.amc.mapper.AmcPlanMapper;
import com.servicehub.amc.repository.AmcPlanRepository;
import com.servicehub.common.exception.ResourceNotFoundException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class AmcPlanServiceImpl implements AmcPlanService {

    private final AmcPlanRepository amcPlanRepository;
    private final AmcPlanMapper amcPlanMapper;

    public AmcPlanServiceImpl(AmcPlanRepository amcPlanRepository, AmcPlanMapper amcPlanMapper) {
        this.amcPlanRepository = amcPlanRepository;
        this.amcPlanMapper = amcPlanMapper;
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "amcPlans")
    public List<AmcPlanResponse> findAll() {
        List<AmcPlanResponse> list = new ArrayList<>();
        for (AmcPlan amcPlan : amcPlanRepository.findAll()) {
            AmcPlanResponse response = amcPlanMapper.toResponse(amcPlan);
            list.add(response);
        }
        return list;
    }

    @Override
    @Transactional()
    @CacheEvict(cacheNames = "amcPlans",allEntries = true)
    public AmcPlanResponse save(AmcPlanSaveRequest request) {
        AmcPlan amcPlan;
        if (request.id() != null) {
            amcPlan = amcPlanRepository.findById(request.id())
                    .orElseThrow(() -> new ResourceNotFoundException(HttpStatus.NOT_FOUND, "AMC-404-002", "AMC plan not found: " + request.id()));
            amcPlanMapper.updateEntityFromRequest(request, amcPlan);
        } else {
            amcPlan = amcPlanMapper.toEntity(request);
        }
        AmcPlan saved = amcPlanRepository.save(amcPlan);
        return amcPlanMapper.toResponse(saved);
    }
}
