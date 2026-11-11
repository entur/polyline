package org.entur.polyline;

import java.io.Serial;

/**
 * Thrown when a polyline string is malformed and cannot be decoded.
 * <p>
 * Typical causes:
 * <ul>
 *     <li>A character outside the valid range {@code '?'} (63) to {@code '~'} (126), for example
 *     trailing whitespace or a newline</li>
 *     <li>The string ends in the middle of a value (truncated polyline)</li>
 *     <li>The string ends after a latitude with no matching longitude</li>
 * </ul>
 * When decoding lazily through {@link Polyline#decodeIterator(String)} or {@link Polyline#decodeStream(String)},
 * this exception is thrown when the malformed part is reached, after any earlier valid coordinates
 * have already been returned.
 */
public final class PolylineDecodeException extends PolylineException {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Character index in the polyline string where decoding failed. */
    private final int index;

    PolylineDecodeException(String message, int index, Throwable cause) {
        super(message + " at index " + index, cause);
        this.index = index;
    }

    /**
     * Returns where in the polyline string decoding failed.
     *
     * @return The character index in the polyline string where decoding failed.
     * For a truncated polyline this is equal to the length of the string.
     */
    public int getIndex() {
        return index;
    }
}
