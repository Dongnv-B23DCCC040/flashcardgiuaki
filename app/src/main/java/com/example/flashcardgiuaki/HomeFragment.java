package com.example.flashcardgiuaki;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.flashcardgiuaki.data.FlashcardRepository;
import com.example.flashcardgiuaki.data.FlashcardSet;
import com.example.flashcardgiuaki.ui.FlashcardSetAdapter;

import java.util.List;
import java.util.stream.Collectors;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        RecyclerView rv = view.findViewById(R.id.rvSets);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setLayoutAnimation(android.view.animation.AnimationUtils.loadLayoutAnimation(requireContext(), R.anim.layout_fall_down));
        rv.setItemAnimator(new androidx.recyclerview.widget.DefaultItemAnimator());
        rv.addItemDecoration(new androidx.recyclerview.widget.DividerItemDecoration(requireContext(), androidx.recyclerview.widget.DividerItemDecoration.VERTICAL));
        List<FlashcardSet> allData = FlashcardRepository.getInstance().getAllSets();
        java.util.ArrayList<FlashcardSet> mutableData = new java.util.ArrayList<>(allData);
        FlashcardSetAdapter adapter = new FlashcardSetAdapter(mutableData, set -> {
            String[] options = new String[]{"Học (Flashcard)", "Làm Quiz", "Luyện nghe", "Thêm từ", "Quản lý từ vựng"};
            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle(set.title)
                    .setItems(options, (dialog, which) -> {
                        if (which == 0) {
                            LearnModeActivity.start(requireContext(), set.id);
                            requireActivity().overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                        } else if (which == 1) {
                            QuizActivity.start(requireContext(), set.id);
                            requireActivity().overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                        } else if (which == 2) {
                            ListenPracticeActivity.start(requireContext(), set.id);
                            requireActivity().overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                        } else if (which == 3) {
                            android.view.View vAdd = getLayoutInflater().inflate(R.layout.dialog_add_card, null, false);
                            android.widget.EditText etTerm = vAdd.findViewById(R.id.etTerm);
                            android.widget.EditText etDef = vAdd.findViewById(R.id.etDefinition);
                            android.widget.EditText etPron = vAdd.findViewById(R.id.etPron);
                            android.widget.EditText etImg = vAdd.findViewById(R.id.etImageUrl);
                            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                                    .setTitle("Thêm từ vào: " + set.title)
                                    .setView(vAdd)
                                    .setPositiveButton("Thêm", (d,w) -> {
                                        String term = etTerm.getText().toString().trim();
                                        String def = etDef.getText().toString().trim();
                                        String pron = etPron.getText().toString().trim();
                                        String img = etImg.getText().toString().trim();
                                        if (term.isEmpty() || def.isEmpty()) return;
                                        if (!img.isEmpty())
                                            FlashcardRepository.getInstance().addCardToSet(set.id, term, def, pron, img);
                                        else
                                            FlashcardRepository.getInstance().addCardToSet(set.id, term, def, pron);
                                        int index = mutableData.indexOf(set);
                                        if (index >= 0) rv.getAdapter().notifyItemChanged(index);
                                    })
                                    .setNegativeButton("Hủy", null)
                                    .show();
                        } else {
                            SetDetailActivity.start(requireContext(), set.id);
                            requireActivity().overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                        }
                    })
                    .show();
        });
        rv.setAdapter(adapter);

        com.google.android.material.chip.ChipGroup chipGroup = view.findViewById(R.id.chipGroupTopics);
        List<String> topics = FlashcardRepository.getInstance().getAllTopics();
        // Add 'Tất cả' chip
        // Add 'Thêm chủ đề' chip
        com.google.android.material.chip.Chip addTopicChip = new com.google.android.material.chip.Chip(requireContext());
        addTopicChip.setText("+ Thêm chủ đề");
        addTopicChip.setCheckable(false);
        chipGroup.addView(addTopicChip);

        com.google.android.material.chip.Chip allChip = new com.google.android.material.chip.Chip(requireContext());
        allChip.setText("Tất cả");
        allChip.setCheckable(true);
        allChip.setChecked(true);
        chipGroup.addView(allChip);
        for (String t : topics) {
            com.google.android.material.chip.Chip chip = new com.google.android.material.chip.Chip(requireContext());
            chip.setText(t);
            chip.setCheckable(true);
            chipGroup.addView(chip);
        }

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            String selected = null;
            for (int i = 0; i < group.getChildCount(); i++) {
                android.view.View child = group.getChildAt(i);
                if (child instanceof com.google.android.material.chip.Chip) {
                    com.google.android.material.chip.Chip c = (com.google.android.material.chip.Chip) child;
                    if (!c.isCheckable()) continue;
                    if (c.isChecked()) {
                        selected = c.getText().toString();
                        break;
                    }
                }
            }
            mutableData.clear();
            if (selected == null || selected.equals("Tất cả")) {
                mutableData.addAll(allData);
            } else {
                for (FlashcardSet s : allData) if (s.topic.equals(selected)) mutableData.add(s);
            }
            adapter.notifyDataSetChanged();
            rv.scheduleLayoutAnimation();
        });

        addTopicChip.setOnClickListener(v -> {
            android.view.View dialogView = getLayoutInflater().inflate(R.layout.dialog_create_set, null, false);
            android.widget.EditText etTitle = dialogView.findViewById(R.id.etSetTitle);
            android.widget.EditText etTopic = dialogView.findViewById(R.id.etSetTopic);
            etTitle.setText("");
            etTopic.setText("");
            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Tạo chủ đề mới")
                    .setView(dialogView)
                    .setPositiveButton("Tạo", (d, w) -> {
                        String title = etTitle.getText().toString().trim();
                        String topic = etTopic.getText().toString().trim();
                        if (topic.isEmpty()) return;
                        if (title.isEmpty()) title = "Bộ thẻ " + topic;
                        FlashcardSet newSet = FlashcardRepository.getInstance().createSet(title, topic);
                        allData.add(newSet);
                        // ensure topic chip exists
                        boolean exists = false;
                        for (int i = 0; i < chipGroup.getChildCount(); i++) {
                            android.view.View child = chipGroup.getChildAt(i);
                            if (child instanceof com.google.android.material.chip.Chip) {
                                com.google.android.material.chip.Chip c = (com.google.android.material.chip.Chip) child;
                                if (c.isCheckable() && topic.contentEquals(c.getText())) { exists = true; break; }
                            }
                        }
                        if (!exists) {
                            com.google.android.material.chip.Chip chip = new com.google.android.material.chip.Chip(requireContext());
                            chip.setText(topic);
                            chip.setCheckable(true);
                            chipGroup.addView(chip);
                            chip.setChecked(true);
                        }
                        // apply filter to new topic
                        mutableData.clear();
                        for (FlashcardSet s : allData) if (s.topic.equals(topic)) mutableData.add(s);
                        adapter.notifyDataSetChanged();
                        rv.scheduleLayoutAnimation();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });

        Button btnCreate = view.findViewById(R.id.btnCreateSet);
        btnCreate.setOnClickListener(v -> {
            android.view.View dialogView = getLayoutInflater().inflate(R.layout.dialog_create_set, null, false);
            android.widget.EditText etTitle = dialogView.findViewById(R.id.etSetTitle);
            android.widget.EditText etTopic = dialogView.findViewById(R.id.etSetTopic);
            // default topic = currently selected chip if any
            String currentTopic = null;
            for (int i = 0; i < chipGroup.getChildCount(); i++) {
                android.view.View child = chipGroup.getChildAt(i);
                if (child instanceof com.google.android.material.chip.Chip) {
                    com.google.android.material.chip.Chip c = (com.google.android.material.chip.Chip) child;
                    if (c.isCheckable() && c.isChecked() && !"Tất cả".contentEquals(c.getText())) {
                        currentTopic = c.getText().toString();
                        break;
                    }
                }
            }
            if (currentTopic != null) etTopic.setText(currentTopic);

            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Tạo bộ thẻ")
                    .setView(dialogView)
                    .setPositiveButton("Tạo", (d, w) -> {
                        String title = etTitle.getText().toString().trim();
                        String topic = etTopic.getText().toString().trim();
                        if (title.isEmpty()) title = "Bộ thẻ mới";
                        if (topic.isEmpty()) topic = "Khác";
                        FlashcardSet newSet = FlashcardRepository.getInstance().createSet(title, topic);
                        allData.add(newSet);
                        // add topic chip if needed
                        boolean exists = false;
                        for (int i = 0; i < chipGroup.getChildCount(); i++) {
                            android.view.View child = chipGroup.getChildAt(i);
                            if (child instanceof com.google.android.material.chip.Chip) {
                                com.google.android.material.chip.Chip c = (com.google.android.material.chip.Chip) child;
                                if (c.isCheckable() && topic.contentEquals(c.getText())) { exists = true; break; }
                            }
                        }
                        if (!exists) {
                            com.google.android.material.chip.Chip chip = new com.google.android.material.chip.Chip(requireContext());
                            chip.setText(topic);
                            chip.setCheckable(true);
                            chipGroup.addView(chip);
                        }
                        // update list respecting current filter
                        String selected = null;
                        for (int i = 0; i < chipGroup.getChildCount(); i++) {
                            android.view.View child = chipGroup.getChildAt(i);
                            if (child instanceof com.google.android.material.chip.Chip) {
                                com.google.android.material.chip.Chip c = (com.google.android.material.chip.Chip) child;
                                if (c.isCheckable() && c.isChecked()) { selected = c.getText().toString(); break; }
                            }
                        }
                        mutableData.clear();
                        if (selected == null || selected.equals("Tất cả")) mutableData.addAll(allData);
                        else for (FlashcardSet s : allData) if (s.topic.equals(selected)) mutableData.add(s);
                        adapter.notifyDataSetChanged();
                        rv.scheduleLayoutAnimation();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });

        return view;
    }
}


