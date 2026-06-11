package com.newbee.mall.controller;

import com.newbee.mall.model.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1")
public class CategoryController {

    @GetMapping("/categories")
    public ApiResponse categories(@RequestHeader(value = "token", required = false) String token) {
        List<Map<String, Object>> list = new ArrayList<>();

        // 1. 家电 数码 手机
        list.add(createCategory(15, 1, "家电 数码 手机", Arrays.asList(
            createSecondLevel(17, 15, 2, "家电", Arrays.asList(
                createThirdLevel(20, 3, "生活电器"),
                createThirdLevel(21, 3, "厨房电器"),
                createThirdLevel(22, 3, "扫地机器人")
            )),
            createSecondLevel(18, 15, 2, "数码", Arrays.asList(
                createThirdLevel(35, 3, "苹果 Apple"),
                createThirdLevel(42, 3, "耳机/耳麦")
            )),
            createSecondLevel(19, 15, 2, "手机", Arrays.asList(
                createThirdLevel(45, 3, "荣耀手机"),
                createThirdLevel(46, 3, "华为手机"),
                createThirdLevel(47, 3, "苹果 iPhone"),
                createThirdLevel(48, 3, "华为 Mate 20"),
                createThirdLevel(49, 3, "华为 P30")
            ))
        )));

        // 2. 女装 男装 穿搭
        list.add(createCategory(16, 1, "女装 男装 穿搭", Arrays.asList(
            createSecondLevel(67, 16, 2, "女装", Arrays.asList(
                createThirdLevel(120, 3, "连衣裙"),
                createThirdLevel(122, 3, "裤子"),
                createThirdLevel(123, 3, "T恤"),
                createThirdLevel(124, 3, "半身裙")
            )),
            createSecondLevel(68, 16, 2, "男装", Arrays.asList(
                createThirdLevel(131, 3, "衬衫"),
                createThirdLevel(132, 3, "外套"),
                createThirdLevel(134, 3, "牛仔裤")
            )),
            createSecondLevel(69, 16, 2, "穿搭", Arrays.asList(
                createThirdLevel(140, 3, "包包"),
                createThirdLevel(142, 3, "帽子")
            ))
        )));

        // 3. 家具 家饰 家纺
        list.add(createCategory(61, 1, "家具 家饰 家纺", Arrays.asList(
            createSecondLevel(70, 61, 2, "家具", Arrays.asList(
                createThirdLevel(77, 3, "沙发"),
                createThirdLevel(150, 3, "床"),
                createThirdLevel(153, 3, "椅子")
            )),
            createSecondLevel(71, 61, 2, "家饰", Arrays.asList(
                createThirdLevel(160, 3, "灯具"),
                createThirdLevel(164, 3, "靠垫抱枕")
            )),
            createSecondLevel(72, 61, 2, "家纺", Arrays.asList(
                createThirdLevel(170, 3, "被子"),
                createThirdLevel(171, 3, "枕头")
            ))
        )));

        // 4. 运动 户外 乐器
        list.add(createCategory(59, 1, "运动 户外 乐器", Arrays.asList(
            createSecondLevel(73, 59, 2, "运动", Arrays.asList(
                createThirdLevel(78, 3, "跑鞋"),
                createThirdLevel(180, 3, "运动服"),
                createThirdLevel(183, 3, "瑜伽用品")
            )),
            createSecondLevel(74, 59, 2, "户外", Arrays.asList(
                createThirdLevel(190, 3, "帐篷"),
                createThirdLevel(191, 3, "登山包")
            )),
            createSecondLevel(75, 59, 2, "乐器", Arrays.asList(
                createThirdLevel(200, 3, "吉他")
            ))
        )));

        // 5. 美妆 清洁 宠物
        list.add(createCategory(62, 1, "美妆 清洁 宠物", Arrays.asList(
            createSecondLevel(83, 62, 2, "美妆", Arrays.asList(
                createThirdLevel(86, 3, "口红"),
                createThirdLevel(99, 3, "气垫"),
                createThirdLevel(100, 3, "美白")
            )),
            createSecondLevel(84, 62, 2, "清洁", Arrays.asList(
                createThirdLevel(210, 3, "洗面奶"),
                createThirdLevel(211, 3, "洗发水")
            )),
            createSecondLevel(85, 62, 2, "宠物", Arrays.asList(
                createThirdLevel(220, 3, "猫粮"),
                createThirdLevel(222, 3, "宠物玩具")
            ))
        )));

        // 6. 新蜂超市
        list.add(createCategory(63, 1, "新蜂超市", Arrays.asList(
            createSecondLevel(230, 63, 2, "休闲食品", Arrays.asList(
                createThirdLevel(241, 3, "坚果")
            )),
            createSecondLevel(231, 63, 2, "饮料冲调", Arrays.asList(
                createThirdLevel(250, 3, "咖啡")
            ))
        )));

        return ApiResponse.success(list);
    }

    private Map<String, Object> createCategory(long id, int level, String name, List<Map<String, Object>> secondLevels) {
        Map<String, Object> c = new HashMap<>();
        c.put("categoryId", id);
        c.put("categoryLevel", level);
        c.put("categoryName", name);
        c.put("secondLevelCategoryVOS", secondLevels);
        return c;
    }

    private Map<String, Object> createSecondLevel(long id, long parentId, int level, String name, List<Map<String, Object>> thirdLevels) {
        Map<String, Object> s = new HashMap<>();
        s.put("categoryId", id);
        s.put("parentId", parentId);
        s.put("categoryLevel", level);
        s.put("categoryName", name);
        s.put("thirdLevelCategoryVOS", thirdLevels);
        return s;
    }

    private Map<String, Object> createThirdLevel(long id, int level, String name) {
        Map<String, Object> t = new HashMap<>();
        t.put("categoryId", id);
        t.put("categoryLevel", level);
        t.put("categoryName", name);
        return t;
    }
}
