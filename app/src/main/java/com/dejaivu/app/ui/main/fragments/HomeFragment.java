package com.dejaivu.app.ui.main.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.dejaivu.app.R;
import com.dejaivu.app.data.FirebaseRepository;
import com.dejaivu.app.data.model.Item;
import com.dejaivu.app.ui.main.adapters.RecentAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import android.text.Editable;
import android.text.TextWatcher;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.app.AlertDialog;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.content.Intent;
import com.dejaivu.app.ui.items.ItemDetailActivity;
import com.dejaivu.app.core.AccentUtil;
import androidx.core.widget.ImageViewCompat;
import android.content.res.ColorStateList;

public class HomeFragment extends Fragment {

    private RecentAdapter adapter;
    private FirebaseRepository repo;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_home, container, false);

        RecyclerView rv = v.findViewById(R.id.rvRecent);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new RecentAdapter(
                item -> openDetail(item.itemId != null && !item.itemId.isEmpty() ? item.itemId : item.id),
                item -> onLongPressRecent(item)
        );
        rv.setAdapter(adapter);

        EditText etSearch = v.findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { adapter.filter(s.toString()); }
        });

        FloatingActionButton fab = v.findViewById(R.id.fabAdd);
        fab.setOnClickListener(view -> showAddItemDialog());
        fab.setImageTintList(ColorStateList.valueOf(AccentUtil.getAccent(requireContext())));

        repo = new FirebaseRepository();
        View tvEmpty = v.findViewById(R.id.tvEmpty);
        View progress = v.findViewById(R.id.progress);
        if (progress != null) progress.setVisibility(View.VISIBLE);
        repo.observeRecent(list -> {
            adapter.submit(list);
            tvEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
            if (progress != null) progress.setVisibility(View.GONE);
        });

        return v;
    }

    private void onLongPressRecent(com.dejaivu.app.data.model.Item item) {
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Delete recent entry?")
                .setMessage("This removes the shortcut from Recents (keeps the memory).")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (d, w) -> new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                        .setTitle("Are you sure?")
                        .setMessage("Confirm delete recent entry.")
                        .setNegativeButton("No", null)
                        .setPositiveButton("Yes", (d2, w2) -> {
                            if (item != null && item.id != null) {
                                repo.deleteRecent(item.id);
                            }
                        })
                        .show())
                .show();
    }

    private void showAddItemDialog() {
        repo.getCategoriesOnce(categories -> {
            AlertDialog.Builder b = new AlertDialog.Builder(requireContext());
            b.setTitle("Add Memory");
            LinearLayout layout = new LinearLayout(requireContext());
            layout.setOrientation(LinearLayout.VERTICAL);
            int pad = (int) (16 * getResources().getDisplayMetrics().density);
            layout.setPadding(pad, pad, pad, pad);

            EditText etTitle = new EditText(requireContext());
            etTitle.setHint("Title");

            android.widget.AutoCompleteTextView acCategory = new android.widget.AutoCompleteTextView(requireContext());
            acCategory.setHint("Category (choose or type new)");
            java.util.List<String> names = new java.util.ArrayList<>();
            if (categories != null) {
                for (com.dejaivu.app.data.model.Category c : categories) {
                    if (c != null && c.name != null) names.add(c.name);
                }
            }
            android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, names);
            acCategory.setAdapter(adapter);

            layout.addView(etTitle);
            layout.addView(acCategory);
            b.setView(layout);

            b.setPositiveButton("Next", (dialog, which) -> {
                String t = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
                String c = acCategory.getText() != null ? acCategory.getText().toString().trim() : "";
                if (t.isEmpty()) { Toast.makeText(requireContext(), "Enter title", Toast.LENGTH_SHORT).show(); return; }
                Intent i = new Intent(requireContext(), ItemDetailActivity.class);
                i.putExtra("preset_title", t);
                if (!c.isEmpty()) i.putExtra("category_name", c);
                startActivity(i);
            });
            b.setNegativeButton("Cancel", null);
            b.show();
        });
    }

    private void openDetail(String itemId) {
        Intent i = new Intent(requireContext(), ItemDetailActivity.class);
        i.putExtra("item_id", itemId);
        startActivity(i);
    }
}
