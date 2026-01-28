package com.technonext.tripfinder.exception;

import lombok.Getter;

@Getter
public class TripProcessingException extends CommonException {

    public TripProcessingException(String errorCode, String message) {
        super(message, errorCode);
    }
}
