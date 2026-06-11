package com.newbee.mall.model;

import java.util.HashMap;
import java.util.Map;

public class ApiResponse {
    private int resultCode;
    private String message;
    private Object data;

    public ApiResponse() {}

    public ApiResponse(int resultCode, String message, Object data) {
        this.resultCode = resultCode;
        this.message = message;
        this.data = data;
    }

    public static ApiResponse success(Object data) {
        return new ApiResponse(200, "SUCCESS", data);
    }

    public static ApiResponse success() {
        return new ApiResponse(200, "SUCCESS", new HashMap<>());
    }

    public static ApiResponse fail(int code, String msg) {
        return new ApiResponse(code, msg, null);
    }

    public static ApiResponse unauthorized() {
        return new ApiResponse(416, "无效认证！请重新登录！", null);
    }

    public int getResultCode() { return resultCode; }
    public void setResultCode(int resultCode) { this.resultCode = resultCode; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }
}
