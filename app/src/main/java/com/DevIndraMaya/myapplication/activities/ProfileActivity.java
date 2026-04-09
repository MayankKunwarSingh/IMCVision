package com.DevIndraMaya.myapplication.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.DevIndraMaya.myapplication.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvEmail, tvProfileName;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private String userRole = "Loading...";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Header & Profile Info
        tvEmail = findViewById(R.id.tvEmail);
        tvProfileName = findViewById(R.id.tvProfileName);
        ImageButton btnBack = findViewById(R.id.btnBack);

        // Main Menu Items
        LinearLayout itemMyProfile = findViewById(R.id.itemMyProfile);
        LinearLayout itemChangePassword = findViewById(R.id.itemChangePassword);
        LinearLayout itemContactUs = findViewById(R.id.itemContactUs);
        LinearLayout itemFeedback = findViewById(R.id.itemFeedback);
        LinearLayout itemDeleteAccount = findViewById(R.id.itemDeleteAccount);
        LinearLayout btnLogout = findViewById(R.id.btnLogout);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        loadUserData();

        if (btnBack != null) btnBack.setOnClickListener(v -> finish());
        if (btnLogout != null) btnLogout.setOnClickListener(v -> showLogoutConfirmation());
        if (itemMyProfile != null) itemMyProfile.setOnClickListener(v -> showUserDetailsDialog());
        if (itemChangePassword != null) itemChangePassword.setOnClickListener(v -> sendResetEmail());
        if (itemContactUs != null) itemContactUs.setOnClickListener(v -> showContactUsDialog());
        if (itemFeedback != null) itemFeedback.setOnClickListener(v -> showFeedbackDialog());
        if (itemDeleteAccount != null) itemDeleteAccount.setOnClickListener(v -> showReauthAndDeleteDialog());
    }

    private void showFeedbackDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.ModernDialog);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_feedback, null);
        
        TextInputEditText etFeedback = view.findViewById(R.id.etFeedback);
        MaterialButton btnSubmit = view.findViewById(R.id.btnSubmitFeedback);
        MaterialButton btnCancel = view.findViewById(R.id.btnCancelFeedback);

        builder.setView(view);
        AlertDialog dialog = builder.create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnSubmit.setOnClickListener(v -> {
            String message = etFeedback.getText().toString().trim();
            if (message.isEmpty()) {
                Toast.makeText(this, "Please write something first", Toast.LENGTH_SHORT).show();
                return;
            }
            sendFeedbackEmail(message);
            dialog.dismiss();
        });

        dialog.show();
    }

    private void sendFeedbackEmail(String message) {
        String recipient = "imcvision.support@gmail.com";
        String subject = "App Feedback from " + (tvProfileName != null ? tvProfileName.getText().toString() : "User");
        
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:")); 
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{recipient});
        intent.putExtra(Intent.EXTRA_SUBJECT, subject);
        intent.putExtra(Intent.EXTRA_TEXT, message);

        try {
            startActivity(Intent.createChooser(intent, "Choose Email App"));
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
        }
    }

    private void showLogoutConfirmation() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.ModernDialog);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_confirm_logout, null);
        MaterialButton btnCancel = view.findViewById(R.id.btnCancelLogout);
        MaterialButton btnConfirm = view.findViewById(R.id.btnConfirmLogout);
        builder.setView(view);
        AlertDialog dialog = builder.create();
        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnConfirm.setOnClickListener(v -> { dialog.dismiss(); performLogout(); });
        dialog.show();
    }

    private void showUserDetailsDialog() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.ModernDialog);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_user_details, null);
        TextView name = view.findViewById(R.id.dialogName);
        TextView email = view.findViewById(R.id.dialogEmail);
        TextView role = view.findViewById(R.id.dialogRole);
        MaterialButton btnClose = view.findViewById(R.id.btnDialogClose);
        name.setText(tvProfileName.getText().toString());
        email.setText(user.getEmail());
        role.setText(userRole);
        builder.setView(view);
        AlertDialog dialog = builder.create();
        if (btnClose != null) btnClose.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void showContactUsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.ModernDialog);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_contact_us, null);
        
        TextView tvSupportEmail = view.findViewById(R.id.dialogSupportEmail); // Needs ID in XML
        TextView tvHelpline = view.findViewById(R.id.dialogHelpline); // Needs ID in XML
        MaterialButton btnClose = view.findViewById(R.id.btnContactClose);

        if (tvSupportEmail != null) tvSupportEmail.setText("imcvision.support@gmail.com");
        if (tvHelpline != null) tvHelpline.setText("+91 7676313278");

        builder.setView(view);
        AlertDialog dialog = builder.create();
        if (btnClose != null) btnClose.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void performLogout() {
        auth.signOut();
        getSharedPreferences("resume_data", MODE_PRIVATE).edit().clear().apply();
        Intent i = new Intent(this, LoginActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    private void loadUserData() {
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            if (tvEmail != null) tvEmail.setText(user.getEmail());
            db.collection("users").document(user.getUid())
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String name = documentSnapshot.getString("name");
                            userRole = documentSnapshot.getString("role");
                            if (name != null && !name.isEmpty() && tvProfileName != null) tvProfileName.setText(name);
                        }
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Failed to load profile", Toast.LENGTH_SHORT).show());
        }
    }

    private void sendResetEmail() {
        FirebaseUser user = auth.getCurrentUser();
        if (user != null && user.getEmail() != null) {
            auth.sendPasswordResetEmail(user.getEmail())
                    .addOnSuccessListener(unused -> Toast.makeText(this, "Reset email sent to " + user.getEmail(), Toast.LENGTH_LONG).show())
                    .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
        }
    }

    private void showReauthAndDeleteDialog() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null || user.getEmail() == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.ModernDialog);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_verify_password, null);
        TextInputEditText etPassword = view.findViewById(R.id.etVerifyPassword);
        MaterialButton btnCancel = view.findViewById(R.id.btnCancelDelete);
        MaterialButton btnConfirm = view.findViewById(R.id.btnConfirmDelete);
        builder.setView(view);
        AlertDialog dialog = builder.create();
        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnConfirm.setOnClickListener(v -> {
            String password = etPassword.getText().toString().trim();
            if (password.isEmpty()) return;
            dialog.dismiss();
            reauthenticateAndDelete(user, password);
        });
        dialog.show();
    }

    private void reauthenticateAndDelete(FirebaseUser user, String password) {
        if (user.getEmail() == null) return;
        AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), password);
        user.reauthenticate(credential).addOnCompleteListener(task -> {
            if (task.isSuccessful()) deleteAccount();
            else Toast.makeText(this, "Incorrect password", Toast.LENGTH_SHORT).show();
        });
    }

    private void deleteAccount() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;
        db.collection("users").document(user.getUid()).delete()
                .addOnSuccessListener(unused -> user.delete()
                        .addOnSuccessListener(aVoid -> {
                            getSharedPreferences("resume_data", MODE_PRIVATE).edit().clear().apply();
                            Intent i = new Intent(ProfileActivity.this, LoginActivity.class);
                            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(i);
                            finish();
                        }));
    }
}
