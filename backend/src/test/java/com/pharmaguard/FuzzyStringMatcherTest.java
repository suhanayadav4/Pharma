package com.pharmaguard;

import com.pharmaguard.identity.FuzzyStringMatcher;
import com.pharmaguard.medicine.Medicine;
import com.pharmaguard.medicine.RegulatorySchedule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class FuzzyStringMatcherTest {

    private final FuzzyStringMatcher matcher = new FuzzyStringMatcher();

    @Test
    @DisplayName("Normalize should standardize whitespace, lowercase, and dosage units")
    void testNormalize() {
        assertEquals("amoxicillin 500mg", matcher.normalize("  Amoxicillin  500  mg  "));
        assertEquals("paracetamol tablet", matcher.normalize("Paracetamol - Tablet!"));
    }

    @Test
    @DisplayName("Levenshtein similarity should return 1.0 for identical and ~0.8 for close typos")
    void testLevenshteinSimilarity() {
        assertEquals(1.0, matcher.levenshteinSimilarity("Paracetamol", "paracetamol"));
        assertTrue(matcher.levenshteinSimilarity("Paracetmol", "Paracetamol") > 0.85);
    }

    @Test
    @DisplayName("Soundex phonetic match should detect phonetically equivalent names")
    void testSoundexMatch() {
        assertTrue(matcher.phoneticMatch("Smith", "Smyth"));
        assertTrue(matcher.phoneticMatch("Robert", "Rupert"));
    }

    @Test
    @DisplayName("Composite score should identify probable match above 85% threshold")
    void testCompositeScore() {
        Medicine master = new Medicine("Dolo 650", "Paracetamol", "TABLET", "650mg", "mg",
                UUID.randomUUID(), RegulatorySchedule.OTC, false, "ROOM_TEMPERATURE");

        double score = matcher.calculateCompositeScore("Dolo 650mg", "Paracetamol", "650mg", master);
        assertTrue(score >= 0.85, "Composite score should be >= 0.85 for high-fidelity candidate");
    }
}
