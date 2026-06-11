package com.newbee.mall.model.bean;

import com.google.gson.annotations.SerializedName;
import com.newbee.mall.util.Constants;

public class CartItem {
    @SerializedName("cartItemId")
    private long cartItemId;

    @SerializedName("goodsId")
    private long goodsId;

    @SerializedName("goodsCount")
    private int goodsCount;

    @SerializedName("goodsName")
    private String goodsName;

    @SerializedName("goodsCoverImg")
    private String goodsCoverImg;

    @SerializedName("sellingPrice")
    private double sellingPrice;

    public long getCartItemId() {
        return cartItemId;
    }

    public void setCartItemId(long cartItemId) {
        this.cartItemId = cartItemId;
    }

    public long getGoodsId() {
        return goodsId;
    }

    public void setGoodsId(long goodsId) {
        this.goodsId = goodsId;
    }

    public int getGoodsCount() {
        return goodsCount;
    }

    public void setGoodsCount(int goodsCount) {
        this.goodsCount = goodsCount;
    }

    public String getGoodsName() {
        return goodsName;
    }

    public void setGoodsName(String goodsName) {
        this.goodsName = goodsName;
    }

    public String getGoodsCoverImg() {
        return goodsCoverImg;
    }

    public void setGoodsCoverImg(String goodsCoverImg) {
        this.goodsCoverImg = goodsCoverImg;
    }

    public double getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(double sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    /** 获取完整的图片URL */
    public String getFullCoverImg() {
        if (goodsCoverImg != null && goodsCoverImg.startsWith("http")) {
            return goodsCoverImg;
        }
        return Constants.IMG_BASE_URL + goodsCoverImg;
    }
}
