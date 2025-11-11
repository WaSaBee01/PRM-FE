package com.example.myapplication.ui.cart;

import android.content.Context;
import android.view.*;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.CheckBox;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.models.CartItem;

import java.text.NumberFormat;
import java.util.*;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.VH> {
    public interface OnCartAction {
        void onQtyChanged(String productId, int newQty);
        void onRemove(String productId);
        void onSelectionChanged(String productId, boolean selected); // đã có
    }

    private final Context ctx;
    private final OnCartAction cb;
    private final NumberFormat nf = NumberFormat.getCurrencyInstance(new java.util.Locale("vi","VN"));
    private List<CartItem> items;

    // MẶC ĐỊNH: không chọn gì
    private final Set<String> selectedIds = new HashSet<>();

    public CartAdapter(Context ctx, List<CartItem> items, OnCartAction cb) {
        this.ctx = ctx;
        this.cb = cb;
        setItems(items);
    }

    public void setItems(List<CartItem> items){
        this.items = (items != null) ? items : new ArrayList<>();
        selectedIds.clear();
        notifyDataSetChanged();
    }

    public Set<String> getSelectedIds() { return new HashSet<>(selectedIds); }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(ctx).inflate(R.layout.item_cart, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        CartItem it = items.get(position);

        h.tvName.setText(it.getName());
        h.tvPrice.setText(nf.format(it.getPrice()));
        h.tvLine.setText(nf.format(it.getLineTotal()));
        h.tvQty.setText(String.valueOf(it.getQty()));

        Glide.with(ctx).load(it.getImageUrl())
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .centerCrop().into(h.img);

        boolean checked = selectedIds.contains(it.getProductId());
        h.cbSelect.setOnCheckedChangeListener(null);
        h.cbSelect.setChecked(checked);
        h.cbSelect.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) selectedIds.add(it.getProductId());
            else selectedIds.remove(it.getProductId());
            if (cb != null) cb.onSelectionChanged(it.getProductId(), isChecked);
        });

        h.btnDec.setOnClickListener(v -> {
            int q = Math.max(1, it.getQty() - 1);
            it.setQty(q);
            h.tvQty.setText(String.valueOf(q));
            h.tvLine.setText(nf.format(it.getLineTotal()));
            if (cb != null) cb.onQtyChanged(it.getProductId(), q);
        });

        h.btnInc.setOnClickListener(v -> {
            int q = it.getQty() + 1;
            it.setQty(q);
            h.tvQty.setText(String.valueOf(q));
            h.tvLine.setText(nf.format(it.getLineTotal()));
            if (cb != null) cb.onQtyChanged(it.getProductId(), q);
        });

        h.btnRemove.setOnClickListener(v -> {
            selectedIds.remove(it.getProductId());
            if (cb != null) cb.onRemove(it.getProductId());
        });
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        CheckBox cbSelect;
        ImageView img; TextView tvName, tvPrice, tvQty, tvLine;
        ImageButton btnDec, btnInc, btnRemove;
        VH(@NonNull View v){
            super(v);
            cbSelect = v.findViewById(R.id.cbSelect);
            img = v.findViewById(R.id.img);
            tvName = v.findViewById(R.id.tvName);
            tvPrice = v.findViewById(R.id.tvPrice);
            tvQty = v.findViewById(R.id.tvQty);
            tvLine = v.findViewById(R.id.tvLine);
            btnDec = v.findViewById(R.id.btnDec);
            btnInc = v.findViewById(R.id.btnInc);
            btnRemove = v.findViewById(R.id.btnRemove);
        }
    }
}
