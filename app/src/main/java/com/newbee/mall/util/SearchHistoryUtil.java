package com.newbee.mall.util;

import android.content.Context;
import android.text.TextUtils;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * 搜索历史记录管理
 */
public class SearchHistoryUtil {

    private static final String KEY_SEARCH_HISTORY = "search_history";
    private static final int MAX_HISTORY = 10;
    private static Gson gson = new Gson();

    /** 获取搜索历史列表 */
    public static List<String> getHistory(Context context) {
        String json = SPUtils.getString(context, KEY_SEARCH_HISTORY);
        if (TextUtils.isEmpty(json)) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<List<String>>() {}.getType();
        return gson.fromJson(json, type);
    }

    /** 添加搜索关键词到历史记录 */
    public static void addHistory(Context context, String keyword) {
        if (TextUtils.isEmpty(keyword)) return;

        List<String> history = getHistory(context);
        // 如果已存在，先移除旧记录
        history.remove(keyword);
        // 插入到最前面
        history.add(0, keyword);
        // 限制数量
        if (history.size() > MAX_HISTORY) {
            history = history.subList(0, MAX_HISTORY);
        }
        SPUtils.putString(context, KEY_SEARCH_HISTORY, gson.toJson(history));
    }

    /** 清空搜索历史 */
    public static void clearHistory(Context context) {
        SPUtils.putString(context, KEY_SEARCH_HISTORY, "[]");
    }
}
