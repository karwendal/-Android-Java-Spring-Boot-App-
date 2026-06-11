package com.newbee.mall.ui.category;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.newbee.mall.R;
import com.newbee.mall.model.bean.ApiResponse;
import com.newbee.mall.model.bean.Category;
import com.newbee.mall.network.HttpClient;
import com.newbee.mall.ui.adapter.CategoryLeftAdapter;

import java.util.ArrayList;
import java.util.List;

public class CategoryFragment extends Fragment {

    private RecyclerView rvLeft;
    private LinearLayout llRightContent;
    private CategoryLeftAdapter leftAdapter;
    private List<Category> categoryList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_category, container, false);

        rvLeft = root.findViewById(R.id.rv_category_left);
        llRightContent = root.findViewById(R.id.ll_right_content);

        leftAdapter = new CategoryLeftAdapter();
        rvLeft.setLayoutManager(new LinearLayoutManager(getContext()));
        rvLeft.setAdapter(leftAdapter);

        leftAdapter.setOnItemClickListener(position -> {
            leftAdapter.setSelectedPosition(position);
            showRightContent(position);
        });

        // 使用 HttpClient 获取分类数据
        loadCategories();

        return root;
    }

    private void loadCategories() {
        new Thread(() -> {
            try {
                String json = HttpClient.get("/categories");
                ApiResponse<List<Category>> resp = new Gson().fromJson(json,
                        new TypeToken<ApiResponse<List<Category>>>() {
                        }.getType());
                if (resp != null && resp.isSuccess() && resp.getData() != null) {
                    categoryList = resp.getData();
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            leftAdapter.setData(categoryList);
                            if (!categoryList.isEmpty())
                                showRightContent(0);
                        });
                    }
                    return;
                }
            } catch (Exception ignored) {
            }
            // API 失败时使用 Demo 数据
            if (getActivity() != null) {
                getActivity().runOnUiThread(this::loadDemoCategories);
            }
        }).start();
    }

    private void loadDemoCategories() {
        String[] names = { "新蜂超市", "新蜂服饰", "全球购", "新蜂生鲜", "新蜂到家" };
        String[][] subs = {
                { "休闲食品", "粮油调味", "饮料冲调", "个人护理" },
                { "男装", "女装", "童装", "鞋靴箱包" },
                { "美妆护肤", "母婴用品", "保健品", "进口食品" },
                { "蔬菜", "水果", "肉类", "海鲜水产" },
                { "家政服务", "家电维修", "搬家", "宠物服务" }
        };
        String[][][] thirds = {
                { { "零食", "饼干", "坚果", "巧克力" }, { "米面", "食用油", "调味品" }, { "咖啡", "茶饮", "果汁" }, { "洗发水", "沐浴露", "护肤品" } },
                { { "T恤", "衬衫", "外套" }, { "连衣裙", "上衣", "裤子" }, { "婴儿服", "童鞋", "玩具" }, { "运动鞋", "背包", "行李箱" } },
                { { "面霜", "精华", "防晒" }, { "奶粉", "纸尿裤", "推车" }, { "维生素", "钙片", "蛋白粉" }, { "零食", "饮品", "厨具" } },
                { { "叶菜", "根茎", "菌菇" }, { "苹果", "香蕉", "橙子" }, { "猪肉", "牛肉", "鸡肉" }, { "鱼", "虾", "贝类" } },
                { { "保洁", "保姆", "月嫂" }, { "空调", "水电", "门窗" }, { "搬家公司", "小件搬家" }, { "遛狗", "寄养", "洗澡" } }
        };
        categoryList = new ArrayList<>();
        for (int i = 0; i < names.length; i++) {
            Category cat = new Category();
            cat.setCategoryId(100000 + i);
            cat.setCategoryName(names[i]);
            List<Category.SecondLevelCategory> secondList = new ArrayList<>();
            for (int j = 0; j < subs[i].length; j++) {
                Category.SecondLevelCategory sec = new Category.SecondLevelCategory();
                sec.setCategoryId((i + 1) * 1000 + j);
                sec.setCategoryName(subs[i][j]);
                List<Category.ThirdLevelCategory> thirdList = new ArrayList<>();
                if (j < thirds[i].length) {
                    for (int k = 0; k < thirds[i][j].length; k++) {
                        Category.ThirdLevelCategory third = new Category.ThirdLevelCategory();
                        third.setCategoryId((i + 1) * 10000 + j * 100 + k);
                        third.setCategoryName(thirds[i][j][k]);
                        thirdList.add(third);
                    }
                }
                sec.setThirdLevelCategoryVOS(thirdList);
                secondList.add(sec);
            }
            cat.setSecondLevelCategoryVOS(secondList);
            categoryList.add(cat);
        }
        leftAdapter.setData(categoryList);
        if (!categoryList.isEmpty())
            showRightContent(0);
    }

    private void showRightContent(int position) {
        llRightContent.removeAllViews();
        if (categoryList == null || position >= categoryList.size())
            return;

        Category category = categoryList.get(position);
        if (category.getSecondLevelCategoryVOS() == null)
            return;

        for (Category.SecondLevelCategory second : category.getSecondLevelCategoryVOS()) {
            // 二级分类标题
            TextView tvTitle = new TextView(getContext());
            tvTitle.setText(second.getCategoryName());
            tvTitle.setTextSize(17);
            tvTitle.setTextColor(0xFF222333);
            tvTitle.setPadding(0, 20, 0, 20);
            llRightContent.addView(tvTitle);

            // 三级分类
            if (second.getThirdLevelCategoryVOS() != null) {
                LinearLayout rowLayout = new LinearLayout(getContext());
                rowLayout.setOrientation(LinearLayout.HORIZONTAL);
                rowLayout.setLayoutParams(new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                for (int i = 0; i < second.getThirdLevelCategoryVOS().size(); i++) {
                    Category.ThirdLevelCategory third = second.getThirdLevelCategoryVOS().get(i);

                    LinearLayout itemLayout = new LinearLayout(getContext());
                    itemLayout.setOrientation(LinearLayout.VERTICAL);
                    itemLayout.setGravity(android.view.Gravity.CENTER);
                    LinearLayout.LayoutParams itemParams = new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    itemLayout.setLayoutParams(itemParams);
                    itemLayout.setPadding(0, 0, 0, 10);

                    TextView tvThirdName = new TextView(getContext());
                    tvThirdName.setText(third.getCategoryName());
                    tvThirdName.setTextSize(15);
                    tvThirdName.setGravity(android.view.Gravity.CENTER);

                    itemLayout.addView(tvThirdName);
                    final long catId = third.getCategoryId();
                    itemLayout.setOnClickListener(v -> {
                        // 跳转到商品列表：router.push({ path: '/product-list', query: { categoryId:
                        // item.categoryId } })
                        ProductListActivity.start(getContext(), catId);
                    });

                    if (i % 3 == 0 && i > 0) {
                        llRightContent.addView(rowLayout);
                        rowLayout = new LinearLayout(getContext());
                        rowLayout.setOrientation(LinearLayout.HORIZONTAL);
                        rowLayout.setLayoutParams(new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                    }
                    rowLayout.addView(itemLayout);
                }
                llRightContent.addView(rowLayout);
            }
        }
    }

    private static class ProductListActivity {
        static void start(android.content.Context context, long categoryId) {
            android.content.Intent intent = new android.content.Intent(context,
                    com.newbee.mall.ui.product.list.ProductListActivity.class);
            intent.putExtra("categoryId", categoryId);
            context.startActivity(intent);
        }
    }
}
