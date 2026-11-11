package org.entur.polyline;

/**
 * Default wrapper class to hold the two coordinate points of a single point in a polyline
 * @param latitude The latitude of the point
 * @param longitude The longitude of the point
 */
public record Coordinate(double latitude, double longitude) {
}
