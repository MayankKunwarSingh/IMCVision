package com.DevIndraMaya.myapplication.model;

public class ChatRequest {
    private String message;
    private Resume resume;

    public ChatRequest(String message, Resume resume) {
        this.message = message;
        this.resume = resume;
    }

    public ChatRequest(String msg) {
    }

    public String getMessage() { return message; }
    public Resume getResume() { return resume; }
}
