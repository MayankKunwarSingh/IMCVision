package com.DevIndraMaya.myapplication.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.DevIndraMaya.myapplication.R;
import com.DevIndraMaya.myapplication.adapter.ApplicantAdapter;
import com.DevIndraMaya.myapplication.model.ApplicantModel;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class ViewApplicantsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_view_applicants);

        String jobId = getIntent().getStringExtra("jobId");
        if (jobId == null) {
            Toast.makeText(this, "Invalid Job", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        RecyclerView rv = findViewById(R.id.recyclerApplicants);
        rv.setLayoutManager(new LinearLayoutManager(this));

        List<ApplicantModel> list = new ArrayList<>();
        ApplicantAdapter adapter = new ApplicantAdapter(list);
        rv.setAdapter(adapter);

        FirebaseFirestore.getInstance()
                .collection("jobs")
                .document(jobId)
                .collection("applications")
                .get()
                .addOnSuccessListener(snapshot -> {
                    list.clear();
                    snapshot.getDocuments().forEach(d -> {
                        ApplicantModel a = d.toObject(ApplicantModel.class);
                        if (a != null) {
                            list.add(a);
                        }
                    });
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}
