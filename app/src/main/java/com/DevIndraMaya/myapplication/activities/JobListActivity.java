package com.DevIndraMaya.myapplication.activities;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.DevIndraMaya.myapplication.R;
import com.DevIndraMaya.myapplication.adapter.JobAdapter;
import com.DevIndraMaya.myapplication.model.Job;
import com.DevIndraMaya.myapplication.network.ApiClient;
import com.DevIndraMaya.myapplication.network.ApiService;
import com.DevIndraMaya.myapplication.network.Config;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class JobListActivity extends AppCompatActivity {

    private JobAdapter adapter;
    private List<Job> jobList;
    private ProgressBar progressBar;
    private FirebaseFirestore db;
    private int activeCalls = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_list);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Job Recommendations");
            toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        }

        RecyclerView recycler = findViewById(R.id.recyclerJobs);
        progressBar = findViewById(R.id.progressBar);
        db = FirebaseFirestore.getInstance();

        recycler.setLayoutManager(new LinearLayoutManager(this));

        jobList = new ArrayList<>();
        adapter = new JobAdapter(jobList);
        recycler.setAdapter(adapter);

        // Show loading immediately
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);

        fetchInternalJobs();
        fetchJSearchMarketJobs();
        fetchAdzunaMarketJobs();
    }

    private void checkAllCallsFinished() {
        activeCalls--;
        if (activeCalls <= 0 && progressBar != null) {
            progressBar.setVisibility(View.GONE);
            if (jobList.isEmpty()) {
                Toast.makeText(this, "No matching jobs found", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void fetchInternalJobs() {
        activeCalls++;
        ArrayList<String> userSkills = getIntent().getStringArrayListExtra("skills");
        String primaryRole = getIntent().getStringExtra("role");
        
        if (userSkills == null) userSkills = new ArrayList<>();
        List<String> finalUserSkills = new ArrayList<>();
        for (String s : userSkills) finalUserSkills.add(s.toLowerCase().trim());

        long currentTime = System.currentTimeMillis();

        db.collection("jobs")
                .whereGreaterThan("expiryAt", currentTime)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Job job = document.toObject(Job.class);
                            job.id = document.getId();
                            
                            boolean roleMatch = primaryRole != null && job.getTitle() != null && 
                                    (job.getTitle().toLowerCase().contains(primaryRole.toLowerCase()) || 
                                     primaryRole.toLowerCase().contains(job.getTitle().toLowerCase()));
                            
                            boolean skillMatch = false;
                            if (job.getSkills() != null) {
                                for (String jobSkill : job.getSkills()) {
                                    if (finalUserSkills.contains(jobSkill.toLowerCase().trim())) {
                                        skillMatch = true;
                                        break;
                                    }
                                }
                            }
                            if (roleMatch || skillMatch) {
                                if (!isJobAlreadyInList(job.getTitle(), job.getCompany())) {
                                    jobList.add(job);
                                }
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }
                    checkAllCallsFinished();
                });
    }

    private void fetchJSearchMarketJobs() {
        activeCalls++;
        String primaryRole = getIntent().getStringExtra("role");
        ArrayList<String> skills = getIntent().getStringArrayListExtra("skills");
        
        String query;
        if (primaryRole != null && !primaryRole.isEmpty()) {
            query = primaryRole.toLowerCase().replace("deeloper", "developer");
        } else if (skills != null && !skills.isEmpty()) {
            query = skills.get(0);
        } else {
            query = "Software Engineer";
        }
        
        query += " professional opportunities in India";

        if (Config.RAPID_API_KEY == null || Config.RAPID_API_KEY.isEmpty()) {
            checkAllCallsFinished();
            return;
        }

        ApiService api = ApiClient.getClient().create(ApiService.class);
        
        // Reduced limit to 1 for faster initial response
        api.searchJSearch(Config.RAPID_API_KEY, Config.RAPID_API_HOST, query, 1).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                try {
                    if (response.isSuccessful() && response.body() != null) {
                        try (ResponseBody body = response.body()) {
                            JSONObject jsonResponse = new JSONObject(body.string());
                            JSONArray data = jsonResponse.getJSONArray("data");

                            for (int i = 0; i < data.length(); i++) {
                                JSONObject obj = data.getJSONObject(i);
                                String title = obj.optString("job_title", "Job Opportunity");
                                String company = obj.optString("employer_name", "Company");
                                String city = obj.optString("job_city", "");
                                String country = obj.optString("job_country", "");
                                String location = (city.isEmpty() ? "" : city + ", ") + country;
                                String jobUrl = obj.optString("job_apply_link", "");
                                String description = obj.optString("job_description", "");

                                if (!isJobAlreadyInList(title, company)) {
                                    Job j = new Job();
                                    j.setTitle(title);
                                    j.setCompany(company);
                                    j.setLocation(location);
                                    j.setUrl(jobUrl);
                                    j.setDescription(description);
                                    jobList.add(j);
                                }
                            }
                            adapter.notifyDataSetChanged();
                        }
                    }
                } catch (Exception e) {
                    Log.e("API_ERROR", "JSearch: " + e.getMessage());
                }
                checkAllCallsFinished();
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                checkAllCallsFinished();
            }
        });
    }

    private void fetchAdzunaMarketJobs() {
        activeCalls++;
        String primaryRole = getIntent().getStringExtra("role");
        if (primaryRole == null || primaryRole.isEmpty()) primaryRole = "developer";
        
        if (Config.ADZUNA_APP_ID == null || Config.ADZUNA_APP_ID.isEmpty()) {
            checkAllCallsFinished();
            return;
        }

        String searchRole = primaryRole.toLowerCase().replace("deeloper", "developer");
        String url = "https://api.adzuna.com/v1/api/jobs/in/search/1?app_id=" + Config.ADZUNA_APP_ID + 
                     "&app_key=" + Config.ADZUNA_APP_KEY + "&what=" + searchRole;

        ApiService api = ApiClient.getClient().create(ApiService.class);

        api.fetchAdzunaJobs(url).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                try {
                    if (response.isSuccessful() && response.body() != null) {
                        try (ResponseBody body = response.body()) {
                            JSONObject jsonResponse = new JSONObject(body.string());
                            JSONArray results = jsonResponse.getJSONArray("results");

                            for (int i = 0; i < results.length(); i++) {
                                JSONObject obj = results.getJSONObject(i);
                                String title = obj.optString("title", "Job Opportunity").replaceAll("<[^>]*>", "");
                                String company = obj.getJSONObject("company").optString("display_name", "Company");
                                String location = obj.getJSONObject("location").optString("display_name", "India");
                                String jobUrl = obj.optString("redirect_url", "");
                                String description = obj.optString("description", "").replaceAll("<[^>]*>", "");

                                if (!isJobAlreadyInList(title, company)) {
                                    Job j = new Job();
                                    j.setTitle(title);
                                    j.setCompany(company);
                                    j.setLocation(location);
                                    j.setUrl(jobUrl);
                                    j.setDescription(description);
                                    jobList.add(j);
                                }
                            }
                            adapter.notifyDataSetChanged();
                        }
                    }
                } catch (Exception e) {
                    Log.e("API_ERROR", "Adzuna: " + e.getMessage());
                }
                checkAllCallsFinished();
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                checkAllCallsFinished();
            }
        });
    }

    private boolean isJobAlreadyInList(String title, String company) {
        for (Job j : jobList) {
            if (j.getTitle() != null && j.getTitle().equalsIgnoreCase(title) && 
                j.getCompany() != null && j.getCompany().equalsIgnoreCase(company)) {
                return true;
            }
        }
        return false;
    }
}
