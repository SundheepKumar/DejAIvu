package com.dejaivu.app.ui.main.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dejaivu.app.R;
import com.dejaivu.app.data.model.ChatMessage;
import com.dejaivu.app.ui.main.adapters.ChatAdapter;
import com.dejaivu.app.data.FirebaseRepository;

import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.os.Handler;
import android.os.Looper;
import java.util.UUID;
import com.dejaivu.app.ai.GeminiClient;

public class ChatFragment extends Fragment {
    private ChatAdapter adapter;
    private RecyclerView rv;
    private EditText etMessage;
    private TextView tvTyping;
    private Handler handler;
    private FirebaseRepository repo;
    private GeminiClient gemini;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_chat, container, false);
        handler = new Handler(Looper.getMainLooper());
        repo = new FirebaseRepository();
        gemini = new GeminiClient();

        rv = v.findViewById(R.id.rvChat);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ChatAdapter();
        rv.setAdapter(adapter);

        etMessage = v.findViewById(R.id.etMessage);
        tvTyping = v.findViewById(R.id.tvTyping);
        Button btnSend = v.findViewById(R.id.btnSend);
        btnSend.setOnClickListener(view -> sendMessage());

        Button chipSuggest = v.findViewById(R.id.chipSuggestTerms);
        chipSuggest.setOnClickListener(view -> {
            String base = etMessage.getText() != null ? etMessage.getText().toString().trim() : "";
            String prompt = base.isEmpty()
                    ? "Suggest terms related to this text:"
                    : "Suggest terms related to this text: " + base;
            etMessage.setText(prompt);
            etMessage.setSelection(etMessage.getText().length());
        });

        Button chipFindRelated = v.findViewById(R.id.chipFindRelated);
        chipFindRelated.setOnClickListener(view -> {
            String base = etMessage.getText() != null ? etMessage.getText().toString().trim() : "";
            String prompt = base.isEmpty()
                    ? "Find related memories to my recent thoughts."
                    : "Find related memories for: " + base;
            etMessage.setText(prompt);
            etMessage.setSelection(etMessage.getText().length());
        });

        Button chipShowRecents = v.findViewById(R.id.chipShowRecents);
        chipShowRecents.setOnClickListener(view -> {
            String prompt = "Show my recent memories (titles and categories).";
            etMessage.setText(prompt);
            etMessage.setSelection(etMessage.getText().length());
        });

        Button chipSearchCategory = v.findViewById(R.id.chipSearchCategory);
        chipSearchCategory.setOnClickListener(view -> {
            String prompt = "List memories in category: ";
            etMessage.setText(prompt);
            etMessage.setSelection(etMessage.getText().length());
        });

        // Observe chat history from Firebase
        repo.observeChat(list -> {
            adapter.submit(list);
            scrollToBottom();
        });

        return v;
    }

    private void sendMessage() {
        String text = etMessage.getText() != null ? etMessage.getText().toString().trim() : "";
        if (text.isEmpty()) return;
        etMessage.setText("");
        // Write user message to Firebase; observeChat will update UI
        repo.addChatMessage(text, true);
        scrollToBottom();
        simulateAIReply(text);
    }

    private void simulateAIReply(String prompt) {
        tvTyping.setVisibility(View.VISIBLE);
        new Thread(() -> {
            String response;
            try {
                if (!gemini.isConfigured()) {
                    response = "AI is not configured. Set GEMINI_API_KEY in your Gradle properties.";
                } else {
                    response = gemini.generateText(prompt);
                    if (response == null || response.isEmpty()) response = "(No response)";
                }
            } catch (Exception e) {
                response = "AI error: " + e.getMessage();
            }
            final String out = response;
            handler.post(() -> {
                tvTyping.setVisibility(View.GONE);
                repo.addChatMessage(out, false);
                scrollToBottom();
            });
        }).start();
    }

    private void scrollToBottom() {
        rv.scrollToPosition(Math.max(0, adapter.getItemCount() - 1));
    }
}
