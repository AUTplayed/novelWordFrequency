package codes.fepi.novelWordFrequency;

import codes.fepi.novelWordFrequency.analyzer.Analyzer;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) throws URISyntaxException, IOException {
        final Analyzer analyzer = new Analyzer();
        final Processor processor = new Processor(analyzer);
        final Reader reader = new Reader(Paths.get(Main.class.getResource("/input.txt").toURI()), processor);
        reader.startReading();
        analyzer.printOverview();
        analyzer.exportTopX(Config.topX, Config.totalChapters, Paths.get("output.csv"));
    }

}