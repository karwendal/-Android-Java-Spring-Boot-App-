package com.newbee.mall.model.bean;

import com.google.gson.annotations.SerializedName;

public class UserInfo {
    @SerializedName("loginName")
    private String loginName;

    @SerializedName("nickName")
    private String nickName;

    @SerializedName("introduceSign")
    private String introduceSign;

    public String getLoginName() {
        return loginName;
    }

    public void setLoginName(String loginName) {
        this.loginName = loginName;
    }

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
}
