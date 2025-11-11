package com.example.myapplication.ui.product;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.models.Product;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ManageProductsAdapter extends RecyclerView.Adapter<ManageProductsAdapter.VH> {

    public interface OnManageAction {
        void onEdit(Product p);
        void onDelete(Product p);
    }

    private final List<Product> items;
    private final OnManageAction cb;
    private final NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

    public ManageProductsAdapter(List<Product> items, OnManageAction cb) {
        this.items = items;
        this.cb = cb;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_manage_product, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Product p = items.get(pos);
        h.tvName.setText(p.getName());
        h.tvPrice.setText(nf.format(p.getPrice()));
        h.tvStock.setText("Tồn kho: " + p.getCountInStock());
        Glide.with(h.itemView.getContext())
                .load(p.getImageUrl())
                .placeholder(R.drawable.ic_launcher_foreground)
                .into(h.img);

        h.btnEdit.setOnClickListener(v -> { if (cb != null) cb.onEdit(p); });
        h.btnDelete.setOnClickListener(v -> { if (cb != null) cb.onDelete(p); });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView img;
        TextView tvName, tvPrice, tvStock;
        ImageButton btnEdit, btnDelete;

        VH(@NonNull View v) {
            super(v);
            img = v.findViewById(R.id.img);
            tvName = v.findViewById(R.id.tvName);
            tvPrice = v.findViewById(R.id.tvPrice);
            tvStock = v.findViewById(R.id.tvStock);
            btnEdit = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}
