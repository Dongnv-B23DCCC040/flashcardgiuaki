package com.example.flashcardgiuaki;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.flashcardgiuaki.data.Flashcard;
import com.example.flashcardgiuaki.data.FlashcardRepository;
import com.example.flashcardgiuaki.data.FlashcardSet;
import com.example.flashcardgiuaki.ui.WordAdapter;

import java.util.ArrayList;
import java.util.List;

public class SetDetailActivity extends AppCompatActivity {
    private static final String EXTRA_SET_ID = "extra_set_id";

    public static void start(Context ctx, String setId) {
        Intent i = new Intent(ctx, SetDetailActivity.class);
        i.putExtra(EXTRA_SET_ID, setId);
        ctx.startActivity(i);
    }

    private String setId;
    private FlashcardSet set;
    private List<Flashcard> data;
    private WordAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_set_detail);

        setId = getIntent().getStringExtra(EXTRA_SET_ID);
        set = FlashcardRepository.getInstance().getSet(setId);
        data = set != null ? set.cards : new ArrayList<>();

        TextView tvHeader = findViewById(R.id.tvSetHeader);
        tvHeader.setText(set != null ? (set.title + " • " + set.topic) : "Bộ thẻ");

        RecyclerView rv = findViewById(R.id.rvWords);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.addItemDecoration(new androidx.recyclerview.widget.DividerItemDecoration(this, androidx.recyclerview.widget.DividerItemDecoration.VERTICAL));
        adapter = new WordAdapter(data, new WordAdapter.Listener() {
            @Override
            public void onEdit(int position, Flashcard card) {
                View v = getLayoutInflater().inflate(R.layout.dialog_add_card, null, false);
                EditText etTerm = v.findViewById(R.id.etTerm);
                EditText etDef = v.findViewById(R.id.etDefinition);
                EditText etPron = v.findViewById(R.id.etPron);
                EditText etImg = v.findViewById(R.id.etImageUrl);
                etTerm.setText(card.term);
                etDef.setText(card.definition);
                etPron.setText(card.pronunciation);
                if (etImg != null) etImg.setText(card.imageUrl);
                new AlertDialog.Builder(SetDetailActivity.this)
                        .setTitle("Sửa từ")
                        .setView(v)
                        .setPositiveButton("Lưu", (d, w) -> {
                            String term = etTerm.getText().toString().trim();
                            String def = etDef.getText().toString().trim();
                            String pron = etPron.getText().toString().trim();
                            String img = etImg != null ? etImg.getText().toString().trim() : null;
                            if (term.isEmpty() || def.isEmpty()) return;
                            if (img != null && !img.isEmpty())
                                FlashcardRepository.getInstance().updateCardInSet(setId, position, term, def, pron, img);
                            else
                                FlashcardRepository.getInstance().updateCardInSet(setId, position, term, def, pron);
                            adapter.notifyItemChanged(position);
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            }

            @Override
            public void onDelete(int position, Flashcard card) {
                new AlertDialog.Builder(SetDetailActivity.this)
                        .setTitle("Xóa từ")
                        .setMessage("Bạn có chắc muốn xóa '" + card.term + "'?")
                        .setPositiveButton("Xóa", (d, w) -> {
                            FlashcardRepository.getInstance().deleteCardInSet(setId, position);
                            adapter.notifyItemRemoved(position);
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            }
        });
        rv.setAdapter(adapter);

        findViewById(R.id.btnAddWord).setOnClickListener(v -> {
            View dv = getLayoutInflater().inflate(R.layout.dialog_add_card, null, false);
            EditText etTerm = dv.findViewById(R.id.etTerm);
            EditText etDef = dv.findViewById(R.id.etDefinition);
            EditText etPron = dv.findViewById(R.id.etPron);
            EditText etImg = dv.findViewById(R.id.etImageUrl);
            new AlertDialog.Builder(SetDetailActivity.this)
                    .setTitle("Thêm từ")
                    .setView(dv)
                    .setPositiveButton("Thêm", (d, w) -> {
                        String term = etTerm.getText().toString().trim();
                        String def = etDef.getText().toString().trim();
                        String pron = etPron.getText().toString().trim();
                        String img = etImg != null ? etImg.getText().toString().trim() : null;
                        if (term.isEmpty() || def.isEmpty()) return;
                        if (img != null && !img.isEmpty())
                            FlashcardRepository.getInstance().addCardToSet(setId, term, def, pron, img);
                        else
                            FlashcardRepository.getInstance().addCardToSet(setId, term, def, pron);
                        adapter.notifyItemInserted(data.size() - 1);
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
    }
}


