package com.newbee.mall.ui.address.list;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.newbee.mall.R;
import com.newbee.mall.model.bean.Address;
import com.newbee.mall.model.bean.ApiResponse;
import com.newbee.mall.network.HttpClient;
import com.newbee.mall.ui.address.edit.AddressEditActivity;

import java.util.ArrayList;
import java.util.List;

public class AddressActivity extends AppCompatActivity {

    private RecyclerView rvAddress;
    private AddressListAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_address);

        com.newbee.mall.widget.SimpleToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("地址管理");
        toolbar.setOnBackClickListener(() -> finish());

        // 添加地址按钮
        findViewById(R.id.fab_add).setOnClickListener(v -> {
            Intent intent = new Intent(AddressActivity.this, AddressEditActivity.class);
            intent.putExtra("type", "add");
            startActivity(intent);
        });

        rvAddress = findViewById(R.id.rv_address);

        adapter = new AddressListAdapter();
        rvAddress.setLayoutManager(new LinearLayoutManager(this));
        rvAddress.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 每次返回此页面时重新加载地址列表（新增/编辑后自动刷新）
        loadAddressList();
    }

    private void loadAddressList() {
        // 使用 HttpClient 加载地址列表
        new Thread(() -> {
            try {
                String json = com.newbee.mall.network.HttpClient.get("/address");
                ApiResponse<List<Address>> resp = new com.google.gson.Gson().fromJson(json,
                        new com.google.gson.reflect.TypeToken<ApiResponse<List<Address>>>() {}.getType());
                if (resp != null && resp.isSuccess() && resp.getData() != null) {
                    List<Address> list = resp.getData();
                    runOnUiThread(() -> adapter.setData(list));
                    return;
                }
            } catch (Exception ignored) {}
            // API 失败时使用本地数据
            runOnUiThread(() -> {
                List<Address> list = com.newbee.mall.util.LocalStorage.getAddresses(AddressActivity.this);
                adapter.setData(list);
            });
        }).start();
    }

    private class AddressListAdapter extends RecyclerView.Adapter<AddressListAdapter.ViewHolder> {
        private List<Address> list = new ArrayList<>();

        void setData(List<Address> data) {
            this.list = data;
            notifyDataSetChanged();
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_address, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            Address address = list.get(position);
            holder.tvName.setText(address.getUserName() + "  " + address.getUserPhone());
            holder.tvAddress.setText(address.getFullAddress());
            holder.tvDefault.setVisibility(address.isDefault() ? View.VISIBLE : View.GONE);

            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(AddressActivity.this, AddressEditActivity.class);
                intent.putExtra("type", "edit");
                intent.putExtra("addressId", address.getAddressId());
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvAddress, tvDefault;

            ViewHolder(View v) {
                super(v);
                tvName = v.findViewById(R.id.tv_name);
                tvAddress = v.findViewById(R.id.tv_address);
                tvDefault = v.findViewById(R.id.tv_default);
            }
        }
    }
}
