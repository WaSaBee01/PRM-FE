package com.example.myapplication.ui.orders;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MyOrdersAdapter extends RecyclerView.Adapter<MyOrdersAdapter.VH> {

    public interface OnOrderClick {
        void onOrderClick(String orderId);
    }

    private final List<Map<String, Object>> orders = new ArrayList<>();
    private final NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    private final OnOrderClick listener;

    public MyOrdersAdapter(OnOrderClick listener) {
        this.listener = listener;
    }

    public void setOrders(List<Map<String, Object>> data) {
        orders.clear();
        if (data != null) orders.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Map<String, Object> order = orders.get(pos);

        String id = String.valueOf(order.get("_id"));
        Object totalObj = order.get("totalPrice");
        double total = 0;
        if (totalObj instanceof Number) total = ((Number) totalObj).doubleValue();
        String status = String.valueOf(order.get("status"));
        String createdAt = String.valueOf(order.get("createdAt"));

        h.tvId.setText("Mã đơn: " + id);
        h.tvTotal.setText("Tổng tiền: " + nf.format(total));
        h.tvStatus.setText("Trạng thái: " + status);
        h.tvDate.setText("Ngày tạo: " + createdAt.substring(0, 10));

        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onOrderClick(id);
        });
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvId, tvTotal, tvStatus, tvDate;
        VH(@NonNull View v) {
            super(v);
            tvId = v.findViewById(R.id.tvId);
            tvTotal = v.findViewById(R.id.tvTotal);
            tvStatus = v.findViewById(R.id.tvStatus);
            tvDate = v.findViewById(R.id.tvDate);
        }
    }
}
