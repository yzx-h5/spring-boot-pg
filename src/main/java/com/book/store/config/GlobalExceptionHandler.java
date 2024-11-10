package com.book.store.config;

import com.book.store.response.Response;
import com.book.store.response.ResponseBuilder;
import com.book.store.response.ResponseCode;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;

@ControllerAdvice
@RestController
public class GlobalExceptionHandler {

    @ExceptionHandler(value = Exception.class)
    public Response<Object> defaultErrorHandler(Exception e) {
        e.printStackTrace();
        return ResponseBuilder.builder(ResponseCode.fail, e.getMessage());
    }

    @ExceptionHandler(value = {IllegalArgumentException.class, IllegalStateException.class})
    public Response<Object> SQLExceptionHandler(Exception e) {
        return ResponseBuilder.builder(ResponseCode.serviceFail, e.getMessage());
    }

    @ExceptionHandler(value = AuthException.class)
    public Response<Object> authExceptionErrorHandler() {
        System.out.println(ResponseCode.auth.getMessage());
        return ResponseBuilder.builder(ResponseCode.auth, ResponseCode.auth.getMessage());
    }
}
