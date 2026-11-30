package com.pharmaguard.identity;

import com.pharmaguard.medicine.Medicine;
import org.apache.commons.codec.language.Soundex;
import org.apache.commons.text.similarity.JaroWinklerSimilarity;
import org.apache.commons.text.similarity.LevenshteinDistance;
import org.springframework.stereotype.Component;

/**
 * Phonetic and fuzzy string matching algorithms for medicine identity resolution,
 * catalogue deduplication, and regulatory recall matching.
 */
@Component
public class FuzzyStringMatcher {

    private final LevenshteinDistance levenshtein = new LevenshteinDistance();
    private final JaroWinklerSimilarity jaroWinkler = new JaroWinklerSimilarity();
    private final Soundex soundex = new Soundex();

    /**
     * Normalizes medicine names: trims whitespace, converts to lowercase,
     * strips extraneous punctuation, and standardizes dosage units.
     */
    public String normalize(String input) {
        if (input == null) return "";
        return input.trim()
                .toLowerCase()
                .replaceAll("[^a-z0-9\\s]", " ")
                .replaceAll("\\s+", " ")
                .replaceAll("(?i)(\\d+)\\s*(mg|mcg|gm|g|ml)", "$1$2")
                .trim();
    }

    /**
     * Computes Levenshtein similarity ratio between 0.0 and 1.0.
     */
    public double levenshteinSimilarity(String s1, String s2) {
        String n1 = normalize(s1);
        String n2 = normalize(s2);
        if (n1.isEmpty() && n2.isEmpty()) return 1.0;
        if (n1.isEmpty() || n2.isEmpty()) return 0.0;
        if (n1.equals(n2)) return 1.0;

        int distance = levenshtein.apply(n1, n2);
        int maxLen = Math.max(n1.length(), n2.length());
        return 1.0 - ((double) distance / maxLen);
    }

    /**
     * Computes Jaro-Winkler similarity between 0.0 and 1.0.
     */
    public double jaroWinklerSimilarity(String s1, String s2) {
        String n1 = normalize(s1);
        String n2 = normalize(s2);
        if (n1.isEmpty() && n2.isEmpty()) return 1.0;
        if (n1.isEmpty() || n2.isEmpty()) return 0.0;
        return jaroWinkler.apply(n1, n2);
    }

    /**
     * Compares phonetic similarity using Soundex algorithm.
     */
    public boolean phoneticMatch(String s1, String s2) {
        try {
            String c1 = soundex.soundex(normalize(s1));
            String c2 = soundex.soundex(normalize(s2));
            return c1 != null && c1.equals(c2);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Calculates composite match score comparing an incoming candidate to a master medicine.
     * Weights: Brand Name (45%), Generic Name (35%), Strength & Dosage (20%).
     */
    public double calculateCompositeScore(String brand, String generic, String strength, Medicine master) {
        double brandScore = 0.0;
        if (brand != null && master.getBrandName() != null) {
            double lev = levenshteinSimilarity(brand, master.getBrandName());
            double jw = jaroWinklerSimilarity(brand, master.getBrandName());
            brandScore = (lev * 0.4) + (jw * 0.6);

            if (phoneticMatch(brand, master.getBrandName())) {
                brandScore = Math.min(1.0, brandScore + 0.05);
            }
        }

        double genericScore = 0.0;
        if (generic != null && master.getGenericName() != null) {
            double lev = levenshteinSimilarity(generic, master.getGenericName());
            double jw = jaroWinklerSimilarity(generic, master.getGenericName());
            genericScore = (lev * 0.4) + (jw * 0.6);
        } else if (generic == null) {
            genericScore = brandScore; // Fallback if generic is missing
        }

        double strengthScore = 1.0;
        if (strength != null && master.getStrength() != null) {
            String nStr1 = normalize(strength);
            String nStr2 = normalize(master.getStrength());
            strengthScore = nStr1.equals(nStr2) ? 1.0 : (levenshteinSimilarity(nStr1, nStr2) * 0.7);
        }

        return (brandScore * 0.45) + (genericScore * 0.35) + (strengthScore * 0.20);
    }
}
