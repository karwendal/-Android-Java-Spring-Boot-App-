package com.newbee.mall.model.request;

import com.google.gson.annotations.SerializedName;

public class ModifyCartRequest {
    @SerializedName("cartItemId")
    private long cartItemId;

    @SerializedName("goodsCount")
    private int goodsCount;

    public ModifyCartRequest(long cartItemId, int goodsCount) {
        this.cartItemId = cartItemId;
        this.goodsCount = goodsCount;
    }

    public long getCartItemId() {
        return cartItemId;
    }

    public void setCartItemId(long cartItemId) {
        this.cartItemId = cartItemId;
    }

    public int getGoodsCount() {
        return goodsCount;
    }

    public void setGoodsCount(int goodsCount) {
        this.goodsCount = goodsCount;
    }
}
