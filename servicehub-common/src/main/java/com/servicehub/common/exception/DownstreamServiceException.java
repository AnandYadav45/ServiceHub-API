package com.servicehub.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

public class DownstreamServiceException extends ServiceHubException {
    public DownstreamServiceException(HttpStatus httpStatus, String errorCode, String message) {
        super(httpStatus, errorCode, message);
    }

    /** 4xx from the dependency keeps its status. 5xx becomes 502. */
    public static DownstreamServiceException forStatus(HttpStatusCode downstream) {
        if (downstream.is4xxClientError()) {
            HttpStatus mapped = HttpStatus.resolve(downstream.value());
            return new DownstreamServiceException(
                    mapped != null ? mapped : HttpStatus.BAD_REQUEST,
                    "DOWNSTREAM-" + downstream.value() + "-001",
                    "The request was rejected by a dependent service");
        }
        return new DownstreamServiceException(HttpStatus.BAD_GATEWAY,
                "DOWNSTREAM-502-001", "A dependent service returned an error");
    }

    public static DownstreamServiceException timeout() {
        return new DownstreamServiceException(HttpStatus.GATEWAY_TIMEOUT,
                "DOWNSTREAM-504-001", "A dependent service took too long to respond");
    }

    public static DownstreamServiceException unavailable() {
        return new DownstreamServiceException(HttpStatus.SERVICE_UNAVAILABLE,
                "DOWNSTREAM-503-001", "A dependent service is temporarily unavailable");
    }

    public static DownstreamServiceException badGateway() {
        return new DownstreamServiceException(HttpStatus.BAD_GATEWAY,
                "DOWNSTREAM-502-002", "Communication with a dependent service failed");
    }
}
