package com.dejaivu.app.ui.main.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dejaivu.app.R;
import com.dejaivu.app.data.FirebaseRepository;
import com.dejaivu.app.data.model.Category;
import com.dejaivu.app.ui.main.adapters.CategoryAdapter;
import android.content.Intent;
import com.dejaivu.app.ui.category.CategoryItemsActivity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import android.text.Editable;
import android.text.TextWatcher;
import androidx.appcompat.app.AlertDialog;
import android.widget.EditText;
import android.view.animation.AnimationUtils;
import com.dejaivu.app.core.AccentUtil;
import android.content.res.ColorStateList;

public class LibraryFragment extends Fragment {
    private CategoryAdapter adapter;
    private FirebaseRepository repo;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_library, container, false);

        RecyclerView rv = v.findViewById(R.id.rvCategories);
        rv.setLayoutManager(new GridLayoutManager(requireContext(), 3));
        rv.setLayoutAnimation(AnimationUtils.loadLayoutAnimation(requireContext(), R.anim.layout_animation_fall_down));
        adapter = new CategoryAdapter(category -> {
            Intent i = new Intent(requireContext(), CategoryItemsActivity.class);
            i.putExtra("category_name", category.name);
            startActivity(i);
        });
        rv.setAdapter(adapter);

        EditText etSearch = v.findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { adapter.filter(s.toString()); }
        });

        FloatingActionButton fab = v.findViewById(R.id.fabAddCategory);
        fab.setOnClickListener(view1 -> showAddCategoryDialog());
        fab.setImageTintList(ColorStateList.valueOf(AccentUtil.getAccent(requireContext())));

        repo = new FirebaseRepository();
        View tvEmpty = v.findViewById(R.id.tvEmpty);
        repo.observeCategories(list -> {
            adapter.submit(list);
            tvEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
        });

        return v;
    }

    private void showAddCategoryDialog() {
        AlertDialog.Builder b = new AlertDialog.Builder(requireContext());
        b.setTitle("Add Category");
        final EditText et = new EditText(requireContext());
        et.setHint("Category name");
        b.setView(et);
        b.setPositiveButton("Add", (dialog, which) -> {
            String name = et.getText() != null ? et.getText().toString().trim() : "";
            if (!name.isEmpty()) {
                repo.addCategory(name);
            }
        });
        b.setNegativeButton("Cancel", null);
        b.show();
    }
}
