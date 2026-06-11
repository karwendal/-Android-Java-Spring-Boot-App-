package com.newbee.mall.model.bean;

import com.google.gson.annotations.SerializedName;
import com.newbee.mall.util.Constants;

public class OrderItem {
    @SerializedName("orderId")
    private long orderId;

    @SerializedName("goodsId")
    private long goodsId;

    @SerializedName("goodsName")
    private String goodsName;

    @SerializedName("goodsCount")
    private int goodsCount;

    @SerializedName("sellingPrice")
    private double sellingPrice;

    @SerializedName("goodsCoverImg")
    private String goodsCoverImg;

    public long getOrderId() {
        return orderId;
    }

    public void setOrderId(long orderId) {
        this.orderId = orderId;
    }

    public long getGoodsId() {
        return goodsId;
    }

    public void setGoodsId(long goodsId) {
        this.goodsId = goodsId;
    }

    public String getGoodsName() {
        return goodsName;
    }

    public void setGoodsName(String goodsName) {
        this.goodsName = goodsName;
    }

    public int getGoodsCount() {
        return goodsCount;
    }

    public void setGoodsCount(int goodsCount) {
        this.goodsCount = goodsCount;
    }

    public double getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(double sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public String getGoodsCoverImg() {
        return goodsCoverImg;
    }

    public void setGoodsCoverImg(String goodsCoverImg) {
        this.goodsCoverImg = goodsCoverImg;
    }

    public String getFullCoverImg() {
        if (goodsCoverImg != null && goodsCoverImg.startsWith("http")) {
            return goodsCoverImg;
        }
        return Constants.IMG_BASE_URL + goodsCoverImg;
    }
}
