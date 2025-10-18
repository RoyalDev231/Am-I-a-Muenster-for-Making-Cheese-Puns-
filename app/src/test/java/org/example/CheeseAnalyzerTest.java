package org.example;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class CheeseAnalyzerTest {

    @Test
    void computesAllMetricsAndWritesOutput() throws IOException {
        Path tempDir = Files.createTempDirectory("cheese-test");
        Path input = tempDir.resolve("cheese_sample.csv");
        Path output = tempDir.resolve("output.txt");

        // Copy fixture
        try (var in = this.getClass().getResourceAsStream("/cheese_sample.csv")) {
            Files.copy(in, input);
        }

        CheeseAnalyzer.analyze(input, output);

        String out = Files.readString(output);

        // Pasteurized vs Raw
        assertTrue(out.contains("Pasteurized: 4"), "Expected 4 pasteurized in sample");
        assertTrue(out.contains("Raw        : 2"), "Expected 2 raw in sample");

        // Organic moisture > 41.0%
        assertTrue(out.contains("Count: 5"), "Expected 5 organic cheeses with Moisture > 41.0%");

        // Most common milk type
        assertTrue(out.toLowerCase().contains("milktypeen: cow"), "Expected most common milk type to be cow");
        // Count line exists and is >= 1
        assertTrue(out.contains("Count     : 4"), "Expected cow count to be 4");
    }
}
