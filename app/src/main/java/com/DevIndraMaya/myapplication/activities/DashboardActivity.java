package com.DevIndraMaya.myapplication.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.DevIndraMaya.myapplication.R;
import com.DevIndraMaya.myapplication.adapter.CourseAdapter;
import com.DevIndraMaya.myapplication.model.Course;
import com.DevIndraMaya.myapplication.utils.LocalResumeAnalyzer;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private static final int PICK_PDF = 100;

    private ProgressBar progressScore;
    private TextView tvScore, tvSkills, tvJob, tvGap;
    private MaterialCardView cardInsights, cardCourses;
    private RecyclerView rvCourses;
    private CourseAdapter courseAdapter;
    private final List<Course> courseList = new ArrayList<>();
    
    private MaterialButton btnUpload, btnAnalyze, btnDressCode, btnViewJobs, btnGlobalSearch;
    private MaterialCardView cardInterviewPrep, cardChatbot;
    private ChipGroup chipGroupCourseCount;

    private Uri selectedPdfUri = null;
    private final ArrayList<String> skillsForJob = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        progressScore = findViewById(R.id.progressScore);
        tvScore = findViewById(R.id.tvScore);
        tvSkills = findViewById(R.id.tvSkills);
        tvJob = findViewById(R.id.tvJob);
        tvGap = findViewById(R.id.tvGap);
        cardInsights = findViewById(R.id.cardInsights);
        cardCourses = findViewById(R.id.cardCourses);
        rvCourses = findViewById(R.id.rvCourses);
        chipGroupCourseCount = findViewById(R.id.chipGroupCourseCount);

        btnUpload = findViewById(R.id.btnUpload);
        btnAnalyze = findViewById(R.id.btnAnalyze);
        btnDressCode = findViewById(R.id.btnDressCode);
        btnViewJobs = findViewById(R.id.btnViewJobs);
        btnGlobalSearch = findViewById(R.id.btnGlobalSearch);
        
        cardInterviewPrep = findViewById(R.id.cardInterviewPrep);
        cardChatbot = findViewById(R.id.cardChatbot);

        // Bottom Navigation
        View navHome = findViewById(R.id.navHome);
        View navSettings = findViewById(R.id.navSettings);

        if (navHome != null) {
            navHome.setOnClickListener(v -> {});
        }
        
        if (navSettings != null) {
            navSettings.setOnClickListener(v -> 
                startActivity(new Intent(this, ProfileActivity.class))
            );
        }

        if (rvCourses != null) {
            rvCourses.setLayoutManager(new LinearLayoutManager(this));
            courseAdapter = new CourseAdapter(courseList);
            rvCourses.setAdapter(courseAdapter);
        }

        loadSavedAnalysis();

        if (btnUpload != null) {
            btnUpload.setOnClickListener(v -> openPicker());
        }

        if (btnAnalyze != null) {
            btnAnalyze.setOnClickListener(v -> {
                if (selectedPdfUri == null) {
                    Toast.makeText(this, "Upload resume first", Toast.LENGTH_SHORT).show();
                    return;
                }
                analyzeResumeLocally();
            });
        }

        if (btnViewJobs != null) {
            btnViewJobs.setOnClickListener(v -> {
                if (skillsForJob.isEmpty()) {
                    Toast.makeText(this, "Analyze resume first", Toast.LENGTH_SHORT).show();
                    return;
                }
                Intent i = new Intent(this, JobListActivity.class);
                i.putStringArrayListExtra("skills", skillsForJob);
                if (tvJob != null) {
                    i.putExtra("role", tvJob.getText().toString().replace("Primary Role: ", ""));
                }
                startActivity(i);
            });
        }

        if (btnGlobalSearch != null) {
            btnGlobalSearch.setOnClickListener(v -> performGlobalJobSearch());
        }

        if (cardInterviewPrep != null) {
            cardInterviewPrep.setOnClickListener(v ->
                    startActivity(new Intent(this, InterviewPrepActivity.class))
            );
        }

        if (cardChatbot != null) {
            cardChatbot.setOnClickListener(v ->
                    startActivity(new Intent(this, ChatbotActivity.class))
            );
        }

        if (btnDressCode != null) {
            btnDressCode.setOnClickListener(v ->
                    startActivity(new Intent(this, DressCodeActivity.class))
            );
        }
    }

    private void showCustomToast(String message) {
        LayoutInflater inflater = getLayoutInflater();
        View layout = inflater.inflate(R.layout.layout_custom_toast, null);
        
        TextView text = layout.findViewById(R.id.toastText);
        text.setText(message);

        Toast toast = new Toast(getApplicationContext());
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setView(layout);
        toast.setGravity(android.view.Gravity.BOTTOM, 0, 150);
        toast.show();
    }

    private int getSelectedCourseCount() {
        if (chipGroupCourseCount == null) return 10;
        int checkedId = chipGroupCourseCount.getCheckedChipId();
        if (checkedId == R.id.chip3) return 3;
        if (checkedId == R.id.chip5) return 5;
        return 10;
    }

    private void analyzeResumeLocally() {
        showCustomToast("AI is analyzing with NLP...");
        int limit = getSelectedCourseCount();
        
        LocalResumeAnalyzer.analyze(this, selectedPdfUri, limit, new LocalResumeAnalyzer.AnalysisCallback() {
            @Override
            public void onResult(JSONObject obj) {
                runOnUiThread(() -> {
                    try {
                        int score = obj.getInt("resume_score");
                        JSONArray skills = obj.getJSONArray("skills");
                        JSONArray gaps = obj.getJSONArray("missing_skills");
                        JSONArray courses = obj.getJSONArray("recommended_courses");
                        String primaryRole = obj.getString("primary_role");

                        skillsForJob.clear();
                        StringBuilder skillsText = new StringBuilder();
                        for (int i = 0; i < skills.length(); i++) {
                            String skill = skills.getString(i);
                            skillsText.append("• ").append(skill).append("\n");
                            skillsForJob.add(skill);
                        }

                        StringBuilder gapText = new StringBuilder();
                        for (int i = 0; i < gaps.length(); i++) {
                            gapText.append("• ").append(gaps.getString(i)).append("\n");
                        }

                        courseList.clear();
                        for (int i = 0; i < courses.length(); i++) {
                            String line = courses.getString(i);
                            if (line.contains(" - ")) {
                                String[] parts = line.split(" - ");
                                String titlePart = parts[0];
                                String url = parts[1];
                                String platform = "Online";
                                if (titlePart.contains("(") && titlePart.contains(")")) {
                                    platform = titlePart.substring(titlePart.lastIndexOf("(") + 1, titlePart.lastIndexOf(")"));
                                    titlePart = titlePart.substring(0, titlePart.lastIndexOf("(")).trim();
                                }
                                courseList.add(new Course(titlePart, platform, url));
                            }
                        }

                        if (progressScore != null) progressScore.setProgress(score);
                        if (tvScore != null) tvScore.setText("Resume Score: " + score + "%");
                        if (tvSkills != null) tvSkills.setText(skillsText.toString());
                        if (tvJob != null) tvJob.setText("Primary Role: " + primaryRole);
                        if (tvGap != null) tvGap.setText(gapText.length() == 0 ? "No skill gaps 🎉" : gapText.toString());
                        
                        if (cardInsights != null) cardInsights.setVisibility(View.VISIBLE);
                        if (!courseList.isEmpty() && cardCourses != null) {
                            cardCourses.setVisibility(View.VISIBLE);
                            if (courseAdapter != null) courseAdapter.notifyDataSetChanged();
                        }

                        SharedPreferences.Editor editor = getSharedPreferences("resume_data", MODE_PRIVATE).edit();
                        editor.putInt("score", score);
                        editor.putString("skills", skillsText.toString());
                        editor.putString("job", primaryRole);
                        editor.putString("gap", gapText.toString());
                        editor.putString("courses_data", courses.toString());
                        editor.apply();

                        showCustomToast("NLP Analysis Complete!");

                    } catch (Exception e) {
                        Toast.makeText(DashboardActivity.this, "Analysis error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> Toast.makeText(DashboardActivity.this, "Error: " + error, Toast.LENGTH_LONG).show());
            }
        });
    }

    private void performGlobalJobSearch() {
        String role = tvJob != null ? tvJob.getText().toString().replace("Primary Role: ", "").trim() : "";
        if (role.isEmpty()) return;
        String query = role + (skillsForJob.isEmpty() ? "" : " " + skillsForJob.get(0));
        String url = "https://www.linkedin.com/jobs/search/?keywords=" + Uri.encode(query);
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }

    private void loadSavedAnalysis() {
        SharedPreferences sp = getSharedPreferences("resume_data", MODE_PRIVATE);
        int score = sp.getInt("score", -1);
        if (score != -1) {
            if (tvScore != null) tvScore.setText("Resume Score: " + score + "%");
            if (progressScore != null) progressScore.setProgress(score);
            if (tvSkills != null) tvSkills.setText(sp.getString("skills", ""));
            if (tvJob != null) tvJob.setText("Primary Role: " + sp.getString("job", ""));
            if (tvGap != null) tvGap.setText(sp.getString("gap", ""));
            if (cardInsights != null) cardInsights.setVisibility(View.VISIBLE);
            
            String savedCourses = sp.getString("courses_data", "");
            if (savedCourses != null && !savedCourses.isEmpty()) {
                parseAndDisplayCourses(savedCourses);
            }
        }
    }

    private void parseAndDisplayCourses(String rawData) {
        try {
            JSONArray arr = new JSONArray(rawData);
            courseList.clear();
            for (int i = 0; i < arr.length(); i++) {
                String line = arr.getString(i);
                if (line.contains(" - ")) {
                    String[] parts = line.split(" - ");
                    String titlePart = parts[0];
                    String url = parts[1];
                    String platform = "Online";
                    if (titlePart.contains("(") && titlePart.contains(")")) {
                        platform = titlePart.substring(titlePart.lastIndexOf("(") + 1, titlePart.lastIndexOf(")"));
                        titlePart = titlePart.substring(0, titlePart.lastIndexOf("(")).trim();
                    }
                    courseList.add(new Course(titlePart, platform, url));
                }
            }
            if (!courseList.isEmpty() && cardCourses != null) {
                cardCourses.setVisibility(View.VISIBLE);
                if (courseAdapter != null) courseAdapter.notifyDataSetChanged();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openPicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("application/pdf");
        startActivityForResult(intent, PICK_PDF);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_PDF && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedPdfUri = data.getData();
            showCustomToast("Resume uploaded successfully!");
            if (btnUpload != null) btnUpload.setText("Resume Ready");
        }
    }
}
