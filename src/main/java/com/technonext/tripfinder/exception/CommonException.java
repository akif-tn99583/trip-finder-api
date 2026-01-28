package com.technonext.tripfinder.exception;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;

@Getter
public abstract class CommonException extends RuntimeException {
    private final String errorCode;
    private final HttpStatus httpStatus;

    protected CommonException(String message) {
        super(message);
        this.errorCode = StringUtils.EMPTY;
        this.httpStatus = HttpStatus.BAD_REQUEST;
    }

    protected CommonException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = HttpStatus.BAD_REQUEST;
    }

    protected CommonException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.httpStatus = HttpStatus.BAD_REQUEST;
    }
}