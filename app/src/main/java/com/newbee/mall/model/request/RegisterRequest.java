package com.newbee.mall.model.request;

import com.google.gson.annotations.SerializedName;

public class RegisterRequest {
    @SerializedName("loginName")
    private String loginName;

    @SerializedName("password")
    private String password;

    public RegisterRequest(String loginName, String password) {
        this.loginName = loginName;
        this.password = password;
    }

    public String getLoginName() {
        return loginName;
    }

    public void setLoginName(String loginName) {
        this.loginName = loginName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
