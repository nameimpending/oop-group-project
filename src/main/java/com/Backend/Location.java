package com.Backend;

/** Location class, used to map different locations on the earth. Used by Airport classes to determine location.
 * Also used to compare the distance between two locations/airports for price calculation. */
public class Location {
    String name;
    GeoPoint coordinates; // Represents the lat and long of the location on the earth

    /**
     * Creates a named location with geographic coordinates.
     *
     * @param newName location name
     * @param latitude latitude in degrees
     * @param longitude longitude in degrees
     */
    Location(String newName, double latitude, double longitude) {
        this.name = newName;
        coordinates = new GeoPoint(latitude, longitude);
    }

    /**
     * Represents a point on the earth. Used for distance calculation.
     *
     * @param latitude latitude in degrees
     * @param longitude longitude in degrees
     */
    public record GeoPoint(double latitude, double longitude) {
        private static final double EARTH_RADIUS_KM = 6371;

        /**
         * Calculates the great-circle distance to another point using the haversine formula.
         *
         * @param other destination point
         * @return distance in kilometers
         * @throws NullPointerException if {@code other} is {@code null}
         */
        public double distanceTo(GeoPoint other) {
            double lat1 = Math.toRadians(this.latitude);
            double lat2 = Math.toRadians(other.latitude);
            double dLat = Math.toRadians(other.latitude - this.latitude);
            double dLon = Math.toRadians(other.longitude - this.longitude);

            double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                    + Math.cos(lat1) * Math.cos(lat2)
                    * Math.sin(dLon / 2) * Math.sin(dLon / 2);
            double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
            return EARTH_RADIUS_KM * c;
        }

    }
}

