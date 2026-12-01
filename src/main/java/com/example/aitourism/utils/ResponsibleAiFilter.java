package com.example.aitourism.utils;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Responsible AI Layer.
 * Two jobs: (1) scan generated chat answers for language implying real-time
 * availability, live ticketing/pricing, or an official advisory, and strip
 * or flag it; (2) decide whether a retrieval result is confident enough to
 * answer from, returning a caveat instead of a fabricated answer when it
 * isn't. Deliberately simple pattern matching for a prototype — not a
 * full classifier.
 */
@Component
public class ResponsibleAiFilter {

    private static final List<Pattern> UNSUPPORTED_CLAIM_PATTERNS = List.of(
            Pattern.compile("\\b(currently|right now)\\s+(open|closed|available)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\btickets?\\s+(are|is)\\s+available\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\blive\\s+(price|pricing|wait\\s*time)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bofficial(ly)?\\s+advis(ory|es|ed)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bguarantee(d)?\\s+(entry|availability)\\b", Pattern.CASE_INSENSITIVE)
    );

    private static final double MIN_RETRIEVAL_CONFIDENCE = 0.55;

    /**
     * Returns a caveat-appended version of the answer if it contains an
     * unsupported real-time/ticketing/advisory claim; otherwise returns the
     * answer unchanged.
     */
    public String filterUnsupportedClaims(String answer) {
        if (answer == null || answer.isBlank()) {
            return answer;
        }
        boolean flagged = UNSUPPORTED_CLAIM_PATTERNS.stream().anyMatch(p -> p.matcher(answer).find());
        if (!flagged) {
            return answer;
        }
        return answer + "\n\nNote: this response may reference availability, ticketing or official status "
                + "that this prototype cannot verify in real time. Please confirm with an official source "
                + "before relying on it.";
    }

    /**
     * True when the top retrieval similarity score is below the confidence
     * threshold — RetrievalService/ChatController should fall back to a
     * caveat instead of asking the model to answer ungrounded.
     */
    public boolean isLowConfidence(double topSimilarityScore) {
        return topSimilarityScore < MIN_RETRIEVAL_CONFIDENCE;
    }

    public String lowConfidenceFallbackMessage(String destinationContext) {
        String scope = (destinationContext == null || destinationContext.isBlank())
                ? "this topic" : destinationContext;
        return "I don't have enough prepared information on " + scope.toLowerCase(Locale.ROOT)
                + " to answer confidently. This is a prototype grounded only on curated/mock tourism "
                + "data, not a live source — please check an official tourism resource.";
    }
}
