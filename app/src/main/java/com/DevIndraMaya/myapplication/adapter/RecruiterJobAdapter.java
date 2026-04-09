package com.DevIndraMaya.myapplication.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.DevIndraMaya.myapplication.R;
import com.DevIndraMaya.myapplication.model.Job;

import java.util.List;

public class RecruiterJobAdapter extends RecyclerView.Adapter<RecruiterJobAdapter.Holder> {

    private final List<Job> jobs;
    private final OnJobInteractionListener listener;

    public RecruiterJobAdapter(List<Job> jobs, OnJobInteractionListener listener) {
        this.jobs = jobs;
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_recruiter_job, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Job j = jobs.get(position);

        h.tvTitle.setText(j.getTitle());
        h.tvMeta.setText(String.format("%s • %s", j.getLocation(), j.getSalary()));

        h.itemView.setOnClickListener(v -> listener.onViewApplicants(j));
        h.btnDelete.setOnClickListener(v -> listener.onDeleteJob(j));
        h.btnViewApplicants.setOnClickListener(v -> listener.onViewApplicants(j));
    }

    @Override
    public int getItemCount() {
        return jobs.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvMeta, tvApplicantCount;
        ImageButton btnDelete;
        View btnViewApplicants;

        Holder(View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tvJobTitle);
            tvMeta = v.findViewById(R.id.tvJobMeta);
            tvApplicantCount = v.findViewById(R.id.tvApplicantCount);
            btnDelete = v.findViewById(R.id.btnDelete);
            btnViewApplicants = v.findViewById(R.id.btnViewApplicants);
        }
    }

    public interface OnJobInteractionListener {
        void onViewApplicants(Job job);
        void onDeleteJob(Job job);
    }
}
