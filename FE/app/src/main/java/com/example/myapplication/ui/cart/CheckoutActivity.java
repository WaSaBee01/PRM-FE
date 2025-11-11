package com.example.myapplication.ui.cart;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.common.CartManager;
import com.example.myapplication.common.SessionManager;
import com.example.myapplication.models.CartItem;
import com.example.myapplication.network.ApiClient;
import com.example.myapplication.network.ApiService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CheckoutActivity extends AppCompatActivity {

    private EditText edtName, edtAddress, edtCity, edtPhone;
    private View btnPlaceOrder;
    private ProgressBar progress;

    private ApiService api;
    private SessionManager session;
    private CartManager cart;

    private Set<String> selectedIds = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        api = ApiClient.get(this).create(ApiService.class);
        session = new SessionManager(this);
        cart = CartManager.get(this);

        edtName = findViewById(R.id.edtName);
        edtAddress = findViewById(R.id.edtAddress);
        edtCity = findViewById(R.id.edtCity);
        edtPhone = findViewById(R.id.edtPhone);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);
        progress = findViewById(R.id.progress);

        ArrayList<String> ids = getIntent().getStringArrayListExtra("selected_ids");
        if (ids != null) selectedIds = new HashSet<>(ids);

        btnPlaceOrder.setOnClickListener(v -> placeOrder());
    }

    private void placeOrder() {
        if (cart.getItems().isEmpty()) {
            Toast.makeText(this, "Giỏ hàng trống", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedIds.isEmpty()) {
            Toast.makeText(this, "Chọn ít nhất 1 sản phẩm để đặt hàng", Toast.LENGTH_SHORT).show();
            return;
        }

        String name = edtName.getText().toString().trim();
        String address = edtAddress.getText().toString().trim();
        String city = edtCity.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();

        if (name.isEmpty() || address.isEmpty() || city.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Nhập đủ thông tin giao hàng", Toast.LENGTH_SHORT).show();
            return;
        }

        // Tạo danh sách sản phẩm được chọn
        List<Map<String, Object>> orderItems = new ArrayList<>();
        for (CartItem it : cart.getItems()) {
            if (!selectedIds.contains(it.getProductId())) continue;
            Map<String, Object> m = new HashMap<>();
            m.put("product", it.getProductId());
            m.put("name", it.getName());
            m.put("imageUrl", it.getImageUrl());
            m.put("price", it.getPrice());
            m.put("qty", it.getQty());
            orderItems.add(m);
        }
        if (orderItems.isEmpty()) {
            Toast.makeText(this, "Không có sản phẩm được chọn", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> shippingAddress = new HashMap<>();
        shippingAddress.put("fullName", name);
        shippingAddress.put("address", address);
        shippingAddress.put("city", city);
        shippingAddress.put("phone", phone);

        Map<String, Object> body = new HashMap<>();
        body.put("orderItems", orderItems);
        body.put("shippingAddress", shippingAddress);
        body.put("shippingPrice", 0);

        btnPlaceOrder.setEnabled(false);
        progress.setVisibility(View.VISIBLE);

        String bearer = "Bearer " + session.getToken();
        api.createOrder(bearer, body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> res) {
                btnPlaceOrder.setEnabled(true);
                progress.setVisibility(View.GONE);
                if (res.isSuccessful()) {
                    cart.clear();
                    Toast.makeText(CheckoutActivity.this, "Đặt hàng thành công", Toast.LENGTH_SHORT).show();

                    // Gửi RESULT_OK để CartActivity reload
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(CheckoutActivity.this, "Tạo đơn thất bại", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                btnPlaceOrder.setEnabled(true);
                progress.setVisibility(View.GONE);
                Toast.makeText(CheckoutActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
