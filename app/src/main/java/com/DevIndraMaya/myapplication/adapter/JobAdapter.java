package com.DevIndraMaya.myapplication.adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.DevIndraMaya.myapplication.R;
import com.DevIndraMaya.myapplication.activities.JobDetailActivity;
import com.DevIndraMaya.myapplication.model.Job;

import java.util.List;

public class JobAdapter extends RecyclerView.Adapter<JobAdapter.Holder> {

    private final List<Job> jobs;

    public JobAdapter(List<Job> jobs) {
        this.jobs = jobs;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_job, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Job j = jobs.get(position);

        h.tvTitle.setText(j.getTitle());
        h.tvCompany.setText(j.getCompany());
        h.tvLocation.setText(j.getLocation());
        h.tvSalary.setText(j.getSalary());

        View.OnClickListener openDetails = v -> {
            Intent i = new Intent(v.getContext(), JobDetailActivity.class);
            i.putExtra("jobId", j.id);
            i.putExtra("jobUrl", j.getUrl());
            i.putExtra("jobTitle", j.getTitle());
            i.putExtra("jobCompany", j.getCompany());
            i.putExtra("jobLocation", j.getLocation());
            i.putExtra("jobDescription", j.getDescription());
            v.getContext().startActivity(i);
        };

        h.itemView.setOnClickListener(openDetails);
        h.btnApply.setOnClickListener(openDetails);
    }

    @Override
    public int getItemCount() {
        return jobs.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCompany, tvLocation, tvSalary;
        Button btnApply;

        Holder(View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tvJobTitle);
            tvCompany = v.findViewById(R.id.tvJobCompany);
            tvLocation = v.findViewById(R.id.tvJobLocation);
            tvSalary = v.findViewById(R.id.tvSalary);
            btnApply = v.findViewById(R.id.btnApplyNow);
        }
    }
}
