package com.example.flashcardgiuaki.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.flashcardgiuaki.R;
import com.example.flashcardgiuaki.data.FlashcardSet;

import java.util.List;

public class FlashcardSetAdapter extends RecyclerView.Adapter<FlashcardSetAdapter.SetViewHolder> {

    public interface OnSetClickListener {
        void onSetClick(FlashcardSet set);
    }

    private final List<FlashcardSet> sets;
    private final OnSetClickListener listener;

    public FlashcardSetAdapter(List<FlashcardSet> sets, OnSetClickListener listener) {
        this.sets = sets;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_flashcard_set, parent, false);
        return new SetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SetViewHolder holder, int position) {
        FlashcardSet set = sets.get(position);
        holder.title.setText(set.title);
        int learned = com.example.flashcardgiuaki.data.ProgressRepository.getInstance().getLearned(set.id);
        holder.count.setText(learned + "/" + set.cards.size() + " cards");
        holder.topic.setText(set.topic);
        holder.itemView.setOnClickListener(v -> listener.onSetClick(set));
    }

    @Override
    public int getItemCount() {
        return sets.size();
    }

    static class SetViewHolder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView count;
        final TextView topic;

        SetViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvTitle);
            count = itemView.findViewById(R.id.tvCount);
            topic = itemView.findViewById(R.id.tvTopic);
        }
    }
}


