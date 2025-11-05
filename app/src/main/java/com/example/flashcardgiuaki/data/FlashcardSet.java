package com.example.flashcardgiuaki.data;

import java.util.ArrayList;
import java.util.List;

public class FlashcardSet {
    public final String id;
    public final String title;
    public final String topic;
    public final List<Flashcard> cards = new ArrayList<>();

    public FlashcardSet(String id, String title, String topic) {
        this.id = id;
        this.title = title;
        this.topic = topic;
    }
}


