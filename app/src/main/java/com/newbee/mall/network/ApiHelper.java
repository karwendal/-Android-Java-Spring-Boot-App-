package com.newbee.mall.network;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.newbee.mall.model.bean.ApiResponse;

import java.util.Map;

/**
 * API 帮助类 - 基于 HttpURLConnection 的统一 API 调用封装
 * 实训要求：网络访问请使用 HttpUrlConnection，不要使用第三方库
 */
public class ApiHelper {

    private static Gson gson = new Gson();

    /** GET 请求，返回 ApiResponse */
    public static <T> ApiResponse<T> get(String path, Class<T> dataType) {
        String json = HttpClient.get(path);
        return parseResponse(json, dataType);
    }

    /** GET 请求带参数，返回 ApiResponse */
    public static <T> ApiResponse<T> get(String path, Map<String, Object> params, Class<T> dataType) {
        StringBuilder sb = new StringBuilder(path);
        if (params != null && !params.isEmpty()) {
            sb.append("?");
            for (Map.Entry<String, Object> e : params.entrySet()) {
                sb.append(e.getKey()).append("=").append(e.getValue()).append("&");
            }
            sb.setLength(sb.length() - 1);
        }
        String json = HttpClient.get(sb.toString());
        return parseResponse(json, dataType);
    }

    /** POST 请求，返回 ApiResponse */
    public static <T> ApiResponse<T> post(String path, Object body, Class<T> dataType) {
        String json = HttpClient.post(path, gson.toJson(body));
        return parseResponse(json, dataType);
    }

    /** PUT 请求，返回 ApiResponse */
    public static <T> ApiResponse<T> put(String path, Object body, Class<T> dataType) {
        String json = HttpClient.put(path, gson.toJson(body));
        return parseResponse(json, dataType);
    }

    /** DELETE 请求，返回 ApiResponse */
    public static <T> ApiResponse<T> delete(String path, Class<T> dataType) {
        String json = HttpClient.delete(path);
        return parseResponse(json, dataType);
    }

    /** 解析 JSON 到 ApiResponse */
    @SuppressWarnings("unchecked")
    private static <T> ApiResponse<T> parseResponse(String json, Class<T> dataType) {
        try {
            // 先解析外层
            ApiResponse<T> resp = gson.fromJson(json, new TypeToken<ApiResponse<T>>() {}.getType());
            if (resp == null) {
                resp = new ApiResponse<>();
                resp.setResultCode(-1);
                resp.setMessage("解析响应失败");
            }
            // 如果有 data 字段且 dataType 不是默认的，尝试解析 data
            if (resp.getData() == null && dataType != null && json.contains("\"data\"")) {
                try {
                    // 尝试将 data 字段转为 Map 再转对象
                    Map<String, Object> fullMap = gson.fromJson(json, new TypeToken<Map<String, Object>>() {}.getType());
                    Object rawData = fullMap.get("data");
                    if (rawData != null) {
                        if (rawData instanceof Map) {
                            resp.setData(gson.fromJson(gson.toJson(rawData), dataType));
                        } else {
                            // 对于 String、Number 等简单类型
                            resp.setData((T) rawData);
                        }
                    }
                } catch (Exception ignored) {}
            }
            return resp;
        } catch (Exception e) {
            ApiResponse<T> resp = new ApiResponse<>();
            resp.setResultCode(-1);
            resp.setMessage("解析错误: " + e.getMessage());
            return resp;
        }
    }
}
