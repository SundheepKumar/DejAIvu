package com.dejaivu.app.data.model;

public class ChatMessage {
    public String id;
    public String text;
    public boolean fromUser;
    public long time;

    public ChatMessage() {}

    public ChatMessage(String id, String text, boolean fromUser, long time) {
        this.id = id;
        this.text = text;
        this.fromUser = fromUser;
        this.time = time;
    }
}
