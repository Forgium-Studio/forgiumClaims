package com.forgium.claims.model;

public class Team {
    private final int id;
    private String name;
    private String tag;
    private String description;
    private long glory;

    public Team(int id, String name, String tag, String description, long glory) {
        this.id = id;
        this.name = name;
        this.tag = tag;
        this.description = description;
        this.glory = glory;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public long getGlory() { return glory; }
    public void setGlory(long glory) { this.glory = glory; }
}
