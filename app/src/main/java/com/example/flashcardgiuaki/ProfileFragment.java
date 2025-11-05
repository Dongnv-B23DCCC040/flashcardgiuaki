package com.example.flashcardgiuaki;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        TextView tv = view.findViewById(R.id.tvProfile);
        int total = com.example.flashcardgiuaki.data.ProgressRepository.getInstance().getTotalLearnedAllSets();
        tv.setText("Tiến độ: " + total + " thẻ đã học");

        RecyclerView rv = view.findViewById(R.id.rvHistory);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        java.util.List<com.example.flashcardgiuaki.data.HistoryEntry> recent = com.example.flashcardgiuaki.data.HistoryRepository.getInstance().getRecent(50);
        rv.setAdapter(new com.example.flashcardgiuaki.ui.HistoryAdapter(recent));
        return view;
    }
}


