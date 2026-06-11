package com.newbee.mall.controller;

import com.newbee.mall.model.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1")
public class IndexController {

    @GetMapping("/index-infos")
    public ApiResponse indexInfos(@RequestHeader(value = "token", required = false) String token) {
        Map<String, Object> data = new HashMap<>();

        // 轮播图
        List<Map<String, String>> carousels = new ArrayList<>();
        carousels.add(createCarousel("https://www.wanandroid.com/blogimgs/42da12d8-de56-4439-b40c-eab66c227a4b.png",
                "https://www.wanandroid.com/blog/show/3352"));
        carousels.add(createCarousel("https://www.wanandroid.com/blogimgs/62c1bd68-b5f3-4a3c-a649-7ca8c7dfabe6.png",
                "https://www.wanandroid.com/navi"));
        data.put("carousels", carousels);

        // 热销商品
        List<Map<String, Object>> hotGoodses = new ArrayList<>();
        hotGoodses.add(createGoods(10700, "荣耀8X 千元屏霸 91%屏占比 2000万AI双摄",
                "4GB+64GB 魅焰红 移动联通电信4G全...", "/goods-img/6a160b96-9b4a-4844-b335-feb31b1f5d8c.jpg", 999, ""));
        hotGoodses.add(createGoods(10742, "华为 HUAWEI P30 Pro",
                "超感光徕卡四摄10倍混合变焦麒麟980芯片屏...", "/goods-img/dda1d575-cdac-4eb4-a118-3834490166f7.jpg", 5488, ""));
        hotGoodses.add(createGoods(10159, "Apple AirPods 配充电盒",
                "苹果蓝牙耳机", "/goods-img/53c9f268-7cd4-4fac-909c-2dc066625655.jpg", 1246, ""));
        hotGoodses.add(createGoods(10779, "华为 HUAWEI Mate 20",
                "麒麟980AI智能芯片全面屏超微距影像超大广...", "/goods-img/08f9a912-f049-4cf8-a839-115fc6582398.jpg", 3199, ""));
        data.put("hotGoodses", hotGoodses);

        // 新品上线
        List<Map<String, Object>> newGoodses = new ArrayList<>();
        newGoodses.add(createGoods(10893, "HUAWEI Mate 30 Pro 双4000万徕卡电影四...",
                "超曲面OLED环幕屏 8GB+256GB 全...", "/goods-img/mate30p2.png", 5399, "重构想象"));
        newGoodses.add(createGoods(10895, "HUAWEI Mate 30 4000万超感光徕卡影像",
                "OLED全面屏 8GB+128GB 全网通4...", "/goods-img/mate30-3.png", 3999, "重构想象"));
        newGoodses.add(createGoods(10283, "Apple iPhone 11 (A2223)",
                "256GB 绿色 移动联通电信4G手机 双卡...", "/goods-img/075a188a-9045-45f0-9c67-1e42e0552aa2.jpg", 6799, ""));
        newGoodses.add(createGoods(10320, "Apple iPhone 11 Pro",
                "(A2217) 256GB 暗夜绿色 移动联...", "/goods-img/0025ad55-e260-4a00-be79-fa5b8c5ac0de.jpg", 9999, ""));
        data.put("newGoodses", newGoodses);

        // 推荐商品
        List<Map<String, Object>> recommendGoodses = new ArrayList<>();
        recommendGoodses.add(createGoods(10195, "索尼 WH-1000XM3 头戴式耳机",
                "高解析度无线蓝牙降噪", "/goods-img/0dc503b2-90a2-4971-9723-c085a1844b76.jpg", 2599, "智能降噪 长久续航"));
        recommendGoodses.add(createGoods(10180, "Apple AirPods 配充电盒",
                "苹果蓝牙耳机", "/goods-img/64768a8d-0664-4b29-88c9-2626578ffbd1.jpg", 1246, "妙出新境界"));
        recommendGoodses.add(createGoods(10147, "MUJI 羽毛 靠垫",
                "白色", "/goods-img/0f701215-b782-40c7-8bbd-97b51be56461.jpg", 65, "悠享惬意"));
        recommendGoodses.add(createGoods(10894, "HUAWEI Mate 30 Pro",
                "超曲面OLED环幕屏 8GB+128GB 全...", "/goods-img/mate30p3.png", 5399, "重构想象"));
        data.put("recommendGoodses", recommendGoodses);

        return ApiResponse.success(data);
    }

    private Map<String, String> createCarousel(String url, String redirectUrl) {
        Map<String, String> c = new HashMap<>();
        c.put("carouselUrl", url);
        c.put("redirectUrl", redirectUrl);
        return c;
    }

    private Map<String, Object> createGoods(long id, String name, String intro, String img, double price, String tag) {
        Map<String, Object> g = new HashMap<>();
        g.put("goodsId", id);
        g.put("goodsName", name);
        g.put("goodsIntro", intro);
        g.put("goodsCoverImg", img);
        g.put("sellingPrice", price);
        g.put("tag", tag);
        return g;
    }
}
