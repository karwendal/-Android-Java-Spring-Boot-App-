package com.newbee.mall.ui.user;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.newbee.mall.R;
import com.newbee.mall.ui.about.AboutActivity;
import com.newbee.mall.ui.address.list.AddressActivity;
import com.newbee.mall.ui.order.list.OrderActivity;
import com.newbee.mall.ui.setting.SettingActivity;
import com.newbee.mall.util.Constants;
import com.newbee.mall.util.MD5Utils;
import com.newbee.mall.util.SPUtils;

public class UserFragment extends Fragment {

    private View layoutUserInfo;
    private TextView tvNickname, tvLoginName, tvSignature;
    private View layoutMyOrders, layoutAccount, layoutAddress, layoutAbout;

    private View layoutLoginForm;
    private EditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvToRegister;

    private View layoutRegisterForm;
    private EditText etRegUsername, etRegPassword;
    private Button btnRegister;
    private TextView tvToLogin;

    private boolean isLoginMode = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_user, container, false);

        // 已登录区域
        layoutUserInfo = root.findViewById(R.id.layout_user_info_section);
        tvNickname = root.findViewById(R.id.tv_nickname);
        tvLoginName = root.findViewById(R.id.tv_login_name);
        tvSignature = root.findViewById(R.id.tv_signature);
        layoutMyOrders = root.findViewById(R.id.layout_my_orders);
        layoutAccount = root.findViewById(R.id.layout_account);
        layoutAddress = root.findViewById(R.id.layout_address);
        layoutAbout = root.findViewById(R.id.layout_about);

        // 登录表单
        layoutLoginForm = root.findViewById(R.id.layout_login_form);
        etUsername = root.findViewById(R.id.et_username);
        etPassword = root.findViewById(R.id.et_password);
        btnLogin = root.findViewById(R.id.btn_login);
        tvToRegister = root.findViewById(R.id.tv_to_register);

        // 注册表单
        layoutRegisterForm = root.findViewById(R.id.layout_register_form);
        etRegUsername = root.findViewById(R.id.et_reg_username);
        etRegPassword = root.findViewById(R.id.et_reg_password);
        btnRegister = root.findViewById(R.id.btn_register);
        tvToLogin = root.findViewById(R.id.tv_to_login);

        // 菜单点击
        layoutMyOrders.setOnClickListener(v -> startActivity(new Intent(getContext(), OrderActivity.class)));
        layoutAccount.setOnClickListener(v -> startActivity(new Intent(getContext(), SettingActivity.class)));
        layoutAddress.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), AddressActivity.class);
            intent.putExtra("from", "mine");
            startActivity(intent);
        });
        layoutAbout.setOnClickListener(v -> startActivity(new Intent(getContext(), AboutActivity.class)));

        // 切换登录/注册
        tvToRegister.setOnClickListener(v -> {
            isLoginMode = false;
            updateFormVisibility();
        });
        tvToLogin.setOnClickListener(v -> {
            isLoginMode = true;
            updateFormVisibility();
        });

        btnLogin.setOnClickListener(v -> doLogin());

        Button btnAdmin = root.findViewById(R.id.btn_admin_login);
        btnAdmin.setOnClickListener(v -> {
            // 服务器不可用时，使用 Demo 模式直接登录
            SPUtils.putString(requireContext(), Constants.KEY_TOKEN, "demo_admin_token_" + System.currentTimeMillis());
            Toast.makeText(getContext(), "Demo 管理员登录成功", Toast.LENGTH_SHORT).show();
            checkLoginState();
            startActivity(new Intent(getContext(), SettingActivity.class));
        });

        btnRegister.setOnClickListener(v -> doRegister());

        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        checkLoginState();
    }

    @Override
    public void onResume() {
        super.onResume();
        checkLoginState();
    }

    private void checkLoginState() {
        String token = SPUtils.getString(requireContext(), Constants.KEY_TOKEN);
        if (!TextUtils.isEmpty(token)) {
            layoutUserInfo.setVisibility(View.VISIBLE);
            layoutLoginForm.setVisibility(View.GONE);
            layoutRegisterForm.setVisibility(View.GONE);
            loadUserInfo();
        } else {
            layoutUserInfo.setVisibility(View.GONE);
            isLoginMode = true;
            updateFormVisibility();
        }
    }

    private void updateFormVisibility() {
        layoutLoginForm.setVisibility(isLoginMode ? View.VISIBLE : View.GONE);
        layoutRegisterForm.setVisibility(isLoginMode ? View.GONE : View.VISIBLE);
    }

    private void loadUserInfo() {
        // 从本地读取昵称和个性签名（不显示登录名）
        String nickname = SPUtils.getString(requireContext(), Constants.KEY_NICKNAME);
        String signature = SPUtils.getString(requireContext(), Constants.KEY_SIGNATURE);

        tvNickname.setText("昵称：" + (nickname != null && !nickname.isEmpty() ? nickname : "未设置"));
        tvSignature.setText("个性签名：" + (signature != null && !signature.isEmpty() ? signature : "未设置"));
    }

    private void doLogin() {
        final String username = etUsername.getText().toString().trim();
        final String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            Toast.makeText(getContext(), "请输入用户名和密码", Toast.LENGTH_SHORT).show();
            return;
        }

        String passwordMd5 = MD5Utils.md5(password);

        // 检查 UserAccount 数组对象中的账号和密码是否匹配
        if (!com.newbee.mall.util.LocalUser.login(requireContext(), username, passwordMd5)) {
            Toast.makeText(getContext(), "用户名或密码错误，请先注册", Toast.LENGTH_SHORT).show();
            return;
        }

        // 登录成功，生成 token 并跳转
        String mockToken = "token_" + username + "_" + System.currentTimeMillis();
        SPUtils.putString(requireContext(), Constants.KEY_TOKEN, mockToken);
        Toast.makeText(getContext(), "登录成功", Toast.LENGTH_SHORT).show();
        checkLoginState();
        startActivity(new Intent(getContext(), SettingActivity.class));
    }

    private void doRegister() {
        final String username = etRegUsername.getText().toString().trim();
        final String password = etRegPassword.getText().toString().trim();

        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            Toast.makeText(getContext(), "请输入用户名和密码", Toast.LENGTH_SHORT).show();
            return;
        }

        String passwordMd5 = MD5Utils.md5(password);

        // 将账号密码添加到 UserAccount 数组对象
        if (!com.newbee.mall.util.LocalUser.register(requireContext(), username, passwordMd5)) {
            Toast.makeText(getContext(), "用户名已存在", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(getContext(), "注册成功", Toast.LENGTH_SHORT).show();
        isLoginMode = true;
        updateFormVisibility();
    }
}
