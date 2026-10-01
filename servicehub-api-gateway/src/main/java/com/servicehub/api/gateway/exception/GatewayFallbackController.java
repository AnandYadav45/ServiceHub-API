package com.servicehub.api.gateway.exception;

import com.servicehub.common.dto.ApiError;
import com.servicehub.common.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GatewayFallbackController {

    @RequestMapping("fallback/auth")
    public ResponseEntity<ApiResponse<Void>> authFallBack(){
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(ApiResponse.error(
                        new ApiError(
                                "GATEWAY-503-001",
                                "Authentication service is temporarily unavailable",
                                null
                        )
                ));
    }
    @RequestMapping("/fallback/crm")
    public ResponseEntity<ApiResponse<Void>> crmFallback() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(ApiResponse.error(
                        new ApiError(
                                "GATEWAY-503-002",
                                "CRM service is temporarily unavailable",
                                null
                        )
                ));
    }
}
