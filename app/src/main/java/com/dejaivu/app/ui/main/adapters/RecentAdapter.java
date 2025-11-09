package com.dejaivu.app.ui.main.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.dejaivu.app.R;
import com.dejaivu.app.data.model.Item;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RecentAdapter extends RecyclerView.Adapter<RecentAdapter.VH> {
    public interface OnClick { void onClick(Item item); }
    public interface OnLongClick { void onLongClick(Item item); }
    private final List<Item> all = new ArrayList<>();
    private final List<Item> shown = new ArrayList<>();
    private final SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private final OnClick onClick;
    private final OnLongClick onLongClick;

    public RecentAdapter() { this.onClick = null; this.onLongClick = null; }
    public RecentAdapter(OnClick onClick) { this.onClick = onClick; this.onLongClick = null; }
    public RecentAdapter(OnClick onClick, OnLongClick onLongClick) {
        this.onClick = onClick; this.onLongClick = onLongClick;
    }

    public void submit(List<Item> items) {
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
            for (Item it : all) {
                String t = it.title != null ? it.title : "";
                String d = it.description != null ? it.description : "";
                if (t.toLowerCase(Locale.getDefault()).contains(qq) || d.toLowerCase(Locale.getDefault()).contains(qq)) {
                    shown.add(it);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recent, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        Item it = shown.get(position);
        h.tvTitle.setText(it.title != null ? it.title : "");
        String cat = it.category != null ? it.category : "";
        String date = it.date > 0 ? df.format(new Date(it.date)) : "";
        h.tvMeta.setText(cat + (date.isEmpty() ? "" : " • " + date));
        h.tvPreview.setText(it.description != null ? it.description : "");
        h.itemView.setOnClickListener(v -> { if (onClick != null) onClick.onClick(it); });
        h.itemView.setOnLongClickListener(v -> { if (onLongClick != null) { onLongClick.onLongClick(it); return true; } return false; });
    }

    @Override public int getItemCount() { return shown.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvMeta, tvPreview;
        VH(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvMeta = itemView.findViewById(R.id.tvMeta);
            tvPreview = itemView.findViewById(R.id.tvPreview);
        }
    }
}
