package com.dejaivu.app.ui.category;

import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.dejaivu.app.data.FirebaseRepository;
import com.dejaivu.app.data.model.Item;
import com.dejaivu.app.databinding.ActivityCategoryItemsBinding;
import com.dejaivu.app.ui.items.ItemDetailActivity;

import android.content.Intent;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import com.dejaivu.app.core.AccentUtil;
import android.content.res.ColorStateList;

public class CategoryItemsActivity extends AppCompatActivity {
    private ActivityCategoryItemsBinding binding;
    private FirebaseRepository repo;
    private ItemAdapter adapter;
    private String categoryName;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCategoryItemsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        categoryName = getIntent().getStringExtra("category_name");
        if (categoryName == null) categoryName = "";
        binding.tvTitle.setText(categoryName);

        binding.rvItems.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ItemAdapter(item -> openDetail(item.id));
        binding.rvItems.setAdapter(adapter);

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { adapter.filter(s.toString()); }
        });

        binding.fabAdd.setOnClickListener(v -> createNewItem());
        binding.fabAdd.setImageTintList(ColorStateList.valueOf(AccentUtil.getAccent(this)));

        repo = new FirebaseRepository();
        binding.progress.setVisibility(View.VISIBLE);
        repo.observeItemsByCategory(categoryName, list -> {
            adapter.submit(list);
            binding.tvEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
            binding.progress.setVisibility(View.GONE);
        });
    }

    private void openDetail(String itemId) {
        Intent i = new Intent(this, ItemDetailActivity.class);
        i.putExtra("item_id", itemId);
        startActivity(i);
    }

    private void createNewItem() {
        Intent i = new Intent(this, ItemDetailActivity.class);
        i.putExtra("category_name", categoryName);
        startActivity(i);
    }
}
