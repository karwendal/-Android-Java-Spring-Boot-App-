package com.newbee.mall.ui.order.detail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.newbee.mall.R;
import com.newbee.mall.model.bean.Order;
import com.newbee.mall.model.bean.OrderItem;
import com.newbee.mall.util.ImageLoader;

import java.util.List;

public class OrderDetailActivity extends AppCompatActivity {

    private TextView tvStatus, tvOrderNo, tvCreateTime, tvTotal, tvDelivery;
    private TextView btnConfirm, btnPay, btnCancel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        com.newbee.mall.widget.SimpleToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("订单详情");
        toolbar.setOnBackClickListener(() -> finish());

        tvStatus = findViewById(R.id.tv_status);
        tvOrderNo = findViewById(R.id.tv_order_no);
        tvCreateTime = findViewById(R.id.tv_create_time);
        tvTotal = findViewById(R.id.tv_total);
        tvDelivery = findViewById(R.id.tv_delivery);
        btnConfirm = findViewById(R.id.btn_confirm);
        btnPay = findViewById(R.id.btn_pay);
        btnCancel = findViewById(R.id.btn_cancel);

        RecyclerView rvOrderItems = findViewById(R.id.rv_order_items);
        rvOrderItems.setLayoutManager(new LinearLayoutManager(this));
        orderItemAdapter = new OrderItemAdapter();
        rvOrderItems.setAdapter(orderItemAdapter);

        String orderNo = getIntent().getStringExtra("orderNo");
        loadOrderDetail(orderNo);
    }

    private void loadOrderDetail(String orderNo) {
        // 先检查并推进所有订单状态
        com.newbee.mall.util.LocalOrder.checkAndProgressOrders(this);

        // 使用 HttpClient 获取订单详情
        new Thread(() -> {
            try {
                String json = com.newbee.mall.network.HttpClient.get("/order/" + orderNo);
                com.newbee.mall.model.bean.ApiResponse<Order> resp = new com.google.gson.Gson().fromJson(json,
                        new com.google.gson.reflect.TypeToken<com.newbee.mall.model.bean.ApiResponse<Order>>() {
                        }.getType());
                if (resp != null && resp.isSuccess() && resp.getData() != null) {
                    Order order = resp.getData();
                    runOnUiThread(() -> showOrder(order));
                    return;
                }
            } catch (Exception ignored) {
            }
            // API 失败时从本地加载
            runOnUiThread(() -> {
                java.util.List<Order> orders = com.newbee.mall.util.LocalOrder.getOrders(OrderDetailActivity.this);
                for (Order order : orders) {
                    if (order.getOrderNo() != null && order.getOrderNo().equals(orderNo)) {
                        showOrder(order);
                        return;
                    }
                }
            });
        }).start();
    }

    private Order currentOrder;
    private OrderItemAdapter orderItemAdapter;

    private void showOrder(Order order) {
        this.currentOrder = order;
        tvStatus.setText(order.getOrderStatusString());
        tvOrderNo.setText(order.getOrderNo());
        tvCreateTime.setText(order.getCreateTime());
        tvTotal.setText("¥" + order.getTotalPrice());
        tvDelivery.setText("普通快递");

        // 显示订单中的所有商品信息
        List<OrderItem> items = order.getNewBeeMallOrderItemVOS();
        if (items != null && !items.isEmpty()) {
            orderItemAdapter.setData(items);
        }

        int status = order.getOrderStatus();
        btnConfirm.setVisibility(status == 3 ? android.view.View.VISIBLE : android.view.View.GONE);
        btnPay.setVisibility(status == 0 ? android.view.View.VISIBLE : android.view.View.GONE);
        btnCancel.setVisibility(status >= 0 && status < 4 ? android.view.View.VISIBLE : android.view.View.GONE);

        // 取消订单按钮
        btnCancel.setOnClickListener(v -> {
            com.newbee.mall.util.LocalOrder.removeOrder(OrderDetailActivity.this, order.getOrderNo());
            new Thread(() -> {
                try {
                    com.newbee.mall.network.HttpClient.put("/order/" + order.getOrderNo() + "/cancel", "");
                } catch (Exception ignored) {
                }
            }).start();
            android.widget.Toast.makeText(OrderDetailActivity.this, "取消成功", android.widget.Toast.LENGTH_SHORT).show();
            finish();
        });

        // 支付按钮
        btnPay.setOnClickListener(v -> {
            order.setOrderStatus(2);
            order.setOrderStatusString("待发货");
            // 记录支付时间
            order.setPayTime(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
                    .format(new java.util.Date()));
            com.newbee.mall.util.LocalOrder.updateOrder(this, order);
            showOrder(order);
            // 启动自动状态推进（双重保障：持久化时间戳 + Handler实时回调）
            com.newbee.mall.util.LocalOrder.startAutoProgress(this, order.getOrderNo());
            android.widget.Toast.makeText(this, "支付成功，等待发货", android.widget.Toast.LENGTH_SHORT).show();
        });
    }

    /** 订单商品列表适配器 — 显示每个商品的所有信息 */
    private static class OrderItemAdapter extends RecyclerView.Adapter<OrderItemAdapter.ViewHolder> {
        private List<OrderItem> list;

        void setData(List<OrderItem> list) {
            this.list = list;
            notifyDataSetChanged();
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_order, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            OrderItem item = list.get(position);
            holder.tvName.setText(item.getGoodsName());
            holder.tvPrice.setText("¥" + item.getSellingPrice());
            holder.tvCount.setText("x" + item.getGoodsCount());

            String coverImg = item.getGoodsCoverImg();
            if (coverImg != null && !coverImg.isEmpty()) {
                ImageLoader.load(holder.ivCover, coverImg);
            }
        }

        @Override
        public int getItemCount() {
            return list != null ? list.size() : 0;
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            ImageView ivCover;
            TextView tvName, tvPrice, tvCount;

            ViewHolder(View v) {
                super(v);
                // 隐藏列表中不需要的控件（订单时间、状态、删除按钮、倒计时等）
                v.findViewById(R.id.tv_order_time).setVisibility(android.view.View.GONE);
                v.findViewById(R.id.tv_status).setVisibility(android.view.View.GONE);
                v.findViewById(R.id.tv_countdown).setVisibility(android.view.View.GONE);
                v.findViewById(R.id.btn_delete_order).setVisibility(android.view.View.GONE);

                ivCover = v.findViewById(R.id.iv_cover);
                tvName = v.findViewById(R.id.tv_name);
                tvPrice = v.findViewById(R.id.tv_price);
                tvCount = v.findViewById(R.id.tv_count);
            }
        }
    }
}
