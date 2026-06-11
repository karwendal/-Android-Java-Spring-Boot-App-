package com.newbee.mall.ui.cart;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.newbee.mall.R;
import com.newbee.mall.model.bean.ApiResponse;
import com.newbee.mall.model.bean.CartItem;
import com.newbee.mall.network.HttpClient;
import com.newbee.mall.util.ImageLoader;

import java.util.ArrayList;
import java.util.List;

public class CartFragment extends Fragment {

    private RecyclerView rvCart;
    private View layoutEmpty, layoutCartContent;
    private MaterialCardView layoutSubmitBar;
    private CheckBox cbSelectAll;
    private TextView tvTotalPrice;
    private MaterialButton btnCheckout;
    private MaterialButton btnGoShopping;
    private CartAdapter cartAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_cart, container, false);

        rvCart = root.findViewById(R.id.rv_cart);
        layoutEmpty = root.findViewById(R.id.layout_empty);
        layoutCartContent = root.findViewById(R.id.layout_cart_content);
        layoutSubmitBar = root.findViewById(R.id.layout_submit_bar);
        cbSelectAll = root.findViewById(R.id.cb_select_all);
        tvTotalPrice = root.findViewById(R.id.tv_total_price);
        btnCheckout = root.findViewById(R.id.btn_checkout);
        btnGoShopping = root.findViewById(R.id.btn_go_shopping);

        cartAdapter = new CartAdapter();
        rvCart.setLayoutManager(new LinearLayoutManager(getContext()));
        rvCart.setAdapter(cartAdapter);

        // 购物车变化时更新总金额
        cartAdapter.setOnCartChangeListener(() -> {
            if (getActivity() != null) {
                getActivity().runOnUiThread(this::updateTotalPrice);
            }
        });

        cbSelectAll.setOnCheckedChangeListener((buttonView, isChecked) -> {
            cartAdapter.selectAll(isChecked);
            updateTotalPrice();
        });

        btnCheckout.setOnClickListener(v -> {
            // 跳转到创建订单
            List<Long> selectedIds = cartAdapter.getSelectedIds();
            if (selectedIds.isEmpty()) {
                // showToast("请选择商品进行结算")
                return;
            }
            CreateOrderActivity.start(getContext(), selectedIds);
        });

        btnGoShopping.setOnClickListener(v -> {
            // 切换到首页 tab
            if (getActivity() != null) {
                com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = getActivity()
                        .findViewById(R.id.bottom_navigation);
                if (bottomNav != null) {
                    bottomNav.setSelectedItemId(R.id.homeFragment);
                }
            }
        });

        loadCartData();

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCartData();
    }

    private void loadCartData() {
        // 优先使用 HttpClient 从 API 加载购物车
        new Thread(() -> {
            try {
                String json = HttpClient.get("/shop-cart");
                ApiResponse<List<CartItem>> resp = new Gson().fromJson(json,
                        new TypeToken<ApiResponse<List<CartItem>>>() {
                        }.getType());
                if (resp != null && resp.isSuccess() && resp.getData() != null) {
                    List<CartItem> apiList = resp.getData();
                    // 补全图片路径
                    for (CartItem item : apiList) {
                        String img = item.getGoodsCoverImg();
                        if (img != null && !img.startsWith("http") && !img.startsWith("android.resource")) {
                            item.setGoodsCoverImg(com.newbee.mall.util.Constants.IMG_BASE_URL + img);
                        }
                    }
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> showCart(apiList));
                    }
                    return;
                }
            } catch (Exception ignored) {
            }
            // API 失败时使用本地 Demo 数据
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    List<CartItem> list = com.newbee.mall.util.LocalCart.getCart(requireContext());
                    showCart(list);
                });
            }
        }).start();
    }

    private void showCart(List<CartItem> list) {
        cartAdapter.setData(list);
        if (list.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            layoutCartContent.setVisibility(View.GONE);
            layoutSubmitBar.setVisibility(View.GONE);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            layoutCartContent.setVisibility(View.VISIBLE);
            layoutSubmitBar.setVisibility(View.VISIBLE);
            updateTotalPrice();
        }
    }

    private void updateTotalPrice() {
        double total = cartAdapter.getSelectedTotal();
        tvTotalPrice.setText("¥" + total);
        // 全部选中时自动勾选全选按钮
        boolean allSelected = cartAdapter.getSelectedIds().size() == cartAdapter.getItemCount()
                && cartAdapter.getItemCount() > 0;
        cbSelectAll.setOnCheckedChangeListener(null);
        cbSelectAll.setChecked(allSelected);
        cbSelectAll.setOnCheckedChangeListener((buttonView, isChecked) -> {
            cartAdapter.selectAll(isChecked);
            updateTotalPrice();
        });
    }

    private static class CreateOrderActivity {
        static void start(android.content.Context context, List<Long> cartItemIds) {
            android.content.Intent intent = new android.content.Intent(context,
                    com.newbee.mall.ui.order.create.CreateOrderActivity.class);
            java.util.ArrayList<Long> ids = new java.util.ArrayList<>(cartItemIds);
            intent.putExtra("cartItemIds", ids);
            context.startActivity(intent);
        }
    }
}
