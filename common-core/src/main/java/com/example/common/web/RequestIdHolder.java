package com.example.common.web;

import org.slf4j.MDC;

public final class RequestIdHolder {

    private RequestIdHolder() {
    }

    public static String getCurrentRequestId() {
        return MDC.get(RequestIdConstants.MDC_KEY);
    }
}
