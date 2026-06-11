package com.newbee.mall.ui.cart;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.newbee.mall.R;
import com.newbee.mall.model.bean.CartItem;
import com.newbee.mall.util.Constants;
import com.newbee.mall.util.ImageLoader;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    private List<CartItem> list = new ArrayList<>();
    private Set<Long> selectedIds = new HashSet<>();
    private Runnable onCartChangeListener;

    public void setOnCartChangeListener(Runnable listener) {
        this.onCartChangeListener = listener;
    }

    public void setData(List<CartItem> data) {
        this.list.clear();
        this.list.addAll(data);
        selectedIds.clear();
        for (CartItem item : data) {
            selectedIds.add(item.getCartItemId());
        }
        notifyDataSetChanged();
    }

    public List<Long> getSelectedIds() {
        return new ArrayList<>(selectedIds);
    }

    public double getSelectedTotal() {
        double total = 0;
        for (CartItem item : list) {
            if (selectedIds.contains(item.getCartItemId())) {
                total += item.getGoodsCount() * item.getSellingPrice();
            }
        }
        return total;
    }

    public void selectAll(boolean selectAll) {
        if (selectAll) {
            for (CartItem item : list) {
                selectedIds.add(item.getCartItemId());
            }
        } else {
            selectedIds.clear();
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CartItem item = list.get(position);
        holder.cbCheck.setChecked(selectedIds.contains(item.getCartItemId()));
        ImageLoader.load(holder.ivCover, item.getGoodsCoverImg());
        holder.tvName.setText(item.getGoodsName());
        holder.tvPrice.setText("¥" + item.getSellingPrice());
        holder.tvCount.setText(String.valueOf(item.getGoodsCount()));

        holder.cbCheck.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selectedIds.add(item.getCartItemId());
            } else {
                selectedIds.remove(item.getCartItemId());
            }
            if (onCartChangeListener != null)
                onCartChangeListener.run();
        });

        holder.btnMinus.setOnClickListener(v -> {
            int count = item.getGoodsCount();
            if (count > Constants.MIN_CART_COUNT) {
                count--;
                item.setGoodsCount(count);
                holder.tvCount.setText(String.valueOf(count));
                updateCartItem(item, holder.itemView.getContext());
                if (onCartChangeListener != null)
                    onCartChangeListener.run();
            }
        });

        holder.btnPlus.setOnClickListener(v -> {
            int count = item.getGoodsCount();
            if (count < Constants.MAX_CART_COUNT) {
                count++;
                item.setGoodsCount(count);
                holder.tvCount.setText(String.valueOf(count));
                updateCartItem(item, holder.itemView.getContext());
                if (onCartChangeListener != null)
                    onCartChangeListener.run();
            }
        });

        // 删除按钮 - 调用后端API删除
        holder.btnDelete.setOnClickListener(v -> {
            // 先从列表移除（即时UI反馈）
            long cartItemId = item.getCartItemId();
            list.remove(position);
            selectedIds.remove(cartItemId);
            notifyDataSetChanged();
            if (onCartChangeListener != null)
                onCartChangeListener.run();
            // 异步调用API删除
            new Thread(() -> {
                try {
                    com.newbee.mall.network.HttpClient.delete("/shop-cart/" + cartItemId);
                    // 同步删除本地存储
                    com.newbee.mall.util.LocalCart.remove(holder.itemView.getContext(), cartItemId);
                } catch (Exception ignored) {
                }
            }).start();
        });
    }

    private void updateCartItem(CartItem item, android.content.Context context) {
        // 同步更新本地存储
        com.newbee.mall.util.LocalCart.updateCount(context, item.getCartItemId(), item.getGoodsCount());
        // 使用 HttpClient 同步到服务器
        new Thread(() -> {
            try {
                String json = "{\"cartItemId\":" + item.getCartItemId() + ",\"goodsCount\":" + item.getGoodsCount()
                        + "}";
                com.newbee.mall.network.HttpClient.put("/shop-cart", json);
            } catch (Exception ignored) {
            }
        }).start();
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CheckBox cbCheck;
        ImageView ivCover, btnDelete;
        TextView tvName, tvPrice, tvCount;
        ImageButton btnMinus, btnPlus;

        ViewHolder(View itemView) {
            super(itemView);
            cbCheck = itemView.findViewById(R.id.cb_check);
            ivCover = itemView.findViewById(R.id.iv_cover);
            btnDelete = itemView.findViewById(R.id.btn_delete);
            tvName = itemView.findViewById(R.id.tv_name);
            tvPrice = itemView.findViewById(R.id.tv_price);
            tvCount = itemView.findViewById(R.id.tv_count);
            btnMinus = itemView.findViewById(R.id.btn_minus);
            btnPlus = itemView.findViewById(R.id.btn_plus);
        }
    }
}
