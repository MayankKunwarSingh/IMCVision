package com.DevIndraMaya.myapplication.utils;

import android.content.Context;
import android.net.Uri;
import com.DevIndraMaya.myapplication.model.GroqRequest;
import com.DevIndraMaya.myapplication.model.GroqResponse;
import com.DevIndraMaya.myapplication.network.ApiClient;
import com.DevIndraMaya.myapplication.network.ApiService;
import com.DevIndraMaya.myapplication.network.Config;
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LocalResumeAnalyzer {

    public interface AnalysisCallback {
        void onResult(JSONObject result);
        void onError(String error);
    }

    public static void analyze(Context context, Uri uri, int courseLimit, AnalysisCallback callback) {
        new Thread(() -> {
            try {
                PDFBoxResourceLoader.init(context);
                InputStream is = context.getContentResolver().openInputStream(uri);
                PDDocument document = PDDocument.load(is);
                PDFTextStripper stripper = new PDFTextStripper();
                String text = stripper.getText(document);
                document.close();

                if (text.length() > 6000) {
                    text = text.substring(0, 6000);
                }

                performNLPAnalysis(text, courseLimit, callback);

            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        }).start();
    }

    private static void performNLPAnalysis(String resumeText, int courseLimit, AnalysisCallback callback) {
        String prompt = "Analyze the following resume text and provide analysis in JSON. " +
                "Requirements: " +
                "1. 'resume_score' (int) " +
                "2. 'primary_role' (string) " +
                "3. 'skills' (array) " +
                "4. 'missing_skills' (array) " +
                "5. 'recommended_courses' (array of exactly " + courseLimit + " strings). " +
                "Include both paid courses and free YouTube tutorials. " +
                "Each course MUST follow this format: 'Course or Tutorial Name (Platform)'. Do not include URLs. " +
                "\n\nResume Text:\n" + resumeText;

        List<GroqRequest.Message> messages = new ArrayList<>();
        messages.add(new GroqRequest.Message("system", "You are a professional HR assistant. Return valid JSON only. Recommend exactly " + courseLimit + " high-quality resources from Coursera, edX, Udemy, or YouTube. Format: 'Complete Python BootCamp (Udemy)' or 'Java Programming Tutorial (YouTube)'"));
        messages.add(new GroqRequest.Message("user", prompt));

        GroqRequest request = new GroqRequest("llama-3.1-8b-instant", messages, 0.1, 4000);
        request.setResponseFormat("json_object");

        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        String authHeader = "Bearer " + Config.GROQ_CHATBOT_KEY;

        apiService.getGroqCompletion(authHeader, request).enqueue(new Callback<GroqResponse>() {
            @Override
            public void onResponse(Call<GroqResponse> call, Response<GroqResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        String jsonString = response.body().getChoices().get(0).getMessage().getContent();
                        JSONObject result = new JSONObject(jsonString.trim());
                        
                        JSONArray originalCourses = result.getJSONArray("recommended_courses");
                        JSONArray fixedCourses = new JSONArray();
                        
                        // Limit to courseLimit just in case the AI provides more
                        int actualLimit = Math.min(originalCourses.length(), courseLimit);
                        for (int i = 0; i < actualLimit; i++) {
                            String courseName = originalCourses.getString(i);
                            String searchUrl;
                            
                            if (courseName.toLowerCase().contains("(youtube)")) {
                                searchUrl = "https://www.youtube.com/results?search_query=" + Uri.encode(courseName.replace("(YouTube)", "").trim());
                            } else {
                                searchUrl = "https://www.google.com/search?q=" + Uri.encode(courseName + " course");
                            }
                            
                            fixedCourses.put(courseName + " - " + searchUrl);
                        }
                        
                        result.put("recommended_courses", fixedCourses);
                        callback.onResult(result);
                        
                    } catch (Exception e) {
                        callback.onError("JSON Parsing error: " + e.getMessage());
                    }
                } else {
                    callback.onError("API Error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<GroqResponse> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }
}
