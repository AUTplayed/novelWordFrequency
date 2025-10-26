package codes.fepi.novelWordFrequency;

import codes.fepi.novelWordFrequency.analyzer.Analyzer;
import com.google.common.collect.EvictingQueue;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Processor {

    private static final Pattern CHAPTER = Pattern.compile("^Chapter (\\d{1,4}):");
    private static final Pattern WORD = Pattern.compile("^\\W{0,3}(.+?)\\W{0,3}$");

    private int chapter = 0;
    private final EvictingQueue<String> buffer = EvictingQueue.create(Config.bufferSize);

    private final Analyzer analyzer;

    public Processor(Analyzer analyzer) {
        this.analyzer = Objects.requireNonNull(analyzer);
    }

    public void processLine(final String line) {
        updateChapter(line);
        if (chapter < 1) {
            return;
        }
        buffer.clear();
        final String[] words = line.split(" ");
        for (String word : words) {
            processWord(word);
        }
    }

    private void processWord(final String word) {
        String coreWord = word.trim();
        if (coreWord.isEmpty()) {
            return;
        }
        final Matcher wordMatcher = WORD.matcher(coreWord);
        if (wordMatcher.find()) {
            coreWord = wordMatcher.group(1);
        } else {
            throw new IllegalStateException("Not a word? " + coreWord);
        }
        coreWord = coreWord.toLowerCase(Locale.US);
        buffer.add(coreWord);
        analyzer.analyzeSequence(buffer.stream().toList(), chapter);
    }

    private void updateChapter(final String line) {
        final Matcher chapterMatcher = CHAPTER.matcher(line);

        if (chapterMatcher.find()) {
            final int newChapter = Integer.parseInt(chapterMatcher.group(1));
            if (newChapter != chapter + 1) {
                throw new IllegalStateException("Did not detect chapter " + (chapter + 1) + " but instead got chapter " + newChapter);
            }
            chapter = newChapter;
            System.out.println("Reading Chapter " + chapter);
        }
    }
}
