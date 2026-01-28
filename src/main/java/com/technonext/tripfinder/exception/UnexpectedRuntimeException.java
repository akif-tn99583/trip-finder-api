package com.technonext.tripfinder.exception;

import lombok.Getter;

@Getter
public class UnexpectedRuntimeException extends CommonException {
    public UnexpectedRuntimeException(String errorCode, String message) {
        super(message, errorCode);
    }
}