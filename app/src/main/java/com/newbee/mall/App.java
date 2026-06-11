package com.newbee.mall;

import android.app.Application;

import com.newbee.mall.util.SPUtils;

public class App extends Application {
    private static App instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        // 初始化SharedPreferences
        SPUtils.init(this, false);
    }

    public static App getInstance() {
        return instance;
    }
}
