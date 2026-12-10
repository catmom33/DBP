package com.dbp.exception;

/** 화면에 그대로 보여줄 수 있는 업무 오류 메시지 (트리거/프로시저 오류 포함) */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
