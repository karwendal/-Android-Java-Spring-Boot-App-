package com.newbee.mall.util;

import android.content.Context;
import android.text.TextUtils;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.newbee.mall.model.bean.UserAccount;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * 本地用户存储 - Demo 模式（后端不可用时）
 * 用于注册时保存用户，登录时验证凭据
 *
 * 存储结构：用户数组（List<UserAccount>）序列化为 JSON 保存到 SharedPreferences
 * JSON 格式：[{"username":"xxx","passwordMd5":"xxx"}, ...]
 */
public class LocalUser {

    private static final String KEY_USERS = "local_users";
    private static Gson gson = new Gson();

    /** 获取所有本地用户（用户数组） */
    private static List<UserAccount> getUsers(Context context) {
        String json = SPUtils.getString(context, KEY_USERS);
        if (TextUtils.isEmpty(json)) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<List<UserAccount>>() {}.getType();
        return gson.fromJson(json, type);
    }

    /** 保存用户数组到本地 */
    private static void saveUsers(Context context, List<UserAccount> users) {
        SPUtils.putString(context, KEY_USERS, gson.toJson(users));
    }

    /**
     * 获取所有注册用户（管理员功能）
     */
    public static List<UserAccount> getAllUsers(Context context) {
        return getUsers(context);
    }

    /**
     * 注册用户到本地存储
     * @return true 注册成功；false 用户名已存在
     */
    public static boolean register(Context context, String username, String passwordMd5) {
        List<UserAccount> users = getUsers(context);
        // 检查用户名是否已存在
        for (UserAccount u : users) {
            if (u.getUsername().equals(username)) {
                return false; // 用户名已存在
            }
        }
        users.add(new UserAccount(username, passwordMd5));
        saveUsers(context, users);
        return true;
    }

    /**
     * 本地登录验证
     * @return true 用户名和密码匹配；false 验证失败
     */
    public static boolean login(Context context, String username, String passwordMd5) {
        List<UserAccount> users = getUsers(context);
        for (UserAccount u : users) {
            if (u.getUsername().equals(username) && u.getPasswordMd5().equals(passwordMd5)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 删除指定用户（管理员功能）
     * @return true 删除成功；false 用户不存在
     */
    public static boolean deleteUser(Context context, String username) {
        List<UserAccount> users = getUsers(context);
        boolean removed = users.removeIf(u -> u.getUsername().equals(username));
        if (removed) {
            saveUsers(context, users);
        }
        return removed;
    }
}
