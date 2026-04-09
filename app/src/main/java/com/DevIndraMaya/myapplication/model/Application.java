package com.DevIndraMaya.myapplication.model;

public class Application {

    public String email;
    public long appliedAt;

    public Application() {}

    public Application(String email) {
        this.email = email;
        this.appliedAt = System.currentTimeMillis();
    }
}
