package com.lhxy.istationdevice.retrofit.request;

/**
 * --
 * Created by 李凯 on 2017/11/22.
 */

public class RequestBody<T> {
    private T data;
    private String sign;

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String getSign() {
        return sign;
    }

    public void setSign(String sign) {
        this.sign = sign;
    }
}
