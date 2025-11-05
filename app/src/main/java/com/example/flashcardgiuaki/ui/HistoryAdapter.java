package com.example.flashcardgiuaki.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.flashcardgiuaki.R;
import com.example.flashcardgiuaki.data.HistoryEntry;
import com.example.flashcardgiuaki.data.HistoryRepository;

import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.Holder> {
    private final List<HistoryEntry> data;

    public HistoryAdapter(List<HistoryEntry> data) {
        this.data = data;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        HistoryEntry e = data.get(position);
        String actionText = e.action.equals("quiz_correct") ? "Quiz đúng" : "Học next";
        h.line1.setText(actionText + " - " + e.setTitle);
        h.line2.setText(HistoryRepository.formatTime(e.timestampMs) + " • " + e.detail);
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView line1;
        final TextView line2;
        Holder(@NonNull View itemView) {
            super(itemView);
            line1 = itemView.findViewById(R.id.tvLine1);
            line2 = itemView.findViewById(R.id.tvLine2);
        }
    }
}


