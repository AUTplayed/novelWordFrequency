package codes.fepi.novelWordFrequency;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public class Reader {
    private final Path path;
    private final Processor processor;

    public Reader(Path path, Processor processor) {
        this.path = Objects.requireNonNull(path);
        this.processor = Objects.requireNonNull(processor);
    }

    public void startReading() throws IOException {
        try (BufferedReader bufferedReader = Files.newBufferedReader(path)) {
            int lineCount = 1;
            String line = bufferedReader.readLine();
            while (line != null) {
                if (!line.isBlank()) {
                    processor.processLine(line);
                }
                line = bufferedReader.readLine();
            }
        }
    }

}
