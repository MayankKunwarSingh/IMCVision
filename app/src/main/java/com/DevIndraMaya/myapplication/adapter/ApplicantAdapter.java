package com.DevIndraMaya.myapplication.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.DevIndraMaya.myapplication.R;
import com.DevIndraMaya.myapplication.model.ApplicantModel;

import java.util.List;

public class ApplicantAdapter extends RecyclerView.Adapter<ApplicantAdapter.Holder> {

    private final List<ApplicantModel> applicants;

    public ApplicantAdapter(List<ApplicantModel> applicants) {
        this.applicants = applicants;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_applicant, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.tvEmail.setText(applicants.get(position).email);
    }

    @Override
    public int getItemCount() {
        return applicants.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView tvEmail;

        Holder(View itemView) {
            super(itemView);
            tvEmail = itemView.findViewById(R.id.tvApplicantEmail);
        }
    }
}
