package com.newbee.mall.ui.order.create;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.newbee.mall.R;
import com.newbee.mall.model.bean.Address;
import com.newbee.mall.model.bean.CartItem;
import com.newbee.mall.util.ImageLoader;
import com.newbee.mall.util.LocalCart;
import com.newbee.mall.util.LocalStorage;

import java.util.ArrayList;
import java.util.List;

public class CreateOrderActivity extends AppCompatActivity {

    private Spinner spinnerAddress;
    private RecyclerView rvGoods;
    private TextView tvTotal;
    private Button btnCreateOrder;
    private RadioGroup radioPayment;

    private String orderNo;
    private List<CartItem> cartList = new ArrayList<>();
    private List<Address> addressList = new ArrayList<>();
    private List<Long> cartItemIds = new ArrayList<>();

    private void saveOrder(int status, String statusStr) {
        // 检查购物车是否为空，防止生成空订单
        if (cartList == null || cartList.isEmpty()) {
            Toast.makeText(this, "订单商品为空，无法下单", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] payNames = { "支付宝支付", "微信支付", "颜值支付", "银行卡支付", "王海洲的屁股" };
        int checkedId = radioPayment.getCheckedRadioButtonId();
        int idx = 0;
        if (checkedId == R.id.pay_wechat)
            idx = 1;
        else if (checkedId == R.id.pay_face)
            idx = 2;
        else if (checkedId == R.id.pay_card)
            idx = 3;
        else if (checkedId == R.id.pay_butt)
            idx = 4;

        String addressInfo = spinnerAddress.getSelectedItem() != null ? spinnerAddress.getSelectedItem().toString()
                : "未选择地址";
        orderNo = "ORD" + System.currentTimeMillis();
        com.newbee.mall.model.bean.Order order = com.newbee.mall.util.LocalOrder.createOrder(this, orderNo,
                Double.parseDouble(tvTotal.getText().toString().replace("¥", "")),
                cartList, payNames[idx], addressInfo);
        order.setOrderStatus(status);
        order.setOrderStatusString(statusStr);
        com.newbee.mall.util.LocalOrder.updateOrder(this, order);

        // 同步到后端API
        new Thread(() -> {
            try {
                String body = "{\"addressId\":0,\"cartItemIds\":" +
                        new com.google.gson.Gson().toJson(cartItemIds) + "}";
                com.newbee.mall.network.HttpClient.post("/saveOrder", body);
            } catch (Exception ignored) {
            }
        }).start();
    }

    public static void start(Context context, List<Long> cartItemIds) {
        Intent intent = new Intent(context, CreateOrderActivity.class);
        intent.putExtra("cartItemIds", new java.util.ArrayList<>(cartItemIds));
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_order);

        com.newbee.mall.widget.SimpleToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("订单详情");
        // 返回时直接退出，不生成空订单
        toolbar.setOnBackClickListener(() -> {
            finish();
        });

        spinnerAddress = findViewById(R.id.spinner_address);
        rvGoods = findViewById(R.id.rv_goods);
        tvTotal = findViewById(R.id.tv_total);
        btnCreateOrder = findViewById(R.id.btn_create_order);
        radioPayment = findViewById(R.id.radio_payment);

        java.util.ArrayList<Long> ids = (java.util.ArrayList<Long>) getIntent().getSerializableExtra("cartItemIds");
        cartItemIds = ids != null ? ids : new ArrayList<Long>();

        rvGoods.setLayoutManager(new LinearLayoutManager(this));

        loadData();

        btnCreateOrder.setOnClickListener(v -> {
            // 判断是否选择了地址
            if (addressList == null || addressList.isEmpty() ||
                    spinnerAddress.getSelectedItem() == null ||
                    "暂无地址，请先添加".equals(spinnerAddress.getSelectedItem().toString())) {
                Toast.makeText(this, "请先选择收货地址", Toast.LENGTH_SHORT).show();
                return;
            }

            String[] payNames = { "支付宝支付", "微信支付", "颜值支付", "银行卡支付", "王海洲的屁股" };
            int checkedId = radioPayment.getCheckedRadioButtonId();
            int idx = 0;
            if (checkedId == R.id.pay_wechat)
                idx = 1;
            else if (checkedId == R.id.pay_face)
                idx = 2;
            else if (checkedId == R.id.pay_card)
                idx = 3;
            else if (checkedId == R.id.pay_butt)
                idx = 4;

            String addressInfo = spinnerAddress.getSelectedItem().toString();

            // 保存为待付款状态（进入订单列表后5分钟内需支付）
            saveOrder(0, "待付款");
            // 删除已购买的购物车商品（本地 + API）
            com.newbee.mall.util.LocalCart.removeItems(this, cartItemIds);
            new Thread(() -> {
                for (Long id : cartItemIds) {
                    try {
                        com.newbee.mall.network.HttpClient.delete("/shop-cart/" + id);
                    } catch (Exception ignored) {
                    }
                }
            }).start();
            Toast.makeText(this, "下单成功，请在5分钟内完成支付", Toast.LENGTH_LONG).show();
            finish();
        });
    }

    private void loadData() {
        // 从API加载地址（优先），失败时回退到本地
        loadAddresses();

        // 从API加载购物车商品（优先），失败时回退到本地
        new Thread(() -> {
            try {
                String json = com.newbee.mall.network.HttpClient.get("/shop-cart");
                com.newbee.mall.model.bean.ApiResponse<List<CartItem>> resp = new com.google.gson.Gson()
                        .fromJson(json,
                                new com.google.gson.reflect.TypeToken<com.newbee.mall.model.bean.ApiResponse<List<CartItem>>>() {
                                }.getType());
                if (resp != null && resp.isSuccess() && resp.getData() != null) {
                    for (CartItem item : resp.getData()) {
                        if (cartItemIds.contains(item.getCartItemId())) {
                            cartList.add(item);
                        }
                    }
                    runOnUiThread(() -> {
                        rvGoods.getAdapter().notifyDataSetChanged();
                        updateTotal();
                    });
                    return;
                }
            } catch (Exception ignored) {
            }
            // API失败时从本地加载
            List<CartItem> allCart = LocalCart.getCart(this);
            for (CartItem item : allCart) {
                if (cartItemIds.contains(item.getCartItemId())) {
                    cartList.add(item);
                }
            }
            runOnUiThread(() -> {
                rvGoods.getAdapter().notifyDataSetChanged();
                updateTotal();
            });
        }).start();

        // 商品列表适配器
        rvGoods.setAdapter(new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            @Override
            public RecyclerView.ViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
                android.view.View v = getLayoutInflater().inflate(R.layout.item_cart, parent, false);
                return new RecyclerView.ViewHolder(v) {
                };
            }

            @Override
            public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
                CartItem item = cartList.get(position);
                android.widget.ImageView ivCover = holder.itemView.findViewById(R.id.iv_cover);
                android.widget.TextView tvName = holder.itemView.findViewById(R.id.tv_name);
                android.widget.TextView tvPrice = holder.itemView.findViewById(R.id.tv_price);
                android.widget.TextView tvCount = holder.itemView.findViewById(R.id.tv_count);
                ImageLoader.load(ivCover, item.getGoodsCoverImg());
                tvName.setText(item.getGoodsName());
                tvPrice.setText("¥" + item.getSellingPrice());
                tvCount.setText("x" + item.getGoodsCount());
                // 隐藏 checkbox 和按钮
                holder.itemView.findViewById(R.id.cb_check).setVisibility(android.view.View.GONE);
                holder.itemView.findViewById(R.id.btn_minus).setVisibility(android.view.View.GONE);
                holder.itemView.findViewById(R.id.btn_plus).setVisibility(android.view.View.GONE);
                holder.itemView.findViewById(R.id.btn_delete).setVisibility(android.view.View.GONE);
            }

            @Override
            public int getItemCount() {
                return cartList.size();
            }
        });

        updateTotal();
    }

    private void loadAddresses() {
        new Thread(() -> {
            try {
                String json = com.newbee.mall.network.HttpClient.get("/address");
                com.newbee.mall.model.bean.ApiResponse<List<Address>> resp = new com.google.gson.Gson()
                        .fromJson(json,
                                new com.google.gson.reflect.TypeToken<com.newbee.mall.model.bean.ApiResponse<List<Address>>>() {
                                }.getType());
                if (resp != null && resp.isSuccess() && resp.getData() != null && !resp.getData().isEmpty()) {
                    addressList = resp.getData();
                    runOnUiThread(this::showAddressSpinner);
                    return;
                }
            } catch (Exception ignored) {
            }
            // API失败时从本地加载
            addressList = LocalStorage.getAddresses(this);
            runOnUiThread(this::showAddressSpinner);
        }).start();
    }

    private void showAddressSpinner() {
        List<String> addressDisplay = new ArrayList<>();
        int defaultIndex = 0;
        if (addressList == null || addressList.isEmpty()) {
            addressDisplay.add("暂无地址，请先添加");
        } else {
            for (int i = 0; i < addressList.size(); i++) {
                Address addr = addressList.get(i);
                addressDisplay.add(addr.getUserName() + " " + addr.getUserPhone() + "\n" + addr.getFullAddress());
                if (addr.isDefault())
                    defaultIndex = i;
            }
        }
        spinnerAddress.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, addressDisplay));
        spinnerAddress.setSelection(defaultIndex);
    }

    private void updateTotal() {
        double total = 0;
        for (CartItem item : cartList) {
            total += item.getGoodsCount() * item.getSellingPrice();
        }
        tvTotal.setText("¥" + total);
    }
}
