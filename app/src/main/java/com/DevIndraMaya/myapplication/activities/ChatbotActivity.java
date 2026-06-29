package com.DevIndraMaya.myapplication.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.widget.NestedScrollView;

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

import io.noties.markwon.Markwon;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatbotActivity extends AppCompatActivity {

    private static final int SPEECH_REQUEST_CODE = 102;
    private EditText etMessage;
    private FloatingActionButton btnSend;
    private TextView tvChat;
    private TextInputLayout tilMessage;
    private Markwon markwon;
    private NestedScrollView scrollChat;
    private final StringBuilder chatHistory = new StringBuilder();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chatbot);

        // Initialize Markwon for professional Markdown rendering
        markwon = Markwon.create(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("AI Career Assistant");
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }

        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        tvChat = findViewById(R.id.tvChat);
        tilMessage = findViewById(R.id.tilMessage);
        scrollChat = findViewById(R.id.scrollChat);

        // Initial Greeting in ChatGPT Style
        renderResponse("👋 **Hello! I'm your AI Career Coach.**\n\nI can help you build a roadmap, prepare for interviews, or improve your technical skills. How can I assist you today? 🚀");

        if (btnSend != null) {
            btnSend.setOnClickListener(v -> sendMessageDirectly());
        }

        if (tilMessage != null) {
            tilMessage.setEndIconOnClickListener(v -> startVoiceRecognition());
        }
    }

    private void renderResponse(String markdown) {
        chatHistory.append(markdown).append("\n\n---\n\n");
        markwon.setMarkdown(tvChat, chatHistory.toString());
        
        // Auto-scroll to bottom
        if (scrollChat != null) {
            scrollChat.post(() -> scrollChat.fullScroll(View.FOCUS_DOWN));
        }
    }

    private void startVoiceRecognition() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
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
        if (message.isEmpty()) return;

        // Display User Message
        renderResponse("👤 **You:**\n" + message);
        etMessage.setText("");

        SharedPreferences sp = getSharedPreferences("resume_data", MODE_PRIVATE);
        String skills = sp.getString("skills", "Not analyzed yet");
        String role = sp.getString("job", "Seeking advice");

        String systemPrompt = "You are a world-class AI Career Consultant with the personality of ChatGPT. \n" +
                "Your mission is to provide visually stunning, highly structured, and deeply helpful career advice.\n\n" +
                "STYLE RULES:\n" +
                "- ALWAYS use Emojis to start every section (e.g., 🚀, 💡, 🛠, 🎯, ✅).\n" +
                "- Use ### for main headers and **bold** for key concepts.\n" +
                "- Use horizontal dividers (---) to separate different topics.\n" +
                "- Use bullet points (•) for lists to ensure maximum readability.\n" +
                "- If providing code, use triple backticks ```.\n" +
                "- Be encouraging and professional.\n\n" +
                "User Context:\n" +
                "- Current Skills: " + skills.replace("\n", ", ") + "\n" +
                "- Target Role: " + role;

        ApiService api = ApiClient.getClient().create(ApiService.class);
        GroqRequest request = new GroqRequest(
                "llama-3.3-70b-versatile",
                Arrays.asList(
                        new GroqRequest.Message("system", systemPrompt),
                        new GroqRequest.Message("user", message)
                ),
                0.7,
                1000 
        );

        api.getGroqCompletion("Bearer " + Config.GROQ_CHATBOT_KEY, request).enqueue(new Callback<GroqResponse>() {
            @Override
            public void onResponse(Call<GroqResponse> call, Response<GroqResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String reply = response.body().getChoices().get(0).getMessage().getContent();
                    runOnUiThread(() -> renderResponse("🤖 **AI Assistant:**\n" + reply));
                } else {
                    runOnUiThread(() -> renderResponse("❌ **Error:** I couldn't reach the AI brain. Please check your connection."));
                }
            }

            @Override
            public void onFailure(Call<GroqResponse> call, Throwable t) {
                runOnUiThread(() -> renderResponse("⚠️ **Network Failure:** " + t.getMessage()));
            }
        });
    }
}
