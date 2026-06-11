package com.newbee.mall.model.request;

import com.google.gson.annotations.SerializedName;

public class AddCartRequest {
    @SerializedName("goodsCount")
    private int goodsCount;

    @SerializedName("goodsId")
    private long goodsId;

    public AddCartRequest(int goodsCount, long goodsId) {
        this.goodsCount = goodsCount;
        this.goodsId = goodsId;
    }

    public int getGoodsCount() {
        return goodsCount;
    }

    public void setGoodsCount(int goodsCount) {
        this.goodsCount = goodsCount;
    }

    public long getGoodsId() {
        return goodsId;
    }

    public void setGoodsId(long goodsId) {
        this.goodsId = goodsId;
    }
}
