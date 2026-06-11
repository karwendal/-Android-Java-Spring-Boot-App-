package com.newbee.mall.controller;

import com.newbee.mall.model.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/v1/shop-cart")
public class CartController {

    // 模拟购物车数据存储: token -> List<CartItem>
    private static final Map<String, List<Map<String, Object>>> CART_DATA = new ConcurrentHashMap<>();
    private static final AtomicLong ID_GEN = new AtomicLong(1000);

    // 预设管理员购物车数据
    static {
        List<Map<String, Object>> items = new ArrayList<>();
        items.add(createCartItem(10700, "荣耀8X", "/goods-img/6a160b96-9b4a-4844-b335-feb31b1f5d8c.jpg", 999, 1));
        items.add(createCartItem(10742, "华为 P30 Pro", "/goods-img/dda1d575-cdac-4eb4-a118-3834490166f7.jpg", 5488, 1));
        CART_DATA.put("admin", items);
    }

    @GetMapping
    public ApiResponse list(@RequestHeader("token") String token) {
        String user = resolveUser(token);
        if (user == null) return ApiResponse.unauthorized();
        return ApiResponse.success(CART_DATA.getOrDefault(user, new ArrayList<>()));
    }

    @PostMapping
    public ApiResponse add(@RequestHeader("token") String token, @RequestBody Map<String, Object> body) {
        String user = resolveUser(token);
        if (user == null) return ApiResponse.unauthorized();

        int goodsId = ((Number) body.get("goodsId")).intValue();
        int count = ((Number) body.get("goodsCount")).intValue();

        List<Map<String, Object>> items = CART_DATA.computeIfAbsent(user, k -> new ArrayList<>());
        // 检查是否已存在
        for (Map<String, Object> item : items) {
            if (((Number) item.get("goodsId")).intValue() == goodsId) {
                item.put("goodsCount", ((Number) item.get("goodsCount")).intValue() + count);
                return ApiResponse.success(new HashMap<>());
            }
        }
        // 从商品数据库获取真实商品信息
        Map<String, Object> goodsInfo = GoodsController.getGoodsData((long) goodsId);
        String goodsName = goodsInfo != null ? (String) goodsInfo.get("goodsName") : ("商品-" + goodsId);
        String goodsImg = goodsInfo != null ? (String) goodsInfo.get("goodsCoverImg") : "/goods-img/6a160b96-9b4a-4844-b335-feb31b1f5d8c.jpg";
        double price = goodsInfo != null ? ((Number) goodsInfo.get("sellingPrice")).doubleValue() : 999;
        
        Map<String, Object> newItem = new HashMap<>();
        newItem.put("cartItemId", ID_GEN.incrementAndGet());
        newItem.put("goodsId", goodsId);
        newItem.put("goodsName", goodsName);
        newItem.put("goodsCoverImg", goodsImg);
        newItem.put("sellingPrice", price);
        newItem.put("goodsCount", count);
        items.add(newItem);
        return ApiResponse.success(new HashMap<>());
    }

    @PutMapping
    public ApiResponse update(@RequestHeader("token") String token, @RequestBody Map<String, Object> body) {
        String user = resolveUser(token);
        if (user == null) return ApiResponse.unauthorized();

        long cartItemId = ((Number) body.get("cartItemId")).longValue();
        int count = ((Number) body.get("goodsCount")).intValue();

        List<Map<String, Object>> items = CART_DATA.get(user);
        if (items != null) {
            for (Map<String, Object> item : items) {
                if (((Number) item.get("cartItemId")).longValue() == cartItemId) {
                    item.put("goodsCount", count);
                    break;
                }
            }
        }
        return ApiResponse.success(new HashMap<>());
    }

    @DeleteMapping("/{cartItemId}")
    public ApiResponse delete(@RequestHeader("token") String token, @PathVariable long cartItemId) {
        String user = resolveUser(token);
        if (user == null) return ApiResponse.unauthorized();

        List<Map<String, Object>> items = CART_DATA.get(user);
        if (items != null) {
            items.removeIf(item -> ((Number) item.get("cartItemId")).longValue() == cartItemId);
        }
        return ApiResponse.success(new HashMap<>());
    }

    @GetMapping("/settle")
    public ApiResponse settle(@RequestHeader("token") String token,
                              @RequestParam(required = false) String cartItemIds) {
        String user = resolveUser(token);
        if (user == null) return ApiResponse.unauthorized();

        List<Map<String, Object>> items = CART_DATA.getOrDefault(user, new ArrayList<>());
        if (cartItemIds != null && !cartItemIds.isEmpty()) {
            Set<Long> ids = new HashSet<>();
            for (String s : cartItemIds.split(",")) {
                ids.add(Long.parseLong(s.trim()));
            }
            List<Map<String, Object>> filtered = new ArrayList<>();
            for (Map<String, Object> item : items) {
                if (ids.contains(((Number) item.get("cartItemId")).longValue())) {
                    filtered.add(item);
                }
            }
            return ApiResponse.success(filtered);
        }
        return ApiResponse.success(items);
    }

    private String resolveUser(String token) {
        if ("8ddcff3a80f4189ca1c9d4d902c3c909".equals(token)) return "admin";
        return null; // 简单实现，实际应查 token 映射
    }

    private static Map<String, Object> createCartItem(long goodsId, String name, String img, double price, int count) {
        Map<String, Object> item = new HashMap<>();
        item.put("cartItemId", ID_GEN.incrementAndGet());
        item.put("goodsId", goodsId);
        item.put("goodsName", name);
        item.put("goodsCoverImg", img);
        item.put("sellingPrice", price);
        item.put("goodsCount", count);
        return item;
    }
}
