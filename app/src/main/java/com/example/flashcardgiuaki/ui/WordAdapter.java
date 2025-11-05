package com.example.flashcardgiuaki.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.flashcardgiuaki.R;
import com.example.flashcardgiuaki.data.Flashcard;

import java.util.List;

public class WordAdapter extends RecyclerView.Adapter<WordAdapter.Holder> {
    public interface Listener {
        void onEdit(int position, Flashcard card);
        void onDelete(int position, Flashcard card);
    }

    private final List<Flashcard> data;
    private final Listener listener;

    public WordAdapter(List<Flashcard> data, Listener listener) {
        this.data = data;
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_word, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Flashcard c = data.get(position);
        h.term.setText(c.term);
        h.definition.setText(c.definition);
        h.btnEdit.setOnClickListener(v -> listener.onEdit(h.getAdapterPosition(), c));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(h.getAdapterPosition(), c));
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView term; final TextView definition; final ImageButton btnEdit; final ImageButton btnDelete;
        Holder(@NonNull View itemView) {
            super(itemView);
            term = itemView.findViewById(R.id.tvTerm);
            definition = itemView.findViewById(R.id.tvDefinition);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}


