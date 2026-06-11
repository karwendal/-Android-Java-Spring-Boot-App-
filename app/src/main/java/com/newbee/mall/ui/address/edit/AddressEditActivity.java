package com.newbee.mall.ui.address.edit;

import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.newbee.mall.R;
import com.newbee.mall.model.bean.Address;
import com.newbee.mall.util.LocalStorage;
import com.newbee.mall.util.RegionData;

import java.util.List;

public class AddressEditActivity extends AppCompatActivity {

    private EditText etName, etPhone, etDetail;
    private CheckBox cbDefault;
    private MaterialButton btnSave, btnDelete;

    private Spinner spinnerProvince, spinnerCity, spinnerDistrict;
    private String selectedProvince, selectedCity, selectedDistrict;

    private String type = "add";
    private long addressId = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_address_edit);

        com.newbee.mall.widget.SimpleToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setOnBackClickListener(() -> finish());

        etName = findViewById(R.id.et_name);
        etPhone = findViewById(R.id.et_phone);
        etDetail = findViewById(R.id.et_detail);
        cbDefault = findViewById(R.id.cb_default);
        btnSave = findViewById(R.id.btn_save);
        btnDelete = findViewById(R.id.btn_delete);

        spinnerProvince = findViewById(R.id.spinner_province);
        spinnerCity = findViewById(R.id.spinner_city);
        spinnerDistrict = findViewById(R.id.spinner_district);

        int spinnerLayout = android.R.layout.simple_spinner_dropdown_item;

        List<String> provinces = RegionData.getProvinces();
        ArrayAdapter<String> provinceAdapter = new ArrayAdapter<>(this, spinnerLayout, provinces);
        provinceAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerProvince.setAdapter(provinceAdapter);

        spinnerProvince.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                selectedProvince = provinces.get(position);
                updateCitySpinner();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        spinnerCity.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                List<String> cities = RegionData.getCities(selectedProvince);
                if (position < cities.size()) {
                    selectedCity = cities.get(position);
                    updateDistrictSpinner();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        spinnerDistrict.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                if (selectedProvince != null && selectedCity != null) {
                    List<String> districts = RegionData.getDistricts(selectedProvince, selectedCity);
                    if (position < districts.size()) {
                        selectedDistrict = districts.get(position);
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        type = getIntent().getStringExtra("type");
        addressId = getIntent().getLongExtra("addressId", 0);

        if ("edit".equals(type) && addressId > 0) {
            toolbar.setTitle("编辑地址");
            btnDelete.setVisibility(android.view.View.VISIBLE);
            loadAddressDetail();
        } else {
            toolbar.setTitle("新增地址");
            btnDelete.setVisibility(android.view.View.GONE);
        }

        btnSave.setOnClickListener(v -> saveAddress());
        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("确认删除")
                    .setMessage("确定要删除这个地址吗？")
                    .setPositiveButton("删除", (dialog, which) -> {
                        deleteAddress();
                    })
                    .setNegativeButton("取消", null)
                    .show();
        });
    }

    private void deleteAddress() {
        LocalStorage.deleteAddress(this, addressId);
        new Thread(() -> {
            try {
                com.newbee.mall.network.HttpClient.delete("/address/" + addressId);
            } catch (Exception ignored) {
            }
        }).start();
        finish();
    }

    private void updateCitySpinner() {
        if (selectedProvince == null)
            return;
        List<String> cities = RegionData.getCities(selectedProvince);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, cities);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCity.setAdapter(adapter);
        if (!cities.isEmpty())
            selectedCity = cities.get(0);
    }

    private void updateDistrictSpinner() {
        if (selectedProvince == null || selectedCity == null)
            return;
        List<String> districts = RegionData.getDistricts(selectedProvince, selectedCity);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                districts);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDistrict.setAdapter(adapter);
        if (!districts.isEmpty())
            selectedDistrict = districts.get(0);
    }

    private void loadAddressDetail() {
        new Thread(() -> {
            try {
                String json = com.newbee.mall.network.HttpClient.get("/address/" + addressId);
                com.newbee.mall.model.bean.ApiResponse<Address> resp = new Gson()
                        .fromJson(json, new TypeToken<com.newbee.mall.model.bean.ApiResponse<Address>>() {
                        }.getType());
                if (resp != null && resp.isSuccess() && resp.getData() != null) {
                    runOnUiThread(() -> fillForm(resp.getData()));
                    return;
                }
            } catch (Exception ignored) {
            }
            List<Address> list = LocalStorage.getAddresses(this);
            for (Address addr : list) {
                if (addr.getAddressId() == addressId) {
                    runOnUiThread(() -> fillForm(addr));
                    return;
                }
            }
        }).start();
    }

    private void fillForm(Address addr) {
        etName.setText(addr.getUserName());
        etPhone.setText(addr.getUserPhone());
        etDetail.setText(addr.getDetailAddress());
        cbDefault.setChecked(addr.isDefault());
    }

    private void saveAddress() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String detail = etDetail.getText().toString().trim();
        boolean isDefault = cbDefault.isChecked();

        if (!phone.matches("^1\\d{10}$")) {
            android.widget.Toast.makeText(this, "请输入正确的手机号（11位，1开头）", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }

        // 一次性处理：获取所有地址 → 修改 → 保存
        List<Address> all = LocalStorage.getAddresses(this);

        // 清除所有默认标记
        if (isDefault) {
            for (Address a : all)
                a.setDefaultFlag(0);
        }

        Address address;
        if ("edit".equals(type)) {
            address = null;
            for (Address a : all) {
                if (a.getAddressId() == addressId) {
                    address = a;
                    break;
                }
            }
            if (address == null) {
                address = new Address();
                address.setAddressId(addressId);
            }
            all.removeIf(a -> a.getAddressId() == addressId);
        } else {
            address = new Address();
            long maxId = 0;
            for (Address a : all)
                maxId = Math.max(maxId, a.getAddressId());
            address.setAddressId(maxId + 1);
        }

        address.setUserName(name);
        address.setUserPhone(phone);
        address.setProvinceName(selectedProvince != null ? selectedProvince : "");
        address.setCityName(selectedCity != null ? selectedCity : "");
        address.setRegionName(selectedDistrict != null ? selectedDistrict : "");
        address.setDetailAddress(detail);
        address.setDefaultFlag(isDefault ? 1 : 0);

        all.add(address);
        LocalStorage.saveAddresses(this, all);

        final String json = new Gson().toJson(address);
        new Thread(() -> {
            try {
                if ("add".equals(type)) {
                    com.newbee.mall.network.HttpClient.post("/address", json);
                } else {
                    com.newbee.mall.network.HttpClient.put("/address", json);
                }
            } catch (Exception ignored) {
            }
        }).start();

        finish();
    }
}
