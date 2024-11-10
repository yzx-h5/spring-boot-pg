package com.book.store.response;

import lombok.Data;

import java.io.Serializable;

@Data
public class Response<T> implements Serializable {


    private int code;
    private String msg;
    private T data;
}
