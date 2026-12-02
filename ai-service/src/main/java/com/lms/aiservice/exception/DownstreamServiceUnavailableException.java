package com.lms.aiservice.exception;

public class DownstreamServiceUnavailableException extends AiServiceException {
    public DownstreamServiceUnavailableException(String message) {
        super(message);
    }

    public DownstreamServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}

