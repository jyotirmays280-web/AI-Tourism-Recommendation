package com.example.aitourism.utils;

import com.example.aitourism.entity.Attraction;

/**
 * Intelligence Layer.
 * Simple proximity heuristics feeding ItineraryGeneratorService's route
 * logic — a prototype-scale haversine distance, not a routing engine.
 * Attractions missing lat/long are treated as "unknown distance" rather
 * than defaulting to 0, so they don't wrongly cluster with everything.
 */
public final class GeoDistanceUtils {

    private static final double EARTH_RADIUS_KM = 6371.0;

    private GeoDistanceUtils() {
    }

    /**
     * Great-circle distance in kilometers. Returns null if either
     * attraction is missing coordinates.
     */
    public static Double distanceKm(Attraction a, Attraction b) {
        if (a.getLatitude() == null || a.getLongitude() == null
                || b.getLatitude() == null || b.getLongitude() == null) {
            return null;
        }
        double lat1 = Math.toRadians(a.getLatitude());
        double lat2 = Math.toRadians(b.getLatitude());
        double dLat = Math.toRadians(b.getLatitude() - a.getLatitude());
        double dLon = Math.toRadians(b.getLongitude() - a.getLongitude());

        double h = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(h), Math.sqrt(1 - h));
        return EARTH_RADIUS_KM * c;
    }

    /**
     * Rough transit-time estimate in minutes from distance, assuming
     * ~20 km/h average urban travel speed (mixed walking/auto/transit).
     * Used as a buffer between itinerary stops when transportHints text
     * isn't structured enough to parse directly.
     */
    public static Integer estimateTransitMinutes(Attraction a, Attraction b) {
        Double km = distanceKm(a, b);
        if (km == null) {
            return null;
        }
        double avgSpeedKmh = 20.0;
        return (int) Math.max(5, Math.round((km / avgSpeedKmh) * 60));
    }
}
