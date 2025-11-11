package com.example.myapplication.ui.auth;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.myapplication.R;
import com.example.myapplication.common.SessionManager;
import com.example.myapplication.network.ApiClient;
import com.example.myapplication.network.ApiService;
import com.example.myapplication.ui.product.ProductListActivity;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText edtEmail, edtPassword;
    private Button btnLogin;
    private TextView tvSignup, tvForgot;
    private ProgressBar progress;
    private CheckBox chkRemember;

    private ApiService api;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        api = ApiClient.get(this).create(ApiService.class);
        session = new SessionManager(this);

        if (session.isRemembered() && session.getToken() != null) {
            startActivity(new Intent(this, ProductListActivity.class));
            finish();
            return;
        }

        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvSignup = findViewById(R.id.tvSignup);
        tvForgot = findViewById(R.id.tvForgot);
        progress = findViewById(R.id.progress);
        chkRemember = findViewById(R.id.chkRemember);

        btnLogin.setOnClickListener(v -> doLogin());
        tvSignup.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class))
        );
        tvForgot.setOnClickListener(v ->
                Toast.makeText(this, "Forgot password (todo)", Toast.LENGTH_SHORT).show());
    }

    private void doLogin() {
        String email = String.valueOf(edtEmail.getText()).trim();
        String pass = String.valueOf(edtPassword.getText()).trim();
        boolean remember = chkRemember.isChecked();

        if (email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Nhập email và mật khẩu", Toast.LENGTH_SHORT).show();
            return;
        }

        progress.setVisibility(View.VISIBLE);
        btnLogin.setEnabled(false);

        Map<String, String> body = new HashMap<>();
        body.put("email", email);
        body.put("password", pass);

        api.login(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> res) {
                progress.setVisibility(View.GONE);
                btnLogin.setEnabled(true);

                if (res.isSuccessful() && res.body() != null) {
                    Object tokenObj = res.body().get("token");
                    Object userObj = res.body().get("user");

                    if (tokenObj instanceof String && userObj instanceof Map) {
                        String token = (String) tokenObj;
                        Map<String, Object> userMap = (Map<String, Object>) userObj;
                        String role = String.valueOf(userMap.get("role"));
                        String name = String.valueOf(userMap.get("name"));

                        session.saveToken(token, chkRemember.isChecked());
                        session.saveUserInfo(name, role);

                        Toast.makeText(LoginActivity.this, "Xin chào " + name, Toast.LENGTH_SHORT).show();

                        if ("admin".equalsIgnoreCase(role)) {
                            // 👉 Chuyển đến màn hình AdminHomeActivity
                            startActivity(new Intent(LoginActivity.this, com.example.myapplication.ui.activities.AdminHomeActivity.class));
                        } else {
                            // 👉 User bình thường
                            startActivity(new Intent(LoginActivity.this, ProductListActivity.class));
                        }

                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "Thiếu dữ liệu trả về từ server", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(LoginActivity.this, "Đăng nhập thất bại", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                progress.setVisibility(View.GONE);
                btnLogin.setEnabled(true);
                Toast.makeText(LoginActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
