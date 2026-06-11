package com.newbee.mall.ui.product.detail;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.newbee.mall.R;
import com.newbee.mall.model.bean.ApiResponse;
import com.newbee.mall.model.bean.Goods;
import com.newbee.mall.network.RetrofitClient;
import com.newbee.mall.ui.home.BannerAdapter;
import com.newbee.mall.util.ImageLoader;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductDetailActivity extends AppCompatActivity {

    private ViewPager2 bannerViewPager;
    private TextView tvName, tvDesc, tvPrice;
    private WebView webDetail;

    public static void start(Context context, long goodsId) {
        Intent intent = new Intent(context, ProductDetailActivity.class);
        intent.putExtra("goodsId", goodsId);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        com.newbee.mall.widget.SimpleToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("商品详情");
        toolbar.setOnBackClickListener(() -> finish());

        bannerViewPager = findViewById(R.id.banner_viewpager);
        tvName = findViewById(R.id.tv_goods_name);
        tvDesc = findViewById(R.id.tv_goods_desc);
        tvPrice = findViewById(R.id.tv_goods_price);
        webDetail = findViewById(R.id.web_detail);

        long goodsId = getIntent().getLongExtra("goodsId", 0);

        // 加入购物车按钮 - 调用后端API
        findViewById(R.id.btn_add_cart).setOnClickListener(v -> {
            addToCartApi(goodsId);
        });
        // 购物车按钮 - 跳转到购物车页面（指定 cart tab）
        findViewById(R.id.tv_cart_badge).setOnClickListener(v -> {
            Intent intent = new Intent(this, com.newbee.mall.MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            intent.putExtra("selectTab", "cart");
            startActivity(intent);
        });

        // 立即购买按钮 - 调用API加入购物车后跳转订单页面
        findViewById(R.id.btn_buy_now).setOnClickListener(v -> {
            addToCartAndBuy(goodsId);
        });

        loadGoodsDetail(goodsId);
    }

    private int getDemoImgResId(long goodsId) {
        // 匹配首页 Demo 数据的图片资源
        if (goodsId >= 2001 && goodsId <= 2006) {
            String[] res = { "p7", "p10", "p16", "p11", "p8", "p13" };
            int idx = (int) (goodsId - 2001);
            return getResources().getIdentifier(res[idx], "drawable", getPackageName());
        }
        if (goodsId >= 3001 && goodsId <= 3006) {
            String[] res = { "p2", "p3", "p1", "p6", "p5", "p17" };
            int idx = (int) (goodsId - 3001);
            return getResources().getIdentifier(res[idx], "drawable", getPackageName());
        }
        if (goodsId >= 4001 && goodsId <= 4005) {
            String[] res = { "p9", "p4", "p15", "p12", "p14" };
            int idx = (int) (goodsId - 4001);
            return getResources().getIdentifier(res[idx], "drawable", getPackageName());
        }
        // 旧版兼容
        int[] ids = { R.drawable.demo_product_1, R.drawable.demo_product_2,
                R.drawable.demo_product_3, R.drawable.demo_phone };
        int idx = (int) ((goodsId - 1000) % ids.length);
        return idx >= 0 && idx < ids.length ? ids[idx] : ids[0];
    }

    private void addToCartApi(long goodsId) {
        new Thread(() -> {
            try {
                String body = "{\"goodsId\":" + goodsId + ",\"goodsCount\":1}";
                String json = com.newbee.mall.network.HttpClient.post("/shop-cart", body);
                runOnUiThread(
                        () -> android.widget.Toast.makeText(this, "已加入购物车", android.widget.Toast.LENGTH_SHORT).show());
            } catch (Exception e) {
                runOnUiThread(
                        () -> android.widget.Toast.makeText(this, "加入购物车失败", android.widget.Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void addToCartAndBuy(long goodsId) {
        new Thread(() -> {
            try {
                String body = "{\"goodsId\":" + goodsId + ",\"goodsCount\":1}";
                com.newbee.mall.network.HttpClient.post("/shop-cart", body);
                String cartJson = com.newbee.mall.network.HttpClient.get("/shop-cart");
                com.newbee.mall.model.bean.ApiResponse<java.util.List<com.newbee.mall.model.bean.CartItem>> resp = new com.google.gson.Gson()
                        .fromJson(cartJson,
                                new com.google.gson.reflect.TypeToken<com.newbee.mall.model.bean.ApiResponse<java.util.List<com.newbee.mall.model.bean.CartItem>>>() {
                                }.getType());
                if (resp != null && resp.isSuccess() && resp.getData() != null && !resp.getData().isEmpty()) {
                    java.util.ArrayList<Long> ids = new java.util.ArrayList<>();
                    ids.add(resp.getData().get(resp.getData().size() - 1).getCartItemId());
                    runOnUiThread(() -> com.newbee.mall.ui.order.create.CreateOrderActivity.start(this, ids));
                } else {
                    runOnUiThread(() -> android.widget.Toast.makeText(this, "操作失败", android.widget.Toast.LENGTH_SHORT)
                            .show());
                }
            } catch (Exception e) {
                runOnUiThread(
                        () -> android.widget.Toast.makeText(this, "网络错误", android.widget.Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private double parsePrice(String priceText) {
        try {
            return Double.parseDouble(priceText.replace("¥", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    private void loadGoodsDetail(long goodsId) {
        // 先立即显示 Demo 商品数据
        showDemoGoods(goodsId);

        // 使用 HttpURLConnection 获取商品详情
        new Thread(() -> {
            try {
                String json = com.newbee.mall.network.HttpClient.get("/goods/detail/" + goodsId);
                android.util.Log.d("ProductDetail", "API response: " + json);
                com.newbee.mall.model.bean.ApiResponse<Goods> resp = new com.google.gson.Gson()
                        .fromJson(json,
                                new com.google.gson.reflect.TypeToken<com.newbee.mall.model.bean.ApiResponse<Goods>>() {
                                }.getType());
                if (resp != null && resp.isSuccess() && resp.getData() != null) {
                    Goods goods = resp.getData();
                    android.util.Log.d("ProductDetail", "API success, goods name: " + goods.getGoodsName());
                    runOnUiThread(() -> showGoods(goods));
                } else {
                    android.util.Log.d("ProductDetail",
                            "API failed: resp=" + (resp != null ? resp.getMessage() : "null"));
                }
            } catch (Exception e) {
                android.util.Log.e("ProductDetail", "API error: " + e.getMessage(), e);
            }
        }).start();
    }

    private void showGoods(Goods goods) {
        tvName.setText(goods.getGoodsName());
        // 优先使用API返回的goodsIntro，否则显示默认文案
        if (goods.getGoodsIntro() != null && !goods.getGoodsIntro().isEmpty()) {
            tvDesc.setText(goods.getGoodsIntro());
        } else {
            tvDesc.setText("免邮费 顺丰快递");
        }
        tvPrice.setText("¥" + goods.getSellingPrice());

        List<String> carouselList = goods.getGoodsCarouselList();
        if (carouselList != null && !carouselList.isEmpty()) {
            for (int i = 0; i < carouselList.size(); i++) {
                carouselList.set(i, ImageLoader.getFullUrl(carouselList.get(i)));
            }
            bannerViewPager.setAdapter(new BannerAdapter(carouselList));
        }

        String detailContent = goods.getGoodsDetailContent();
        if (detailContent != null && !detailContent.isEmpty()) {
            webDetail.loadDataWithBaseURL(null, detailContent, "text/html", "UTF-8", null);
        }
    }

    private void showDemoGoods(long goodsId) {
        String name = "", imgRes = "", detail = "";
        double price = 0;

        // 新品上线 goodsId: 2001-2006
        if (goodsId == 2001) {
            name = "智能手表";
            price = 299.0;
            imgRes = "p7";
            detail = "<h3>智能运动手表</h3><p>1.39英寸AMOLED高清屏，支持100+运动模式</p><p>心率血氧监测，IP68防水，14天超长续航</p><p>支持蓝牙通话、消息提醒、NFC支付</p>";
        } else if (goodsId == 2002) {
            name = "电动牙刷";
            price = 199.0;
            imgRes = "p10";
            detail = "<h3>声波电动牙刷</h3><p>31000次/分钟高频振动，深度清洁牙菌斑</p><p>5种清洁模式，IPX7全身防水，无线快充</p><p>2分钟智能计时，30秒换区提醒</p>";
        } else if (goodsId == 2003) {
            name = "蓝牙音响";
            price = 159.0;
            imgRes = "p16";
            detail = "<h3>便携蓝牙音响</h3><p>20W大功率，360°环绕立体声</p><p>IPX7级防水，户外随身携带</p><p>12小时续航，TWS串联立体声</p>";
        } else if (goodsId == 2004) {
            name = "太阳眼镜";
            price = 399.0;
            imgRes = "p11";
            detail = "<h3>偏光太阳眼镜</h3><p>高清偏光镜片，有效阻隔紫外线和眩光</p><p>TR90超轻镜架，佩戴舒适无压力</p><p>适合驾驶、户外运动、日常出行</p>";
        } else if (goodsId == 2005) {
            name = "智能插座";
            price = 79.0;
            imgRes = "p8";
            detail = "<h3>WiFi智能插座</h3><p>手机远程控制，定时开关，语音控制</p><p>支持小爱同学、天猫精灵、Google Assistant</p><p>电量统计功能，节能省电看得见</p>";
        } else if (goodsId == 2006) {
            name = "行李箱";
            price = 499.0;
            imgRes = "p13";
            detail = "<h3>PC拉杆箱</h3><p>德国拜耳PC材质，轻韧抗压</p><p>360°静音万向轮，TSA海关密码锁</p><p>20寸登机箱，畅享无忧出行</p>";
        }
        // 热门商品 goodsId: 3001-3006
        else if (goodsId == 3001) {
            name = "净水器";
            price = 1299.0;
            imgRes = "p2";
            detail = "<h3>RO反渗透净水器</h3><p>800G大通量，即滤即饮无需等待</p><p>五级精滤，去除重金属、细菌、病毒</p><p>智能龙头显示水质，换芯提醒</p>";
        } else if (goodsId == 3002) {
            name = "电动刮胡刀";
            price = 359.0;
            imgRes = "p3";
            detail = "<h3>三刀头电动剃须刀</h3><p>浮动三刀头设计，贴合面部轮廓</p><p>IPX7全身水洗，干湿双剃</p><p>LED电量显示，1小时快充续航60分钟</p>";
        } else if (goodsId == 3003) {
            name = "儿童书包";
            price = 169.0;
            imgRes = "p1";
            detail = "<h3>护脊减负书包</h3><p>S型加宽肩带，分散脊椎压力</p><p>轻量化设计，仅重约500g</p><p>大容量分层收纳，防水耐磨面料</p>";
        } else if (goodsId == 3004) {
            name = "运动手表";
            price = 899.0;
            imgRes = "p6";
            detail = "<h3>GPS运动手表</h3><p>五星定位系统，精准记录运动轨迹</p><p>全天候心率监测，睡眠质量分析</p><p>30天超长续航，50米防水等级</p>";
        } else if (goodsId == 3005) {
            name = "蓝牙耳机";
            price = 259.0;
            imgRes = "p5";
            detail = "<h3>真无线蓝牙耳机</h3><p>蓝牙5.3芯片，连接稳定低延迟</p><p>13mm大动圈单元，Hi-Fi级音质</p><p>单次续航8小时，配合充电仓32小时</p>";
        } else if (goodsId == 3006) {
            name = "智能音响";
            price = 699.0;
            imgRes = "p17";
            detail = "<h3>AI智能音箱</h3><p>高保真音质，DTS调音认证</p><p>语音控制智能家居，一呼即应</p><p>海量在线内容，百科问答、新闻播报</p>";
        }
        // 最新推荐 goodsId: 4001-4005
        else if (goodsId == 4001) {
            name = "电动滑板车";
            price = 1999.0;
            imgRes = "p9";
            detail = "<h3>智能电动滑板车</h3><p>500W无刷电机，30km/h最高时速</p><p>8.5英寸充气轮胎，减震舒适</p><p>E-ABS电子刹车+碟刹双重保障</p>";
        } else if (goodsId == 4002) {
            name = "婴儿推车";
            price = 899.0;
            imgRes = "p4";
            detail = "<h3>轻便折叠婴儿车</h3><p>单手秒收，可登机便携</p><p>四轮避震系统，宝宝乘坐更舒适</p><p>可坐可躺，超大置物篮</p>";
        } else if (goodsId == 4003) {
            name = "家用跑步机";
            price = 2999.0;
            imgRes = "p15";
            detail = "<h3>智能家用跑步机</h3><p>折叠设计，占地仅0.5㎡</p><p>持续马力1.5HP，速度1-16km/h</p><p>15档电动坡度调节，APP互联课程</p>";
        } else if (goodsId == 4004) {
            name = "智能空调";
            price = 3599.0;
            imgRes = "p12";
            detail = "<h3>1.5匹新一级变频空调</h3><p>新一级能效，APF值5.27超省电</p><p>变频冷暖，快速制冷/制热</p><p>智能WiFi控制，自清洁防霉</p>";
        } else if (goodsId == 4005) {
            name = "旅行行李箱";
            price = 599.0;
            imgRes = "p14";
            detail = "<h3>铝框行李箱</h3><p>航空级铝合金框架，抗摔耐压</p><p>双排静音轮，YKK拉链顺滑耐用</p><p>24寸大容量，满足长途旅行需求</p>";
        }
        // 旧版兼容 goodsId: 1000-1003
        else {
            String[] names = { "新款手机", "时尚耳机", "智能手表", "精品手机" };
            double[] prices = { 99.0, 199.0, 299.0, 399.0 };
            int[] oldImgs = { R.drawable.demo_product_1, R.drawable.demo_product_2,
                    R.drawable.demo_product_3, R.drawable.demo_phone };
            int idx = (int) ((goodsId - 1000) % 4);
            if (idx < 0)
                idx = 0;
            String uri = "android.resource://" + getPackageName() + "/" + oldImgs[idx];
            tvName.setText(names[idx]);
            tvPrice.setText("¥" + prices[idx]);
            List<String> urls = new ArrayList<>();
            urls.add(uri);
            bannerViewPager.setAdapter(new BannerAdapter(urls));
            webDetail.loadDataWithBaseURL(null, "<p>这是Demo商品详情</p>", "text/html", "UTF-8", null);
            return;
        }

        int resId = getResources().getIdentifier(imgRes, "drawable", getPackageName());
        tvName.setText(name);
        tvDesc.setText("免邮费 顺丰快递");
        tvPrice.setText("¥" + price);

        List<String> demoUrls = new ArrayList<>();
        demoUrls.add("android.resource://" + getPackageName() + "/" + resId);
        bannerViewPager.setAdapter(new BannerAdapter(demoUrls));
        webDetail.loadDataWithBaseURL(null, detail, "text/html", "UTF-8", null);
    }
}
