package com.technonext.tripfinder.exception;

import lombok.Getter;

@Getter
public class NoParticipantsFoundException extends CommonException {
    public NoParticipantsFoundException(String errorCode, String message) {
        super(message, errorCode);
    }
}
