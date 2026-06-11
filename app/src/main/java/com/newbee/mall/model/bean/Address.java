package com.newbee.mall.model.bean;

import com.google.gson.annotations.SerializedName;

public class Address {
    @SerializedName("addressId")
    private long addressId;

    @SerializedName("userName")
    private String userName;

    @SerializedName("userPhone")
    private String userPhone;

    @SerializedName("provinceName")
    private String provinceName;

    @SerializedName("cityName")
    private String cityName;

    @SerializedName("regionName")
    private String regionName;

    @SerializedName("detailAddress")
    private String detailAddress;

    @SerializedName("defaultFlag")
    private int defaultFlag;

    public long getAddressId() {
        return addressId;
    }

    public void setAddressId(long addressId) {
        this.addressId = addressId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserPhone() {
        return userPhone;
    }

    public void setUserPhone(String userPhone) {
        this.userPhone = userPhone;
    }

    public String getProvinceName() {
        return provinceName;
    }

    public void setProvinceName(String provinceName) {
        this.provinceName = provinceName;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public String getRegionName() {
        return regionName;
    }

    public void setRegionName(String regionName) {
        this.regionName = regionName;
    }

    public String getDetailAddress() {
        return detailAddress;
    }

    public void setDetailAddress(String detailAddress) {
        this.detailAddress = detailAddress;
    }

    public int getDefaultFlag() {
        return defaultFlag;
    }

    public void setDefaultFlag(int defaultFlag) {
        this.defaultFlag = defaultFlag;
    }

    public boolean isDefault() {
        return defaultFlag == 1;
    }

    public String getFullAddress() {
        return provinceName + " " + cityName + " " + regionName + " " + detailAddress;
    }
}
