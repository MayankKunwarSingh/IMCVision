package com.DevIndraMaya.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.DevIndraMaya.myapplication.R;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class SplashActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        MaterialCardView logoCard = findViewById(R.id.logoCard);
        TextView tvWelcome = findViewById(R.id.tvWelcome);
        TextView tvTagline = findViewById(R.id.tvTagline);
        View loader = findViewById(R.id.splashLoader);

        // 1. Logo Animation
        logoCard.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(1000)
                .setStartDelay(200)
                .start();

        // 2. Title Animation
        tvWelcome.animate()
                .alpha(1f)
                .translationY(0)
                .setDuration(800)
                .setStartDelay(800)
                .start();

        // 3. Tagline Animation
        tvTagline.animate()
                .alpha(1f)
                .setDuration(800)
                .setStartDelay(1200)
                .start();

        // 4. Check session and navigate
        new Handler(Looper.getMainLooper()).postDelayed(this::checkSession, 3500);
    }

    private void checkSession() {
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) {
            navigateToLogin();
            return;
        }

        // User is logged in, check their role
        db.collection("users").document(currentUser.getUid()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String role = documentSnapshot.getString("role");
                        if ("jobseeker".equals(role)) {
                            startActivity(new Intent(SplashActivity.this, DashboardActivity.class));
                        } else if ("recruiter".equals(role)) {
                            startActivity(new Intent(SplashActivity.this, RecruiterDashboardActivity.class));
                        } else {
                            navigateToLogin();
                        }
                    } else {
                        navigateToLogin();
                    }
                    finishTransition();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Session error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    navigateToLogin();
                });
    }

    private void navigateToLogin() {
        startActivity(new Intent(SplashActivity.this, LoginActivity.class));
        finishTransition();
    }

    private void finishTransition() {
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}
