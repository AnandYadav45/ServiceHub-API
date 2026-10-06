package com.servicehub.common.exception;

import com.servicehub.common.dto.ApiError;
import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Map;

@Getter
public class FieldConflictException extends ServiceHubException {

    private final List<ApiError.FieldError> details;

    public FieldConflictException(
            String errorCode,
            String message,
            List<ApiError.FieldError> details) {

        super(HttpStatus.CONFLICT, errorCode, message);
        this.details = details;
    }
}
