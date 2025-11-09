package com.dejaivu.app.ui.main.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.core.text.HtmlCompat;

import com.dejaivu.app.R;
import com.dejaivu.app.data.model.ChatMessage;

import java.util.ArrayList;
import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int TYPE_USER = 1;
    private static final int TYPE_AI = 2;

    private final List<ChatMessage> items = new ArrayList<>();

    public void add(ChatMessage msg) {
        items.add(msg);
        notifyItemInserted(items.size() - 1);
    }

    public void addAll(List<ChatMessage> list) {
        int start = items.size();
        items.addAll(list);
        notifyItemRangeInserted(start, list.size());
    }

    public void submit(List<ChatMessage> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @Override public int getItemViewType(int position) {
        return items.get(position).fromUser ? TYPE_USER : TYPE_AI;
    }

    @NonNull @Override public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_USER) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat_user, parent, false);
            return new UserVH(v);
        } else {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat_ai, parent, false);
            return new AIVH(v);
        }
    }

    @Override public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ChatMessage m = items.get(position);
        if (holder instanceof UserVH) {
            ((UserVH) holder).tvText.setText(m.text);
        } else if (holder instanceof AIVH) {
            ((AIVH) holder).tvText.setText(renderMarkdown(m.text));
        }
    }

    @Override public int getItemCount() { return items.size(); }

    static class UserVH extends RecyclerView.ViewHolder {
        TextView tvText;
        UserVH(@NonNull View itemView) {
            super(itemView);
            tvText = itemView.findViewById(R.id.tvText);
        }
    }

    static class AIVH extends RecyclerView.ViewHolder {
        TextView tvText;
        AIVH(@NonNull View itemView) {
            super(itemView);
            tvText = itemView.findViewById(R.id.tvText);
        }
    }

    private CharSequence renderMarkdown(String src) {
        if (src == null) return "";
        // Basic replacements: bold **text**, italic *text*, inline code `code`, line breaks
        String html = src
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
        // bold
        html = html.replaceAll("\\*\\*(.+?)\\*\\*", "<b>$1</b>");
        // italic (single *)
        html = html.replaceAll("(?<!\\*)\\*(?!\\*)(.+?)(?<!\\*)\\*(?!\\*)", "<i>$1</i>");
        // inline code
        html = html.replaceAll("`([^`]+)`", "<tt>$1</tt>");
        // newlines
        html = html.replace("\n", "<br/>");
        return HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_LEGACY);
    }
}
