package com.pos_system.core.exceptions;

import com.pos_system.core.enums.ErrorCode;

public class AppException extends RuntimeException {
        private final ErrorCode errorCode;

        public AppException(ErrorCode errorCode, String message){
            super(message);
            this.errorCode = errorCode;
        }

        public ErrorCode getErrorCode(){
            return errorCode;
        }
}
