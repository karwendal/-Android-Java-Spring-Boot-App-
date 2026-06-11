package com.newbee.mall.ui.login;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.newbee.mall.R;
import com.newbee.mall.util.Constants;
import com.newbee.mall.util.LocalUser;
import com.newbee.mall.util.MD5Utils;
import com.newbee.mall.util.SPUtils;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword, etUsername1, etPassword1, etVerify;
    private View layoutLogin, layoutRegister;
    private Button btnSubmit;
    private TextView tvToggle;
    private boolean isLoginMode = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        com.newbee.mall.widget.SimpleToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("登录");
        toolbar.setOnBackClickListener(() -> finish());

        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        etUsername1 = findViewById(R.id.et_username1);
        etPassword1 = findViewById(R.id.et_password1);
        etVerify = findViewById(R.id.et_verify);
        layoutLogin = findViewById(R.id.layout_login);
        layoutRegister = findViewById(R.id.layout_register);
        btnSubmit = findViewById(R.id.btn_submit);
        tvToggle = findViewById(R.id.tv_toggle);

        updateUI();

        tvToggle.setOnClickListener(v -> {
            isLoginMode = !isLoginMode;
            updateUI();
        });

        btnSubmit.setOnClickListener(v -> {
            if (isLoginMode) {
                doLogin();
            } else {
                doRegister();
            }
        });
    }

    private void updateUI() {
        if (isLoginMode) {
            layoutLogin.setVisibility(View.VISIBLE);
            layoutRegister.setVisibility(View.GONE);
            btnSubmit.setText("登录");
            tvToggle.setText("立即注册");
        } else {
            layoutLogin.setVisibility(View.GONE);
            layoutRegister.setVisibility(View.VISIBLE);
            btnSubmit.setText("注册");
            tvToggle.setText("已有登录账号");
        }
    }

    private void doLogin() {
        final String username = etUsername.getText().toString().trim();
        final String password = etPassword.getText().toString().trim();
        String verify = etVerify.getText().toString().trim();

        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "请输入用户名和密码", Toast.LENGTH_SHORT).show();
            return;
        }

        // 先尝试本地登录（Demo 模式不破坏已有功能）
        String passwordMd5 = MD5Utils.md5(password);
        if (LocalUser.login(this, username, passwordMd5)) {
            SPUtils.putString(this, Constants.KEY_LOGIN_NAME, username);
            String mockToken = "token_" + username + "_" + System.currentTimeMillis();
            SPUtils.putString(this, Constants.KEY_TOKEN, mockToken);
            Toast.makeText(this, "登录成功", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
            return;
        }

        // 本地登录失败 → 使用 HttpURLConnection 调用实训 API 登录
        Toast.makeText(this, "正在连接服务器...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            try {
                String json = "{\"loginName\":\"" + username + "\",\"passwordMd5\":\"" + passwordMd5 + "\"}";
                String result = com.newbee.mall.network.HttpClient.post("/user/login", json);

                // 解析 JSON
                org.json.JSONObject obj = new org.json.JSONObject(result);
                if (obj.getInt("resultCode") == 200) {
                    String token = obj.getString("data");
                    // 保存 token 到 SharedPreferences("info") — 实训要求
                    getSharedPreferences(Constants.SP_INFO, MODE_PRIVATE)
                            .edit().putString(Constants.KEY_TOKEN, token).apply();
                    // 保存登录名
                    getSharedPreferences(Constants.SP_INFO, MODE_PRIVATE)
                            .edit().putString(Constants.KEY_LOGIN_NAME, username).apply();

                    runOnUiThread(() -> {
                        Toast.makeText(this, "登录成功", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    });
                } else {
                    String msg = obj.optString("message", "登录失败");
                    runOnUiThread(() ->
                            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show());
                }
            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "网络错误: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void doRegister() {
        String username = etUsername1.getText().toString().trim();
        String password = etPassword1.getText().toString().trim();

        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "请输入用户名和密码", Toast.LENGTH_SHORT).show();
            return;
        }

        String passwordMd5 = MD5Utils.md5(password);

        // 使用 HttpURLConnection 调用实训 API 注册
        Toast.makeText(this, "正在注册...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            try {
                String json = "{\"loginName\":\"" + username + "\",\"password\":\"" + password + "\"}";
                String result = com.newbee.mall.network.HttpClient.post("/user/register", json);

                org.json.JSONObject obj = new org.json.JSONObject(result);
                if (obj.getInt("resultCode") == 200) {
                    runOnUiThread(() -> {
                        Toast.makeText(this, "注册成功，请登录", Toast.LENGTH_SHORT).show();
                        etUsername.setText(username);
                        etPassword.setText(password);
                        isLoginMode = true;
                        updateUI();
                    });
                } else {
                    String msg = obj.optString("message", "注册失败");
                    runOnUiThread(() -> Toast.makeText(this, msg, Toast.LENGTH_SHORT).show());
                }
            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "网络错误: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    /** 注册成功后的统一处理 */
    private void onRegisterSuccess(String username, String password) {
        Toast.makeText(this, "注册成功，请登录", Toast.LENGTH_SHORT).show();
        // 自动填充登录表单
        etUsername.setText(username);
        etPassword.setText(password);
        isLoginMode = true;
        updateUI();
    }

    // 内部类，用于登录请求
    static class LoginRequest {
        String loginName;
        String passwordMd5;

        LoginRequest(String loginName, String passwordMd5) {
            this.loginName = loginName;
            this.passwordMd5 = passwordMd5;
        }
    }
}
