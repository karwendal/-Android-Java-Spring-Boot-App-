package com.newbee.mall.util;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.newbee.mall.model.bean.Order;
import com.newbee.mall.model.bean.OrderItem;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LocalOrder {
    private static final String KEY_ORDERS = "local_orders";
    private static Gson gson = new Gson();
    private static int orderCounter = 0;

    // 状态推进时间常量（单位：毫秒）
    /** 待发货(2) → 已发货(3)：支付后5分钟 */
    private static final long TO_SHIPPED_DELAY = 5 * 60 * 1000;
    /** 已发货(3) → 交易完成(4)：发货后再5分钟（即支付后10分钟） */
    private static final long TO_COMPLETED_DELAY = 10 * 60 * 1000;

    public static List<Order> getOrders(Context context) {
        String json = SPUtils.getString(context, KEY_ORDERS);
        if (json.isEmpty())
            return new ArrayList<>();
        Type type = new TypeToken<List<Order>>() {
        }.getType();
        return gson.fromJson(json, type);
    }

    public static void addOrder(Context context, Order order) {
        List<Order> list = getOrders(context);
        list.add(0, order); // 新订单放最前面
        SPUtils.putString(context, KEY_ORDERS, gson.toJson(list));
    }

    // 订单超时时间（5分钟）
    public static final long ORDER_TIMEOUT_MS = 5 * 60 * 1000;

    /** 检查并删除过期订单 */
    public static void checkAndRemoveExpired(Context context) {
        List<Order> list = getOrders(context);
        boolean changed = false;
        long now = System.currentTimeMillis();
        java.util.Iterator<Order> it = list.iterator();
        while (it.hasNext()) {
            Order order = it.next();
            if (order.getOrderStatus() == 0) { // 待付款
                long createTimeMs = parseTimeToMillis(order.getCreateTime());
                if (createTimeMs > 0 && (now - createTimeMs) > ORDER_TIMEOUT_MS) {
                    it.remove(); // 直接删除过期订单
                    changed = true;
                }
            }
        }
        if (changed) {
            SPUtils.putString(context, KEY_ORDERS, gson.toJson(list));
        }
    }

    /** 更新订单 */
    public static void updateOrder(Context context, Order updatedOrder) {
        List<Order> list = getOrders(context);
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getOrderNo() != null && list.get(i).getOrderNo().equals(updatedOrder.getOrderNo())) {
                list.set(i, updatedOrder);
                break;
            }
        }
        SPUtils.putString(context, KEY_ORDERS, gson.toJson(list));
    }

    /**
     * 检查并推进所有订单状态（基于支付时间戳，持久化机制）
     * 每次加载订单时调用，即使应用重启也能正确推进
     *
     * 状态流转：
     * 待发货(2) → 已发货(3)：支付后5分钟
     * 已发货(3) → 交易完成(4)：支付后10分钟（即发货后再5分钟）
     */
    public static void checkAndProgressOrders(Context context) {
        List<Order> list = getOrders(context);
        boolean changed = false;
        long now = System.currentTimeMillis();

        for (Order order : list) {
            // 优先使用 payTime，若没有则回退到 createTime
            String timeRef = order.getPayTime();
            if (timeRef == null || timeRef.isEmpty()) {
                timeRef = order.getCreateTime();
            }
            long refTimeMs = parseTimeToMillis(timeRef);
            if (refTimeMs <= 0)
                continue;

            long elapsed = now - refTimeMs;

            if (order.getOrderStatus() == 2 && elapsed >= TO_SHIPPED_DELAY) {
                // 待发货(2) → 已发货(3)
                order.setOrderStatus(3);
                order.setOrderStatusString("已发货");
                changed = true;
            }

            if (order.getOrderStatus() == 3 && elapsed >= TO_COMPLETED_DELAY) {
                // 已发货(3) → 交易完成(4)
                order.setOrderStatus(4);
                order.setOrderStatusString("交易完成");
                changed = true;
            }
        }

        if (changed) {
            SPUtils.putString(context, KEY_ORDERS, gson.toJson(list));
        }
    }

    /**
     * 启动自动状态推进（双重保障）：
     * 1. 持久化记录支付时间，供 checkAndProgressOrders() 使用
     * 2. Handler 实时回调（应用存活时即时更新）
     */
    public static void startAutoProgress(Context context, String orderNo) {
        // 先记录支付时间到订单
        List<Order> orders = getOrders(context);
        String payTimeStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(new Date());
        for (Order o : orders) {
            if (o.getOrderNo() != null && o.getOrderNo().equals(orderNo)) {
                o.setPayTime(payTimeStr);
                updateOrder(context, o);
                break;
            }
        }

        // Handler 实时回调：待发货(2) → 已发货(3) → 交易完成(4)
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            List<Order> ordersAfter = getOrders(context);
            for (Order o : ordersAfter) {
                if (o.getOrderNo() != null && o.getOrderNo().equals(orderNo) && o.getOrderStatus() == 2) {
                    o.setOrderStatus(3);
                    o.setOrderStatusString("已发货");
                    updateOrder(context, o);
                    break;
                }
            }
            // 再等5分钟 → 交易完成
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                List<Order> ordersFinal = getOrders(context);
                for (Order o2 : ordersFinal) {
                    if (o2.getOrderNo() != null && o2.getOrderNo().equals(orderNo) && o2.getOrderStatus() == 3) {
                        o2.setOrderStatus(4);
                        o2.setOrderStatusString("交易完成");
                        updateOrder(context, o2);
                        break;
                    }
                }
            }, TO_SHIPPED_DELAY); // 发货后再5分钟
        }, TO_SHIPPED_DELAY);
    }

    /** 删除指定订单 */
    public static void removeOrder(Context context, String orderNo) {
        List<Order> list = getOrders(context);
        list.removeIf(o -> o.getOrderNo() != null && o.getOrderNo().equals(orderNo));
        SPUtils.putString(context, KEY_ORDERS, gson.toJson(list));
    }

    public static long parseTimeToMillis(String timeStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            Date date = sdf.parse(timeStr);
            return date != null ? date.getTime() : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    /** 创建订单并保存 */
    public static Order createOrder(Context context, String orderNo, double totalPrice,
            List<com.newbee.mall.model.bean.CartItem> cartItems,
            String payType, String address) {
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setTotalPrice(totalPrice);
        order.setOrderStatus(0); // 待付款
        order.setOrderStatusString("待付款");
        order.setCreateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(new Date()));

        List<OrderItem> items = new ArrayList<>();
        for (com.newbee.mall.model.bean.CartItem ci : cartItems) {
            OrderItem oi = new OrderItem();
            oi.setGoodsId(ci.getGoodsId());
            oi.setGoodsName(ci.getGoodsName());
            oi.setGoodsCount(ci.getGoodsCount());
            oi.setSellingPrice(ci.getSellingPrice());
            oi.setGoodsCoverImg(ci.getGoodsCoverImg());
            items.add(oi);
        }
        order.setNewBeeMallOrderItemVOS(items);
        addOrder(context, order);
        return order;
    }
}
