package com.dejaivu.app.ui.main.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.dejaivu.app.R;
import com.dejaivu.app.data.model.Category;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.VH> {
    public interface OnClick { void onClick(Category c); }
    public interface OnLongClick { void onLongClick(Category c); }

    private final List<Category> all = new ArrayList<>();
    private final List<Category> shown = new ArrayList<>();
    private final OnClick onClick;
    private final OnLongClick onLongClick;

    public CategoryAdapter(OnClick onClick) {
        this.onClick = onClick; this.onLongClick = null;
    }
    public CategoryAdapter(OnClick onClick, OnLongClick onLongClick) {
        this.onClick = onClick; this.onLongClick = onLongClick;
    }

    public void submit(List<Category> items) {
        all.clear();
        if (items != null) all.addAll(items);
        filter("");
    }

    public void filter(String q) {
        shown.clear();
        if (q == null || q.trim().isEmpty()) {
            shown.addAll(all);
        } else {
            String qq = q.toLowerCase(Locale.getDefault());
            for (Category c : all) {
                String name = c.name != null ? c.name : "";
                if (name.toLowerCase(Locale.getDefault()).contains(qq)) {
                    shown.add(c);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        Category c = shown.get(position);
        h.tvName.setText(c.name != null ? c.name : "");
        h.itemView.setOnClickListener(v -> { if (onClick != null) onClick.onClick(c); });
        h.itemView.setOnLongClickListener(v -> { if (onLongClick != null) { onLongClick.onLongClick(c); return true; } return false; });
    }

    @Override public int getItemCount() { return shown.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName; ImageView ivIcon;
        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            ivIcon = itemView.findViewById(R.id.ivIcon);
        }
    }
}
