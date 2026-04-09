package com.DevIndraMaya.myapplication.model;

import com.google.firebase.firestore.Exclude;
import java.util.List;

public class Job {

    @Exclude
    public String id;
    
    private String title;
    private String company;
    private String location;
    private String description;
    private List<String> skills;
    private String minSalary;
    private String maxSalary;
    private String currency;
    private String workMode;
    private String jobType;
    private String recruiterId;
    private String url; // for external jobs

    public Job() {}

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }

    public String getMinSalary() { return minSalary; }
    public void setMinSalary(String minSalary) { this.minSalary = minSalary; }

    public String getMaxSalary() { return maxSalary; }
    public void setMaxSalary(String maxSalary) { this.maxSalary = maxSalary; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getWorkMode() { return workMode; }
    public void setWorkMode(String workMode) { this.workMode = workMode; }

    public String getJobType() { return jobType; }
    public void setJobType(String jobType) { this.jobType = jobType; }

    public String getRecruiterId() { return recruiterId; }
    public void setRecruiterId(String recruiterId) { this.recruiterId = recruiterId; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    @Exclude
    public String getSalary() {
        if (minSalary != null && maxSalary != null && currency != null) {
            return String.format("%s %s - %s", currency, minSalary, maxSalary);
        }
        return "Salary Not Disclosed";
    }
}
