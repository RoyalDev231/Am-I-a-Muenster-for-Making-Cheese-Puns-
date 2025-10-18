package org.example;

import java.util.Optional;

public class CheeseRow {
    // Column names expected in the CSV
    public static final String COL_MILK_TREATMENT = "MilkTreatmentTypeEn";
    public static final String COL_ORGANIC = "Organic";
    public static final String COL_MOISTURE = "MoisturePercent";
    public static final String COL_MILK_TYPE = "MilkTypeEn";

    private final String milkTreatmentTypeEn; // e.g., "Pasteurized" or "Raw"
    private final Integer organic;            // 0 or 1
    private final Double moisturePercent;     // numeric
    private final String milkTypeEn;          // "cow", "goat", "ewe", "buffalo", etc.

    public CheeseRow(String milkTreatmentTypeEn, Integer organic, Double moisturePercent, String milkTypeEn) {
        this.milkTreatmentTypeEn = milkTreatmentTypeEn;
        this.organic = organic;
        this.moisturePercent = moisturePercent;
        this.milkTypeEn = milkTypeEn;
    }

    public Optional<String> milkTreatmentTypeEn() {
        return Optional.ofNullable(nullIfBlank(milkTreatmentTypeEn));
    }
    public Optional<Integer> organic() {
        return Optional.ofNullable(organic);
    }
    public Optional<Double> moisturePercent() {
        return Optional.ofNullable(moisturePercent);
    }
    public Optional<String> milkTypeEn() {
        return Optional.ofNullable(nullIfBlank(milkTypeEn));
    }

    private static String nullIfBlank(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }
}
