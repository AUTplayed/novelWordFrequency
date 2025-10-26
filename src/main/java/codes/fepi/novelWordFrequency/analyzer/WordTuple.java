package codes.fepi.novelWordFrequency.analyzer;

import java.util.List;
import java.util.Objects;

public class WordTuple {
    private final List<String> words;

    public WordTuple(List<String> words) {
        this.words = Objects.requireNonNull(words);
    }

    public List<String> getWords() {
        return words;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        WordTuple wordTuple = (WordTuple) o;
        return Objects.equals(words, wordTuple.words);
    }

    @Override
    public int hashCode() {
        return Objects.hash(words);
    }

    @Override
    public String toString() {
        return String.join(" ", words);
    }
}
