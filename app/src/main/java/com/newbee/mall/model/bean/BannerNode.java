package com.newbee.mall.model.bean;

/**
 * 轮播图链表节点
 * 每个节点持有一张图片的 URL 和指向下一个节点的指针
 * 构成环形链表实现无限循环滚动
 */
public class BannerNode {

    /** 图片 URL */
    private String imageUrl;

    /** 指向下一个节点的指针 */
    private BannerNode next;

    public BannerNode(String imageUrl) {
        this.imageUrl = imageUrl;
        this.next = null;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public BannerNode getNext() {
        return next;
    }

    public void setNext(BannerNode next) {
        this.next = next;
    }
}
