package com.newbee.mall.controller;

import com.newbee.mall.model.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/v1/address")
public class AddressController {

    private static final Map<String, List<Map<String, Object>>> ADDR_DATA = new ConcurrentHashMap<>();
    private static final AtomicLong ID_GEN = new AtomicLong(100);

    static {
        List<Map<String, Object>> addrs = new ArrayList<>();
        Map<String, Object> addr = new HashMap<>();
        addr.put("addressId", ID_GEN.incrementAndGet());
        addr.put("userId", 1);
        addr.put("userName", "张三");
        addr.put("userPhone", "13800138000");
        addr.put("provinceName", "广东省");
        addr.put("regionName", "深圳市");
        addr.put("cityName", "南山区");
        addr.put("detailAddress", "科技园南区A栋1001室");
        addr.put("defaultFlag", "1");
        addrs.add(addr);
        ADDR_DATA.put("admin", addrs);
    }

    private String resolveUser(String token) {
        if ("8ddcff3a80f4189ca1c9d4d902c3c909".equals(token)) return "admin";
        return null;
    }

    @GetMapping
    public ApiResponse list(@RequestHeader("token") String token) {
        String user = resolveUser(token);
        if (user == null) return ApiResponse.unauthorized();
        return ApiResponse.success(ADDR_DATA.getOrDefault(user, new ArrayList<>()));
    }

    @GetMapping("/default")
    public ApiResponse getDefault(@RequestHeader("token") String token) {
        String user = resolveUser(token);
        if (user == null) return ApiResponse.unauthorized();
        List<Map<String, Object>> addrs = ADDR_DATA.getOrDefault(user, new ArrayList<>());
        for (Map<String, Object> addr : addrs) {
            if ("1".equals(addr.get("defaultFlag"))) {
                return ApiResponse.success(addr);
            }
        }
        return ApiResponse.success(addrs.isEmpty() ? new HashMap<>() : addrs.get(0));
    }

    @GetMapping("/{addressId}")
    public ApiResponse detail(@RequestHeader("token") String token, @PathVariable long addressId) {
        String user = resolveUser(token);
        if (user == null) return ApiResponse.unauthorized();
        List<Map<String, Object>> addrs = ADDR_DATA.getOrDefault(user, new ArrayList<>());
        for (Map<String, Object> addr : addrs) {
            if (((Number) addr.get("addressId")).longValue() == addressId) {
                return ApiResponse.success(addr);
            }
        }
        return ApiResponse.fail(500, "地址不存在");
    }

    @PostMapping
    public ApiResponse add(@RequestHeader("token") String token, @RequestBody Map<String, Object> body) {
        String user = resolveUser(token);
        if (user == null) return ApiResponse.unauthorized();

        List<Map<String, Object>> addrs = ADDR_DATA.computeIfAbsent(user, k -> new ArrayList<>());
        // 如果是默认地址，先清除所有其他地址的默认标记
        if ("1".equals(String.valueOf(body.get("defaultFlag")))) {
            for (Map<String, Object> a : addrs) a.put("defaultFlag", "0");
        }
        Map<String, Object> addr = new HashMap<>(body);
        addr.put("addressId", ID_GEN.incrementAndGet());
        addr.put("userId", 1);
        // 确保 defaultFlag 为字符串
        addr.put("defaultFlag", "1".equals(String.valueOf(body.get("defaultFlag"))) ? "1" : "0");
        addrs.add(addr);
        return ApiResponse.success(true);
    }

    @PutMapping
    public ApiResponse update(@RequestHeader("token") String token, @RequestBody Map<String, Object> body) {
        String user = resolveUser(token);
        if (user == null) return ApiResponse.unauthorized();

        long addressId = ((Number) body.get("addressId")).longValue();
        List<Map<String, Object>> addrs = ADDR_DATA.get(user);
        if (addrs != null) {
            // 如果是默认地址，先清除所有其他地址的默认标记
            if ("1".equals(String.valueOf(body.get("defaultFlag")))) {
                for (Map<String, Object> a : addrs) a.put("defaultFlag", "0");
            }
            for (int i = 0; i < addrs.size(); i++) {
                if (((Number) addrs.get(i).get("addressId")).longValue() == addressId) {
                    body.put("userId", 1);
                    body.put("defaultFlag", "1".equals(String.valueOf(body.get("defaultFlag"))) ? "1" : "0");
                    addrs.set(i, body);
                    break;
                }
            }
        }
        return ApiResponse.success(true);
    }

    @DeleteMapping("/{addressId}")
    public ApiResponse delete(@RequestHeader("token") String token, @PathVariable long addressId) {
        String user = resolveUser(token);
        if (user == null) return ApiResponse.unauthorized();
        List<Map<String, Object>> addrs = ADDR_DATA.get(user);
        if (addrs != null) {
            addrs.removeIf(a -> ((Number) a.get("addressId")).longValue() == addressId);
        }
        return ApiResponse.success(new HashMap<>());
    }
}
