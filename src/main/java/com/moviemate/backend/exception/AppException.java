package com.moviemate.backend.exception;

import org.springframework.http.HttpStatus;

public class AppException extends RuntimeException {

    private final String code;
    private final HttpStatus status;
    private final String messageKey;
    private final Object[] args;

    // Mặc định dùng key "error.<code >" trong file i18n/messages_*.properties.
    public AppException(String code, HttpStatus status, Object... args) {
        super(code);
        this.code = code;
        this.status = status;
        this.messageKey = "error." + code;
        this.args = args;
    }

    // Dùng khi muốn chỉ định key i18n riêng (vd: error.CINEMA_ACTIVE_NOT_FOUND) hoặc giữ fallback message.
    public AppException(String code, String messageKeyOrDefault, HttpStatus status, Object... args) {
        super(messageKeyOrDefault);
        this.code = code;
        this.status = status;
        this.messageKey = messageKeyOrDefault;
        this.args = args;
    }

    public String getCode() {
        return code;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getMessageKey() {
        return messageKey;
    }

    public Object[] getArgs() {
        return args;
    }
}
