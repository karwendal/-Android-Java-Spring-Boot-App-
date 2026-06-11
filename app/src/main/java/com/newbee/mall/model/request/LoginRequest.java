package com.newbee.mall.model.request;

import com.google.gson.annotations.SerializedName;

public class LoginRequest {
    @SerializedName("loginName")
    private String loginName;

    @SerializedName("passwordMd5")
    private String passwordMd5;

    public LoginRequest(String loginName, String passwordMd5) {
        this.loginName = loginName;
        this.passwordMd5 = passwordMd5;
    }

    public String getLoginName() {
        return loginName;
    }

    public void setLoginName(String loginName) {
        this.loginName = loginName;
    }

    public String getPasswordMd5() {
        return passwordMd5;
    }

    public void setPasswordMd5(String passwordMd5) {
        this.passwordMd5 = passwordMd5;
    }
}
