package com.dejaivu.app.data;

import androidx.annotation.NonNull;

import com.dejaivu.app.data.model.Category;
import com.dejaivu.app.data.model.Item;
import com.dejaivu.app.data.model.ChatMessage;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirebaseRepository {
    private final DatabaseReference root;
    private final String uid;

    public interface ItemsCallback {
        void onData(List<Item> list);
    }

    public interface CategoriesCallback {
        void onData(List<Category> list);
    }

    public interface ItemCallback {
        void onData(Item item);
    }

    public interface ChatCallback {
        void onData(List<ChatMessage> list);
    }

    public FirebaseRepository() {
        this.uid = FirebaseAuth.getInstance().getUid();
        this.root = FirebaseDatabase.getInstance("https://dejaivu-default-rtdb.firebaseio.com/").getReference();
    }

    private DatabaseReference userRef() {
        return root.child("users").child(uid != null ? uid : "guest");
    }

    public void observeRecent(ItemsCallback cb) {
        userRef().child("recent").addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Item> out = new ArrayList<>();
                for (DataSnapshot s : snapshot.getChildren()) {
                    Item it = s.getValue(Item.class);
                    if (it != null) out.add(it);
                }
                // Sort by date descending (recent first)
                Collections.sort(out, (a, b) -> Long.compare(b != null ? b.date : 0, a != null ? a.date : 0));
                cb.onData(out);
            }
            @Override public void onCancelled(@NonNull DatabaseError error) { cb.onData(new ArrayList<>()); }
        });
    }

    public void observeCategories(CategoriesCallback cb) {
        userRef().child("categories").addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Category> out = new ArrayList<>();
                for (DataSnapshot s : snapshot.getChildren()) {
                    Category c = s.getValue(Category.class);
                    if (c != null) out.add(c);
                }
                cb.onData(out);
            }
            @Override public void onCancelled(@NonNull DatabaseError error) { cb.onData(new ArrayList<>()); }
        });
    }

    public void getCategoriesOnce(CategoriesCallback cb) {
        userRef().child("categories").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Category> out = new ArrayList<>();
                for (DataSnapshot s : snapshot.getChildren()) {
                    Category c = s.getValue(Category.class);
                    if (c != null) out.add(c);
                }
                cb.onData(out);
            }
            @Override public void onCancelled(@NonNull DatabaseError error) { cb.onData(new ArrayList<>()); }
        });
    }

    public void addCategory(String name) {
        DatabaseReference ref = userRef().child("categories").push();
        String id = ref.getKey();
        Category c = new Category(id, name, null);
        ref.setValue(c);
    }

    public void addRecentItem(String title, String categoryName) {
        long now = System.currentTimeMillis();
        DatabaseReference ref = userRef().child("recent").push();
        String id = ref.getKey();
        Map<String, Object> item = new HashMap<>();
        item.put("id", id);
        item.put("title", title);
        item.put("category", categoryName);
        item.put("description", "");
        item.put("date", now);
        ref.setValue(item);
    }

    public void addRecentItemWithId(String itemId, String title, String categoryName) {
        long now = System.currentTimeMillis();
        DatabaseReference ref = userRef().child("recent").push();
        Map<String, Object> item = new HashMap<>();
        // Keep push key in 'id' (recent entry id) but store linked item id for navigation
        item.put("id", ref.getKey());
        item.put("itemId", itemId);
        item.put("title", title);
        item.put("category", categoryName);
        item.put("description", "");
        item.put("date", now);
        ref.setValue(item);
    }

    private DatabaseReference itemsRef() { return userRef().child("items"); }

    public void observeItemsByCategory(String category, ItemsCallback cb) {
        itemsRef().orderByChild("category").equalTo(category)
                .addValueEventListener(new ValueEventListener() {
                    @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<Item> out = new ArrayList<>();
                        for (DataSnapshot s : snapshot.getChildren()) {
                            Item it = s.getValue(Item.class);
                            if (it != null) out.add(it);
                        }
                        // Sort by date descending (recent first)
                        Collections.sort(out, (a, b) -> Long.compare(b != null ? b.date : 0, a != null ? a.date : 0));
                        cb.onData(out);
                    }
                    @Override public void onCancelled(@NonNull DatabaseError error) { cb.onData(new ArrayList<>()); }
                });
    }

    public void getItemById(String id, ItemCallback cb) {
        itemsRef().child(id).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                Item it = snapshot.getValue(Item.class);
                cb.onData(it);
            }
            @Override public void onCancelled(@NonNull DatabaseError error) { cb.onData(null); }
        });
    }

    public String saveItem(Item item) {
        if (item.id == null || item.id.isEmpty()) {
            DatabaseReference ref = itemsRef().push();
            item.id = ref.getKey();
            if (item.date == 0) item.date = System.currentTimeMillis();
            ref.setValue(item);
            if (item.category != null && !item.category.isEmpty()) {
                ensureCategoryExists(item.category);
            }
            return item.id;
        } else {
            itemsRef().child(item.id).setValue(item);
            if (item.category != null && !item.category.isEmpty()) {
                ensureCategoryExists(item.category);
            }
            return item.id;
        }
    }

    public void deleteItem(String id) {
        if (id == null) return;
        itemsRef().child(id).removeValue();
    }

    public void deleteRecent(String recentId) {
        if (recentId == null) return;
        userRef().child("recent").child(recentId).removeValue();
    }

    public void deleteCategory(String categoryId) {
        if (categoryId == null) return;
        userRef().child("categories").child(categoryId).removeValue();
    }

    public void ensureCategoryExists(String name) {
        if (name == null || name.trim().isEmpty()) return;
        userRef().child("categories").orderByChild("name").equalTo(name)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (!snapshot.hasChildren()) {
                            addCategory(name);
                        }
                    }
                    @Override public void onCancelled(@NonNull DatabaseError error) { }
                });
    }

    private DatabaseReference chatRef() { return userRef().child("chatHistory"); }

    public void observeChat(ChatCallback cb) {
        chatRef().addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<ChatMessage> out = new ArrayList<>();
                for (DataSnapshot s : snapshot.getChildren()) {
                    ChatMessage m = s.getValue(ChatMessage.class);
                    if (m != null) out.add(m);
                }
                cb.onData(out);
            }
            @Override public void onCancelled(@NonNull DatabaseError error) { cb.onData(new ArrayList<>()); }
        });
    }

    public void addChatMessage(String text, boolean fromUser) {
        DatabaseReference ref = chatRef().push();
        String id = ref.getKey();
        ChatMessage m = new ChatMessage(id, text, fromUser, System.currentTimeMillis());
        ref.setValue(m);
    }
}
