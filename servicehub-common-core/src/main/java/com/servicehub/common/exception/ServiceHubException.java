package com.servicehub.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ServiceHubException extends RuntimeException {
    private final HttpStatus httpStatus;
    private final String errorCode;

    public ServiceHubException(HttpStatus httpStatus, String errorCode, String message){
          super(message);
          this.httpStatus = httpStatus;
          this.errorCode = errorCode;
    }
    public ServiceHubException(HttpStatus httpStatus,String errorCode,
            String message, Throwable cause) {
        super(message, cause);
        this.httpStatus = httpStatus;
        this.errorCode = errorCode;
    }

}
