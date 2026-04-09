package com.DevIndraMaya.myapplication.network;

import com.DevIndraMaya.myapplication.model.ChatRequest;
import com.DevIndraMaya.myapplication.model.ChatResponse;
import com.DevIndraMaya.myapplication.model.JobResponse;
import com.DevIndraMaya.myapplication.model.MockInterviewResponse;
import com.DevIndraMaya.myapplication.model.GroqRequest;
import com.DevIndraMaya.myapplication.model.GroqResponse;

import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;
import retrofit2.http.Url;

public interface ApiService {

    @Multipart
    @POST("upload_resume")
    Call<ResponseBody> uploadResume(@Part MultipartBody.Part resume);

    @POST("analyze_resume")
    Call<ResponseBody> analyzeResume();

    @POST("resume-chat")
    Call<ResponseBody> sendMessage(@Body ChatRequest request);

    @POST("chat")
    Call<ChatResponse> sendChat(@Body ChatRequest chatRequest);

    @POST("interview/prep")
    Call<Map<String, String>> InterviewPrep(@Body Map<String, String> body);

    @POST("interview/mock")
    Call<MockInterviewResponse> mockInterview(@Body Map<String, Object> body);

    @POST("/jobs/recommend")
    Call<JobResponse> getRecommendedJobs(@Body Map<String, Object> body);

    // --- External Job APIs ---

    @GET("https://jsearch.p.rapidapi.com/search")
    Call<ResponseBody> searchJSearch(
            @Header("X-RapidAPI-Key") String apiKey,
            @Header("X-RapidAPI-Host") String apiHost,
            @Query("query") String query,
            @Query("num_pages") int numPages
    );

    @GET
    Call<ResponseBody> fetchExternalJobs(@Url String url, 
                                       @Header("X-RapidAPI-Key") String apiKey, 
                                       @Header("X-RapidAPI-Host") String apiHost);

    @GET
    Call<ResponseBody> fetchAdzunaJobs(@Url String url);

    // --- Groq LLM API ---
    @POST("chat/completions")
    Call<GroqResponse> getGroqCompletion(
            @Header("Authorization") String authHeader,
            @Body GroqRequest request
    );
}
