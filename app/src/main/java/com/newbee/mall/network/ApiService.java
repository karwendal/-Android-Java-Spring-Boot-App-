package com.newbee.mall.network;

import com.newbee.mall.model.bean.Address;
import com.newbee.mall.model.bean.ApiResponse;
import com.newbee.mall.model.bean.CartItem;
import com.newbee.mall.model.bean.Category;
import com.newbee.mall.model.bean.Goods;
import com.newbee.mall.model.bean.HomeData;
import com.newbee.mall.model.bean.Order;
import com.newbee.mall.model.bean.SearchResult;
import com.newbee.mall.model.bean.UserInfo;
import com.newbee.mall.model.request.AddCartRequest;
import com.newbee.mall.model.request.AddressRequest;
import com.newbee.mall.model.request.CreateOrderRequest;
import com.newbee.mall.model.request.LoginRequest;
import com.newbee.mall.model.request.ModifyCartRequest;
import com.newbee.mall.model.request.RegisterRequest;
import com.newbee.mall.model.request.UpdateUserRequest;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.QueryMap;

/**
 * API 接口定义
 * 对应 src/service/ 下所有 service 文件
 */
public interface ApiService {

    // ==================== 首页 ====================
    @GET("/index-infos")
    Call<ApiResponse<HomeData>> getHomeData();

    // ==================== 商品 ====================
    @GET("/goods/detail/{id}")
    Call<ApiResponse<Goods>> getGoodsDetail(@Path("id") long id);

    @GET("/categories")
    Call<ApiResponse<List<Category>>> getCategories();

    @GET("/search")
    Call<ApiResponse<SearchResult>> search(@QueryMap Map<String, Object> params);

    // ==================== 购物车 ====================
    @POST("/shop-cart")
    Call<ApiResponse<Object>> addToCart(@Body AddCartRequest request);

    @PUT("/shop-cart")
    Call<ApiResponse<Object>> updateCartItem(@Body ModifyCartRequest request);

    @GET("/shop-cart")
    Call<ApiResponse<List<CartItem>>> getCartList(@QueryMap Map<String, Object> params);

    @DELETE("/shop-cart/{id}")
    Call<ApiResponse<Object>> deleteCartItem(@Path("id") long id);

    @GET("/shop-cart/settle")
    Call<ApiResponse<List<CartItem>>> getSettleItems(@QueryMap Map<String, Object> params);

    // ==================== 用户 ====================
    @POST("/user/login")
    Call<ApiResponse<String>> login(@Body LoginRequest request);

    @POST("/user/register")
    Call<ApiResponse<Object>> register(@Body RegisterRequest request);

    @GET("/user/info")
    Call<ApiResponse<UserInfo>> getUserInfo();

    @PUT("/user/info")
    Call<ApiResponse<Object>> updateUserInfo(@Body UpdateUserRequest request);

    @POST("/user/logout")
    Call<ApiResponse<Object>> logout();

    // ==================== 地址 ====================
    @POST("/address")
    Call<ApiResponse<Object>> addAddress(@Body AddressRequest request);

    @PUT("/address")
    Call<ApiResponse<Object>> updateAddress(@Body AddressRequest request);

    @DELETE("/address/{id}")
    Call<ApiResponse<Object>> deleteAddress(@Path("id") long id);

    @GET("/address")
    Call<ApiResponse<List<Address>>> getAddressList();

    @GET("/address/{id}")
    Call<ApiResponse<Address>> getAddressDetail(@Path("id") long id);

    @GET("/address/default")
    Call<ApiResponse<Address>> getDefaultAddress();

    // ==================== 订单 ====================
    @POST("/saveOrder")
    Call<ApiResponse<String>> createOrder(@Body CreateOrderRequest request);

    @GET("/order")
    Call<ApiResponse<SearchResult>> getOrderList(@QueryMap Map<String, Object> params);

    @GET("/order/{id}")
    Call<ApiResponse<Order>> getOrderDetail(@Path("id") String id);

    @PUT("/order/{id}/cancel")
    Call<ApiResponse<Object>> cancelOrder(@Path("id") String id);

    @PUT("/order/{id}/finish")
    Call<ApiResponse<Object>> confirmOrder(@Path("id") String id);

    @GET("/paySuccess")
    Call<ApiResponse<Object>> payOrder(@QueryMap Map<String, Object> params);
}
