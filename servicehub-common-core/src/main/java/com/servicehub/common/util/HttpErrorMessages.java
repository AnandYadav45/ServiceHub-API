package com.servicehub.common.util;

import org.springframework.http.HttpStatusCode;

public final class HttpErrorMessages {

    private HttpErrorMessages() {}

    /** Builds codes like GATEWAY-503-000 or COMMON-404-000. */
    public static String errorCode(String prefix, HttpStatusCode status) {
        return prefix + "-" + status.value() + "-000";
    }

    public static String messageFor(HttpStatusCode status) {
        return switch (status.value()) {
            case 400 -> "Bad request";
            case 401 -> "Authentication is required";
            case 403 -> "Access denied";
            case 404 -> "The requested resource was not found";
            case 405 -> "Method not allowed";
            case 413 -> "Request payload is too large";
            case 415 -> "Unsupported media type";
            case 429 -> "Too many requests, please try again later";
            case 502 -> "Received an invalid response from the upstream service";
            case 503 -> "The service is temporarily unavailable, please try again later";
            case 504 -> "The service took too long to respond";
            default -> status.is5xxServerError()
                    ? "Unable to process request"
                    : "Request could not be processed";
        };
    }
}