package org.entur.polyline;

import java.io.Serial;

/**
 * Thrown when a coordinate cannot be represented in the polyline format.
 * <p>
 * This happens when a latitude or longitude is {@code NaN}, infinite, or has an absolute value above
 * {@link Polyline#MAX_ABS_VALUE}. The last case usually means the coordinates are not in degrees,
 * for example projected coordinates such as UTM.
 */
public final class PolylineEncodeException extends PolylineException {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Zero-based position of the offending coordinate in the input. */
    private final int pointIndex;

    PolylineEncodeException(String message, int pointIndex) {
        super(message + " (point index " + pointIndex + ")", null);
        this.pointIndex = pointIndex;
    }

    /**
     * Returns which coordinate in the input could not be encoded.
     *
     * @return The zero-based position of the offending coordinate in the input.
     */
    public int getPointIndex() {
        return pointIndex;
    }
}
