package com.dejaivu.app.data.model;

public class Category {
    public String id;
    public String name;
    public String icon; // optional material name or url

    public Category() {}

    public Category(String id, String name, String icon) {
        this.id = id;
        this.name = name;
        this.icon = icon;
    }
}
