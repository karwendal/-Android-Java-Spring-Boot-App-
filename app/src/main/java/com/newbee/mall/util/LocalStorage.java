package com.newbee.mall.util;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.newbee.mall.model.bean.Address;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * 本地存储 - 用于 Demo 模式（后端不可用时）
 */
public class LocalStorage {

    private static final String KEY_LOCAL_ADDRESSES = "local_addresses";
    private static Gson gson = new Gson();

    /**
     * 保存地址列表到本地
     */
    public static void saveAddresses(Context context, List<Address> addresses) {
        String json = gson.toJson(addresses);
        SPUtils.putString(context, KEY_LOCAL_ADDRESSES, json);
    }

    /**
     * 从本地读取地址列表
     */
    public static List<Address> getAddresses(Context context) {
        String json = SPUtils.getString(context, KEY_LOCAL_ADDRESSES);
        if (json.isEmpty()) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<List<Address>>() {
        }.getType();
        return gson.fromJson(json, type);
    }

    /**
     * 添加单个地址到本地
     */
    public static void addAddress(Context context, Address address) {
        List<Address> list = getAddresses(context);
        // 生成一个模拟ID
        long maxId = 0;
        for (Address a : list) {
            if (a.getAddressId() > maxId)
                maxId = a.getAddressId();
        }
        address.setAddressId(maxId + 1);
        list.add(address);
        saveAddresses(context, list);
    }

    /**
     * 更新本地地址
     */
    public static void updateAddress(Context context, Address address) {
        List<Address> list = getAddresses(context);
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getAddressId() == address.getAddressId()) {
                list.set(i, address);
                break;
            }
        }
        saveAddresses(context, list);
    }

    /**
     * 删除本地地址
     */
    public static void deleteAddress(Context context, long id) {
        List<Address> list = getAddresses(context);
        list.removeIf(a -> a.getAddressId() == id);
        saveAddresses(context, list);
    }
}
