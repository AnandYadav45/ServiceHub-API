package com.servicehub.amc.controller;

import com.servicehub.amc.dto.AmcPlanResponse;
import com.servicehub.amc.service.AmcPlanService;
import com.servicehub.common.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/amc-plans")
public class PublicAmcPlanController {

    private final AmcPlanService amcPlanService;

    public PublicAmcPlanController(AmcPlanService amcPlanService) {
        this.amcPlanService = amcPlanService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AmcPlanResponse>>> listPublicPlans() {
        return ResponseEntity.ok(ApiResponse.success(amcPlanService.findAll()));
    }
}
