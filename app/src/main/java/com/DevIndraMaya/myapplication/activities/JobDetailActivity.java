package com.DevIndraMaya.myapplication.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.DevIndraMaya.myapplication.R;
import com.DevIndraMaya.myapplication.model.AppliedJob;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class JobDetailActivity extends AppCompatActivity {

    private TextView tvTitle, tvCompany, tvLocation, tvDescription;
    private Button btnApply, btnDeleteJob;
    private MaterialButton btnReportJob;
    private String jobId, jobUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_detail);

        tvTitle = findViewById(R.id.tvTitle);
        tvCompany = findViewById(R.id.tvCompany);
        tvLocation = findViewById(R.id.tvLocation);
        tvDescription = findViewById(R.id.tvDescription);
        btnApply = findViewById(R.id.btnApply);
        btnDeleteJob = findViewById(R.id.btnDeleteJob);
        btnReportJob = findViewById(R.id.btnReportJob);
        ImageButton btnBack = findViewById(R.id.btnBack);

        jobId = getIntent().getStringExtra("jobId");
        jobUrl = getIntent().getStringExtra("jobUrl");

        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        if (jobId != null) {
            loadJobFromFirestore();
        } else {
            tvTitle.setText(getIntent().getStringExtra("jobTitle"));
            tvCompany.setText(getIntent().getStringExtra("jobCompany"));
            tvLocation.setText(getIntent().getStringExtra("jobLocation"));
            tvDescription.setText(getIntent().getStringExtra("jobDescription"));
            btnDeleteJob.setVisibility(View.GONE);
        }

        btnApply.setOnClickListener(v -> applyJob());
        if (btnDeleteJob != null) {
            btnDeleteJob.setOnClickListener(v -> deleteJob());
        }

        if (btnReportJob != null) {
            btnReportJob.setOnClickListener(v -> showReportDialog());
        }
    }

    private void showReportDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Report This Job")
                .setMessage("Is this job posting suspicious, fraudulent, or inappropriate? Reporting it helps us keep IMCVision safe.")
                .setPositiveButton("Report", (dialog, which) -> {
                    Toast.makeText(this, "Thank you. Our team will review this posting.", Toast.LENGTH_LONG).show();
                    // In a real app, you would send this jobId to a 'reports' collection in Firestore
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void loadJobFromFirestore() {
        FirebaseFirestore.getInstance()
                .collection("jobs")
                .document(jobId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) return;

                    tvTitle.setText(doc.getString("title"));
                    tvCompany.setText(doc.getString("company"));
                    tvLocation.setText(doc.getString("location"));
                    tvDescription.setText(doc.getString("description"));

                    String recruiterId = doc.getString("recruiterId");
                    String currentUser = FirebaseAuth.getInstance().getUid();

                    if (currentUser != null && currentUser.equals(recruiterId)) {
                        btnDeleteJob.setVisibility(View.VISIBLE);
                        btnReportJob.setVisibility(View.GONE); // Recruiter shouldn't report their own job
                    }
                });
    }

    private void applyJob() {
        if (jobUrl != null && !jobUrl.isEmpty()) {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(jobUrl));
            startActivity(browserIntent);
            return;
        }

        if (jobId == null) {
            Toast.makeText(this, "Application link not available", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) {
            Toast.makeText(this, "Please login to apply", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("jobs")
                .document(jobId)
                .collection("applications")
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        Toast.makeText(this, "Already applied", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    AppliedJob aj = new AppliedJob(
                            jobId,
                            tvTitle.getText().toString(),
                            tvCompany.getText().toString(),
                            tvLocation.getText().toString()
                    );

                    db.collection("jobs")
                            .document(jobId)
                            .collection("applications")
                            .document(uid)
                            .set(aj);

                    db.collection("users")
                            .document(uid)
                            .collection("appliedJobs")
                            .document(jobId)
                            .set(aj);

                    Toast.makeText(this, "Applied successfully", Toast.LENGTH_SHORT).show();
                });
    }

    private void deleteJob() {
        if (jobId == null) return;
        FirebaseFirestore.getInstance()
                .collection("jobs")
                .document(jobId)
                .delete()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Job deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}
