package org.entur.polyline;

import java.io.Serial;

/**
 * Base class for all exceptions thrown by this library because of invalid input data.
 * Catch this type to handle both encoding and decoding failures in one place.
 * <p>
 * Extends {@link IllegalArgumentException}, so existing handlers for illegal arguments also catch it.
 * Programming errors such as passing {@code null} are not wrapped and surface as the usual JDK exceptions
 * ({@link NullPointerException}, {@link java.util.NoSuchElementException}).
 */
public abstract sealed class PolylineException extends IllegalArgumentException
        permits PolylineDecodeException, PolylineEncodeException {

    @Serial
    private static final long serialVersionUID = 1L;

    PolylineException(String message, Throwable cause) {
        super(message, cause);
    }
}
