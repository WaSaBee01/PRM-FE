package com.example.myapplication.ui.product;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.common.CartManager;
import com.example.myapplication.models.Product;
import com.example.myapplication.network.ApiClient;
import com.example.myapplication.network.ApiService;

import java.text.NumberFormat;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductDetailActivity extends AppCompatActivity {
    private ImageView imgProduct;
    private TextView tvName, tvDescription, tvPrice, tvCategory, tvStock, tvQuantity;
    private AppCompatButton btnDecrease, btnIncrease, btnAddToCart;
    private ProgressBar progressBar;

    private Product product;
    private int quantity = 1;
    private String productId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        // Get product ID from intent
        productId = getIntent().getStringExtra("product_id");
        if (productId == null) {
            Toast.makeText(this, "Lỗi: Không tìm thấy sản phẩm", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // Initialize Views
        initViews();

        // Setup Listeners
        setupListeners();

        // Load product details
        loadProductDetails();
    }

    private void initViews() {
        imgProduct = findViewById(R.id.imgProduct);
        tvName = findViewById(R.id.tvName);
        tvDescription = findViewById(R.id.tvDescription);
        tvPrice = findViewById(R.id.tvPrice);
        tvCategory = findViewById(R.id.tvCategory);
        tvStock = findViewById(R.id.tvStock);
        tvQuantity = findViewById(R.id.tvQuantity);
        btnDecrease = findViewById(R.id.btnDecrease);
        btnIncrease = findViewById(R.id.btnIncrease);
        btnAddToCart = findViewById(R.id.btnAddToCart);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupListeners() {
        // Decrease quantity
        btnDecrease.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                updateQuantityDisplay();
            }
        });

        // Increase quantity
        btnIncrease.setOnClickListener(v -> {
            if (product != null && quantity < product.getCountInStock()) {
                quantity++;
                updateQuantityDisplay();
            } else {
                Toast.makeText(this, "Không đủ hàng trong kho", Toast.LENGTH_SHORT).show();
            }
        });

        // Add to cart
        btnAddToCart.setOnClickListener(v -> addToCart());
    }

    private void loadProductDetails() {
        showLoading(true);

        ApiService api = ApiClient.get(this).create(ApiService.class);
        Call<Product> call = api.getProductById(productId);

        call.enqueue(new Callback<Product>() {
            @Override
            public void onResponse(@NonNull Call<Product> call, @NonNull Response<Product> response) {
                showLoading(false);

                if (response.isSuccessful() && response.body() != null) {
                    product = response.body();
                    displayProduct();
                } else {
                    Toast.makeText(ProductDetailActivity.this,
                            "Không thể tải thông tin sản phẩm", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Product> call, @NonNull Throwable t) {
                showLoading(false);
                Toast.makeText(ProductDetailActivity.this,
                        "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void displayProduct() {
        // Product name
        tvName.setText(product.getName());

        // Description
        tvDescription.setText(product.getDescription());

        // Price
        NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
        String priceText = formatter.format(product.getPrice()) + "đ";
        tvPrice.setText(priceText);

        // Category
        String category = product.getCategory();
        if (category != null && !category.isEmpty()) {
            tvCategory.setText(category.toUpperCase());
            tvCategory.setVisibility(View.VISIBLE);
        } else {
            tvCategory.setVisibility(View.GONE);
        }

        // Stock
        int stock = product.getCountInStock();
        if (stock > 0) {
            tvStock.setText("Còn " + stock + " sản phẩm");
            tvStock.setTextColor(getResources().getColor(stock > 20 ?
                    android.R.color.holo_green_dark : android.R.color.holo_orange_dark));
            btnAddToCart.setEnabled(true);
        } else {
            tvStock.setText("Hết hàng");
            tvStock.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            btnAddToCart.setEnabled(false);
            btnAddToCart.setAlpha(0.5f);
        }

        // Load image
        Glide.with(this)
                .load(product.getImageUrl())
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .centerCrop()
                .into(imgProduct);
    }

    private void updateQuantityDisplay() {
        tvQuantity.setText(String.valueOf(quantity));
    }

    private void addToCart() {
        if (product == null) return;
        CartManager
                .get(this)
                .add(product.get_id(), product.getName(), product.getImageUrl(), product.getPrice(), quantity);

        Toast.makeText(this, "Đã thêm vào giỏ hàng", Toast.LENGTH_SHORT).show();
        finish();
    }


    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }
}