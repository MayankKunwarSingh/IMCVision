package com.DevIndraMaya.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.DevIndraMaya.myapplication.R;
import com.DevIndraMaya.myapplication.model.GroqRequest;
import com.DevIndraMaya.myapplication.model.GroqResponse;
import com.DevIndraMaya.myapplication.network.ApiClient;
import com.DevIndraMaya.myapplication.network.ApiService;
import com.DevIndraMaya.myapplication.network.Config;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InterviewPrepActivity extends AppCompatActivity {

    private static final int SPEECH_REQUEST_CODE = 101;
    private EditText etPrompt;
    private Button btnGenerate;
    private TextView tvResult;
    private TextInputLayout tilPrompt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_interview_prep);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }

        etPrompt = findViewById(R.id.etPrompt);
        btnGenerate = findViewById(R.id.btnGenerate);
        tvResult = findViewById(R.id.tvInterview);
        tilPrompt = findViewById(R.id.tilPrompt);

        if (btnGenerate != null) {
            btnGenerate.setOnClickListener(v -> generateInterviewDirectly());
        }

        if (tilPrompt != null) {
            tilPrompt.setEndIconOnClickListener(v -> startVoiceRecognition());
        }
    }

    private void startVoiceRecognition() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak the job role...");

        try {
            startActivityForResult(intent, SPEECH_REQUEST_CODE);
        } catch (Exception e) {
            Toast.makeText(this, "Speech recognition not supported on this device", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SPEECH_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            ArrayList<String> result = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (result != null && !result.isEmpty()) {
                etPrompt.setText(result.get(0));
            }
        }
    }

    private void generateInterviewDirectly() {
        String prompt = etPrompt.getText().toString().trim();

        if (prompt.isEmpty()) {
            Toast.makeText(this, "Enter interview prompt", Toast.LENGTH_SHORT).show();
            return;
        }

        tvResult.setText("AI is generating your interview guide...");

        ApiService api = ApiClient.getClient().create(ApiService.class);
        
        // Following your Python reference: System prompt + User prompt
        String systemMessage = "You are an expert technical interview coach. Provide a structured guide including:\n" +
                "1. Technical Questions\n" +
                "2. Sample Answers\n" +
                "3. Preparation Tips\n" +
                "4. Common Mistakes\n" +
                "Be concise and professional.";

        GroqRequest request = new GroqRequest(
                "llama-3.3-70b-versatile", // Using the model from your Python file
                Arrays.asList(
                    new GroqRequest.Message("system", systemMessage),
                    new GroqRequest.Message("user", prompt)
                ),
                0.7, // Temperature from Python
                1000 // Max tokens from Python
        );

        // Note: Using GROQ_CHATBOT_KEY as per your Python file's API_KEY if needed, 
        // but Config.GROQ_INTERVIEW_KEY should work if it's correct.
        String authHeader = "Bearer " + Config.GROQ_INTERVIEW_KEY;

        api.getGroqCompletion(authHeader, request).enqueue(new Callback<GroqResponse>() {
            @Override
            public void onResponse(Call<GroqResponse> call, Response<GroqResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getChoices() != null && !response.body().getChoices().isEmpty()) {
                    String reply = response.body().getChoices().get(0).getMessage().getContent();
                    tvResult.setText(reply);
                } else {
                    try {
                        String errorBody = response.errorBody() != null ? response.errorBody().string() : "Unknown Error";
                        Log.e("InterviewPrep", "API Error: " + errorBody);
                        tvResult.setText("AI Error: " + response.code() + "\nDetails: " + errorBody);
                    } catch (Exception e) {
                        tvResult.setText("AI Error: " + response.code());
                    }
                }
            }

            @Override
            public void onFailure(Call<GroqResponse> call, Throwable t) {
                tvResult.setText("Connection failed: " + t.getMessage());
                Log.e("InterviewPrep", "Failure: ", t);
            }
        });
    }
}
