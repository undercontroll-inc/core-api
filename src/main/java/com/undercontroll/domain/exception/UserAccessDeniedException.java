package com.undercontroll.domain.exception;

public class UserAccessDeniedException extends BusinessException {
    public UserAccessDeniedException() {
        super("This user operation is not permitted");
    }
}
