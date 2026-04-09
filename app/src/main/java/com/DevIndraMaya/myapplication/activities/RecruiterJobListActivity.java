package com.DevIndraMaya.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.DevIndraMaya.myapplication.R;
import com.DevIndraMaya.myapplication.adapter.RecruiterJobAdapter;
import com.DevIndraMaya.myapplication.model.Job;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class RecruiterJobListActivity extends AppCompatActivity implements RecruiterJobAdapter.OnJobInteractionListener {

    private RecyclerView recycler;
    private ProgressBar progressBar;
    private TextView tvNoJobs;
    private RecruiterJobAdapter adapter;
    private List<Job> jobList = new ArrayList<>();
    private FirebaseFirestore db;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recruiter_job_list);

        db = FirebaseFirestore.getInstance();
        currentUserId = FirebaseAuth.getInstance().getUid();

        recycler = findViewById(R.id.recyclerRecruiterJobs);
        progressBar = findViewById(R.id.progressBar);
        tvNoJobs = findViewById(R.id.tvNoJobs);

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecruiterJobAdapter(jobList, this);
        recycler.setAdapter(adapter);

        loadPostedJobs();
    }

    private void loadPostedJobs() {
        if (currentUserId == null) return;

        progressBar.setVisibility(View.VISIBLE);
        db.collection("jobs")
                .whereEqualTo("recruiterId", currentUserId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    progressBar.setVisibility(View.GONE);
                    jobList.clear();
                    snapshot.forEach(doc -> {
                        Job job = doc.toObject(Job.class);
                        if (job != null) {
                            job.id = doc.getId();
                            jobList.add(job);
                        }
                    });
                    
                    if (jobList.isEmpty()) {
                        tvNoJobs.setVisibility(View.VISIBLE);
                    } else {
                        tvNoJobs.setVisibility(View.GONE);
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public void onViewApplicants(Job job) {
        Intent intent = new Intent(this, ViewApplicantsActivity.class);
        intent.putExtra("jobId", job.id);
        startActivity(intent);
    }

    @Override
    public void onDeleteJob(Job job) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Job")
                .setMessage("Are you sure you want to delete this job posting? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    db.collection("jobs").document(job.id)
                            .delete()
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, "Job deleted", Toast.LENGTH_SHORT).show();
                                loadPostedJobs(); // Reload list
                            })
                            .addOnFailureListener(e -> Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
