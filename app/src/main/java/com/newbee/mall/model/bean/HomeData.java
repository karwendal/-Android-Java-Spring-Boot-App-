package com.newbee.mall.model.bean;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class HomeData {
    @SerializedName("carousels")
    private List<Carousel> carousels;

    @SerializedName("newGoodses")
    private List<Goods> newGoodses;

    @SerializedName("hotGoodses")
    private List<Goods> hotGoodses;

    @SerializedName("recommendGoodses")
    private List<Goods> recommendGoodses;

    public List<Carousel> getCarousels() {
        return carousels;
    }

    public void setCarousels(List<Carousel> carousels) {
        this.carousels = carousels;
    }

    public List<Goods> getNewGoodses() {
        return newGoodses;
    }

    public void setNewGoodses(List<Goods> newGoodses) {
        this.newGoodses = newGoodses;
    }

    public List<Goods> getHotGoodses() {
        return hotGoodses;
    }

    public void setHotGoodses(List<Goods> hotGoodses) {
        this.hotGoodses = hotGoodses;
    }

    public List<Goods> getRecommendGoodses() {
        return recommendGoodses;
    }

    public void setRecommendGoodses(List<Goods> recommendGoodses) {
        this.recommendGoodses = recommendGoodses;
    }
}
