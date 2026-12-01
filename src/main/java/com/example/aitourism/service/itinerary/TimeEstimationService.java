package com.example.aitourism.service.itinerary;

import com.example.aitourism.entity.Attraction;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

import static java.lang.Math.*;

/**
 * Intelligence Layer.
 * Per-attraction duration + buffer/transit heuristics for a realistic day
 * length: falls back to a category default when indicativeDurationMinutes
 * is missing, and adds transit time between consecutive stops using
 * GeoDistanceUtils where coordinates are available.
 */
@Service
public class TimeEstimationService {

    private static final Map<String, Integer> CATEGORY_DEFAULT_MINUTES = Map.of(
            "HERITAGE", 90,
            "MUSEUM", 75,
            "NATURE", 120,
            "SHOPPING", 60,
            "FOOD", 45,
            "ADVENTURE", 150,
            "GENERAL", 60
    );

    private static final int DEFAULT_BUFFER_MINUTES = 15; // entry queues, rest breaks, photos
    private static final int DEFAULT_TRANSIT_MINUTES_NO_COORDS = 20; // fallback when no lat/long

    public int estimateAttractionMinutes(Attraction attraction) {
        if (attraction.getIndicativeDurationMinutes() != null) {
            return attraction.getIndicativeDurationMinutes();
        }
        return CATEGORY_DEFAULT_MINUTES.getOrDefault(attraction.getCategory(), CATEGORY_DEFAULT_MINUTES.get("GENERAL"));
    }

    /**
     * Total minutes for an ordered day of attractions: sum of each
     * attraction's estimated duration, a fixed per-stop buffer, and
     * estimated transit time between consecutive stops.
     */
    public int estimateDayTotalMinutes(List<Attraction> orderedDayAttractions) {
        int total = 0;
        for (int i = 0; i < orderedDayAttractions.size(); i++) {
            Attraction current = orderedDayAttractions.get(i);
            total += estimateAttractionMinutes(current) + DEFAULT_BUFFER_MINUTES;

            if (i < orderedDayAttractions.size() - 1) {
                Attraction next = orderedDayAttractions.get(i + 1);
                Integer transit = estimateTransitMinutes(current, next);
                total += (transit != null) ? transit : DEFAULT_TRANSIT_MINUTES_NO_COORDS;
            }
        }
        return total;
    }

    /**
     * Whether adding {@code candidate} to an already-planned day would push
     * the day over a reasonable touring budget (default 8 hours / 480 min).
     */
    public boolean fitsWithinDayBudget(List<Attraction> plannedSoFar, Attraction candidate, int dayBudgetMinutes) {
        List<Attraction> withCandidate = new java.util.ArrayList<>(plannedSoFar);
        withCandidate.add(candidate);
        return estimateDayTotalMinutes(withCandidate) <= dayBudgetMinutes;
    }

    // Simple local transit estimator: use Haversine distance if lat/long available.
    private Integer estimateTransitMinutes(Attraction a, Attraction b) {
        if (a.getLatitude() == null || a.getLongitude() == null || b.getLatitude() == null || b.getLongitude() == null) {
            return null;
        }
        double lat1 = a.getLatitude();
        double lon1 = a.getLongitude();
        double lat2 = b.getLatitude();
        double lon2 = b.getLongitude();
        // Haversine formula
        double R = 6371.0; // km
        double dLat = toRadians(lat2 - lat1);
        double dLon = toRadians(lon2 - lon1);
        double radLat1 = toRadians(lat1);
        double radLat2 = toRadians(lat2);
        double hav = sin(dLat/2) * sin(dLat/2) + sin(dLon/2) * sin(dLon/2) * cos(radLat1) * cos(radLat2);
        double c = 2 * atan2(sqrt(hav), sqrt(1 - hav));
        double distanceKm = R * c;
        // assume average local transit speed ~30 km/h -> minutes
        double minutes = (distanceKm / 30.0) * 60.0;
        return (int) Math.max(5, Math.round(minutes)); // minimum 5 minutes
    }
}

