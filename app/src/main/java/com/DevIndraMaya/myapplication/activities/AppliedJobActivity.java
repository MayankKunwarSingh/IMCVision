package com.DevIndraMaya.myapplication.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.DevIndraMaya.myapplication.R;
import com.DevIndraMaya.myapplication.adapter.AppliedJobAdapter;
import com.DevIndraMaya.myapplication.model.AppliedJob;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class AppliedJobActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_applied_job);

        RecyclerView rv = findViewById(R.id.recyclerAppliedJobs);
        rv.setLayoutManager(new LinearLayoutManager(this));

        List<AppliedJob> list = new ArrayList<>();
        AppliedJobAdapter adapter = new AppliedJobAdapter(list);
        rv.setAdapter(adapter);

        String uid = FirebaseAuth.getInstance().getUid();

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .collection("appliedJobs")
                .get()
                .addOnSuccessListener(snap -> {
                    list.clear();
                    snap.forEach(d -> list.add(d.toObject(AppliedJob.class)));
                    adapter.notifyDataSetChanged();
                });
    }
}
