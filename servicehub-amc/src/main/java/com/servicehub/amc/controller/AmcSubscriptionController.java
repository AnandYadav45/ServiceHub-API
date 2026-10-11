package com.servicehub.amc.controller;


import com.servicehub.amc.dto.AmcSubscriptionResponse;
import com.servicehub.amc.dto.AmcSubscriptionSaveRequest;
import com.servicehub.amc.service.AmcSubscriptionService;
import com.servicehub.common.dto.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/amc-subscriptions")
public class AmcSubscriptionController {

    private final AmcSubscriptionService subscriptionService;

    public AmcSubscriptionController(AmcSubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<AmcSubscriptionResponse>>> getAllSubscriptions(Pageable pageable){
        return ResponseEntity.ok(ApiResponse.success(subscriptionService.findAll(pageable)));
    }

    @PostMapping(
            path = "/create",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<AmcSubscriptionResponse>> save(@Valid @RequestBody AmcSubscriptionSaveRequest request) {
        AmcSubscriptionResponse response = subscriptionService.save(request);
        HttpStatus status = request.id() == null ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(ApiResponse.success(response));
    }
}
