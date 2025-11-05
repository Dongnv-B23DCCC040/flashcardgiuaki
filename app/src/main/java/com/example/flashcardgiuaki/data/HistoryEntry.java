package com.example.flashcardgiuaki.data;

public class HistoryEntry {
    public final long timestampMs;
    public final String setId;
    public final String setTitle;
    public final String action; // e.g., "learn_next", "quiz_correct"
    public final String detail; // e.g., term or score snippet

    public HistoryEntry(long timestampMs, String setId, String setTitle, String action, String detail) {
        this.timestampMs = timestampMs;
        this.setId = setId;
        this.setTitle = setTitle;
        this.action = action;
        this.detail = detail;
    }
}


