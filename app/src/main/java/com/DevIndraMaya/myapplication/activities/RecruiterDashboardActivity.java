package com.DevIndraMaya.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.DevIndraMaya.myapplication.R;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class RecruiterDashboardActivity extends AppCompatActivity {

    private MaterialButton btnPostJob, btnMyJobs;
    private TextView tvTotalJobs, tvTotalApplicants, tvShortlisted, tvSuccessRate;
    private View layoutOnboarding, layoutStats;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recruiter_dashboard);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnPostJob = findViewById(R.id.btnPostJob);
        btnMyJobs = findViewById(R.id.btnMyJobs);
        
        tvTotalJobs = findViewById(R.id.tvTotalJobs);
        tvTotalApplicants = findViewById(R.id.tvTotalApplicants);
        tvShortlisted = findViewById(R.id.tvShortlisted);
        tvSuccessRate = findViewById(R.id.tvSuccessRate);

        layoutOnboarding = findViewById(R.id.layoutOnboarding);
        layoutStats = findViewById(R.id.layoutStats);

        if (btnPostJob != null) {
            btnPostJob.setOnClickListener(v -> startActivity(new Intent(this, PostJobActivity.class)));
        }
        
        if (btnMyJobs != null) {
            btnMyJobs.setOnClickListener(v -> startActivity(new Intent(this, RecruiterJobListActivity.class)));
        }

        checkJobsAndToggleUI();

        View navSettings = findViewById(R.id.navSettings);
        if (navSettings != null) {
            navSettings.setOnClickListener(v -> 
                startActivity(new Intent(this, ProfileActivity.class))
            );
        }
    }

    private void checkJobsAndToggleUI() {
        if (auth.getCurrentUser() == null) return;
        if (layoutOnboarding == null || layoutStats == null) return;

        String uid = auth.getCurrentUser().getUid();

        db.collection("jobs")
                .whereEqualTo("recruiterId", uid)
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        layoutOnboarding.setVisibility(View.VISIBLE);
                        layoutStats.setVisibility(View.GONE);
                    } else {
                        layoutOnboarding.setVisibility(View.GONE);
                        layoutStats.setVisibility(View.VISIBLE);
                    }
                })
                .addOnFailureListener(e -> {
                    // Fallback to avoid a blank screen if Firestore fails
                    layoutOnboarding.setVisibility(View.VISIBLE);
                    layoutStats.setVisibility(View.GONE);
                });
    }
}
