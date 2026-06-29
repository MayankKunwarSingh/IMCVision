package com.DevIndraMaya.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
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

import io.noties.markwon.Markwon;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InterviewPrepActivity extends AppCompatActivity {

    private static final int SPEECH_REQUEST_CODE = 101;
    private EditText etPrompt;
    private Button btnGenerate;
    private TextView tvResult;
    private TextInputLayout tilPrompt;
    private Markwon markwon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_interview_prep);

        // Initialize Markwon for industrial-grade formatting
        markwon = Markwon.create(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("AI Interview Coach");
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
            Toast.makeText(this, "Speech recognition not supported", Toast.LENGTH_SHORT).show();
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
            Toast.makeText(this, "Enter a job role first", Toast.LENGTH_SHORT).show();
            return;
        }

        markwon.setMarkdown(tvResult, "⏳ **AI Coach is preparing your personalized interview guide...**");

        ApiService api = ApiClient.getClient().create(ApiService.class);
        
        String systemMessage = "You are an elite Industrial Technical Interview Coach. \n" +
                "Your goal is to provide a visually stunning and professional guide.\n\n" +
                "GUIDELINES:\n" +
                "- Use ### for clear headings.\n" +
                "- Use **bolding** for important terms.\n" +
                "- Use emojis to categorize sections (🎯 Technical, 💡 Tips, ✅ Answers, ❌ Mistakes).\n" +
                "- Use horizontal lines (---) to separate sections.\n" +
                "- Use structured bullet points (•).\n" +
                "- Ensure the tone is 100% professional and industry-level.";

        GroqRequest request = new GroqRequest(
                "llama-3.3-70b-versatile",
                Arrays.asList(
                    new GroqRequest.Message("system", systemMessage),
                    new GroqRequest.Message("user", "Prepare an interview guide for: " + prompt)
                ),
                0.7,
                1500
        );

        api.getGroqCompletion("Bearer " + Config.GROQ_INTERVIEW_KEY, request).enqueue(new Callback<GroqResponse>() {
            @Override
            public void onResponse(Call<GroqResponse> call, Response<GroqResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String reply = response.body().getChoices().get(0).getMessage().getContent();
                    runOnUiThread(() -> markwon.setMarkdown(tvResult, reply));
                } else {
                    runOnUiThread(() -> markwon.setMarkdown(tvResult, "❌ **Error:** Failed to generate guide. Please try again."));
                }
            }

            @Override
            public void onFailure(Call<GroqResponse> call, Throwable t) {
                runOnUiThread(() -> markwon.setMarkdown(tvResult, "⚠️ **Connection failed:** " + t.getMessage()));
            }
        });
    }
}
