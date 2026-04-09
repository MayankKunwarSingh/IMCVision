package com.DevIndraMaya.myapplication.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.util.Log;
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
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatbotActivity extends AppCompatActivity {

    private static final int SPEECH_REQUEST_CODE = 102;
    private EditText etMessage;
    private FloatingActionButton btnSend;
    private TextView tvChat;
    private TextInputLayout tilMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chatbot);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }

        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        tvChat = findViewById(R.id.tvChat);
        tilMessage = findViewById(R.id.tilMessage);

        if (btnSend != null) {
            btnSend.setOnClickListener(v -> sendMessageDirectly());
        }

        if (tilMessage != null) {
            tilMessage.setEndIconOnClickListener(v -> startVoiceRecognition());
        }
    }

    private void startVoiceRecognition() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "How can I help you with your career?");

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
                etMessage.setText(result.get(0));
            }
        }
    }

    private void sendMessageDirectly() {
        String message = etMessage.getText().toString().trim();

        if (message.isEmpty()) {
            Toast.makeText(this, "Type a message", Toast.LENGTH_SHORT).show();
            return;
        }

        tvChat.append("\n\nYou: " + message);
        etMessage.setText("");

        // Load Resume Context from SharedPreferences (if available)
        SharedPreferences sp = getSharedPreferences("resume_data", MODE_PRIVATE);
        String skills = sp.getString("skills", "N/A");
        String role = sp.getString("job", "N/A");

        String resumeInfo = "\nResume Context:\n" +
                "- Skills: " + skills.replace("\n", ", ") + "\n" +
                "- Target Role: " + role + "\n";

        // System Prompt from your Python reference
        String systemPrompt = "You are a professional AI Career Assistant.\n" +
                "\n" +
                "Your responsibilities:\n" +
                "- Give career guidance\n" +
                "- Suggest skills to learn\n" +
                "- Help with job preparation\n" +
                "- Help with interview preparation\n" +
                "- Be concise and practical\n" +
                "- DO NOT analyze resumes\n" +
                "- DO NOT hallucinate personal data\n" +
                resumeInfo;

        ApiService api = ApiClient.getClient().create(ApiService.class);

        GroqRequest request = new GroqRequest(
                "llama-3.3-70b-versatile", // CORRECT MODEL NAME
                Arrays.asList(
                        new GroqRequest.Message("system", systemPrompt),
                        new GroqRequest.Message("user", message)
                ),
                0.6, // CORRECT temperature
                400  // CORRECT max tokens
        );

        String authHeader = "Bearer " + Config.GROQ_CHATBOT_KEY;

        api.getGroqCompletion(authHeader, request).enqueue(new Callback<GroqResponse>() {
            @Override
            public void onResponse(Call<GroqResponse> call, Response<GroqResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getChoices() != null && !response.body().getChoices().isEmpty()) {
                    String reply = response.body().getChoices().get(0).getMessage().getContent();
                    runOnUiThread(() -> tvChat.append("\n\nAI: " + reply));
                } else {
                    try {
                        String errorBody = response.errorBody() != null ? response.errorBody().string() : "Unknown Error";
                        Log.e("ChatbotActivity", "API Error: " + errorBody);
                        runOnUiThread(() -> tvChat.append("\n\nAI Error: " + response.code() + "\nDetails: " + errorBody));
                    } catch (Exception e) {
                        runOnUiThread(() -> tvChat.append("\n\nAI Error: " + response.code()));
                    }
                }
            }

            @Override
            public void onFailure(Call<GroqResponse> call, Throwable t) {
                runOnUiThread(() -> tvChat.append("\n\nConnection failed: " + t.getMessage()));
                Log.e("ChatbotActivity", "Failure: ", t);
            }
        });
    }
}
