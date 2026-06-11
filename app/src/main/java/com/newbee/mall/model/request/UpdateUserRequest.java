package com.newbee.mall.model.request;

import com.google.gson.annotations.SerializedName;

public class UpdateUserRequest {
    @SerializedName("nickName")
    private String nickName;

    @SerializedName("introduceSign")
    private String introduceSign;

    @SerializedName("passwordMd5")
    private String passwordMd5;

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getIntroduceSign() {
        return introduceSign;
    }

    public void setIntroduceSign(String introduceSign) {
        this.introduceSign = introduceSign;
    }

    public String getPasswordMd5() {
        return passwordMd5;
    }

    public void setPasswordMd5(String passwordMd5) {
        this.passwordMd5 = passwordMd5;
    }
}
