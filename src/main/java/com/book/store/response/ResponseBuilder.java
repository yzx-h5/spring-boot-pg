package com.book.store.response;

import com.github.pagehelper.Page;

import java.util.List;

public class ResponseBuilder {

    public static <T> Response<T> builder(T data) {
        Response<T> response = new Response<>();
        response.setCode(ResponseCode.success.getCode());
        response.setMsg(ResponseCode.success.getMessage());
        response.setData(data);
        return response;
    }

    public static <T> Response<List<T>> builder(Page<T> data) {
        Response<List<T>> response = new PageResponse<>(data.getPageNum(), data.getPageSize()
                , data.getPages()
                , data.getTotal()
                , data.getResult());
        response.setCode(ResponseCode.success.getCode());
        response.setMsg(ResponseCode.success.getMessage());
        return response;
    }

    public static <T> Response<T> builder(ResponseCode responseCode, T data) {
        Response<T> response = new Response<>();
        response.setCode(responseCode.getCode());
        response.setMsg(responseCode.getMessage());
        response.setData(data);
        return response;
    }

    public static Response<String> ok() {
        Response<String> response = new Response<>();
        response.setCode(ResponseCode.success.getCode());
        response.setMsg(ResponseCode.success.getMessage());
        return response;
    }
}
