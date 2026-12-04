package com.undercontroll.domain.exception;

public class InvalidUploadException extends BusinessException {

    public static final String CODE = "UPLOAD_INVALID";

    public InvalidUploadException(String message) {
        super(message);
    }
}
