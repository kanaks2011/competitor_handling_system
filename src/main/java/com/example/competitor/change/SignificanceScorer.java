package com.example.competitor.change;

import com.github.difflib.patch.AbstractDelta;
import com.github.difflib.patch.DeltaType;
import com.github.difflib.patch.Patch;

final class SignificanceScorer {

    private static final int SIGNIFICANT_THRESHOLD = 35;

    private SignificanceScorer() {
    }

    record ScoreResult(int score, SignificanceLevel level, boolean significant, int linesAdded, int linesRemoved) {
    }

    static ScoreResult score(Patch<String> filteredPatch, int previousLineCount, int currentLineCount) {
        int linesAdded = 0;
        int linesRemoved = 0;
        int headingChanges = 0;
        int pricingChanges = 0;

        for (AbstractDelta<String> delta : filteredPatch.getDeltas()) {
            if (delta.getType() == DeltaType.EQUAL) {
                continue;
            }
            if (delta.getSource() != null) {
                linesRemoved += delta.getSource().getLines().size();
                headingChanges += countHeadingLines(delta.getSource().getLines());
                pricingChanges += countPricingLines(delta.getSource().getLines());
            }
            if (delta.getTarget() != null) {
                linesAdded += delta.getTarget().getLines().size();
                headingChanges += countHeadingLines(delta.getTarget().getLines());
                pricingChanges += countPricingLines(delta.getTarget().getLines());
            }
        }

        if (linesAdded == 0 && linesRemoved == 0) {
            return new ScoreResult(0, SignificanceLevel.NONE, false, 0, 0);
        }

        int totalLines = Math.max(previousLineCount, currentLineCount);
        int changedLines = linesAdded + linesRemoved;
        double ratio = totalLines == 0 ? 1.0 : (double) changedLines / totalLines;

        int score = (int) Math.min(100, Math.round(ratio * 45));
        score += Math.min(20, changedLines * 4);
        score += Math.min(20, headingChanges * 10);
        score += Math.min(15, pricingChanges * 8);

        SignificanceLevel level = toLevel(score);
        boolean significant = score >= SIGNIFICANT_THRESHOLD;
        return new ScoreResult(score, level, significant, linesAdded, linesRemoved);
    }

    private static SignificanceLevel toLevel(int score) {
        if (score >= 70) {
            return SignificanceLevel.HIGH;
        }
        if (score >= 45) {
            return SignificanceLevel.MEDIUM;
        }
        if (score >= 15) {
            return SignificanceLevel.LOW;
        }
        return SignificanceLevel.NONE;
    }

    private static int countHeadingLines(java.util.List<String> lines) {
        int count = 0;
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.startsWith("#") || trimmed.matches("(?i)^<h[1-6][^>]*>.*")) {
                count++;
            }
        }
        return count;
    }

    private static int countPricingLines(java.util.List<String> lines) {
        int count = 0;
        for (String line : lines) {
            String normalized = line.toLowerCase();
            if (normalized.contains("price")
                    || normalized.contains("pricing")
                    || normalized.contains("plan")
                    || normalized.contains("$")
                    || normalized.contains("per month")) {
                count++;
            }
        }
        return count;
    }
}
