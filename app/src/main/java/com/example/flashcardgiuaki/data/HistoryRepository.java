package com.example.flashcardgiuaki.data;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryRepository {
    private static HistoryRepository instance;
    private final ArrayList<HistoryEntry> entries = new ArrayList<>();

    public static synchronized HistoryRepository getInstance() {
        if (instance == null) instance = new HistoryRepository();
        return instance;
    }

    public void log(String setId, String setTitle, String action, String detail) {
        entries.add(0, new HistoryEntry(System.currentTimeMillis(), setId, setTitle, action, detail));
        if (entries.size() > 500) entries.remove(entries.size() - 1);
    }

    public List<HistoryEntry> getRecent(int limit) {
        if (limit >= entries.size()) return Collections.unmodifiableList(entries);
        return Collections.unmodifiableList(entries.subList(0, limit));
    }

    public static String formatTime(long millis) {
        return new SimpleDateFormat("HH:mm dd/MM", Locale.getDefault()).format(new Date(millis));
    }
}


