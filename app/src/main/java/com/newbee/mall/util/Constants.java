package com.newbee.mall.util;

public class Constants {
    // ==================== API 配置 ====================
    // 后端API基础URL (必须以 / 结尾)
    // 本地后端（模拟器通过10.0.2.2访问宿主机）
    public static final String BASE_URL = "http://10.0.2.2:28019/mallapi/api/v1/";
    // public static final String BASE_URL =
    // "http://172.21.3.8:28019/mallapi/api/v1/";

    // 商品图片前缀（图片从实训服务器加载，本地没有图片文件）
    public static final String IMG_BASE_URL = "http://172.21.3.8:28019/mallapi";

    // ==================== SharedPreferences ====================
    /** 实训要求：使用 getSharedPreferences("info", MODE_PRIVATE) */
    public static final String SP_INFO = "info";
    public static final String KEY_TOKEN = "token";

    // 兼容旧的 Key（Demo 模式）
    public static final String KEY_CART_ITEM_IDS = "cartItemIds";

    // Token 前缀（Demo 模式用）
    public static final String ADMIN_TOKEN_PREFIX = "demo_admin_token_";
    public static final String USER_TOKEN_PREFIX = "token_";

    // 用户信息 Key
    public static final String KEY_LOGIN_NAME = "user_login_name";
    public static final String KEY_NICKNAME = "user_nickname";
    public static final String KEY_SIGNATURE = "user_signature";

    // ==================== 订单状态 ====================
    public static final int ORDER_STATUS_PENDING_PAY = 0;
    public static final int ORDER_STATUS_PENDING_CONFIRM = 1;
    public static final int ORDER_STATUS_PENDING_DELIVERY = 2;
    public static final int ORDER_STATUS_SHIPPED = 3;
    public static final int ORDER_STATUS_COMPLETED = 4;
    public static final int ORDER_STATUS_CANCELLED = -1;

    // ==================== 支付类型 ====================
    public static final int PAY_TYPE_ALIPAY = 1;
    public static final int PAY_TYPE_WECHAT = 2;

    // ==================== 其他 ====================
    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int MAX_CART_COUNT = 10000;
    public static final int MIN_CART_COUNT = 1;
}
