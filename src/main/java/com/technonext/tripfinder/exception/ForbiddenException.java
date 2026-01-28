package com.technonext.tripfinder.exception;

import lombok.Getter;

@Getter
public class ForbiddenException extends CommonException {
    public ForbiddenException(String errorCode, String message) {
        super(message, errorCode);
    }
}
