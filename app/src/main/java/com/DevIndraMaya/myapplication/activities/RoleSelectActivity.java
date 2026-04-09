package com.DevIndraMaya.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.DevIndraMaya.myapplication.R;

public class RoleSelectActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_select);

        Button btnJobSeeker = findViewById(R.id.btnJobSeeker);
        Button btnRecruiter = findViewById(R.id.btnRecruiter);

        btnJobSeeker.setOnClickListener(v ->
                startActivity(new Intent(this, DashboardActivity.class))
        );

        btnRecruiter.setOnClickListener(v ->
                startActivity(new Intent(this, RecruiterDashboardActivity.class))
        );
    }
}
