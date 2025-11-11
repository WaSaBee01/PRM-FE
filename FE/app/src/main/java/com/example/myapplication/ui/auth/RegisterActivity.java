package com.example.myapplication.ui.auth;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.myapplication.R;
import com.example.myapplication.network.ApiClient;
import com.example.myapplication.network.ApiService;
import com.google.android.material.textfield.TextInputEditText;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText edtName, edtEmail, edtPassword, edtConfirm;
    private View btnRegister;
    private ProgressBar progress;
    private TextView tvGoLogin;

    private ApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        api = ApiClient.get(this).create(ApiService.class);

        edtName     = findViewById(R.id.edtName);
        edtEmail    = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirm  = findViewById(R.id.edtConfirm);
        btnRegister = findViewById(R.id.btnRegister);
        progress    = findViewById(R.id.progress);
        tvGoLogin   = findViewById(R.id.tvGoLogin);

        btnRegister.setOnClickListener(v -> doRegister());
        tvGoLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void doRegister() {
        String name = String.valueOf(edtName.getText()).trim();
        String email = String.valueOf(edtEmail.getText()).trim();
        String pass = String.valueOf(edtPassword.getText()).trim();
        String confirm = String.valueOf(edtConfirm.getText()).trim();

        if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Nhập đủ Name, Email, Password", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!pass.equals(confirm)) {
            Toast.makeText(this, "Mật khẩu xác nhận không khớp", Toast.LENGTH_SHORT).show();
            return;
        }

        progress.setVisibility(View.VISIBLE);
        btnRegister.setEnabled(false);

        Map<String, String> body = new HashMap<>();
        body.put("name", name);
        body.put("email", email);
        body.put("password", pass);

        api.register(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> res) {
                progress.setVisibility(View.GONE);
                btnRegister.setEnabled(true);

                if (res.isSuccessful()) {
                    Toast.makeText(RegisterActivity.this, "Đăng ký thành công. Đăng nhập nhé!", Toast.LENGTH_SHORT).show();
                    // chuyển sang Login và prefill email
                    Intent i = new Intent(RegisterActivity.this, LoginActivity.class);
                    i.putExtra("email_prefill", email);
                    startActivity(i);
                    finish();
                } else {
                    // đọc message từ errorBody nếu backend trả { message: ... }
                    String msg = "Đăng ký thất bại";
                    try {
                        if (res.errorBody() != null) msg = res.errorBody().string();
                    } catch (IOException ignored) {}
                    Toast.makeText(RegisterActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                progress.setVisibility(View.GONE);
                btnRegister.setEnabled(true);
                Toast.makeText(RegisterActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
