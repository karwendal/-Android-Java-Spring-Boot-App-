package com.newbee.mall.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SPUtils {
    private static final String SP_NAME = "newbee_mall_prefs";
    private static SharedPreferences sp;
    private static SharedPreferences.Editor editor;

    private static void init(Context context) {
        if (sp == null) {
            sp = context.getApplicationContext().getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);
            editor = sp.edit();
        }
    }

    public static void init(Context context, boolean force) {
        if (sp == null || force) {
            init(context);
        }
    }

    public static void putString(Context context, String key, String value) {
        init(context);
        editor.putString(key, value);
        editor.apply();
    }

    public static String getString(Context context, String key) {
        init(context);
        return sp.getString(key, "");
    }

    public static String getString(Context context, String key, String defaultValue) {
        init(context);
        return sp.getString(key, defaultValue);
    }

    public static void putInt(Context context, String key, int value) {
        init(context);
        editor.putInt(key, value);
        editor.apply();
    }

    public static int getInt(Context context, String key) {
        init(context);
        return sp.getInt(key, 0);
    }

    public static void putBoolean(Context context, String key, boolean value) {
        init(context);
        editor.putBoolean(key, value);
        editor.apply();
    }

    public static boolean getBoolean(Context context, String key) {
        init(context);
        return sp.getBoolean(key, false);
    }

    public static void remove(Context context, String key) {
        init(context);
        editor.remove(key);
        editor.apply();
    }

    public static void clear(Context context) {
        init(context);
        editor.clear();
        editor.apply();
    }
}
