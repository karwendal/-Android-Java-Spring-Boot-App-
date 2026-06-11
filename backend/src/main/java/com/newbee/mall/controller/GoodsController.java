package com.newbee.mall.controller;

import com.newbee.mall.model.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1")
public class GoodsController {

    // 商品数据库（与 index-infos 返回的数据一致）
    static final Map<Long, Map<String, Object>> GOODS_DB = new LinkedHashMap<>();

    public static Map<String, Object> getGoodsData(long goodsId) {
        return GOODS_DB.get(goodsId);
    }

    static {
        // 热销商品
        addGoods(10700, 45, "荣耀8X 千元屏霸 91%屏占比 2000万AI双摄",
                "4GB+64GB 魅焰红 移动联通电信4G全...", "/goods-img/6a160b96-9b4a-4844-b335-feb31b1f5d8c.jpg", 999, 1299,
                "千元屏霸 手机", "<h3>荣耀8X 千元屏霸</h3><p>91%屏占比|2000万AI双摄|4GB+64GB</p>");
        addGoods(10742, 49, "华为 HUAWEI P30 Pro",
                "超感光徕卡四摄10倍混合变焦麒麟980芯片屏...", "/goods-img/dda1d575-cdac-4eb4-a118-3834490166f7.jpg", 5488, 6288,
                "徕卡四摄 手机", "<h3>华为 P30 Pro</h3><p>超感光徕卡四摄|10倍混合变焦|麒麟980</p>");
        addGoods(10159, 42, "Apple AirPods 配充电盒",
                "苹果蓝牙耳机", "/goods-img/53c9f268-7cd4-4fac-909c-2dc066625655.jpg", 1246, 1599,
                "妙出新境界", "<h3>Apple AirPods</h3><p>苹果蓝牙耳机|配充电盒|无线聆听</p>");
        addGoods(10779, 48, "华为 HUAWEI Mate 20",
                "麒麟980AI智能芯片全面屏超微距影像超大广...", "/goods-img/08f9a912-f049-4cf8-a839-115fc6582398.jpg", 3199, 3999,
                "全面屏 手机", "<h3>华为 Mate 20</h3><p>麒麟980|AI智能芯片|超微距影像</p>");

        // 新品上线
        addGoods(10893, 46, "HUAWEI Mate 30 Pro 双4000万徕卡电影四...",
                "超曲面OLED环幕屏 8GB+256GB", "/goods-img/mate30p2.png", 5399, 6899,
                "重构想象 手机", "<h3>HUAWEI Mate 30 Pro</h3><p>双4000万徕卡电影四摄|超曲面OLED环幕屏</p>");
        addGoods(10895, 46, "HUAWEI Mate 30 4000万超感光徕卡影像",
                "OLED全面屏 8GB+128GB", "/goods-img/mate30-3.png", 3999, 4999,
                "重构想象 手机", "<h3>HUAWEI Mate 30</h3><p>4000万超感光徕卡影像|OLED全面屏</p>");
        addGoods(10283, 47, "Apple iPhone 11 (A2223)",
                "256GB 绿色 移动联通电信4G手机 双卡双待", "/goods-img/075a188a-9045-45f0-9c67-1e42e0552aa2.jpg", 6799, 7999,
                "双卡双待 手机", "<h3>Apple iPhone 11</h3><p>256GB|双卡双待|A13仿生芯片</p>");
        addGoods(10320, 47, "Apple iPhone 11 Pro",
                "(A2217) 256GB 暗夜绿色 高端手机", "/goods-img/0025ad55-e260-4a00-be79-fa5b8c5ac0de.jpg", 9999, 10999,
                "Pro级 手机", "<h3>Apple iPhone 11 Pro</h3><p>256GB|暗夜绿|三摄系统</p>");

        // 推荐商品
        addGoods(10195, 42, "索尼 WH-1000XM3 头戴式耳机",
                "高解析度无线蓝牙降噪", "/goods-img/0dc503b2-90a2-4971-9723-c085a1844b76.jpg", 2599, 3299,
                "智能降噪 长久续航", "<h3>索尼 WH-1000XM3</h3><p>高解析度|无线蓝牙|智能降噪</p>");
        addGoods(10180, 42, "Apple AirPods 配充电盒",
                "苹果蓝牙耳机", "/goods-img/64768a8d-0664-4b29-88c9-2626578ffbd1.jpg", 1246, 1599,
                "妙出新境界", "<h3>Apple AirPods</h3><p>苹果蓝牙耳机|无线充电盒</p>");
        addGoods(10147, 164, "MUJI 羽毛 靠垫",
                "白色", "/goods-img/0f701215-b782-40c7-8bbd-97b51be56461.jpg", 65, 99,
                "悠享惬意", "<h3>MUJI 羽毛靠垫</h3><p>白色|柔软舒适|日式简约</p>");
        addGoods(10894, 46, "HUAWEI Mate 30 Pro",
                "超曲面OLED环幕屏 8GB+128GB", "/goods-img/mate30p3.png", 5399, 6899,
                "重构想象", "<h3>HUAWEI Mate 30 Pro</h3><p>超曲面OLED|环幕屏</p>");
        addGoods(10237, 86, "MAC 雾面丝绒哑光子弹头口红",
                "磨砂系列 3g 316", "/goods-img/1930d79b-88bd-4c5c-8510-0697c9ad2578.jpg", 165, 199,
                "雾面丝绒哑光", "<h3>MAC 子弹头口红</h3><p>雾面丝绒哑光|316 devoted to chili</p>");
        addGoods(10160, 42, "小米 Redmi AirDots",
                "真无线蓝牙耳机", "/goods-img/c47403f1-b706-453b-88d8-2bfdee0316be.jpg", 129, 199,
                "为自由发声", "<h3>小米 Redmi AirDots</h3><p>真无线|蓝牙5.0|分体式</p>");
        addGoods(10254, 35, "Apple 2019款 MacBook Air 13.3",
                "Retina屏 八代i5 8G 128G", "/goods-img/7810bc9d-236f-4386-a0ef-45a831b49bf2.jpg", 8499, 9499,
                "再次倾心", "<h3>MacBook Air 13.3</h3><p>Retina屏|八代i5|8G内存</p>");
        addGoods(10154, 77, "无印良品 MUJI 塑料浴室座椅",
                "原色", "/goods-img/15395057-94e9-4545-a8ee-8aee025f40c5.jpg", 85, 120,
                "无印良品", "<h3>MUJI 浴室座椅</h3><p>塑料材质|原色|简约设计</p>");
        addGoods(10113, 20, "无印良品 MUJI 小型超声波香薰机",
                "其他", "/goods-img/9608b59d-cbca-4b70-9f05-226fde41c51c.jpg", 250, 350,
                "呼吸品质生活", "<h3>MUJI 香薰机</h3><p>超声波|小型|静音设计</p>");
        addGoods(10158, 123, "无印良品 女式粗棉线条纹长袖T恤",
                "黑*横条 L", "/goods-img/5488564b-8335-4b0c-a5a4-52f3f03ee728.jpg", 70, 99,
                "无印良品", "<h3>MUJI 条纹T恤</h3><p>粗棉线|长袖|黑*横条</p>");

        // ===== 女装 =====
        addGoods(20001, 120, "ZARA 碎花连衣裙 2020新款",
                "V领收腰 优雅气质 S-XL", "/goods-img/5488564b-8335-4b0c-a5a4-52f3f03ee728.jpg", 299, 399,
                "优雅气质 连衣裙", "<h3>ZARA 碎花连衣裙</h3><p>V领收腰|2020新款|S-XL</p>");
        addGoods(20002, 122, "优衣库 女装 高腰阔腿裤",
                "垂感直筒 通勤百搭 藏青色", "/goods-img/15395057-94e9-4545-a8ee-8aee025f40c5.jpg", 199, 299,
                "通勤百搭 裤子", "<h3>优衣库 阔腿裤</h3><p>高腰|垂感直筒|藏青色</p>");
        addGoods(20003, 124, "ONLY 高腰A字半身裙",
                "韩版显瘦 百搭纯色 黑色", "/goods-img/1930d79b-88bd-4c5c-8510-0697c9ad2578.jpg", 239, 359,
                "韩版显瘦 半身裙", "<h3>ONLY 半身裙</h3><p>高腰A字|百搭纯色|黑色</p>");

        // ===== 男装 =====
        addGoods(20004, 131, "优衣库 男装 精纺牛津纺衬衫",
                "长袖 免烫 商务休闲 白色", "/goods-img/08f9a912-f049-4cf8-a839-115fc6582398.jpg", 199, 299,
                "免烫 衬衫", "<h3>优衣库 牛津纺衬衫</h3><p>长袖免烫|商务休闲|白色</p>");
        addGoods(20005, 134, "Levi's 501 经典直筒牛仔裤",
                "美式复古 中腰直筒 蓝色", "/goods-img/0f701215-b782-40c7-8bbd-97b51be56461.jpg", 499, 699,
                "经典直筒 牛仔裤", "<h3>Levi's 501</h3><p>美式复古|中腰直筒|蓝色</p>");
        addGoods(20006, 132, "JackJones 男士休闲夹克外套",
                "春秋薄款 立领 黑色", "/goods-img/53c9f268-7cd4-4fac-909c-2dc066625655.jpg", 459, 599,
                "休闲夹克 外套", "<h3>JackJones 夹克</h3><p>春秋薄款|立领|黑色</p>");

        // ===== 穿搭 =====
        addGoods(20007, 140, "COACH 蔻驰 女士单肩斜挎包",
                "经典C纹 牛皮 棕色", "/goods-img/1930d79b-88bd-4c5c-8510-0697c9ad2578.jpg", 1899, 2599,
                "轻奢 包包", "<h3>COACH 单肩包</h3><p>经典C纹|牛皮|棕色</p>");
        addGoods(20008, 142, "MLB 棒球帽 男女同款",
                "NY字母 遮阳 黑色", "/goods-img/c47403f1-b706-453b-88d8-2bfdee0316be.jpg", 269, 399,
                "潮牌 帽子", "<h3>MLB 棒球帽</h3><p>NY字母|遮阳|黑色</p>");

        // ===== 家电 =====
        addGoods(20009, 21, "美的 MB-FB40E503 智能电饭煲",
                "4L容量 24H预约 不粘内胆", "/goods-img/dda1d575-cdac-4eb4-a118-3834490166f7.jpg", 329, 459,
                "智能预约 厨房电器", "<h3>美的 电饭煲</h3><p>4L容量|24H预约|不粘内胆</p>");
        addGoods(20010, 22, "石头 T7 扫地机器人",
                "激光导航 2500Pa吸力 智能规划", "/goods-img/0dc503b2-90a2-4971-9723-c085a1844b76.jpg", 2299, 2799,
                "智能清扫 扫地机器人", "<h3>石头 T7</h3><p>激光导航|2500Pa吸力|智能规划</p>");

        // ===== 家具 =====
        addGoods(20011, 150, "IKEA 宜家 MALM 双人床架",
                "白色 1.5m×2m 简约现代", "/goods-img/7810bc9d-236f-4386-a0ef-45a831b49bf2.jpg", 1299, 1699,
                "简约现代 床", "<h3>IKEA 双人床架</h3><p>白色|1.5m×2m|简约现代</p>");
        addGoods(20012, 153, "IKEA 宜家 MARKUS 办公椅",
                "人体工学 透气网面 黑色", "/goods-img/15395057-94e9-4545-a8ee-8aee025f40c5.jpg", 999, 1299,
                "人体工学 椅子", "<h3>IKEA 办公椅</h3><p>人体工学|透气网面|黑色</p>");

        // ===== 家饰 =====
        addGoods(20013, 160, "北欧简约LED台灯",
                "护眼阅读 三档调光 白色", "/goods-img/9608b59d-cbca-4b70-9f05-226fde41c51c.jpg", 159, 229,
                "护眼 灯具", "<h3>北欧简约台灯</h3><p>护眼阅读|三档调光|白色</p>");

        // ===== 家纺 =====
        addGoods(20014, 170, "南极人 羽绒被 95%白鸭绒",
                "200×230cm 加厚保暖 冬季", "/goods-img/0f701215-b782-40c7-8bbd-97b51be56461.jpg", 599, 899,
                "加厚保暖 被子", "<h3>南极人 羽绒被</h3><p>95%白鸭绒|200×230cm|冬季</p>");
        addGoods(20015, 171, "睡眠博士 记忆棉枕头",
                "护颈椎 慢回弹 单人枕", "/goods-img/5488564b-8335-4b0c-a5a4-52f3f03ee728.jpg", 129, 199,
                "护颈椎 枕头", "<h3>睡眠博士 枕头</h3><p>记忆棉|慢回弹|护颈椎</p>");

        // ===== 运动 =====
        addGoods(20016, 180, "Nike 耐克 Dri-FIT 运动T恤",
                "速干透气 跑步健身 黑色", "/goods-img/08f9a912-f049-4cf8-a839-115fc6582398.jpg", 199, 299,
                "速干 运动服", "<h3>Nike 运动T恤</h3><p>Dri-FIT|速干透气|黑色</p>");
        addGoods(20017, 78, "Adidas 阿迪达斯 UltraBOOST 跑鞋",
                "全掌Boost 针织鞋面 男款", "/goods-img/6a160b96-9b4a-4844-b335-feb31b1f5d8c.jpg", 899, 1199,
                "全掌Boost 跑鞋", "<h3>Adidas UltraBOOST</h3><p>全掌Boost|针织鞋面|男款</p>");
        addGoods(20018, 183, "Keep 瑜伽垫 加厚防滑",
                "185×68cm 初学者 紫色", "/goods-img/64768a8d-0664-4b29-88c9-2626578ffbd1.jpg", 89, 139,
                "防滑 瑜伽用品", "<h3>Keep 瑜伽垫</h3><p>加厚防滑|185×68cm|紫色</p>");

        // ===== 户外 =====
        addGoods(20019, 190, "迪卡侬 户外露营帐篷 3-4人",
                "双层防雨 自动速开 带防潮垫", "/goods-img/53c9f268-7cd4-4fac-909c-2dc066625655.jpg", 399, 549,
                "双层防雨 帐篷", "<h3>迪卡侬 帐篷</h3><p>3-4人|双层防雨|自动速开</p>");
        addGoods(20020, 191, "探路者 50L登山背包",
                "防水耐磨 户外徒步 蓝色", "/goods-img/0025ad55-e260-4a00-be79-fa5b8c5ac0de.jpg", 329, 459,
                "大容量 登山包", "<h3>探路者 登山包</h3><p>50L|防水耐磨|蓝色</p>");

        // ===== 乐器 =====
        addGoods(20021, 200, "YAMAHA 雅马哈 F310 民谣吉他",
                "41寸 原木色 初学者套装", "/goods-img/7810bc9d-236f-4386-a0ef-45a831b49bf2.jpg", 899, 1199,
                "经典款 吉他", "<h3>YAMAHA F310</h3><p>41寸|原木色|初学者套装</p>");

        // ===== 美妆 =====
        addGoods(20022, 99, "兰蔻 空气轻垫气垫CC霜",
                "SPF23 遮瑕保湿 BO-01", "/goods-img/1930d79b-88bd-4c5c-8510-0697c9ad2578.jpg", 420, 580,
                "遮瑕保湿 气垫", "<h3>兰蔻 气垫CC霜</h3><p>SPF23|遮瑕保湿|BO-01</p>");
        addGoods(20023, 100, "SK-II 肌源钻白精华液",
                "小灯泡 淡化斑点 30ml", "/goods-img/dda1d575-cdac-4eb4-a118-3834490166f7.jpg", 1040, 1540,
                "淡化斑点 美白", "<h3>SK-II 小灯泡</h3><p>肌源钻白|淡化斑点|30ml</p>");

        // ===== 清洁 =====
        addGoods(20024, 210, "资生堂 洗颜专科 洗面奶",
                "泡沫绵密 深层清洁 120g", "/goods-img/5488564b-8335-4b0c-a5a4-52f3f03ee728.jpg", 49, 79,
                "深层清洁 洗面奶", "<h3>资生堂 洗面奶</h3><p>泡沫绵密|深层清洁|120g</p>");
        addGoods(20025, 211, "海飞丝 去屑洗发水",
                "柠檬清爽 700ml 家庭装", "/goods-img/15395057-94e9-4545-a8ee-8aee025f40c5.jpg", 69, 99,
                "去屑 洗发水", "<h3>海飞丝 洗发水</h3><p>去屑|柠檬清爽|700ml</p>");

        // ===== 宠物 =====
        addGoods(20026, 220, "皇家 室内成猫粮 I27",
                "营养均衡 2kg 适口性好", "/goods-img/53c9f268-7cd4-4fac-909c-2dc066625655.jpg", 169, 219,
                "营养均衡 猫粮", "<h3>皇家 猫粮 I27</h3><p>室内成猫|营养均衡|2kg</p>");
        addGoods(20027, 222, "Catit 猫咪自嗨逗猫棒",
                "羽毛 弹性钢丝 互动玩具", "/goods-img/c47403f1-b706-453b-88d8-2bfdee0316be.jpg", 29, 49,
                "互动 宠物玩具", "<h3>Catit 逗猫棒</h3><p>羽毛|弹性钢丝|互动玩具</p>");

        // ===== 超市 =====
        addGoods(20028, 241, "三只松鼠 每日坚果礼盒",
                "750g/30袋 混合坚果 零食", "/goods-img/0f701215-b782-40c7-8bbd-97b51be56461.jpg", 109, 149,
                "每日坚果 零食", "<h3>三只松鼠 坚果</h3><p>750g/30袋|混合坚果|零食</p>");
        addGoods(20029, 250, "雀巢 金牌速溶咖啡",
                "瑞士进口 200g 醇香浓郁", "/goods-img/6a160b96-9b4a-4844-b335-feb31b1f5d8c.jpg", 79, 119,
                "速溶 咖啡", "<h3>雀巢 金牌咖啡</h3><p>瑞士进口|200g|醇香浓郁</p>");
    }

    private static void addGoods(long id, long categoryId, String name, String intro, String img, double price, double origPrice, String tag, String detail) {
        Map<String, Object> goods = new LinkedHashMap<>();
        goods.put("goodsId", id);
        goods.put("goodsCategoryId", categoryId);
        goods.put("goodsName", name);
        goods.put("goodsIntro", intro);
        goods.put("goodsCoverImg", img);
        goods.put("sellingPrice", price);
        goods.put("originalPrice", origPrice);
        goods.put("tag", tag);
        goods.put("goodsDetailContent", detail);
        // 轮播图：主图 + 一张备用图
        List<String> carouselList = new ArrayList<>();
        carouselList.add(img);
        goods.put("goodsCarouselList", carouselList);
        GOODS_DB.put(id, goods);
    }

    @GetMapping("/goods/detail/{goodsId}")
    public ApiResponse goodsDetail(@PathVariable long goodsId,
                                   @RequestHeader(value = "token", required = false) String token) {
        Map<String, Object> data = GOODS_DB.get(goodsId);
        if (data != null) {
            // 返回副本避免并发修改
            return ApiResponse.success(new HashMap<>(data));
        }
        // 商品不存在时返回默认数据
        Map<String, Object> fallback = new HashMap<>();
        fallback.put("goodsId", goodsId);
        fallback.put("goodsName", "商品详情-" + goodsId);
        fallback.put("goodsIntro", "暂无详细介绍");
        fallback.put("goodsCoverImg", "/goods-img/6a160b96-9b4a-4844-b335-feb31b1f5d8c.jpg");
        fallback.put("sellingPrice", 999);
        fallback.put("originalPrice", 1299);
        fallback.put("tag", "");
        fallback.put("goodsDetailContent", "<p>暂无商品详情</p>");
        List<String> carouselList = new ArrayList<>();
        carouselList.add("/goods-img/6a160b96-9b4a-4844-b335-feb31b1f5d8c.jpg");
        fallback.put("goodsCarouselList", carouselList);
        return ApiResponse.success(fallback);
    }

    @GetMapping("/search")
    public ApiResponse search(@RequestParam(required = false) String keyword,
                              @RequestParam(required = false, defaultValue = "1") int pageNumber,
                              @RequestParam(required = false) String orderBy,
                              @RequestParam(required = false) Integer goodsCategoryId,
                              @RequestHeader(value = "token", required = false) String token) {
        Map<String, Object> data = new HashMap<>();
        List<Map<String, Object>> list = new ArrayList<>();

        // 搜索匹配（名称、介绍、标签都参与匹配）
        for (Map<String, Object> goods : GOODS_DB.values()) {
            String name = (String) goods.get("goodsName");
            String intro = (String) goods.get("goodsIntro");
            String tag = (String) goods.get("tag");

            // 分类过滤
            if (goodsCategoryId != null && goodsCategoryId > 0) {
                Object gcidObj = goods.get("goodsCategoryId");
                long gcid = gcidObj instanceof Number ? ((Number) gcidObj).longValue() : 0;
                if (gcid != goodsCategoryId.longValue()) {
                    continue;
                }
            }

            // 关键词过滤
            boolean matched = keyword == null || keyword.isEmpty()
                    || (name != null && name.contains(keyword))
                    || (intro != null && intro.contains(keyword))
                    || (tag != null && tag.contains(keyword));
            if (matched) {
                Map<String, Object> item = new HashMap<>();
                item.put("goodsId", goods.get("goodsId"));
                item.put("goodsCategoryId", goods.get("goodsCategoryId"));
                item.put("goodsName", name);
                item.put("goodsIntro", intro);
                item.put("goodsCoverImg", goods.get("goodsCoverImg"));
                item.put("sellingPrice", goods.get("sellingPrice"));
                list.add(item);
            }
        }

        data.put("currPage", pageNumber);
        data.put("pageSize", 10);
        data.put("totalCount", list.size());
        data.put("totalPage", (list.size() + 9) / 10);
        data.put("list", list);
        return ApiResponse.success(data);
    }
}
