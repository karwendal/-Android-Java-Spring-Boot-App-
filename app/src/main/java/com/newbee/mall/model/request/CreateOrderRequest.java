package com.newbee.mall.model.request;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class CreateOrderRequest {
    @SerializedName("addressId")
    private long addressId;

    @SerializedName("cartItemIds")
    private List<Long> cartItemIds;

    public CreateOrderRequest(long addressId, List<Long> cartItemIds) {
        this.addressId = addressId;
        this.cartItemIds = cartItemIds;
    }

    public long getAddressId() {
        return addressId;
    }

    public void setAddressId(long addressId) {
        this.addressId = addressId;
    }

    public List<Long> getCartItemIds() {
        return cartItemIds;
    }

    public void setCartItemIds(List<Long> cartItemIds) {
        this.cartItemIds = cartItemIds;
    }
}
