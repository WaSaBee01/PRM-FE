package com.example.myapplication.ui.orders;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.common.SessionManager;
import com.example.myapplication.network.ApiClient;
import com.example.myapplication.network.ApiService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyOrdersActivity extends AppCompatActivity implements MyOrdersAdapter.OnOrderClick {

    private RecyclerView recyclerOrders;
    private ProgressBar progress;
    private LinearLayout emptyView;
    private SessionManager session;
    private ApiService api;
    private MyOrdersAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_orders);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        //
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerOrders = findViewById(R.id.recyclerOrders);
        progress       = findViewById(R.id.progress);
        emptyView      = findViewById(R.id.emptyView);

        session = new SessionManager(this);
        api     = ApiClient.get(this).create(ApiService.class);

        recyclerOrders.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MyOrdersAdapter(this);
        recyclerOrders.setAdapter(adapter);

        loadOrders();
    }

    private void loadOrders() {
        progress.setVisibility(View.VISIBLE);
        emptyView.setVisibility(View.GONE);
        adapter.setOrders(new ArrayList<>());

        String bearer = "Bearer " + session.getToken();
        api.getMyOrders(bearer).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> res) {
                progress.setVisibility(View.GONE);
                if (!res.isSuccessful() || res.body() == null) {
                    Toast.makeText(MyOrdersActivity.this, "Không thể tải đơn hàng", Toast.LENGTH_SHORT).show();
                    emptyView.setVisibility(View.VISIBLE);
                    return;
                }

                Map<String, Object> body = res.body();
                Object ordersObj = body.get("orders");
                if (ordersObj == null) ordersObj = body.get("data");
                if (ordersObj == null && body.get("result") instanceof Map) {
                    ordersObj = ((Map<?, ?>) body.get("result")).get("orders");
                }
                if (ordersObj instanceof List) {
                    List<Map<String, Object>> orders = (List<Map<String, Object>>) ordersObj;
                    if (orders.isEmpty()) {
                        emptyView.setVisibility(View.VISIBLE);
                    } else {
                        adapter.setOrders(orders);
                    }
                } else {
                    if (body instanceof List) {
                        adapter.setOrders((List<Map<String, Object>>) (Object) body);
                    } else {
                        emptyView.setVisibility(View.VISIBLE);
                        Toast.makeText(MyOrdersActivity.this, "Dữ liệu đơn hàng không hợp lệ", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                progress.setVisibility(View.GONE);
                emptyView.setVisibility(View.VISIBLE);
                Toast.makeText(MyOrdersActivity.this, "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onOrderClick(String orderId) {
        Intent i = new Intent(this, OrderDetailsActivity.class);
        i.putExtra("order_id", orderId);
        startActivity(i);
    }
}
