package com.example.flashcardgiuaki.data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class FlashcardRepository {
    private static FlashcardRepository instance;
    private final Map<String, FlashcardSet> idToSet = new HashMap<>();

    public static synchronized FlashcardRepository getInstance() {
        if (instance == null) {
            instance = new FlashcardRepository();
        }
        return instance;
    }

    private FlashcardRepository() {
        seed();
    }

    public List<FlashcardSet> getAllSets() {
        return new ArrayList<>(idToSet.values());
    }

    public FlashcardSet getSet(String id) {
        return idToSet.get(id);
    }

    public void addCardToSet(String setId, String term, String definition, String pronunciation) {
        FlashcardSet set = idToSet.get(setId);
        if (set == null) return;
        set.cards.add(new Flashcard(term, definition, pronunciation));
    }

    public void addCardToSet(String setId, String term, String definition, String pronunciation, String imageUrl) {
        FlashcardSet set = idToSet.get(setId);
        if (set == null) return;
        set.cards.add(new Flashcard(term, definition, pronunciation, imageUrl));
    }

    public void updateCardInSet(String setId, int index, String term, String definition, String pronunciation) {
        FlashcardSet set = idToSet.get(setId);
        if (set == null) return;
        if (index < 0 || index >= set.cards.size()) return;
        set.cards.set(index, new Flashcard(term, definition, pronunciation));
    }

    public void updateCardInSet(String setId, int index, String term, String definition, String pronunciation, String imageUrl) {
        FlashcardSet set = idToSet.get(setId);
        if (set == null) return;
        if (index < 0 || index >= set.cards.size()) return;
        set.cards.set(index, new Flashcard(term, definition, pronunciation, imageUrl));
    }

    public void deleteCardInSet(String setId, int index) {
        FlashcardSet set = idToSet.get(setId);
        if (set == null) return;
        if (index < 0 || index >= set.cards.size()) return;
        set.cards.remove(index);
    }

    public FlashcardSet createSet(String title) {
        String id = UUID.randomUUID().toString();
        FlashcardSet set = new FlashcardSet(id, title, "Khác");
        idToSet.put(id, set);
        return set;
    }

    public FlashcardSet createSet(String title, String topic) {
        String id = UUID.randomUUID().toString();
        FlashcardSet set = new FlashcardSet(id, title, topic);
        idToSet.put(id, set);
        return set;
    }

    public List<String> getAllTopics() {
        List<String> topics = new ArrayList<>();
        for (FlashcardSet s : idToSet.values()) {
            if (!topics.contains(s.topic)) topics.add(s.topic);
        }
        return topics;
    }

    private void seed() {
        FlashcardSet set1 = createSet("English Basics", "Từ vựng cơ bản");
        set1.cards.add(new Flashcard("apple", "quả táo", "ˈæp.əl"));
        set1.cards.add(new Flashcard("banana", "chuối", "bəˈnɑː.nə"));
        set1.cards.add(new Flashcard("orange", "cam", "ˈɒr.ɪndʒ"));
        set1.cards.add(new Flashcard("grape", "nho", "ɡreɪp"));
        set1.cards.add(new Flashcard("water", "nước", "ˈwɔː.tər"));

        FlashcardSet set2 = createSet("Phrases", "Cụm từ thông dụng");
        set2.cards.add(new Flashcard("How are you?", "Bạn khỏe không?", "haʊ ɑː juː"));
        set2.cards.add(new Flashcard("Thank you", "Cảm ơn", "θæŋk juː"));
        set2.cards.add(new Flashcard("Goodbye", "Tạm biệt", "ɡʊdˈbaɪ"));
        set2.cards.add(new Flashcard("See you later", "Hẹn gặp lại", "siː juː ˈleɪ.tər"));
        set2.cards.add(new Flashcard("Excuse me", "Xin lỗi/Cho tôi hỏi", "ɪkˈskjuːz miː"));

        FlashcardSet set3 = createSet("Food", "Chủ đề Ẩm thực");
        set3.cards.add(new Flashcard("bread", "bánh mì", "bred"));
        set3.cards.add(new Flashcard("milk", "sữa", "mɪlk"));
        set3.cards.add(new Flashcard("rice", "cơm/gạo", "raɪs"));
        set3.cards.add(new Flashcard("noodles", "mì", "ˈnuː.dəlz"));

        FlashcardSet set4 = createSet("Travel", "Du lịch");
        set4.cards.add(new Flashcard("airport", "sân bay", "ˈeə.pɔːt"));
        set4.cards.add(new Flashcard("ticket", "vé", "ˈtɪk.ɪt"));
        set4.cards.add(new Flashcard("hotel", "khách sạn", "həʊˈtel"));
    }
}


