package com.newbee.mall.ui.home;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.newbee.mall.R;
import com.newbee.mall.model.bean.BannerNode;
import com.newbee.mall.model.bean.Carousel;
import com.newbee.mall.ui.product.detail.ProductDetailActivity;
import com.newbee.mall.model.bean.Goods;
import com.newbee.mall.model.bean.HomeData;
import com.newbee.mall.ui.adapter.GoodsAdapter;
import com.newbee.mall.util.ImageLoader;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private ViewPager2 bannerViewPager;
    private GridLayout categoryGrid;
    private RecyclerView rvNewGoods, rvHotGoods, rvRecommendGoods;
    private GoodsAdapter newGoodsAdapter, hotGoodsAdapter, recommendGoodsAdapter;

    // 轮播图自动轮播
    private static final long BANNER_AUTO_SCROLL_INTERVAL = 5000; // 5秒
    private Handler bannerHandler;
    private Runnable bannerRunnable;
    private int bannerItemCount;

    // 循环链表管理的轮播图数据
    private BannerNode bannerHead; // 链表头节点
    private BannerNode bannerCurrent; // 当前播放节点指针
    private List<String> bannerUrls; // 保留原始列表供 Adapter 使用

    // 分类数据（对应 Home.vue categoryList）
    private final CategoryItem[] categories = {
            new CategoryItem("新蜂超市", "https://s.yezgea02.com/1604041127880/%E8%B6%85%E5%B8%82%402x.png"),
            new CategoryItem("新蜂服饰", "https://s.yezgea02.com/1604041127880/%E6%9C%8D%E9%A5%B0%402x.png"),
            new CategoryItem("全球购", "https://s.yezgea02.com/1604041127880/%E5%85%A8%E7%90%83%E8%B4%AD%402x.png"),
            new CategoryItem("新蜂生鲜", "https://s.yezgea02.com/1604041127880/%E7%94%9F%E9%B2%9C%402x.png"),
            new CategoryItem("新蜂到家", "https://s.yezgea02.com/1604041127880/%E5%88%B0%E5%AE%B6%402x.png"),
            new CategoryItem("充值缴费", "https://s.yezgea02.com/1604041127880/%E5%85%85%E5%80%BC%402x.png"),
            new CategoryItem("9.9元拼", "https://s.yezgea02.com/1604041127880/9.9%402x.png"),
            new CategoryItem("领劵", "https://s.yezgea02.com/1604041127880/%E9%A2%86%E5%88%B8%402x.png"),
            new CategoryItem("省钱", "https://s.yezgea02.com/1604041127880/%E7%9C%81%E9%92%B1%402x.png"),
            new CategoryItem("全部", "https://s.yezgea02.com/1604041127880/%E5%85%A8%E9%83%A8%402x.png"),
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_home, container, false);

        bannerViewPager = root.findViewById(R.id.banner_viewpager);
        categoryGrid = root.findViewById(R.id.category_grid);
        rvNewGoods = root.findViewById(R.id.rv_new_goods);
        rvHotGoods = root.findViewById(R.id.rv_hot_goods);
        rvRecommendGoods = root.findViewById(R.id.rv_recommend_goods);

        initSearch(root);
        setupCategoryGrid();
        setupGoodsList();
        loadHomeData();

        return root;
    }

    /** 初始化搜索栏 */
    private void initSearch(View root) {
        android.widget.EditText etSearch = root.findViewById(R.id.et_search);
        android.widget.TextView btnSearch = root.findViewById(R.id.btn_search);

        // 点击搜索按钮
        btnSearch.setOnClickListener(v -> doSearch(etSearch.getText().toString().trim()));

        // 键盘搜索键
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) {
                doSearch(etSearch.getText().toString().trim());
                return true;
            }
            return false;
        });
    }

    /** 点击搜索跳转到搜索页面（显示历史搜索记录） */
    private void doSearch(String keyword) {
        Intent intent = new Intent(getContext(), com.newbee.mall.ui.search.SearchActivity.class);
        startActivity(intent);
    }

    @Override
    public void onResume() {
        super.onResume();
        startBannerAutoScroll();
    }

    @Override
    public void onPause() {
        super.onPause();
        stopBannerAutoScroll();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        stopBannerAutoScroll();
        bannerHandler = null;
        bannerRunnable = null;
    }

    /** 启动轮播图自动轮播（遍历循环链表实现环状滚动） */
    private void startBannerAutoScroll() {
        if (bannerHandler != null)
            return; // 已在运行
        if (bannerViewPager.getAdapter() == null || bannerItemCount <= 1)
            return;

        // 初始化当前节点为头节点
        bannerCurrent = bannerHead;

        bannerHandler = new Handler(Looper.getMainLooper());
        bannerRunnable = new Runnable() {
            @Override
            public void run() {
                // 沿链表 next 指针移动到下一节点
                if (bannerCurrent != null) {
                    bannerCurrent = bannerCurrent.getNext(); // 环形链表：尾节点指向头节点
                }

                // 将当前节点的图片 URL 映射为 ViewPager2 的 index
                int nextIndex = findIndexByUrl(bannerCurrent != null ? bannerCurrent.getImageUrl() : null);
                if (nextIndex >= 0) {
                    bannerViewPager.setCurrentItem(nextIndex, true);
                }
                bannerHandler.postDelayed(this, BANNER_AUTO_SCROLL_INTERVAL);
            }
        };
        bannerHandler.postDelayed(bannerRunnable, BANNER_AUTO_SCROLL_INTERVAL);
    }

    /** 根据图片 URL 查找在 Adapter 列表中的索引 */
    private int findIndexByUrl(String url) {
        if (url == null || bannerUrls == null)
            return -1;
        for (int i = 0; i < bannerUrls.size(); i++) {
            if (url.equals(bannerUrls.get(i)))
                return i;
        }
        return -1;
    }

    /**
     * 从图片 URL 列表构建环形链表
     * 尾节点的 next 指针指向头节点，形成环状结构
     */
    private void buildCircularBannerList(List<String> urls) {
        if (urls == null || urls.isEmpty()) {
            bannerHead = null;
            bannerCurrent = null;
            return;
        }

        // 创建头节点
        bannerHead = new BannerNode(urls.get(0));
        BannerNode tail = bannerHead;

        // 依次链接后续节点
        for (int i = 1; i < urls.size(); i++) {
            BannerNode newNode = new BannerNode(urls.get(i));
            tail.setNext(newNode);
            tail = newNode;
        }

        // 尾节点指向头节点，形成环状结构
        tail.setNext(bannerHead);
    }

    /** 停止自动轮播 */
    private void stopBannerAutoScroll() {
        if (bannerHandler != null && bannerRunnable != null) {
            bannerHandler.removeCallbacks(bannerRunnable);
            bannerHandler = null;
        }
    }

    private void setupCategoryGrid() {
        categoryGrid.setColumnCount(5);
        for (int i = 0; i < categories.length; i++) {
            View item = LayoutInflater.from(getContext()).inflate(R.layout.item_home_category, null);
            ImageView ivIcon = item.findViewById(R.id.iv_category_icon);
            TextView tvName = item.findViewById(R.id.tv_category_name);
            tvName.setText(categories[i].name);
            ImageLoader.load(ivIcon, categories[i].iconUrl);
            item.setOnClickListener(v -> {
                // TODO: showToast("敬请期待");
            });

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            params.columnSpec = GridLayout.spec(i % 5, 1, 1f);
            params.rowSpec = GridLayout.spec(i / 5, 1);
            item.setLayoutParams(params);
            categoryGrid.addView(item);
        }
    }

    private void setupGoodsList() {
        final Context ctx = getContext();

        // 新品上线 - 2列网格
        newGoodsAdapter = new GoodsAdapter();
        rvNewGoods.setNestedScrollingEnabled(false); // 嵌套在 NestedScrollView 中必须禁用
        rvNewGoods.setLayoutManager(new GridLayoutManager(ctx, 2));
        rvNewGoods.setAdapter(newGoodsAdapter);
        newGoodsAdapter.setOnItemClickListener(item -> {
            if (ctx != null)
                ProductDetailActivity.start(ctx, item.getGoodsId());
        });

        // 热门商品
        hotGoodsAdapter = new GoodsAdapter();
        rvHotGoods.setNestedScrollingEnabled(false);
        rvHotGoods.setLayoutManager(new GridLayoutManager(ctx, 2));
        rvHotGoods.setAdapter(hotGoodsAdapter);
        hotGoodsAdapter.setOnItemClickListener(item -> {
            if (ctx != null)
                ProductDetailActivity.start(ctx, item.getGoodsId());
        });

        // 最新推荐
        recommendGoodsAdapter = new GoodsAdapter();
        rvRecommendGoods.setNestedScrollingEnabled(false);
        rvRecommendGoods.setLayoutManager(new GridLayoutManager(ctx, 2));
        rvRecommendGoods.setAdapter(recommendGoodsAdapter);
        recommendGoodsAdapter.setOnItemClickListener(item -> {
            if (ctx != null)
                ProductDetailActivity.start(ctx, item.getGoodsId());
        });
    }

    private void loadHomeData() {
        // 先显示 Demo 数据（立即展示本地图片，保证首页有内容）
        if (getActivity() != null) {
            getActivity().runOnUiThread(this::loadDemoData);
        }

        // 再异步尝试加载 API 数据（使用线程池）
        com.newbee.mall.network.HttpClient.execute(() -> {
            try {
                String json = com.newbee.mall.network.HttpClient.get("/index-infos");
                com.newbee.mall.model.bean.ApiResponse<HomeData> resp = new com.google.gson.Gson().fromJson(json,
                        new com.google.gson.reflect.TypeToken<com.newbee.mall.model.bean.ApiResponse<HomeData>>() {
                        }.getType());

                if (resp != null && resp.isSuccess() && resp.getData() != null) {
                    HomeData data = resp.getData();
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            // 只在 Demo 轮播图数量为 0 时才替换，否则保留 Demo 轮播图
                            // 商品数据正常显示 API 数据
                            if (bannerItemCount == 0) {
                                setupBanner(data.getCarousels());
                            }
                            newGoodsAdapter.setData(data.getNewGoodses());
                            hotGoodsAdapter.setData(data.getHotGoodses());
                            recommendGoodsAdapter.setData(data.getRecommendGoodses());
                        });
                    }
                }
                // API 数据为空时不回退，因为已经显示了 Demo 数据
            } catch (Exception e) {
                // API 失败，Demo 数据已显示，无需处理
            }
        });
    }

    /** 加载 Demo 商品数据（后端不可用时展示本地图片） */
    private void loadDemoData() {
        // 设置轮播图：使用 drawable/lunimg/ 下的 5 张本地图片
        setupDemoBanner();
        // 启动自动轮播
        startBannerAutoScroll();

        String pkg = getContext().getPackageName();
        List<Goods> newList = new ArrayList<>();
        List<Goods> hotList = new ArrayList<>();
        List<Goods> recommendList = new ArrayList<>();

        // ===== 新品上线（6件） =====
        addDemoGoods(newList, 2001, "智能手表", pkg, "p7", 299.0);
        addDemoGoods(newList, 2002, "电动牙刷", pkg, "p10", 199.0);
        addDemoGoods(newList, 2003, "蓝牙音响", pkg, "p16", 159.0);
        addDemoGoods(newList, 2004, "太阳眼镜", pkg, "p11", 399.0);
        addDemoGoods(newList, 2005, "智能插座", pkg, "p8", 79.0);
        addDemoGoods(newList, 2006, "行李箱", pkg, "p13", 499.0);

        // ===== 热门推荐（6件） =====
        addDemoGoods(hotList, 3001, "净水器", pkg, "p2", 1299.0);
        addDemoGoods(hotList, 3002, "电动刮胡刀", pkg, "p3", 359.0);
        addDemoGoods(hotList, 3003, "儿童书包", pkg, "p1", 169.0);
        addDemoGoods(hotList, 3004, "运动手表", pkg, "p6", 899.0);
        addDemoGoods(hotList, 3005, "蓝牙耳机", pkg, "p5", 259.0);
        addDemoGoods(hotList, 3006, "智能音响", pkg, "p17", 699.0);

        // ===== 最新推荐（5件） =====
        addDemoGoods(recommendList, 4001, "电动滑板车", pkg, "p9", 1999.0);
        addDemoGoods(recommendList, 4002, "婴儿推车", pkg, "p4", 899.0);
        addDemoGoods(recommendList, 4003, "家用跑步机", pkg, "p15", 2999.0);
        addDemoGoods(recommendList, 4004, "智能空调", pkg, "p12", 3599.0);
        addDemoGoods(recommendList, 4005, "旅行行李箱", pkg, "p14", 599.0);

        newGoodsAdapter.setData(newList);
        hotGoodsAdapter.setData(hotList);
        recommendGoodsAdapter.setData(recommendList);
    }

    private void addDemoGoods(List<Goods> list, long id, String name, String pkg, String resName, double price) {
        int resId = getResources().getIdentifier(resName, "drawable", pkg);
        if (resId == 0)
            return;
        Goods g = new Goods();
        g.setGoodsId(id);
        g.setGoodsName(name);
        g.setGoodsCoverImg("android.resource://" + pkg + "/" + resId);
        g.setSellingPrice(price);
        list.add(g);
    }

    /** 设置 Demo 轮播图：加载 drawable/lunimg/ 下的 5 张本地图片 */
    private void setupDemoBanner() {
        if (getContext() == null || getActivity() == null)
            return;
        Context context = getContext();
        if (context == null)
            return;

        // lunimg 图片文件名列表（不含扩展名，资源名必须全小写）
        String[] lunimgFiles = {
                "dm_20260605232720_001",
                "dm_20260605232720_002",
                "dm_20260605232720_003",
                "dm_20260605232720_004",
                "dm_20260605232720_005"
        };

        bannerUrls = new ArrayList<>();
        String pkg = context.getPackageName();

        for (String name : lunimgFiles) {
            // 通过资源名动态查找 drawable 资源 ID
            int resId = context.getResources().getIdentifier(name, "drawable", pkg);
            if (resId != 0) {
                bannerUrls.add("android.resource://" + pkg + "/" + resId);
            }
        }

        if (!bannerUrls.isEmpty()) {
            // 构建环形链表
            buildCircularBannerList(bannerUrls);
            BannerAdapter adapter = new BannerAdapter(bannerUrls);
            bannerViewPager.setAdapter(adapter);
            bannerItemCount = bannerUrls.size();
        }
    }

    private void setupBanner(List<Carousel> carousels) {
        if (carousels == null || carousels.isEmpty())
            return;
        android.util.Log.d("HomeFragment", "API carousels count: " + carousels.size());
        for (Carousel c : carousels) {
            android.util.Log.d("HomeFragment", "  carouselUrl: " + c.getCarouselUrl());
        }
        bannerUrls = new ArrayList<>();
        for (Carousel c : carousels) {
            bannerUrls.add(c.getCarouselUrl());
        }
        // 构建环形链表，尾节点指向头节点形成环状结构
        buildCircularBannerList(bannerUrls);
        BannerAdapter adapter = new BannerAdapter(bannerUrls);
        bannerViewPager.setAdapter(adapter);
        bannerItemCount = bannerUrls.size();
        startBannerAutoScroll();
    }

    private static class CategoryItem {
        String name;
        String iconUrl;

        CategoryItem(String name, String iconUrl) {
            this.name = name;
            this.iconUrl = iconUrl;
        }
    }
}
