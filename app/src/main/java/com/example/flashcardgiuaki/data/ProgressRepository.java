package com.example.flashcardgiuaki.data;

import java.util.HashMap;
import java.util.Map;

public class ProgressRepository {
    private static ProgressRepository instance;
    private final Map<String, Integer> setIdToLearnedCount = new HashMap<>();

    public static synchronized ProgressRepository getInstance() {
        if (instance == null) instance = new ProgressRepository();
        return instance;
    }

    public void incrementLearned(String setId) {
        int v = setIdToLearnedCount.containsKey(setId) ? setIdToLearnedCount.get(setId) : 0;
        setIdToLearnedCount.put(setId, v + 1);
    }

    public int getLearned(String setId) {
        Integer v = setIdToLearnedCount.get(setId);
        return v == null ? 0 : v;
    }

    public int getTotalLearnedAllSets() {
        int sum = 0;
        for (Integer v : setIdToLearnedCount.values()) sum += v;
        return sum;
    }
}


