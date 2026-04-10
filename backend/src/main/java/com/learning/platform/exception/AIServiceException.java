package com.learning.platform.exception;

/**
 * AI服务异常
 */
public class AIServiceException extends RuntimeException {

    private final String errorCode;

    public AIServiceException(String message) {
        super(message);
        this.errorCode = "AI_SERVICE_ERROR";
    }

    public AIServiceException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "AI_SERVICE_ERROR";
    }

    public AIServiceException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public AIServiceException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
