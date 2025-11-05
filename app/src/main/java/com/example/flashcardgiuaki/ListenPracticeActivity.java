package com.example.flashcardgiuaki;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.flashcardgiuaki.data.Flashcard;
import com.example.flashcardgiuaki.data.FlashcardRepository;
import com.example.flashcardgiuaki.data.FlashcardSet;

import java.util.List;
import java.util.Locale;

public class ListenPracticeActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {
    private static final String EXTRA_SET_ID = "extra_set_id";
    public static void start(Context context, String setId) {
        Intent i = new Intent(context, ListenPracticeActivity.class);
        i.putExtra(EXTRA_SET_ID, setId);
        context.startActivity(i);
    }

    private TextToSpeech tts;
    private List<Flashcard> cards;
    private int index = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listen);
        tts = new TextToSpeech(this, this);

        String setId = getIntent().getStringExtra(EXTRA_SET_ID);
        FlashcardSet set = FlashcardRepository.getInstance().getSet(setId);
        cards = set != null ? set.cards : null;

        TextView tv = findViewById(R.id.tvListenWord);
        TextView tvIpa = findViewById(R.id.tvIpa);
        Button btnListen = findViewById(R.id.btnListen);
        Button btnNext = findViewById(R.id.btnNextWord);

        update(tv, tvIpa);

        btnListen.setOnClickListener(v -> speakCurrent());
        btnNext.setOnClickListener(v -> {
            if (cards == null || cards.isEmpty()) return;
            index = (index + 1) % cards.size();
            update(tv, tvIpa);
        });
    }

    private void update(TextView tv, TextView tvIpa) {
        if (cards == null || cards.isEmpty()) {
            tv.setText("Không có từ");
            tvIpa.setText("");
            return;
        }
        Flashcard c = cards.get(index);
        tv.setText(c.term);
        tvIpa.setText("/" + (c.pronunciation == null ? "" : c.pronunciation) + "/");
    }

    private void speakCurrent() {
        if (tts == null || cards == null || cards.isEmpty()) return;
        tts.speak(cards.get(index).term, TextToSpeech.QUEUE_FLUSH, null, "UTTER_1");
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            tts.setLanguage(Locale.US);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
    }
}


