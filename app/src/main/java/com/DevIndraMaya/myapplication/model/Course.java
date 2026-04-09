package com.DevIndraMaya.myapplication.model;

public class Course {
    private String title;
    private String platform;
    private String url;

    public Course(String title, String platform, String url) {
        this.title = title;
        this.platform = platform;
        this.url = url;
    }

    public String getTitle() { return title; }
    public String getPlatform() { return platform; }
    public String getUrl() { return url; }
}
