package codes.fepi.novelWordFrequency.analyzer;

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;

public class TupleData {
    private final Map<Integer, AtomicInteger> chapterWordFrequency = new TreeMap<>();

    public Map<Integer, AtomicInteger> getChapterWordFrequency() {
        return chapterWordFrequency;
    }

    public int getTotalCount() {
        return chapterWordFrequency.values().stream().mapToInt(AtomicInteger::get).sum();
    }
}
