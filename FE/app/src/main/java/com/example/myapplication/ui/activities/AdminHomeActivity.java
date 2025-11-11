package com.example.myapplication.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.ui.cart.CartActivity;
import com.example.myapplication.ui.orders.OrderDetailsActivity;
import com.example.myapplication.ui.product.ProductListActivity;


public class AdminHomeActivity extends AppCompatActivity {

    Button btnManageProducts, btnManageOrders, btnViewCart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_home);

        btnManageProducts = findViewById(R.id.btnManageProducts);
        btnManageOrders = findViewById(R.id.btnManageOrders);
        btnViewCart = findViewById(R.id.btnViewCart);

        btnManageProducts.setOnClickListener(v ->
                startActivity(new Intent(this, ProductListActivity.class)));

        btnManageOrders.setOnClickListener(v ->
                startActivity(new Intent(this, OrderDetailsActivity.class)));

        btnViewCart.setOnClickListener(v ->
                startActivity(new Intent(this, CartActivity.class)));
    }
}
