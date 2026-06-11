package com.newbee.mall.model.bean;

import com.google.gson.annotations.SerializedName;

public class ApiResponse<T> {
    @SerializedName("resultCode")
    private int resultCode;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private T data;

    public int getResultCode() {
        return resultCode;
    }

    public void setResultCode(int resultCode) {
        this.resultCode = resultCode;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public boolean isSuccess() {
        return resultCode == 200;
    }
}
