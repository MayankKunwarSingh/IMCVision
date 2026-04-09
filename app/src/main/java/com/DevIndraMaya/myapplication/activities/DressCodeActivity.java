package com.DevIndraMaya.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.DevIndraMaya.myapplication.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Locale;

public class DressCodeActivity extends AppCompatActivity {

    private static final int SPEECH_REQUEST_CODE = 103;
    private TextInputEditText etClothesDescription;
    private TextInputLayout tilClothes;
    private TextView tvAdvice;
    private Button btnMale, btnFemale;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dress_code);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }

        etClothesDescription = findViewById(R.id.etClothesDescription);
        tilClothes = findViewById(R.id.tilClothes);
        tvAdvice = findViewById(R.id.tvDressCodeAdvice);
        btnMale = findViewById(R.id.btnAnalyzeMale);
        btnFemale = findViewById(R.id.btnAnalyzeFemale);

        btnMale.setOnClickListener(v -> generateAdvice(true));
        btnFemale.setOnClickListener(v -> generateAdvice(false));

        if (tilClothes != null) {
            tilClothes.setEndIconOnClickListener(v -> startVoiceRecognition());
        }
    }

    private void startVoiceRecognition() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Describe your clothes...");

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
                etClothesDescription.setText(result.get(0));
            }
        }
    }

    private void generateAdvice(boolean isMale) {
        String input = etClothesDescription.getText().toString().toLowerCase().trim();

        if (input.isEmpty()) {
            Toast.makeText(this, "Please describe the clothes you have", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder advice = new StringBuilder();
        advice.append("👔 AI Stylist Recommendation (").append(isMale ? "Male" : "Female").append(")\n\n");

        if (isMale) {
            if (input.contains("white shirt") && (input.contains("black") || input.contains("navy"))) {
                advice.append("Exquisite choice! A crisp white shirt paired with black or navy blue trousers is the gold standard for interviews. ");
                advice.append("Ensure your belt matches your shoes (preferably black leather).");
            } else if (input.contains("blue shirt") || input.contains("light blue")) {
                advice.append("Light blue is a very professional color. Pair it with dark grey or charcoal trousers. ");
                advice.append("Avoid bright colored ties; a dark silk tie would look perfect.");
            } else {
                advice.append("Based on what you have: Try to pick the lightest colored shirt and darkest trousers. ");
                advice.append("Make sure clothes are well-ironed. A silver watch can add a touch of professionalism.");
            }
            advice.append("\n\nPro-Tip: Clean, polished shoes are noticed immediately by recruiters.");
        } else {
            if (input.contains("kurti") || input.contains("suit")) {
                advice.append("A formal Kurti or Salwar Suit is very professional. Stick to solid colors or subtle patterns. ");
                advice.append("Avoid heavy embroidery. Pair it with a simple dupatta if applicable.");
            } else if (input.contains("shirt") || input.contains("blouse")) {
                advice.append("A formal shirt or blouse paired with trousers or a knee-length skirt is an excellent western formal choice. ");
                advice.append("Stick to neutral tones like beige, white, or light pink.");
            } else {
                advice.append("General Recommendation: Focus on comfort and elegance. ");
                advice.append("Choose clothes that fit well but aren't too tight. Minimal jewelry is preferred.");
            }
            advice.append("\n\nPro-Tip: Keep your hair neat and stick to natural makeup tones.");
        }

        tvAdvice.setText(advice.toString());
        etClothesDescription.setText("");
    }
}
