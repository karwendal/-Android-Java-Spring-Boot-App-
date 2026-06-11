package com.newbee.mall.model.bean;

import com.google.gson.annotations.SerializedName;

/**
 * 用户账户数据模型
 * 用于本地存储注册用户信息（用户名 + MD5密码）
 */
public class UserAccount {

    @SerializedName("username")
    private String username;

    @SerializedName("passwordMd5")
    private String passwordMd5;

    public UserAccount() {
    }

    public UserAccount(String username, String passwordMd5) {
        this.username = username;
        this.passwordMd5 = passwordMd5;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordMd5() {
        return passwordMd5;
    }

    public void setPasswordMd5(String passwordMd5) {
        this.passwordMd5 = passwordMd5;
    }
}
