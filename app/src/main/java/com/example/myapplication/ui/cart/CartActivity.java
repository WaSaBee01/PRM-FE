package com.example.myapplication.ui.cart;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.common.CartManager;
import com.example.myapplication.common.SessionManager;
import com.example.myapplication.models.CartItem;
import com.example.myapplication.network.ApiClient;
import com.example.myapplication.network.ApiService;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class CartActivity extends AppCompatActivity implements CartAdapter.OnCartAction {

    private RecyclerView rv;
    private CartAdapter adapter;
    private TextView tvItemsPrice, tvShipping, tvTotal, btnCheckout, btnEmpty;
    private ProgressBar progress;

    private static final double SHIPPING_FEE_DEFAULT = 0;
    private final NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

    private ApiService api;
    private SessionManager session;
    private CartManager cart;

    private final Set<String> selectedIds = new HashSet<>();
    private static final int REQ_CHECKOUT = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        api = ApiClient.get(this).create(ApiService.class);
        session = new SessionManager(this);
        cart = CartManager.get(this);

        rv = findViewById(R.id.recyclerCart);
        tvItemsPrice = findViewById(R.id.tvItemsPrice);
        tvShipping = findViewById(R.id.tvShipping);
        tvTotal = findViewById(R.id.tvTotal);
        btnCheckout = findViewById(R.id.btnCheckout);
        btnEmpty = findViewById(R.id.btnEmpty);
        progress = findViewById(R.id.progress);

        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter(this, cart.getItems(), this);
        rv.setAdapter(adapter);

        selectedIds.clear();

        btnEmpty.setOnClickListener(v -> {
            cart.clear();
            adapter.setItems(cart.getItems());
            selectedIds.clear();
            updateTotals();
        });

        btnCheckout.setOnClickListener(v -> openCheckout());
        updateTotals();
    }

    private void updateTotals() {
        double itemsPrice = 0;
        for (CartItem it : cart.getItems()) {
            if (selectedIds.contains(it.getProductId())) {
                itemsPrice += it.getLineTotal();
            }
        }
        double shipping = SHIPPING_FEE_DEFAULT;
        double total = itemsPrice + shipping;

        tvItemsPrice.setText(nf.format(itemsPrice));
        tvShipping.setText(nf.format(shipping));
        tvTotal.setText(nf.format(total));

        boolean hasSelected = !selectedIds.isEmpty();
        btnCheckout.setEnabled(hasSelected);
        btnEmpty.setEnabled(!cart.getItems().isEmpty());
    }

    private void openCheckout() {
        Intent i = new Intent(this, CheckoutActivity.class);
        i.putStringArrayListExtra("selected_ids", new ArrayList<>(selectedIds));
        startActivityForResult(i, REQ_CHECKOUT);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_CHECKOUT && resultCode == RESULT_OK) {
            adapter.setItems(cart.getItems());
            selectedIds.clear();
            updateTotals();
        }
    }

    @Override
    public void onQtyChanged(String productId, int newQty) {
        cart.updateQty(productId, newQty);
        updateTotals();
    }

    @Override
    public void onRemove(String productId) {
        cart.remove(productId);
        adapter.setItems(cart.getItems());
        selectedIds.remove(productId);
        updateTotals();
    }

    @Override
    public void onSelectionChanged(String productId, boolean selected) {
        if (selected) selectedIds.add(productId);
        else selectedIds.remove(productId);
        updateTotals();
    }
}
