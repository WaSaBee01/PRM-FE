package com.example.myapplication.ui.product;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.models.Product;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductListAdapter extends RecyclerView.Adapter<ProductListAdapter.ViewHolder> {
    private List<Product> products = new ArrayList<>();
    private final Context context;
    private OnProductClickListener listener;

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    public ProductListAdapter(Context context) {
        this.context = context;
    }

    public void setOnProductClickListener(OnProductClickListener listener) {
        this.listener = listener;
    }

    public void setProducts(List<Product> products) {
        this.products = products != null ? products : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = products.get(position);
        holder.bind(product);
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imgProduct;
        private final TextView tvName;
        private final TextView tvDescription;
        private final TextView tvPrice;
        private final TextView tvCategory;
        private final TextView tvStock;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            tvName = itemView.findViewById(R.id.tvName);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvStock = itemView.findViewById(R.id.tvStock);

            itemView.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    Product product = products.get(pos);
                    listener.onProductClick(product);
                }
            });
        }

        public void bind(Product product) {
            tvName.setText(product.getName());

            tvDescription.setText(product.getDescription());

            NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
            String priceText = formatter.format(product.getPrice()) + "đ";
            tvPrice.setText(priceText);

            String category = product.getCategory();
            if (category != null && !category.isEmpty()) {
                tvCategory.setText(category.toUpperCase());
                tvCategory.setVisibility(View.VISIBLE);
            } else {
                tvCategory.setVisibility(View.GONE);
            }

            int stock = product.getCountInStock();
            tvStock.setText("Còn " + stock);

            if (stock > 20) {
                tvStock.setBackgroundResource(R.drawable.badge_stock);
            } else if (stock > 0) {
                tvStock.setBackgroundResource(R.drawable.badge_stock_low);
            } else {
                tvStock.setBackgroundResource(R.drawable.badge_stock_out);
                tvStock.setText("Hết hàng");
            }

            Glide.with(context)
                    .load(product.getImageUrl())
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .error(R.drawable.ic_launcher_foreground)
                    .centerCrop()
                    .into(imgProduct);
        }
    }
}