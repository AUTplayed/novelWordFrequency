package codes.fepi.novelWordFrequency.analyzer;

import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Analyzer {

    private final Map<WordTuple, TupleData> tupleCountMap = new HashMap<>();

    public void analyzeSequence(final List<String> wordSequence, int chapter) {
        // newest word is the last element, that's why we go backwards
        final List<String> workingTuple = new ArrayList<>(wordSequence.size());
        for (int i = wordSequence.size() - 1; i >= 0; i--) {
            workingTuple.add(wordSequence.get(i));
            tupleCountMap.computeIfAbsent(new WordTuple(new ArrayList<>(workingTuple.reversed())), wordTuple -> new TupleData())
                    .getChapterWordFrequency().computeIfAbsent(chapter, integer -> new AtomicInteger(0)).incrementAndGet();
        }
    }

    public void printOverview() {
        final Map<Integer, Map.Entry<WordTuple, TupleData>> frequencyMap = new TreeMap<>(Comparator.reverseOrder());
        for (Map.Entry<WordTuple, TupleData> entry : tupleCountMap.entrySet()) {
            if (entry.getKey().toString().contains("sample")) {
                frequencyMap.put(entry.getValue().getTotalCount(), entry);
            }
        }
        frequencyMap.entrySet().stream().limit(50).forEach(entry -> {
            System.out.println(entry.getValue().getKey().toString() + ": " + entry.getValue().getValue().getTotalCount());
        });
    }

    public void exportTopX(final int topX, final int totalChapters, final Path outputFile) throws IOException {
        final Map<Integer, List<Map.Entry<WordTuple, TupleData>>> groupedByWordCount = new TreeMap<>();
        for (var tuple : tupleCountMap.entrySet()) {
            groupedByWordCount.computeIfAbsent(tuple.getKey().getWords().size(), integer -> new ArrayList<>())
                    .add(tuple);
        }

        outputFile.toFile().createNewFile();
        try (var writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(outputFile.toFile()), StandardCharsets.UTF_8))) {
            writer.newLine();
            writer.write("totalOccurrence,sequenceLength,sequence");
            for (int i = 1; i <= totalChapters; i++) {
                writer.write("," + i);
            }
            writer.newLine();
            for (var integerListEntry : groupedByWordCount.entrySet()) {
                System.out.println("exporting sequences with length " + integerListEntry.getKey());
                final List<Map.Entry<WordTuple, TupleData>> rankedTuples = integerListEntry.getValue().stream()
                        .sorted(Comparator.<Map.Entry<WordTuple, TupleData>, Integer>comparing(entry -> entry.getValue().getTotalCount()).reversed())
                        .toList();
                for (int i = 0; i < Math.min(rankedTuples.size(), topX); i++) {
                    final Map.Entry<WordTuple, TupleData> topXEntry = rankedTuples.get(i);
                    writer.write(String.format("%s,%s,%s", topXEntry.getValue().getTotalCount(), topXEntry.getKey().getWords().size(), topXEntry.getKey().toString()));
                    for (int j = 1; j <= totalChapters; j++) {
                        final AtomicInteger chapterCount = topXEntry.getValue().getChapterWordFrequency().get(j);
                        if (chapterCount == null) {
                            writer.write(",");
                        } else {
                            writer.write("," + chapterCount.get());
                        }
                    }
                    writer.newLine();
                }
            }
        }
    }


}
