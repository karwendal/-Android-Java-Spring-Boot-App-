package com.newbee.mall.model.bean;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Order {
    @SerializedName("orderId")
    private long orderId;

    @SerializedName("orderNo")
    private String orderNo;

    @SerializedName("totalPrice")
    private double totalPrice;

    @SerializedName("orderStatus")
    private String orderStatus; // API返回String，如 "0","1","2","3","4","-1"

    @SerializedName("orderStatusString")
    private String orderStatusString;

    @SerializedName("createTime")
    private String createTime;

    @SerializedName("payTime")
    private String payTime;

    @SerializedName("payType")
    private String payType; // API返回String，如 "1","2"

    @SerializedName("newBeeMallOrderItemVOS")
    private List<OrderItem> newBeeMallOrderItemVOS;

    public long getOrderId() {
        return orderId;
    }

    public void setOrderId(long orderId) {
        this.orderId = orderId;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    /** 获取订单状态（int） */
    public int getOrderStatus() {
        try {
            return Integer.parseInt(orderStatus);
        } catch (Exception e) {
            return 0;
        }
    }

    /** 获取订单状态原始字符串 */
    public String getOrderStatusStr() {
        return orderStatus;
    }

    public void setOrderStatus(int orderStatus) {
        this.orderStatus = String.valueOf(orderStatus);
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getOrderStatusString() {
        return orderStatusString;
    }

    public void setOrderStatusString(String orderStatusString) {
        this.orderStatusString = orderStatusString;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getPayTime() {
        return payTime;
    }

    public void setPayTime(String payTime) {
        this.payTime = payTime;
    }

    /** 获取支付类型（int） */
    public int getPayType() {
        try {
            return Integer.parseInt(payType);
        } catch (Exception e) {
            return 0;
        }
    }

    public void setPayType(int payType) {
        this.payType = String.valueOf(payType);
    }

    public void setPayType(String payType) {
        this.payType = payType;
    }

    public List<OrderItem> getNewBeeMallOrderItemVOS() {
        return newBeeMallOrderItemVOS;
    }

    public void setNewBeeMallOrderItemVOS(List<OrderItem> newBeeMallOrderItemVOS) {
        this.newBeeMallOrderItemVOS = newBeeMallOrderItemVOS;
    }
}
