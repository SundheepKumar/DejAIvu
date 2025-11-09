package com.dejaivu.app.data.model;

import java.util.List;

public class Item {
    public String id;
    public String itemId; // when used in 'recent', links to actual item id
    public String title;
    public String category;
    public String description;
    public List<String> media; // urls
    public List<String> links; // urls
    public long date;
    public List<String> tags;

    public Item() {}
}
