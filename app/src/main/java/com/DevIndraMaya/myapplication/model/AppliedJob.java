package com.DevIndraMaya.myapplication.model;

public class AppliedJob {
    public String jobId;
    public String title;
    public String company;
    public String location;

    public AppliedJob() {}

    public AppliedJob(String jobId, String title, String company, String location) {
        this.jobId = jobId;
        this.title = title;
        this.company = company;
        this.location = location;
    }
}
