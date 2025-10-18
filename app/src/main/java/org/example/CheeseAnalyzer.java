package org.example;




import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import com.opencsv.CSVReaderHeaderAware;
import com.opencsv.exceptions.CsvValidationException;

/**
 * Performs the required calculations and writes results to output.txt.
 */
public class CheeseAnalyzer {

    public static void analyze(Path inputCsv, Path outputTxt) throws IOException {
        int pasteurizedCount = 0;
        int rawCount = 0;
        int organicMoistureGt41Count = 0;
        Map<String, Integer> milkTypeCounts = new HashMap<>();

       try (CSVReaderHeaderAware reader = new CSVReaderHeaderAware(new FileReader(inputCsv.toFile()))) {
    Map<String, String> row;
    while (true) {
        try {
            row = reader.readMap(); // may throw CsvValidationException
        } catch (CsvValidationException e) {
            throw new IOException("Invalid CSV format: " + e.getMessage(), e);
        }
        if (row == null) break;

        String milkTreatment = trimOrNull(row.get(CheeseRow.COL_MILK_TREATMENT));
        String organicStr     = trimOrNull(row.get(CheeseRow.COL_ORGANIC));
        String moistureStr    = trimOrNull(row.get(CheeseRow.COL_MOISTURE));
        String milkType       = trimOrNull(row.get(CheeseRow.COL_MILK_TYPE));

                // 1) Pasteurized vs Raw (skip if missing)
                if (milkTreatment != null) {
                    // Normalize common variants
                    String mt = milkTreatment.toLowerCase();
                    if (mt.contains("pasteur")) {
                        pasteurizedCount++;
                    } else if (mt.contains("raw")) {
                        rawCount++;
                    }
                    // else: ignore other/unknown values
                }

                // 2) Organic moisture > 41.0 (skip if either field missing or invalid)
                Integer organic = parseIntOrNull(organicStr);
                Double moisture = parseDoubleOrNull(moistureStr);
                if (organic != null && moisture != null) {
                    if (organic == 1 && moisture > 41.0) {
                        organicMoistureGt41Count++;
                    }
                }

                // 3) Most common MilkTypeEn (skip if missing)
                if (milkType != null) {
                    // Normalize to lower-case, trim for stable counting
                    String key = milkType.toLowerCase();
                    milkTypeCounts.merge(key, 1, Integer::sum);
                }
            }
        }

        // Determine most common milk type (handle empty map defensively)
        String mostCommonMilkType;
        int mostCommonMilkTypeCount;
        if (milkTypeCounts.isEmpty()) {
            mostCommonMilkType = "N/A";
            mostCommonMilkTypeCount = 0;
        } else {
            var entry = milkTypeCounts.entrySet().stream()
                    .max(Comparator.<Map.Entry<String,Integer>>comparingInt(Map.Entry::getValue)
                            .thenComparing(Map.Entry::getKey))
                    .orElseThrow();
            mostCommonMilkType = entry.getKey();
            mostCommonMilkTypeCount = entry.getValue();
        }

        // Write results
        try (BufferedWriter bw = Files.newBufferedWriter(outputTxt)) {
            bw.write("Cheese Dataset Analysis\n");
            bw.write("=======================\n\n");

            bw.write("1) Milk Treatment (counts, skipping missing/unknown):\n");
            bw.write(String.format("   Pasteurized: %d%n", pasteurizedCount));
            bw.write(String.format("   Raw        : %d%n", rawCount));
            bw.write("\n");

            bw.write("2) Organic cheeses with MoisturePercent > 41.0% (Organic==1):\n");
            bw.write(String.format("   Count: %d%n", organicMoistureGt41Count));
            bw.write("\n");

            bw.write("3) Most common MilkTypeEn among rows with a value:\n");
            bw.write(String.format("   MilkTypeEn: %s%n", mostCommonMilkType));
            bw.write(String.format("   Count     : %d%n", mostCommonMilkTypeCount));
            bw.write("\n");

            bw.write("Notes:\n");
            bw.write(" - Rows with missing values for a given calculation were omitted from that calculation.\n");
            bw.write(" - MilkTreatmentTypeEn was normalized by keywords (\"pasteur\" vs. \"raw\").\n");
            bw.write(" - MilkTypeEn was compared case-insensitively.\n");
        }
    }

    private static String trimOrNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private static Integer parseIntOrNull(String s) {
        try {
            return (s == null) ? null : Integer.valueOf(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Double parseDoubleOrNull(String s) {
        try {
            return (s == null) ? null : Double.valueOf(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}