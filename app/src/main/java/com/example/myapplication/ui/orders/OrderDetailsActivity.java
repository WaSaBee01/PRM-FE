package com.example.myapplication.ui.orders;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.common.SessionManager;
import com.example.myapplication.network.ApiClient;
import com.example.myapplication.network.ApiService;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderDetailsActivity extends AppCompatActivity {

    private TextView tvOrderId, tvStatus, tvTotal, tvAddress, tvDate;
    private RecyclerView recyclerItems;
    private ProgressBar progress;
    private LinearLayout layoutContent;

    private ApiService api;
    private SessionManager session;
    private final NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_details);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        tvOrderId = findViewById(R.id.tvOrderId);
        tvStatus = findViewById(R.id.tvStatus);
        tvTotal = findViewById(R.id.tvTotal);
        tvAddress = findViewById(R.id.tvAddress);
        tvDate = findViewById(R.id.tvDate);
        recyclerItems = findViewById(R.id.recyclerItems);
        progress = findViewById(R.id.progress);
        layoutContent = findViewById(R.id.layoutContent);

        recyclerItems.setLayoutManager(new LinearLayoutManager(this));
        api = ApiClient.get(this).create(ApiService.class);
        session = new SessionManager(this);

        String orderId = getIntent().getStringExtra("order_id");
        if (orderId == null) {
            Toast.makeText(this, "Không tìm thấy ID đơn hàng", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadOrderDetails(orderId);
    }

    private void loadOrderDetails(String id) {
        progress.setVisibility(View.VISIBLE);
        layoutContent.setVisibility(View.GONE);

        String bearer = "Bearer " + session.getToken();
       api.getOrderById(bearer, id).enqueue(new Callback<Map<String , Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> res) {
                progress.setVisibility(View.GONE);
                if (res.isSuccessful() && res.body() != null) {
                    Map<String, Object> data = res.body();
                    Object orderObj = data.get("order") != null ? data.get("order") : data;
                    if (!(orderObj instanceof Map)) {
                        Toast.makeText(OrderDetailsActivity.this, "Dữ liệu đơn hàng không hợp lệ", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Map<String, Object> order = (Map<String, Object>) orderObj;
                    layoutContent.setVisibility(View.VISIBLE);

                    tvOrderId.setText("Mã đơn: " + safe(order.get("_id")));
                    tvStatus.setText("Trạng thái: " + safe(order.get("status")));

                    double total = 0;
                    try { total = Double.parseDouble(String.valueOf(order.get("totalPrice"))); } catch (Exception ignored) {}
                    tvTotal.setText("Tổng tiền: " + nf.format(total));

                    String created = safe(order.get("createdAt"));
                    try {
                        Date d = new Date(created);
                        tvDate.setText("Ngày tạo: " + sdf.format(d));
                    } catch (Exception e) {
                        tvDate.setText("Ngày tạo: " + created);
                    }

                    Object shipObj = order.get("shippingAddress");
                    if (shipObj instanceof Map) {
                        Map<String, Object> s = (Map<String, Object>) shipObj;
                        String addr = safe(s.get("fullName")) + " - "
                                + safe(s.get("address")) + ", "
                                + safe(s.get("city")) + " (" + safe(s.get("phone")) + ")";
                        tvAddress.setText(addr);
                    } else tvAddress.setText("Không có thông tin giao hàng");

                    Object itemsObj = order.get("orderItems");
                    if (itemsObj instanceof List) {
                        List<Map<String, Object>> items = (List<Map<String, Object>>) itemsObj;
                        recyclerItems.setAdapter(new OrderItemsAdapter(items));
                    } else {
                        Toast.makeText(OrderDetailsActivity.this, "Không có sản phẩm trong đơn này", Toast.LENGTH_SHORT).show();
                    }

                } else {
                    Toast.makeText(OrderDetailsActivity.this, "Không thể tải chi tiết đơn hàng", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                progress.setVisibility(View.GONE);
                Toast.makeText(OrderDetailsActivity.this, "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String safe(Object o) {
        return o == null ? "" : String.valueOf(o);
    }
}
