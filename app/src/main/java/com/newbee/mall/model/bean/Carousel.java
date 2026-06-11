package com.newbee.mall.model.bean;

import com.google.gson.annotations.SerializedName;

public class Carousel {
    @SerializedName("carouselUrl")
    private String carouselUrl;

    @SerializedName("redirectUrl")
    private String redirectUrl;

    public String getCarouselUrl() {
        return carouselUrl;
    }

    public void setCarouselUrl(String carouselUrl) {
        this.carouselUrl = carouselUrl;
    }

    public String getRedirectUrl() {
        return redirectUrl;
    }

    public void setRedirectUrl(String redirectUrl) {
        this.redirectUrl = redirectUrl;
    }
}
