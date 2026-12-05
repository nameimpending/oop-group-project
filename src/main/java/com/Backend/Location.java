package com.Backend;

public class Location {
    String name;
    GeoPoint coordinates; // Represents the lat and long of the location on the earth

    Location(String newName, double latitude, double longitude) {
        this.name = newName;
        coordinates = new GeoPoint(latitude, longitude);
    }

    public record GeoPoint(double latitude, double longitude) { // Class for implementing coordinates
        private static final double EARTH_RADIUS_KM = 6371;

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

