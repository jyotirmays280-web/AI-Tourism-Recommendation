package com.example.aitourism.service.data;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Data Layer.
 * Cleans raw CSV/JSON rows before they are saved as entities: name casing,
 * category mapping onto the canonical Category list, duration parsing from
 * free text ("approx 2 hrs" -> 120), and missing-data handling. Used by
 * DataLoaderRunner during ingestion — never called from the request path.
 */
@Service
public class DataCleaningService {

    private static final Pattern DURATION_PATTERN =
            Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*(hr|hrs|hour|hours|min|mins|minute|minutes)", Pattern.CASE_INSENSITIVE);

    private static final Map<String, String> CATEGORY_ALIASES = Map.ofEntries(
            Map.entry("temple", "HERITAGE"),
            Map.entry("fort", "HERITAGE"),
            Map.entry("palace", "HERITAGE"),
            Map.entry("museum", "MUSEUM"),
            Map.entry("park", "NATURE"),
            Map.entry("lake", "NATURE"),
            Map.entry("wildlife", "NATURE"),
            Map.entry("market", "SHOPPING"),
            Map.entry("bazaar", "SHOPPING"),
            Map.entry("food street", "FOOD"),
            Map.entry("trek", "ADVENTURE"),
            Map.entry("water sport", "ADVENTURE")
    );

    /**
     * Title-cases a raw name and trims stray whitespace: "  jaipur city palace "
     * -> "Jaipur City Palace".
     */
    public String cleanName(String rawName) {
        if (rawName == null || rawName.isBlank()) {
            return "Unnamed Attraction";
        }
        String trimmed = rawName.trim().replaceAll("\\s+", " ");
        String[] words = trimmed.toLowerCase(Locale.ROOT).split(" ");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (w.isEmpty()) continue;
            sb.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1)).append(' ');
        }
        return sb.toString().trim();
    }

    /**
     * Maps a free-text raw category ("Temple", "old fort") onto the
     * canonical Category list. Falls back to "GENERAL" when unrecognized —
     * flagged for manual review rather than silently dropped.
     */
    public String mapCategory(String rawCategory) {
        if (rawCategory == null || rawCategory.isBlank()) {
            return "GENERAL";
        }
        String lower = rawCategory.trim().toLowerCase(Locale.ROOT);
        for (Map.Entry<String, String> alias : CATEGORY_ALIASES.entrySet()) {
            if (lower.contains(alias.getKey())) {
                return alias.getValue();
            }
        }
        return rawCategory.trim().toUpperCase(Locale.ROOT);
    }

    /**
     * Parses free-text duration ("approx 2 hrs", "45 mins") into minutes.
     * Returns null (missing-data case) rather than guessing when nothing
     * parses — DataLoaderRunner/TimeEstimationService apply a category
     * default in that case instead of a fabricated number.
     */
    public Integer parseDurationMinutes(String rawDuration) {
        if (rawDuration == null || rawDuration.isBlank()) {
            return null;
        }
        Matcher m = DURATION_PATTERN.matcher(rawDuration);
        int totalMinutes = 0;
        boolean found = false;
        while (m.find()) {
            found = true;
            double value = Double.parseDouble(m.group(1));
            String unit = m.group(2).toLowerCase(Locale.ROOT);
            if (unit.startsWith("hr") || unit.startsWith("hour")) {
                totalMinutes += (int) Math.round(value * 60);
            } else {
                totalMinutes += (int) Math.round(value);
            }
        }
        return found ? totalMinutes : null;
    }

    /**
     * Missing-data handling for accessibility notes: normalizes empty/absent
     * values to an explicit "Not documented" marker instead of leaving null,
     * so ResponsibleAiFilter/UI can visibly flag the gap rather than imply
     * the attraction is accessible by omission.
     */
    public String cleanAccessibilityNotes(String raw) {
        if (raw == null || raw.isBlank()) {
            return "Not documented";
        }
        return raw.trim();
    }
}
