package com.newbee.mall.ui.setting;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.newbee.mall.R;
import com.newbee.mall.model.bean.UserAccount;
import com.newbee.mall.util.Constants;
import com.newbee.mall.util.LocalUser;
import com.newbee.mall.util.SPUtils;

import java.util.List;

public class SettingActivity extends AppCompatActivity {

    private EditText etNickName, etSign;
    private MaterialButton btnSave, btnLogout;
    private MaterialButton btnUserManage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting);

        // 设置标题栏
        com.newbee.mall.widget.SimpleToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("账号管理");
        toolbar.setOnBackClickListener(() -> finish());

        etNickName = findViewById(R.id.et_nickname);
        etSign = findViewById(R.id.et_sign);
        btnSave = findViewById(R.id.btn_save);
        btnLogout = findViewById(R.id.btn_logout);
        btnUserManage = findViewById(R.id.btn_user_manage);

        // 从本地加载昵称和个性签名
        loadLocalUserInfo();

        btnSave.setOnClickListener(v -> saveSettings());
        btnLogout.setOnClickListener(v -> logout());

        // 根据当前登录用户角色显示/隐藏"用户管理"按钮
        String token = SPUtils.getString(this, Constants.KEY_TOKEN);
        if (token != null && token.startsWith(Constants.ADMIN_TOKEN_PREFIX)) {
            btnUserManage.setVisibility(android.view.View.VISIBLE);
            btnUserManage.setOnClickListener(v -> showUserManageDialog());
        } else {
            btnUserManage.setVisibility(android.view.View.GONE);
        }
    }

    /** 从本地加载用户信息 */
    private void loadLocalUserInfo() {
        String nickname = SPUtils.getString(this, Constants.KEY_NICKNAME);
        String signature = SPUtils.getString(this, Constants.KEY_SIGNATURE);
        if (nickname != null && !nickname.isEmpty()) {
            etNickName.setText(nickname);
        }
        if (signature != null && !signature.isEmpty()) {
            etSign.setText(signature);
        }
    }

    /** 保存昵称和个性签名到本地 */
    private void saveSettings() {
        String nickname = etNickName.getText().toString().trim();
        String signature = etSign.getText().toString().trim();

        SPUtils.putString(this, Constants.KEY_NICKNAME, nickname);
        SPUtils.putString(this, Constants.KEY_SIGNATURE, signature);

        Toast.makeText(this, "保存成功", Toast.LENGTH_SHORT).show();
    }

    /** 显示用户管理对话框 */
    private void showUserManageDialog() {
        List<UserAccount> users = LocalUser.getAllUsers(this);
        if (users.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("用户管理").setMessage("暂无注册用户")
                    .setPositiveButton("确定", null).show();
            return;
        }
        String[] usernames = new String[users.size()];
        for (int i = 0; i < users.size(); i++) {
            usernames[i] = users.get(i).getUsername();
        }
        new AlertDialog.Builder(this)
                .setTitle("用户管理（共" + users.size() + "个账号）")
                .setItems(usernames, (dialog, which) -> {
                    String targetUser = usernames[which];
                    new AlertDialog.Builder(this)
                            .setTitle("删除账号")
                            .setMessage("确定要删除用户 \"" + targetUser + "\" 吗？")
                            .setPositiveButton("删除", (dialog2, which2) -> {
                                LocalUser.deleteUser(this, targetUser);
                                showUserManageDialog();
                            })
                            .setNegativeButton("取消", null).show();
                })
                .setPositiveButton("关闭", null).show();
    }

    private void logout() {
        SPUtils.putString(this, Constants.KEY_TOKEN, "");
        Toast.makeText(this, "已退出登录", Toast.LENGTH_SHORT).show();
        finish();
    }
}
