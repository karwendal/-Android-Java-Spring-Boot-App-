package com.newbee.mall.controller;

import com.newbee.mall.model.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
public class OrderController {

    private static final Map<String, List<Map<String, Object>>> ORDER_DATA = new ConcurrentHashMap<>();
    private static final AtomicLong ORDER_ID_GEN = new AtomicLong(20260001);
    private static final Map<String, String> TOKEN_USER = new ConcurrentHashMap<>();

    static {
        TOKEN_USER.put("8ddcff3a80f4189ca1c9d4d902c3c909", "admin");
        // 预置订单
        List<Map<String, Object>> orders = new ArrayList<>();
        Map<String, Object> order = createOrder("admin");
        orders.add(order);
        ORDER_DATA.put("admin", orders);
    }

    @PostMapping("/api/v1/saveOrder")
    public ApiResponse saveOrder(@RequestHeader("token") String token, @RequestBody Map<String, Object> body) {
        String user = TOKEN_USER.get(token);
        if (user == null) return ApiResponse.unauthorized();
        Map<String, Object> order = createOrder(user);
        List<Map<String, Object>> orders = ORDER_DATA.computeIfAbsent(user, k -> new ArrayList<>());
        orders.add(0, order);
        return ApiResponse.success(order.get("orderNo"));
    }

    @GetMapping("/api/v1/order")
    public ApiResponse orderList(@RequestHeader("token") String token,
                                 @RequestParam(defaultValue = "1") int pageNumber,
                                 @RequestParam(required = false) Integer status) {
        String user = TOKEN_USER.get(token);
        if (user == null) return ApiResponse.unauthorized();

        List<Map<String, Object>> allOrders = ORDER_DATA.getOrDefault(user, new ArrayList<>());
        List<Map<String, Object>> filtered = new ArrayList<>();
        for (Map<String, Object> order : allOrders) {
            if (status != null && !order.get("orderStatus").equals(String.valueOf(status))) continue;
            filtered.add(order);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("currPage", pageNumber);
        data.put("pageSize", 10);
        data.put("totalCount", filtered.size());
        data.put("totalPage", 1);
        data.put("list", filtered);
        return ApiResponse.success(data);
    }

    @GetMapping("/api/v1/order/{orderNo}")
    public ApiResponse orderDetail(@RequestHeader("token") String token, @PathVariable String orderNo) {
        String user = TOKEN_USER.get(token);
        if (user == null) return ApiResponse.unauthorized();

        List<Map<String, Object>> orders = ORDER_DATA.getOrDefault(user, new ArrayList<>());
        for (Map<String, Object> order : orders) {
            if (orderNo.equals(order.get("orderNo"))) {
                Map<String, Object> detail = new HashMap<>(order);
                detail.put("payStatus", "1");
                detail.put("payTime", new Date().toString());
                detail.put("payType", "1");
                detail.put("payTypeString", "支付宝");
                return ApiResponse.success(detail);
            }
        }
        return ApiResponse.fail(500, "订单不存在");
    }

    @PutMapping("/api/v1/order/{orderNo}/cancel")
    public ApiResponse cancelOrder(@RequestHeader("token") String token, @PathVariable String orderNo) {
        String user = TOKEN_USER.get(token);
        if (user == null) return ApiResponse.unauthorized();
        updateOrderStatus(user, orderNo, "-1");
        return ApiResponse.success(new HashMap<>());
    }

    @PutMapping("/api/v1/order/{orderNo}/finish")
    public ApiResponse finishOrder(@RequestHeader("token") String token, @PathVariable String orderNo) {
        String user = TOKEN_USER.get(token);
        if (user == null) return ApiResponse.unauthorized();
        updateOrderStatus(user, orderNo, "4");
        return ApiResponse.success(new HashMap<>());
    }

    @GetMapping("/api/v1/paySuccess")
    public ApiResponse paySuccess(@RequestHeader("token") String token,
                                  @RequestParam String orderNo,
                                  @RequestParam int payType) {
        String user = TOKEN_USER.get(token);
        if (user == null) return ApiResponse.unauthorized();
        updateOrderStatus(user, orderNo, "1");
        return ApiResponse.success(new HashMap<>());
    }

    private void updateOrderStatus(String user, String orderNo, String status) {
        List<Map<String, Object>> orders = ORDER_DATA.get(user);
        if (orders != null) {
            for (Map<String, Object> order : orders) {
                if (orderNo.equals(order.get("orderNo"))) {
                    order.put("orderStatus", status);
                    break;
                }
            }
        }
    }

    private static Map<String, Object> createOrder(String user) {
        Map<String, Object> order = new LinkedHashMap<>();
        String orderNo = "NEWBEE" + ORDER_ID_GEN.incrementAndGet();
        order.put("orderId", ORDER_ID_GEN.get());
        order.put("orderNo", orderNo);
        order.put("orderStatus", "0");
        order.put("orderStatusString", "待支付");
        order.put("payType", "1");
        order.put("payTypeString", "支付宝");
        order.put("totalPrice", 999);
        order.put("createTime", new Date().toString());

        List<Map<String, Object>> items = new ArrayList<>();
        Map<String, Object> item = new HashMap<>();
        item.put("goodsId", 10700);
        item.put("goodsName", "荣耀8X");
        item.put("goodsCount", 1);
        item.put("goodsCoverImg", "/goods-img/6a160b96-9b4a-4844-b335-feb31b1f5d8c.jpg");
        item.put("sellingPrice", 999);
        items.add(item);
        order.put("newBeeMallOrderItemVOS", items);
        return order;
    }
}
