package com.example.flashcardgiuaki;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.flashcardgiuaki.data.Flashcard;
import com.example.flashcardgiuaki.data.FlashcardRepository;
import com.example.flashcardgiuaki.data.FlashcardSet;
import com.example.flashcardgiuaki.data.ProgressRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class QuizActivity extends AppCompatActivity {
    private static final String EXTRA_SET_ID = "extra_set_id";
    private static final long QUESTION_DURATION_MS = 15000;

    public static void start(Context context, String setId) {
        Intent i = new Intent(context, QuizActivity.class);
        i.putExtra(EXTRA_SET_ID, setId);
        context.startActivity(i);
    }

    private List<Flashcard> cards;
    private int index = 0;
    private int score = 0;
    private final Random random = new Random();
    private String setTitle = "";
    private android.os.CountDownTimer countDownTimer;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        String setId = getIntent().getStringExtra(EXTRA_SET_ID);
        FlashcardSet set = FlashcardRepository.getInstance().getSet(setId);
        cards = set != null ? new ArrayList<>(set.cards) : new ArrayList<>();
        setTitle = set != null ? set.title : "";
        Collections.shuffle(cards);

        TextView tvQ = findViewById(R.id.tvQuestion);
        android.widget.ImageView imgQ = findViewById(R.id.imgQuestion);
        TextView tvScore = findViewById(R.id.tvScore);
        TextView tvTimer = findViewById(R.id.tvTimer);
        android.widget.ProgressBar progressTimer = findViewById(R.id.progressTimer);
        Button b1 = findViewById(R.id.btnA);
        Button b2 = findViewById(R.id.btnB);
        Button b3 = findViewById(R.id.btnC);
        Button b4 = findViewById(R.id.btnD);

        ViewHolder holder = new ViewHolder(tvQ, tvScore, imgQ, tvTimer, progressTimer, new Button[]{b1,b2,b3,b4});
        nextQuestion(holder, setId);
    }

    private void nextQuestion(ViewHolder h, String setId) {
        cancelTimer();
        if (cards.isEmpty()) {
            h.tvQuestion.setText("Hết câu hỏi. Điểm: " + score);
            h.tvScore.setText("");
            for (Button b : h.options) b.setEnabled(false);
            return;
        }
        Flashcard q = cards.get(index % cards.size());
        h.tvQuestion.setText("Từ: " + q.term);
        h.tvScore.setText("Điểm: " + score);
        if (q.imageUrl != null && !q.imageUrl.isEmpty()) {
            h.img.setVisibility(android.view.View.VISIBLE);
            try {
                com.bumptech.glide.Glide.with(this).load(q.imageUrl).into(h.img);
            } catch (Exception e) {
                h.img.setVisibility(android.view.View.GONE);
            }
        } else {
            h.img.setVisibility(android.view.View.GONE);
        }

        List<String> options = new ArrayList<>();
        options.add(q.definition);
        // pick 3 random other definitions
        List<Flashcard> pool = new ArrayList<>(cards);
        Collections.shuffle(pool);
        for (Flashcard c : pool) {
            if (options.size() >= 4) break;
            if (!c.definition.equals(q.definition)) options.add(c.definition);
        }
        while (options.size() < 4) options.add(q.definition);
        Collections.shuffle(options);

        for (int i = 0; i < 4; i++) {
            String opt = options.get(i);
            Button btn = h.options[i];
            btn.setText(opt);
            btn.setEnabled(true);
            final android.graphics.drawable.Drawable originalBg = btn.getBackground();
            btn.setOnClickListener(v -> {
                boolean correct = opt.equals(q.definition);
                if (correct) {
                    score++;
                    ProgressRepository.getInstance().incrementLearned(setId);
                    com.example.flashcardgiuaki.data.HistoryRepository.getInstance()
                            .log(setId, setTitle, "quiz_correct", q.term);
                    v.animate().scaleX(1.05f).scaleY(1.05f).setDuration(100).withEndAction(() ->
                            v.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                    ).start();
                    v.setBackgroundColor(android.graphics.Color.parseColor("#C8E6C9"));
                    v.postDelayed(() -> {
                        v.setBackground(originalBg);
                        cancelTimer();
                        index++;
                        nextQuestion(h, setId);
                    }, 400);
                } else {
                    v.startAnimation(android.view.animation.AnimationUtils.loadAnimation(this, R.anim.shake));
                    v.setBackgroundColor(android.graphics.Color.parseColor("#FFCDD2"));
                    for (Button b : h.options) {
                        if (b.getText().toString().equals(q.definition)) {
                            b.setBackgroundColor(android.graphics.Color.parseColor("#C8E6C9"));
                        }
                    }
                    v.postDelayed(() -> {
                        v.setBackground(originalBg);
                        for (Button b : h.options) b.setBackground(null);
                        cancelTimer();
                        index++;
                        nextQuestion(h, setId);
                    }, 600);
                }
            });
        }

        // start per-question timer
        h.timerText.setText((QUESTION_DURATION_MS / 1000) + "s");
        h.timerProgress.setMax(100);
        h.timerProgress.setProgress(100);
        countDownTimer = new android.os.CountDownTimer(QUESTION_DURATION_MS, 50) {
            @Override public void onTick(long millisUntilFinished) {
                int pct = (int)(100 * millisUntilFinished / QUESTION_DURATION_MS);
                h.timerProgress.setProgress(pct);
                h.timerText.setText((millisUntilFinished/1000) + "s");
                if (millisUntilFinished < 4000) {
                    h.timerText.animate().scaleX(1.1f).scaleY(1.1f).setDuration(100).withEndAction(() ->
                            h.timerText.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                    ).start();
                }
            }
            @Override public void onFinish() {
                h.timerProgress.setProgress(0);
                // time out -> treat as wrong
                android.view.View qView = h.tvQuestion;
                qView.startAnimation(android.view.animation.AnimationUtils.loadAnimation(QuizActivity.this, R.anim.shake));
                qView.postDelayed(() -> {
                    index++;
                    nextQuestion(h, setId);
                }, 600);
            }
        }.start();
    }

    private void cancelTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
    }

    static class ViewHolder {
        final TextView tvQuestion;
        final TextView tvScore;
        final android.widget.ImageView img;
        final TextView timerText;
        final android.widget.ProgressBar timerProgress;
        final Button[] options;

        ViewHolder(TextView q, TextView s, android.widget.ImageView img, TextView timerText, android.widget.ProgressBar timerProgress, Button[] opts) {
            this.tvQuestion = q;
            this.tvScore = s;
            this.img = img;
            this.timerText = timerText;
            this.timerProgress = timerProgress;
            this.options = opts;
        }
    }
}


