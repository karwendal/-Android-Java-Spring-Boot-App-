package com.newbee.mall.network;

import android.content.Context;
import android.content.SharedPreferences;

import com.newbee.mall.App;
import com.newbee.mall.util.Constants;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * 基于 HttpURLConnection 的网络请求工具类
 * 实训要求：网络访问请使用 HttpUrlConnection，不要使用第三方库
 */
public class HttpClient {

    /** 发送 GET 请求，返回 JSON 字符串 */
    public static String get(String path) {
        return request("GET", path, null);
    }

    /** 发送 POST 请求，返回 JSON 字符串 */
    public static String post(String path, String jsonBody) {
        return request("POST", path, jsonBody);
    }

    /** 发送 PUT 请求，返回 JSON 字符串 */
    public static String put(String path, String jsonBody) {
        return request("PUT", path, jsonBody);
    }

    /** 发送 DELETE 请求，返回 JSON 字符串 */
    public static String delete(String path) {
        return request("DELETE", path, null);
    }

    /** 通用请求方法 */
    /** 全局线程池，避免频繁创建销毁线程 */
    private static final java.util.concurrent.ExecutorService EXECUTOR = java.util.concurrent.Executors
            .newFixedThreadPool(4);

    /** 提交异步任务到线程池 */
    public static void execute(Runnable task) {
        EXECUTOR.execute(task);
    }

    /** 通用请求方法 */
    private static String request(String method, String path, String jsonBody) {
        HttpURLConnection cn = null;
        try {
            // 拼接完整URL
            String fullUrl = Constants.BASE_URL + (path.startsWith("/") ? path.substring(1) : path);
            URL url = new URL(fullUrl);
            cn = (HttpURLConnection) url.openConnection();

            // 设置请求方法
            cn.setRequestMethod(method);
            cn.setConnectTimeout(5000);
            cn.setReadTimeout(5000);
            cn.setDoInput(true);
            // 启用连接复用
            System.setProperty("http.keepAlive", "true");

            // 设置请求头
            cn.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
            cn.setRequestProperty("X-Requested-With", "XMLHttpRequest");

            // 添加 Token（使用固定 token 或从 SharedPreferences 读取）
            String token = "8ddcff3a80f4189ca1c9d4d902c3c909";
            cn.setRequestProperty("token", token);

            // 写入请求体（POST/PUT）
            if (jsonBody != null && !jsonBody.isEmpty()) {
                cn.setDoOutput(true);
                try (OutputStream os = cn.getOutputStream()) {
                    byte[] input = jsonBody.getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }
            }

            // 读取响应
            int responseCode = cn.getResponseCode();
            BufferedReader br = new BufferedReader(new InputStreamReader(
                    (responseCode >= 200 && responseCode < 300) ? cn.getInputStream() : cn.getErrorStream(),
                    StandardCharsets.UTF_8));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
            return response.toString();

        } catch (Exception e) {
            e.printStackTrace();
            return "{\"resultCode\":-1,\"message\":\"" + e.getMessage() + "\"}";
        } finally {
            if (cn != null)
                cn.disconnect();
        }
    }
}
