package com.DevIndraMaya.myapplication.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.DevIndraMaya.myapplication.R;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText etEmail, etPassword, etFullName;
    private RadioGroup rgRole;
    private Button btnRegister, tvLogin;
    private CheckBox cbPrivacyPolicy;
    private TextView tvPrivacyPolicyLink;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etFullName = findViewById(R.id.etFullName);
        rgRole = findViewById(R.id.rgRole);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);
        cbPrivacyPolicy = findViewById(R.id.cbPrivacyPolicy);
        tvPrivacyPolicyLink = findViewById(R.id.tvPrivacyPolicyLink);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnRegister.setOnClickListener(v -> registerUser());
        
        if (tvLogin != null) {
            tvLogin.setOnClickListener(v -> {
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            });
        }

        tvPrivacyPolicyLink.setOnClickListener(v -> showPrivacyPolicyDialog());
    }

    private void showPrivacyPolicyDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_privacy_policy, null);
        
        TextView tvPolicyContent = view.findViewById(R.id.tvPolicyContent);
        MaterialButton btnAccept = view.findViewById(R.id.btnAcceptPolicy);

        String policy = "<b>IMCVision – Privacy Policy</b><br>" +
                "Last Updated: March 2025<br><br>" +
                "<b>1. Information We Collect</b><br>" +
                "• <b>Personal:</b> Email and Name (via Firebase Auth).<br>" +
                "• <b>Professional:</b> Resumes, skills, and target roles.<br>" +
                "• <b>AI Content:</b> Chat messages and career queries.<br>" +
                "• <b>Files:</b> Temporary access to user-selected PDF resumes.<br><br>" +
                "<b>2. How We Use Information</b><br>" +
                "To provide AI resume scoring, career guidance, job matching, and recruiter insights. We do not sell your data.<br><br>" +
                "<b>3. Third-Party Services</b><br>" +
                "We use Google Firebase (storage/auth), Groq AI (real-time analysis), and RapidAPI (job listings). Data is transmitted securely and is not used for training third-party models.<br><br>" +
                "<b>4. App Permissions</b><br>" +
                "Storage access is requested solely for uploading your resume PDF. We do not access other personal files.<br><br>" +
                "<b>5. Account Deletion</b><br>" +
                "You can delete your account via app settings or by emailing <b>imcvision.support@gmail.com</b>. All data will be permanently removed from our servers.<br><br>" +
                "<b>6. Children's Privacy</b><br>" +
                "IMCVision is intended for users aged 18 and over.<br><br>" +
                "By using this app, you agree to these terms.";

        tvPolicyContent.setText(Html.fromHtml(policy, Html.FROM_HTML_MODE_LEGACY));

        view.setBackground(ContextCompat.getDrawable(this, R.drawable.rounded_dialog_bg));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        btnAccept.setOnClickListener(v -> dialog.dismiss());
        
        dialog.show();
    }

    private void registerUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String fullName = etFullName != null ? etFullName.getText().toString().trim() : "";

        int selectedRoleId = rgRole.getCheckedRadioButtonId();

        if (email.isEmpty() || password.isEmpty() || selectedRoleId == -1) {
            Toast.makeText(this, "Fill all fields & select role", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!cbPrivacyPolicy.isChecked()) {
            Toast.makeText(this, "Please agree to the Privacy Policy", Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton rb = findViewById(selectedRoleId);
        String role = rb.getTag().toString(); // "jobseeker" or "recruiter"

        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {

                    String uid = result.getUser().getUid();

                    Map<String, Object> user = new HashMap<>();
                    user.put("email", email);
                    user.put("name", fullName);
                    user.put("role", role);

                    db.collection("users")
                            .document(uid)
                            .set(user)
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(this, "Registration successful", Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(this, LoginActivity.class));
                                finish();
                            });
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show()
                );
    }
}
