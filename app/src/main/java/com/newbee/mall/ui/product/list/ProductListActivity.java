package com.newbee.mall.ui.product.list;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.newbee.mall.R;
import com.newbee.mall.model.bean.Goods;
import com.newbee.mall.ui.adapter.GoodsAdapter;
import com.newbee.mall.ui.product.detail.ProductDetailActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ProductListActivity extends AppCompatActivity {

    private EditText etSearch;
    private TextView btnSearch;
    private RecyclerView rvProducts;
    private GoodsAdapter adapter;

    private String keyword = "";
    private int sortMode = 0; // 0=推荐 1=新品 2=价格
    private long categoryId = 0;
    private volatile boolean searchRunning = false;
    private android.widget.Toast mToast;

    public static void start(Context context, String keyword) {
        Intent intent = new Intent(context, ProductListActivity.class);
        intent.putExtra("keyword", keyword);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_list);

        ImageView ivBack = findViewById(R.id.iv_back);
        etSearch = findViewById(R.id.et_search);
        btnSearch = findViewById(R.id.btn_search);
        com.google.android.material.tabs.TabLayout tabLayout = findViewById(R.id.tab_layout);
        rvProducts = findViewById(R.id.rv_products);

        keyword = getIntent().getStringExtra("keyword");
        categoryId = getIntent().getLongExtra("categoryId", 0);
        if (keyword != null)
            etSearch.setText(keyword);

        adapter = new GoodsAdapter();
        // 2列网格布局，更美观
        rvProducts.setLayoutManager(new androidx.recyclerview.widget.GridLayoutManager(this, 2));
        rvProducts.setAdapter(adapter);
        rvProducts.setPadding(8, 8, 8, 8);

        adapter.setOnItemClickListener(item -> ProductDetailActivity.start(this, item.getGoodsId()));

        ivBack.setOnClickListener(v -> finish());

        btnSearch.setOnClickListener(v -> {
            keyword = etSearch.getText().toString().trim();
            doSearch();
        });

        // 键盘搜索键
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) {
                keyword = etSearch.getText().toString().trim();
                doSearch();
                return true;
            }
            return false;
        });

        tabLayout.addOnTabSelectedListener(new com.google.android.material.tabs.TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(com.google.android.material.tabs.TabLayout.Tab tab) {
                sortMode = tab.getPosition();
                doSearch();
            }

            @Override
            public void onTabUnselected(com.google.android.material.tabs.TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(com.google.android.material.tabs.TabLayout.Tab tab) {
            }
        });

        // 首次加载
        doSearch();
    }

    private void doSearch() {
        String kw = keyword != null ? keyword : "";
        final String orderBy;
        if (sortMode == 1)
            orderBy = "new";
        else if (sortMode == 2)
            orderBy = "price";
        else
            orderBy = "";

        // 防止重复搜索
        if (searchRunning)
            return;
        searchRunning = true;

        // 使用线程池调用搜索 API
        com.newbee.mall.network.HttpClient.execute(() -> {
            try {
                String path = "/search?pageNumber=1&keyword=" + java.net.URLEncoder.encode(kw, "UTF-8") + "&orderBy="
                        + orderBy;
                if (categoryId > 0)
                    path += "&goodsCategoryId=" + categoryId;
                String json = com.newbee.mall.network.HttpClient.get(path);

                com.newbee.mall.model.bean.ApiResponse<com.newbee.mall.model.bean.SearchResult> resp = new com.google.gson.Gson()
                        .fromJson(json,
                                new com.google.gson.reflect.TypeToken<com.newbee.mall.model.bean.ApiResponse<com.newbee.mall.model.bean.SearchResult>>() {
                                }.getType());
                if (resp != null && resp.isSuccess() && resp.getData() != null) {
                    java.util.List<Goods> list = resp.getData().getList();
                    if (list != null && !list.isEmpty()) {
                        // 补全图片路径
                        for (Goods g : list) {
                            String img = g.getGoodsCoverImg();
                            if (img != null && !img.startsWith("http")) {
                                g.setGoodsCoverImg(com.newbee.mall.util.Constants.IMG_BASE_URL + img);
                            }
                        }
                        java.util.List<Goods> finalList = list;
                        runOnUiThread(() -> {
                            adapter.setData(finalList);
                            searchRunning = false;
                        });
                        return;
                    }
                }
            } catch (Exception ignored) {
            }
            runOnUiThread(() -> {
                if (mToast != null)
                    mToast.cancel();
                mToast = android.widget.Toast.makeText(ProductListActivity.this, "未找到匹配的商品",
                        android.widget.Toast.LENGTH_SHORT);
                mToast.show();
                searchRunning = false;
            });
        });
    }
}
