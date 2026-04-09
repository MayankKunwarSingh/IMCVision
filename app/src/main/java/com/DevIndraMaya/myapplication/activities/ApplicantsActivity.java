package com.DevIndraMaya.myapplication.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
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

public class ApplicantsActivity extends AppCompatActivity {

    private LinearLayout layoutEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_applicants);

        String jobId = getIntent().getStringExtra("jobId");
        if (jobId == null) {
            finish();
            return;
        }

        RecyclerView recycler = findViewById(R.id.recyclerApplicants);
        layoutEmpty = findViewById(R.id.layoutEmptyApplicants);
        
        recycler.setLayoutManager(new LinearLayoutManager(this));

        List<ApplicantModel> list = new ArrayList<>();
        ApplicantAdapter adapter = new ApplicantAdapter(list);
        recycler.setAdapter(adapter);

        FirebaseFirestore.getInstance()
                .collection("jobs")
                .document(jobId)
                .collection("applications")
                .get()
                .addOnSuccessListener(snapshot -> {
                    list.clear();
                    if (snapshot.isEmpty()) {
                        layoutEmpty.setVisibility(View.VISIBLE);
                        recycler.setVisibility(View.GONE);
                    } else {
                        layoutEmpty.setVisibility(View.GONE);
                        recycler.setVisibility(View.VISIBLE);
                        snapshot.forEach(doc ->
                                list.add(doc.toObject(ApplicantModel.class))
                        );
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}
