package com.DevIndraMaya.myapplication.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.DevIndraMaya.myapplication.R;
import com.DevIndraMaya.myapplication.model.GroqRequest;
import com.DevIndraMaya.myapplication.model.GroqResponse;
import com.DevIndraMaya.myapplication.network.ApiClient;
import com.DevIndraMaya.myapplication.network.ApiService;
import com.DevIndraMaya.myapplication.network.Config;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PostJobActivity extends AppCompatActivity {

    private EditText etTitle, etCompany, etLocation, etSkills, etDescription;
    private EditText etSalaryMin, etSalaryMax, etCompanyWebsite, etApplyLink, etExpiryDate;
    private AutoCompleteTextView autoWorkMode, autoJobType, autoExperience, autoEducation, autoCurrency;
    private MaterialSwitch switchNegotiable;
    private Button btnPostJob, btnAiOptimize;

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private long selectedExpiryTimestamp = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_job);

        // Initialize Views
        etTitle = findViewById(R.id.etTitle);
        etCompany = findViewById(R.id.etCompany);
        etCompanyWebsite = findViewById(R.id.etCompanyWebsite);
        etLocation = findViewById(R.id.etLocation);
        etSkills = findViewById(R.id.etSkills);
        etDescription = findViewById(R.id.etDescription);
        etSalaryMin = findViewById(R.id.etSalaryMin);
        etSalaryMax = findViewById(R.id.etSalaryMax);
        etApplyLink = findViewById(R.id.etApplyLink);
        etExpiryDate = findViewById(R.id.etExpiryDate);
        
        autoWorkMode = findViewById(R.id.autoWorkMode);
        autoJobType = findViewById(R.id.autoJobType);
        autoExperience = findViewById(R.id.autoExperience);
        autoEducation = findViewById(R.id.autoEducation);
        autoCurrency = findViewById(R.id.autoCurrency);
        
        switchNegotiable = findViewById(R.id.switchNegotiable);
        btnPostJob = findViewById(R.id.btnPostJob);
        btnAiOptimize = findViewById(R.id.btnAiOptimize);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        setupDropdowns();
        setupDatePicker();

        btnPostJob.setOnClickListener(v -> postJob());
        btnAiOptimize.setOnClickListener(v -> optimizeDescriptionWithAi());

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());
    }

    private void setupDatePicker() {
        etExpiryDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year1, month1, dayOfMonth) -> {
                Calendar selectedDate = Calendar.getInstance();
                selectedDate.set(year1, month1, dayOfMonth);
                selectedExpiryTimestamp = selectedDate.getTimeInMillis();
                etExpiryDate.setText(dayOfMonth + "/" + (month1 + 1) + "/" + year1);
            }, year, month, day);
            
            datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
            datePickerDialog.show();
        });
    }

    private void setupDropdowns() {
        String[] workModes = {"Remote", "On-site", "Hybrid"};
        autoWorkMode.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, workModes));

        String[] jobTypes = {"Full-time", "Part-time", "Contract", "Internship"};
        autoJobType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, jobTypes));

        String[] experienceLevels = {"Fresher", "1-3 Years", "3-5 Years", "5+ Years"};
        autoExperience.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, experienceLevels));

        String[] educationLevels = {"Any", "Bachelor's", "Master's", "PhD"};
        autoEducation.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, educationLevels));

        String[] currencies = {"INR", "USD", "EUR", "GBP"};
        autoCurrency.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, currencies));
    }

    private void optimizeDescriptionWithAi() {
        String title = etTitle.getText().toString().trim();
        String skills = etSkills.getText().toString().trim();
        String currentDesc = etDescription.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(this, "Enter job title first", Toast.LENGTH_SHORT).show();
            return;
        }

        btnAiOptimize.setEnabled(false);
        btnAiOptimize.setText("AI Optimizing...");

        String prompt = "Act as a professional HR and technical recruiter. Optimize this job description to be attractive and professional.\n" +
                "Job Title: " + title + "\n" +
                "Required Skills: " + skills + "\n" +
                "Current Description Draft: " + currentDesc + "\n" +
                "Provide only the enhanced job description text.";

        ApiService api = ApiClient.getClient().create(ApiService.class);
        GroqRequest request = new GroqRequest(
                "llama-3.3-70b-versatile",
                Collections.singletonList(new GroqRequest.Message("user", prompt)),
                0.6,
                1000
        );

        String authHeader = "Bearer " + Config.GROQ_CHATBOT_KEY;

        api.getGroqCompletion(authHeader, request).enqueue(new Callback<GroqResponse>() {
            @Override
            public void onResponse(Call<GroqResponse> call, Response<GroqResponse> response) {
                btnAiOptimize.setEnabled(true);
                btnAiOptimize.setText("AI Optimize Description");
                
                if (response.isSuccessful() && response.body() != null && !response.body().getChoices().isEmpty()) {
                    String optimizedText = response.body().getChoices().get(0).getMessage().getContent().trim();
                    etDescription.setText(optimizedText);
                    Toast.makeText(PostJobActivity.this, "Description Optimized! ✨", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(PostJobActivity.this, "AI optimization failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<GroqResponse> call, Throwable t) {
                btnAiOptimize.setEnabled(true);
                btnAiOptimize.setText("AI Optimize Description");
                Toast.makeText(PostJobActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void postJob() {
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "Login required", Toast.LENGTH_SHORT).show();
            return;
        }

        String title = etTitle.getText().toString().trim();
        String company = etCompany.getText().toString().trim();
        String companyWebsite = etCompanyWebsite.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String skillsInput = etSkills.getText().toString().trim();
        String applyLink = etApplyLink.getText().toString().trim();
        
        String workMode = autoWorkMode.getText().toString().trim();
        String jobType = autoJobType.getText().toString().trim();
        String experience = autoExperience.getText().toString().trim();
        String education = autoEducation.getText().toString().trim();
        String minSalary = etSalaryMin.getText().toString().trim();
        String maxSalary = etSalaryMax.getText().toString().trim();
        String currency = autoCurrency.getText().toString().trim();

        if (title.isEmpty() || company.isEmpty() || location.isEmpty() || skillsInput.isEmpty()) {
            Toast.makeText(this, "Fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedExpiryTimestamp == 0) {
            Toast.makeText(this, "Please select an expiry date", Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> skills = Arrays.asList(skillsInput.toLowerCase().split("\\s*,\\s*"));

        long now = System.currentTimeMillis();

        Map<String, Object> job = new HashMap<>();
        job.put("title", title);
        job.put("company", company);
        job.put("companyWebsite", companyWebsite);
        job.put("location", location);
        job.put("skills", skills);
        job.put("description", description);
        job.put("applyLink", applyLink);
        job.put("workMode", workMode);
        job.put("jobType", jobType);
        job.put("experience", experience);
        job.put("education", education);
        job.put("minSalary", minSalary);
        job.put("maxSalary", maxSalary);
        job.put("currency", currency);
        job.put("isNegotiable", switchNegotiable.isChecked());
        job.put("recruiterId", auth.getCurrentUser().getUid());
        job.put("createdAt", now);
        job.put("expiryAt", selectedExpiryTimestamp);

        btnPostJob.setEnabled(false);

        db.collection("jobs")
                .add(job)
                .addOnSuccessListener(doc -> {
                    Toast.makeText(this, "Job posted successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnPostJob.setEnabled(true);
                    Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
