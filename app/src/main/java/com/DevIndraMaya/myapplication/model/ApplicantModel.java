package com.DevIndraMaya.myapplication.model;

public class ApplicantModel {

    public String email;
    public String userId;

    public ApplicantModel() {
        // required for Firestore
    }

    public ApplicantModel(String email, String userId) {
        this.email = email;
        this.userId = userId;
    }
}
