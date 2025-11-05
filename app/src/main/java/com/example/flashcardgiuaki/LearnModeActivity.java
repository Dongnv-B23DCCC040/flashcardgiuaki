package com.example.flashcardgiuaki;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.speech.tts.TextToSpeech;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.flashcardgiuaki.data.Flashcard;
import com.example.flashcardgiuaki.data.FlashcardRepository;
import com.example.flashcardgiuaki.data.FlashcardSet;

import java.util.List;

public class LearnModeActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private static final String EXTRA_SET_ID = "extra_set_id";

    private List<Flashcard> cards;
    private int index = 0;
    private boolean showingTerm = true;
    private TextToSpeech tts;

    public static void start(Context context, String setId) {
        Intent intent = new Intent(context, LearnModeActivity.class);
        intent.putExtra(EXTRA_SET_ID, setId);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_learn_mode);

        String setId = getIntent().getStringExtra(EXTRA_SET_ID);
        FlashcardSet set = FlashcardRepository.getInstance().getSet(setId);
        cards = set != null ? set.cards : null;

        TextView tvTitle = findViewById(R.id.tvSetTitle);
        android.view.View cardView = findViewById(R.id.cardView);
        TextView tvCard = findViewById(R.id.tvCardMain);
        TextView tvPron = findViewById(R.id.tvPron);
        android.widget.ImageView img = findViewById(R.id.imgCard);
        Button btnFlip = findViewById(R.id.btnFlip);
        Button btnSpeak = findViewById(R.id.btnSpeak);
        Button btnNext = findViewById(R.id.btnNext);

        tvTitle.setText(set != null ? set.title : "Learn");

        updateCardContent(tvCard, tvPron, img);

        btnFlip.setOnClickListener(v -> {
            float scale = getResources().getDisplayMetrics().density;
            cardView.setCameraDistance(8000 * scale);
            cardView.animate().rotationYBy(180f).setDuration(300).withEndAction(() -> {
                showingTerm = !showingTerm;
                updateCardContent(tvCard, tvPron, img);
                cardView.setRotationY(0f);
            }).start();
        });

        tts = new TextToSpeech(this, this);
        btnSpeak.setOnClickListener(v -> speakCurrent());

        btnNext.setOnClickListener(v -> {
            if (cards == null || cards.isEmpty()) return;
            com.example.flashcardgiuaki.data.ProgressRepository.getInstance().incrementLearned(setId);
            com.example.flashcardgiuaki.data.HistoryRepository.getInstance()
                    .log(setId, set != null ? set.title : "", "learn_next", cards.get(index).term);
            index = (index + 1) % cards.size();
            showingTerm = true;
            updateCardContent(tvCard, tvPron, img);
        });
    }

    private void updateCardContent(TextView tvCard, TextView tvPron, android.widget.ImageView img) {
        if (cards == null || cards.isEmpty()) {
            tvCard.setText("Không có thẻ");
            tvPron.setText("");
            img.setVisibility(android.view.View.GONE);
            return;
        }
        Flashcard c = cards.get(index);
        if (showingTerm) {
            tvCard.setText(c.term);
            tvPron.setText(c.pronunciation != null && !c.pronunciation.isEmpty() ? "/" + c.pronunciation + "/" : "");
        } else {
            tvCard.setText(c.definition);
            tvPron.setText("");
        }
        if (c.imageUrl != null && !c.imageUrl.isEmpty()) {
            img.setVisibility(android.view.View.VISIBLE);
            try {
                com.bumptech.glide.Glide.with(this).load(c.imageUrl).into(img);
            } catch (Exception e) {
                img.setVisibility(android.view.View.GONE);
            }
        } else {
            img.setVisibility(android.view.View.GONE);
        }
    }

    private void speakCurrent() {
        if (tts == null || cards == null || cards.isEmpty()) return;
        Flashcard c = cards.get(index);
        String toSpeak = c.term;
        tts.speak(toSpeak, TextToSpeech.QUEUE_FLUSH, null, "LEARN_TTS");
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            try { tts.setLanguage(java.util.Locale.US); } catch (Exception ignored) {}
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (tts != null) { tts.stop(); tts.shutdown(); }
    }
}


