package com.DevIndraMaya.myapplication.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.DevIndraMaya.myapplication.R;
import com.DevIndraMaya.myapplication.model.AppliedJob;

import java.util.List;

public class AppliedJobAdapter extends RecyclerView.Adapter<AppliedJobAdapter.Holder> {

    private List<AppliedJob> list;

    public AppliedJobAdapter(List<AppliedJob> list) {
        this.list = list;
    }

    @Override
    public Holder onCreateViewHolder(ViewGroup p, int v) {
        return new Holder(LayoutInflater.from(p.getContext())
                .inflate(R.layout.row_applied_job, p, false));
    }

    @Override
    public void onBindViewHolder(Holder h, int pos) {
        AppliedJob j = list.get(pos);
        h.tvTitle.setText(j.title);
        h.tvCompany.setText(j.company);
        h.tvLocation.setText(j.location);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCompany, tvLocation;
        Holder(View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvCompany = v.findViewById(R.id.tvCompany);
            tvLocation = v.findViewById(R.id.tvLocation);
        }
    }
}
