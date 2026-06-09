package com.example.common;

import lombok.Getter;

/**
 * 自定义业务异常
 *
 * @author example
 * @since 2026-06-09
 */
@Getter
public class BusinessException extends RuntimeException {

    private final Integer code;

    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
