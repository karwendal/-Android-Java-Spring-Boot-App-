package com.newbee.mall.util;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.newbee.mall.model.bean.CartItem;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * 本地购物车 - Demo 模式
 */
public class LocalCart {

    private static final String KEY_CART = "local_cart";
    private static Gson gson = new Gson();

    /** 获取购物车列表 */
    public static List<CartItem> getCart(Context context) {
        String json = SPUtils.getString(context, KEY_CART);
        if (json.isEmpty())
            return new ArrayList<>();
        Type type = new TypeToken<List<CartItem>>() {
        }.getType();
        return gson.fromJson(json, type);
    }

    /** 添加商品到购物车 */
    public static void addToCart(Context context, long goodsId, String name, int imgResId, double price) {
        List<CartItem> list = getCart(context);
        // 检查是否已存在
        for (CartItem item : list) {
            if (item.getGoodsId() == goodsId) {
                item.setGoodsCount(item.getGoodsCount() + 1);
                saveCart(context, list);
                return;
            }
        }
        // 新增
        CartItem item = new CartItem();
        item.setCartItemId(System.currentTimeMillis());
        item.setGoodsId(goodsId);
        item.setGoodsName(name);
        item.setGoodsCoverImg("android.resource://" + context.getPackageName() + "/" + imgResId);
        item.setSellingPrice(price);
        item.setGoodsCount(1);
        list.add(item);
        saveCart(context, list);
    }

    /** 更新数量 */
    public static void updateCount(Context context, long cartItemId, int count) {
        List<CartItem> list = getCart(context);
        for (CartItem item : list) {
            if (item.getCartItemId() == cartItemId) {
                item.setGoodsCount(count);
                break;
            }
        }
        saveCart(context, list);
    }

    /** 删除单个购物车项 */
    public static void remove(Context context, long cartItemId) {
        List<CartItem> list = getCart(context);
        list.removeIf(item -> item.getCartItemId() == cartItemId);
        saveCart(context, list);
    }

    /** 批量删除购物车项（用于结算后删除已购买商品） */
    public static void removeItems(Context context, List<Long> cartItemIds) {
        List<CartItem> list = getCart(context);
        list.removeIf(item -> cartItemIds.contains(item.getCartItemId()));
        saveCart(context, list);
    }

    /** 获取购物车数量 */
    public static int getCount(Context context) {
        return getCart(context).size();
    }

    private static void saveCart(Context context, List<CartItem> list) {
        SPUtils.putString(context, KEY_CART, gson.toJson(list));
    }
}
