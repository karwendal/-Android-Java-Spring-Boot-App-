package com.newbee.mall.model.bean;

import com.google.gson.annotations.SerializedName;
import com.newbee.mall.util.Constants;
import java.util.List;

public class Goods {
    @SerializedName("goodsId")
    private long goodsId;

    @SerializedName("goodsCategoryId")
    private long goodsCategoryId;

    @SerializedName("goodsName")
    private String goodsName;

    @SerializedName("goodsIntro")
    private String goodsIntro;

    @SerializedName("goodsCoverImg")
    private String goodsCoverImg;

    @SerializedName("sellingPrice")
    private double sellingPrice;

    @SerializedName("originalPrice")
    private double originalPrice;

    @SerializedName("goodsDetailContent")
    private String goodsDetailContent;

    @SerializedName("tag")
    private String tag;

    @SerializedName("goodsCarouselList")
    private List<String> goodsCarouselList;

    public long getGoodsId() {
        return goodsId;
    }

    public void setGoodsId(long goodsId) {
        this.goodsId = goodsId;
    }

    public long getGoodsCategoryId() {
        return goodsCategoryId;
    }

    public void setGoodsCategoryId(long goodsCategoryId) {
        this.goodsCategoryId = goodsCategoryId;
    }

    public String getGoodsName() {
        return goodsName;
    }

    public void setGoodsName(String goodsName) {
        this.goodsName = goodsName;
    }

    public String getGoodsIntro() {
        return goodsIntro;
    }

    public void setGoodsIntro(String goodsIntro) {
        this.goodsIntro = goodsIntro;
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

    public double getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(double originalPrice) {
        this.originalPrice = originalPrice;
    }

    public String getGoodsDetailContent() {
        return goodsDetailContent;
    }

    public void setGoodsDetailContent(String goodsDetailContent) {
        this.goodsDetailContent = goodsDetailContent;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public List<String> getGoodsCarouselList() {
        return goodsCarouselList;
    }

    public void setGoodsCarouselList(List<String> goodsCarouselList) {
        this.goodsCarouselList = goodsCarouselList;
    }

    /** 获取完整的图片URL（拼接前缀） */
    public String getFullCoverImg() {
        if (goodsCoverImg != null && goodsCoverImg.startsWith("http")) {
            return goodsCoverImg;
        }
        return Constants.IMG_BASE_URL + goodsCoverImg;
    }
}
