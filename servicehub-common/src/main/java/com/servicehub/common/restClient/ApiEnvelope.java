package com.servicehub.common.restClient;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.servicehub.common.exception.DownstreamServiceException;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiEnvelope<T>(boolean success, T data, ApiEnvelopeError error) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ApiEnvelopeError(String code, String message) {}

    public T requireData() {
        if (!success || data == null) {
            throw DownstreamServiceException.badGateway();
        }
        return data;
    }
}