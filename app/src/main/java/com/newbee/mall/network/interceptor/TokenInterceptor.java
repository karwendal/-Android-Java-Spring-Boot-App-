package com.newbee.mall.network.interceptor;

import android.content.Context;
import android.content.SharedPreferences;

import com.newbee.mall.App;
import com.newbee.mall.util.Constants;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * OkHttp 拦截器，自动为所有请求添加 token header
 * 实训要求：从 SharedPreferences("info", MODE_PRIVATE) 读取 token
 */
public class TokenInterceptor implements Interceptor {
    @Override
    public Response intercept(Chain chain) throws IOException {
        // 从 SharedPreferences("info") 读取 token（实训要求）
        SharedPreferences sp = App.getInstance().getSharedPreferences(Constants.SP_INFO, Context.MODE_PRIVATE);
        String token = sp.getString(Constants.KEY_TOKEN, "");

        Request.Builder builder = chain.request().newBuilder();
        if (!token.isEmpty()) {
            builder.addHeader("token", token);
        }
        builder.addHeader("X-Requested-With", "XMLHttpRequest");
        return chain.proceed(builder.build());
    }
}
