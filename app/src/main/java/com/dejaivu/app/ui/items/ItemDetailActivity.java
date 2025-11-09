package com.dejaivu.app.ui.items;

import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.dejaivu.app.databinding.ActivityItemDetailBinding;
import com.dejaivu.app.data.FirebaseRepository;
import com.dejaivu.app.data.model.Item;
import android.text.TextUtils;
import android.widget.Toast;
import android.view.View;
import androidx.core.text.HtmlCompat;

public class ItemDetailActivity extends AppCompatActivity {
    private ActivityItemDetailBinding binding;
    private FirebaseRepository repo;
    private Item current;
    private String itemId;
    private String presetCategory;
    private String presetTitle;
    private boolean editMode = false;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityItemDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repo = new FirebaseRepository();
        itemId = getIntent().getStringExtra("item_id");
        presetCategory = getIntent().getStringExtra("category_name");
        presetTitle = getIntent().getStringExtra("preset_title");

        binding.btnSave.setOnClickListener(v -> save());
        binding.btnDelete.setOnClickListener(v -> delete());
        binding.btnEdit.setOnClickListener(v -> setEditMode(true));
        binding.btnSummarize.setOnClickListener(v -> summarize());

        if (!TextUtils.isEmpty(itemId)) {
            // Avoid initial flicker of input fields by starting in view mode
            setEditMode(false);
            load(itemId);
        } else {
            current = new Item();
            if (!TextUtils.isEmpty(presetCategory)) binding.etCategory.setText(presetCategory);
            if (!TextUtils.isEmpty(presetTitle)) binding.etTitle.setText(presetTitle);
            setEditMode(true); // new item: start in edit mode
        }
    }

    private void load(String id) {
        repo.getItemById(id, item -> {
            if (item == null) {
                Toast.makeText(this, "Item not found", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            current = item;
            binding.etTitle.setText(item.title);
            binding.etCategory.setText(item.category);
            binding.etDescription.setText(item.description);
            if (item.tags != null && !item.tags.isEmpty()) {
                binding.etTags.setText(TextUtils.join(", ", item.tags));
            }
            setEditMode(false); // existing item: view mode first
        });
    }

    private void save() {
        String title = binding.etTitle.getText() != null ? binding.etTitle.getText().toString().trim() : "";
        String category = binding.etCategory.getText() != null ? binding.etCategory.getText().toString().trim() : "";
        String desc = binding.etDescription.getText() != null ? binding.etDescription.getText().toString().trim() : "";
        String tagsStr = binding.etTags.getText() != null ? binding.etTags.getText().toString().trim() : "";

        if (TextUtils.isEmpty(title)) { Toast.makeText(this, "Title is required", Toast.LENGTH_SHORT).show(); return; }

        if (current == null) current = new Item();
        boolean isNew = TextUtils.isEmpty(current.id);
        current.title = title;
        current.category = category;
        current.description = desc;
        if (!TextUtils.isEmpty(tagsStr)) {
            current.tags = java.util.Arrays.asList(tagsStr.split("\\s*,\\s*"));
        } else {
            current.tags = null;
        }
        String id = repo.saveItem(current);
        // Only add to recent for new items
        if (isNew) {
            repo.addRecentItemWithId(id, current.title, current.category);
        }
        Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void delete() {
        if (current == null || TextUtils.isEmpty(current.id)) {
            Toast.makeText(this, "Nothing to delete", Toast.LENGTH_SHORT).show();
            return;
        }
        repo.deleteItem(current.id);
        Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void setEditMode(boolean enabled) {
        this.editMode = enabled;
        // Enable/disable edit fields
        binding.etTitle.setEnabled(enabled);
        binding.etCategory.setEnabled(enabled);
        binding.etDescription.setEnabled(enabled);
        binding.etTags.setEnabled(enabled);

        // Toggle containers vs value TextViews
        binding.tilTitle.setVisibility(enabled ? View.VISIBLE : View.GONE);
        binding.tilCategory.setVisibility(enabled ? View.VISIBLE : View.GONE);
        binding.tilDescription.setVisibility(enabled ? View.VISIBLE : View.GONE);
        binding.tilTags.setVisibility(enabled ? View.VISIBLE : View.GONE);

        if (!enabled) {
            updateViewValues();
        }
        binding.tvTitleVal.setVisibility(enabled ? View.GONE : View.VISIBLE);
        binding.tvTitleLabel.setVisibility(enabled ? View.GONE : View.VISIBLE);
        binding.tvCategoryVal.setVisibility(enabled ? View.GONE : View.VISIBLE);
        binding.tvCategoryLabel.setVisibility(enabled ? View.GONE : View.VISIBLE);
        // Description uses a card container
        binding.cardDescription.setVisibility(enabled ? View.GONE : View.VISIBLE);
        binding.tvDescriptionLabel.setVisibility(enabled ? View.GONE : View.VISIBLE);
        binding.tvTagsVal.setVisibility(enabled ? View.GONE : View.VISIBLE);
        binding.tvTagsLabel.setVisibility(enabled ? View.GONE : View.VISIBLE);

        // Buttons
        binding.btnSave.setVisibility(enabled ? View.VISIBLE : View.GONE);
        binding.btnDelete.setVisibility(enabled ? View.VISIBLE : View.GONE);
        binding.btnEdit.setVisibility(enabled ? View.GONE : View.VISIBLE);
    }

    private void updateViewValues() {
        CharSequence title = binding.etTitle.getText();
        CharSequence category = binding.etCategory.getText();
        CharSequence desc = binding.etDescription.getText();
        CharSequence tags = binding.etTags.getText();

        boolean hasTitle = !TextUtils.isEmpty(title);
        boolean hasCategory = !TextUtils.isEmpty(category);
        boolean hasDesc = !TextUtils.isEmpty(desc);
        boolean hasTags = !TextUtils.isEmpty(tags);

        binding.tvTitleVal.setText(hasTitle ? title : "");
        binding.tvTitleLabel.setVisibility(hasTitle ? View.VISIBLE : View.GONE);
        binding.tvTitleVal.setVisibility(hasTitle ? View.VISIBLE : View.GONE);

        binding.tvCategoryVal.setText(hasCategory ? category : "");
        binding.tvCategoryLabel.setVisibility(hasCategory ? View.VISIBLE : View.GONE);
        binding.tvCategoryVal.setVisibility(hasCategory ? View.VISIBLE : View.GONE);

        binding.tvDescriptionVal.setText(hasDesc ? desc : "");
        binding.tvDescriptionLabel.setVisibility(hasDesc ? View.VISIBLE : View.GONE);
        binding.cardDescription.setVisibility(hasDesc ? View.VISIBLE : View.GONE);

        binding.tvTagsVal.setText(hasTags ? tags : "");
        binding.tvTagsLabel.setVisibility(hasTags ? View.VISIBLE : View.GONE);
        binding.tvTagsVal.setVisibility(hasTags ? View.VISIBLE : View.GONE);
    }

    private void summarize() {
        String text = binding.etDescription.getText() != null ? binding.etDescription.getText().toString() : "";
        if (TextUtils.isEmpty(text)) {
            Toast.makeText(this, "No text to summarize", Toast.LENGTH_SHORT).show();
            return;
        }
        String prompt = "Summarize the following thought in 3-5 concise bullet points, highlighting key ideas and actionables. Keep it friendly and clear.\n\n" + text;
        binding.btnSummarize.setEnabled(false);
        new Thread(() -> {
            String result;
            try {
                com.dejaivu.app.ai.GeminiClient client = new com.dejaivu.app.ai.GeminiClient();
                if (!client.isConfigured()) {
                    result = "Gemini is not configured. Set GEMINI_API_KEY in your Gradle properties.";
                } else {
                    result = client.generateText(prompt);
                }
            } catch (Exception e) {
                result = "AI error: " + e.getMessage();
            }
            final String summary = result;
            runOnUiThread(() -> {
                binding.btnSummarize.setEnabled(true);
                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("Summary")
                        .setMessage(renderMarkdown(summary))
                        .setPositiveButton("OK", null)
                        .show();
            });
        }).start();
    }

    private CharSequence renderMarkdown(String src) {
        if (src == null) return "";
        String html = src
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
        html = html.replaceAll("\\*\\*(.+?)\\*\\*", "<b>$1</b>");
        html = html.replaceAll("(?<!\\*)\\*(?!\\*)(.+?)(?<!\\*)\\*(?!\\*)", "<i>$1</i>");
        html = html.replaceAll("`([^`]+)`", "<tt>$1</tt>");
        html = html.replace("\n", "<br/>");
        return HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_LEGACY);
    }
}
