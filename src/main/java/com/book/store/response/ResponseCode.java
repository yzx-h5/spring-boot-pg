package com.book.store.response;

import lombok.Getter;

@Getter
public enum ResponseCode {

    success(200, "成功"),
    fail(1001, "服务器异常请联系管理员"),
    serviceFail(1001, "业务异常"),
    auth(403, "用户未登录或登录失效");

    private final int code;
    private final String message;

    ResponseCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

}
