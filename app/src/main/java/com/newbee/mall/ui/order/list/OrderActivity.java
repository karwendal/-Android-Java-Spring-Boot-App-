package com.newbee.mall.ui.order.list;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;
import com.newbee.mall.R;
import com.newbee.mall.model.bean.ApiResponse;
import com.newbee.mall.model.bean.Order;
import com.newbee.mall.model.bean.OrderItem;
import com.newbee.mall.model.bean.SearchResult;
import com.newbee.mall.network.RetrofitClient;
import com.newbee.mall.ui.order.detail.OrderDetailActivity;
import com.newbee.mall.util.ImageLoader;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderActivity extends AppCompatActivity {

    private RecyclerView rvOrders;
    private TabLayout tabLayout;
    private OrderAdapter orderAdapter;
    private String currentStatus = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order);

        com.newbee.mall.widget.SimpleToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("我的订单");
        toolbar.setOnBackClickListener(() -> finish());

        rvOrders = findViewById(R.id.rv_orders);
        tabLayout = findViewById(R.id.tab_layout);

        orderAdapter = new OrderAdapter();
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        rvOrders.setAdapter(orderAdapter);

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                String[] statuses = { "", "0", "2", "3", "4" };
                currentStatus = statuses[tab.getPosition()];
                loadOrders();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        loadOrders();
    }

    private void loadOrders() {
        // 保留本地订单管理
        com.newbee.mall.util.LocalOrder.checkAndRemoveExpired(this);
        com.newbee.mall.util.LocalOrder.checkAndProgressOrders(this);

        // 优先使用本地数据（包含用户实际创建的订单）
        java.util.List<Order> localOrders = com.newbee.mall.util.LocalOrder.getOrders(OrderActivity.this);
        java.util.List<Order> filtered = new java.util.ArrayList<>();
        for (Order o : localOrders) {
            if (currentStatus.isEmpty() || String.valueOf(o.getOrderStatus()).equals(currentStatus)) {
                filtered.add(o);
            }
        }
        orderAdapter.setData(filtered);
    }

    private class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {
        private List<Order> list = new ArrayList<>();

        void setData(List list) {
            this.list = list;
            notifyDataSetChanged();
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false));
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            Order order = list.get(position);
            holder.tvOrderTime.setText("订单时间：" + order.getCreateTime());
            holder.tvStatus.setText(order.getOrderStatusString());

            List<OrderItem> items = order.getNewBeeMallOrderItemVOS();
            if (items != null && !items.isEmpty()) {
                OrderItem item = items.get(0);
                holder.tvName.setText(item.getGoodsName());
                holder.tvCount.setText("x" + item.getGoodsCount());
                holder.tvPrice.setText("¥" + item.getSellingPrice());
                ImageLoader.load(holder.ivCover, item.getGoodsCoverImg());
            }

            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(OrderActivity.this, OrderDetailActivity.class);
                intent.putExtra("orderNo", order.getOrderNo());
                startActivity(intent);
            });

            // 删除按钮
            holder.btnDeleteOrder.setOnClickListener(v -> {
                com.newbee.mall.util.LocalOrder.removeOrder(OrderActivity.this, order.getOrderNo());
                list.remove(position);
                notifyDataSetChanged();
            });

            // 倒计时（仅待付款订单显示）
            if (order.getOrderStatus() == 0) {
                holder.tvCountdown.setVisibility(android.view.View.VISIBLE);
                startCountdown(holder, order);
            } else {
                holder.tvCountdown.setVisibility(android.view.View.GONE);
            }
        }

        private void startCountdown(ViewHolder holder, Order order) {
            long createTimeMs = com.newbee.mall.util.LocalOrder.parseTimeToMillis(order.getCreateTime());
            if (createTimeMs <= 0)
                return;

            android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
            handler.post(new Runnable() {
                @Override
                public void run() {
                    long now = System.currentTimeMillis();
                    long remaining = com.newbee.mall.util.LocalOrder.ORDER_TIMEOUT_MS - (now - createTimeMs);
                    if (remaining <= 0) {
                        holder.tvCountdown.setText("订单已取消");
                        // 延迟后刷新列表
                        holder.itemView.postDelayed(() -> loadOrders(), 2000);
                    } else {
                        long mins = remaining / 60000;
                        long secs = (remaining % 60000) / 1000;
                        holder.tvCountdown.setText(String.format("还剩 %d分%d秒 自动取消", mins, secs));
                        handler.postDelayed(this, 1000); // 每秒更新
                    }
                }
            });
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvOrderTime, tvStatus, tvCountdown, tvName, tvCount, tvPrice;
            android.widget.ImageView ivCover, btnDeleteOrder;

            ViewHolder(View v) {
                super(v);
                tvOrderTime = v.findViewById(R.id.tv_order_time);
                tvStatus = v.findViewById(R.id.tv_status);
                tvCountdown = v.findViewById(R.id.tv_countdown);
                tvName = v.findViewById(R.id.tv_name);
                tvCount = v.findViewById(R.id.tv_count);
                tvPrice = v.findViewById(R.id.tv_price);
                ivCover = v.findViewById(R.id.iv_cover);
                btnDeleteOrder = v.findViewById(R.id.btn_delete_order);
            }
        }
    }
}
