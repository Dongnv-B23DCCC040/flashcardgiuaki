package com.example.flashcardgiuaki.data;

public class Flashcard {
    public final String term;
    public final String definition;
    public final String pronunciation;
    public final String imageUrl;

    public Flashcard(String term, String definition, String pronunciation) {
        this(term, definition, pronunciation, null);
    }

    public Flashcard(String term, String definition, String pronunciation, String imageUrl) {
        this.term = term;
        this.definition = definition;
        this.pronunciation = pronunciation;
        this.imageUrl = imageUrl;
    }
}


