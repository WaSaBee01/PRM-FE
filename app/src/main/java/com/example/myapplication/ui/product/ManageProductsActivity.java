package com.example.myapplication.ui.product;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.common.SessionManager;
import com.example.myapplication.models.Product;
import com.example.myapplication.network.ApiClient;
import com.example.myapplication.network.ApiService;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ManageProductsActivity extends AppCompatActivity implements ManageProductsAdapter.OnManageAction {

    private RecyclerView recycler;
    private ProgressBar progress;
    private FloatingActionButton btnAdd;

    private final List<Product> data = new ArrayList<>();
    private ManageProductsAdapter adapter;

    private ApiService api;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_products);

        // Toolbar + back
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null){
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        recycler = findViewById(R.id.recyclerProducts);
        progress = findViewById(R.id.progress);
        btnAdd   = findViewById(R.id.btnAdd);

        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ManageProductsAdapter(data, this);
        recycler.setAdapter(adapter);

        api = ApiClient.get(this).create(ApiService.class);
        session = new SessionManager(this);

        btnAdd.setOnClickListener(v -> showAddEditDialog(null));

        loadProducts();
    }

    private void loadProducts(){
        progress.setVisibility(View.VISIBLE);
        api.getProducts().enqueue(new Callback<List<Product>>() {
            @Override public void onResponse(Call<List<Product>> call, Response<List<Product>> res) {
                progress.setVisibility(View.GONE);
                data.clear();
                if (res.isSuccessful() && res.body()!=null) {
                    data.addAll(res.body());
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(ManageProductsActivity.this, "Không tải được danh sách", Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<List<Product>> call, Throwable t) {
                progress.setVisibility(View.GONE);
                Toast.makeText(ManageProductsActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ===== OnManageAction callbacks =====
    @Override
    public void onEdit(Product p) {
        showAddEditDialog(p);
    }

    @Override
    public void onDelete(Product p) {
        new AlertDialog.Builder(this)
                .setTitle("Xoá sản phẩm")
                .setMessage("Bạn chắc muốn xoá \"" + p.getName() + "\"?")
                .setPositiveButton("Xoá", (d,w) -> doDelete(p.getId()))
                .setNegativeButton("Huỷ", null).show();
    }

    private void showAddEditDialog(Product pEdit){
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_product_edit, null, false);
        EditText edtName = view.findViewById(R.id.edtName);
        EditText edtPrice = view.findViewById(R.id.edtPrice);
        EditText edtImage = view.findViewById(R.id.edtImage);
        EditText edtCategory = view.findViewById(R.id.edtCategory);
        EditText edtStock = view.findViewById(R.id.edtStock);
        EditText edtDesc = view.findViewById(R.id.edtDesc);

        boolean isEdit = (pEdit != null);
        if (isEdit){
            edtName.setText(pEdit.getName());
            edtPrice.setText(String.format(Locale.US,"%.0f", pEdit.getPrice()));
            edtImage.setText(pEdit.getImageUrl());
            edtCategory.setText(pEdit.getCategory());
            edtStock.setText(String.valueOf(pEdit.getCountInStock()));
            edtDesc.setText(pEdit.getDescription());
        }

        new AlertDialog.Builder(this)
                .setTitle(isEdit? "Sửa sản phẩm": "Thêm sản phẩm")
                .setView(view)
                .setPositiveButton(isEdit? "Lưu":"Tạo", (d,w)->{
                    String name = edtName.getText().toString().trim();
                    String priceStr = edtPrice.getText().toString().trim();
                    String imageUrl = edtImage.getText().toString().trim();
                    String category = edtCategory.getText().toString().trim();
                    String stockStr = edtStock.getText().toString().trim();
                    String desc = edtDesc.getText().toString().trim();

                    if (TextUtils.isEmpty(name) || TextUtils.isEmpty(priceStr) || TextUtils.isEmpty(stockStr)){
                        Toast.makeText(this, "Tên, giá và tồn kho là bắt buộc", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double price;
                    int stock;
                    try { price = Double.parseDouble(priceStr); } catch (Exception e){ price=0; }
                    try { stock = Integer.parseInt(stockStr); } catch (Exception e){ stock=0; }

                    Map<String,Object> body = new HashMap<>();
                    body.put("name", name);
                    body.put("price", price);
                    body.put("imageUrl", imageUrl);
                    body.put("category", category);
                    body.put("countInStock", stock);
                    body.put("description", desc);

                    if (isEdit) doUpdate(pEdit.getId(), body);
                    else doCreate(body);
                })
                .setNegativeButton("Huỷ", null)
                .show();
    }

    private String bearer(){
        return "Bearer " + session.getToken();
    }

    private void doCreate(Map<String,Object> body){
        progress.setVisibility(View.VISIBLE);
        api.adminCreateProduct(bearer(), body).enqueue(new Callback<Map<String, Object>>() {
            @Override public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> res) {
                progress.setVisibility(View.GONE);
                if (res.isSuccessful()){
                    Toast.makeText(ManageProductsActivity.this, "Tạo sản phẩm thành công", Toast.LENGTH_SHORT).show();
                    loadProducts();
                } else {
                    Toast.makeText(ManageProductsActivity.this, "Tạo thất bại", Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                progress.setVisibility(View.GONE);
                Toast.makeText(ManageProductsActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void doUpdate(String id, Map<String,Object> body){
        progress.setVisibility(View.VISIBLE);
        api.adminUpdateProduct(bearer(), id, body).enqueue(new Callback<Map<String, Object>>() {
            @Override public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> res) {
                progress.setVisibility(View.GONE);
                if (res.isSuccessful()){
                    Toast.makeText(ManageProductsActivity.this, "Đã cập nhật", Toast.LENGTH_SHORT).show();
                    loadProducts();
                } else {
                    Toast.makeText(ManageProductsActivity.this, "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                progress.setVisibility(View.GONE);
                Toast.makeText(ManageProductsActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void doDelete(String id){
        progress.setVisibility(View.VISIBLE);
        api.adminDeleteProduct(bearer(), id).enqueue(new Callback<Map<String, Object>>() {
            @Override public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> res) {
                progress.setVisibility(View.GONE);
                if (res.isSuccessful()){
                    Toast.makeText(ManageProductsActivity.this, "Đã xoá", Toast.LENGTH_SHORT).show();
                    loadProducts();
                } else {
                    Toast.makeText(ManageProductsActivity.this, "Xoá thất bại", Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                progress.setVisibility(View.GONE);
                Toast.makeText(ManageProductsActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
