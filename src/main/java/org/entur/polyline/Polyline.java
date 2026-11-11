package org.entur.polyline;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Static class that provides functionality to either encode or decode a polyline. For encoding we support either a collection or an iterator.
 * For decoding we support Stream, Iterator or a list.
 * <p>
 * Made for a precision of 5 decimals (factor 1e5), as in Google's polyline algorithm.
 * <p>
 * Invalid input data causes a {@link PolylineException}, which is an {@link IllegalArgumentException}:
 * {@link PolylineDecodeException} when decoding and {@link PolylineEncodeException} when encoding.
 */
public class Polyline {

    //All functions in class are static and don't require instantiation so we prevent it with private constructor
    private Polyline() {
    }

    private static final double POWER = 1e+5;

    /**
     * Largest absolute latitude or longitude value that can be encoded.
     * The polyline format stores the difference between points as a 32-bit value, so larger values would overflow.
     * Valid geographic coordinates (within ±90 and ±180) are always well within this limit.
     */
    public static final double MAX_ABS_VALUE = 5368.0;

    //A value is never more than 7 chunks of 5 bits (35 bits, enough for 32-bit integer).
    //More chunks than this would make the bit shift wrap around and silently produce wrong values
    private static final int MAX_CHUNKS = 7;

    /**
     * Encodes a collection of coordinates to a polyline string.
     *
     * @param points Collection of coordinates in degrees
     * @return A polyline string of the coordinates
     * @throws NullPointerException     if {@code points} or any of its elements is {@code null}
     * @throws PolylineEncodeException if a latitude or longitude is {@code NaN}, infinite or has an absolute value
     *                                  above {@link #MAX_ABS_VALUE}
     */
    public static String encode(Collection<Coordinate> points) {
        return encode(Objects.requireNonNull(points, "points").iterator());
    }

    /**
     * Encodes a list of coordinates to a polyline string. This method accepts a iterator, allowing us to send a stream iterator for lazy evaluation.
     * This lets us lazily wrap objects into Coordinate from any stream type through Stream().iterator()
     * <p>
     * Exceptions thrown by the iterator itself (for example from a mapping function in a stream) are passed on unchanged.
     *
     * @param points Iterator of coordinates in degrees
     * @return A polyline string of the coordinates
     * @throws NullPointerException     if {@code points} or any element it returns is {@code null}
     * @throws PolylineEncodeException if a latitude or longitude is {@code NaN}, infinite or has an absolute value
     *                                  above {@link #MAX_ABS_VALUE}
     */
    public static String encode(Iterator<Coordinate> points) {
        Objects.requireNonNull(points, "points");
        StringBuilder result = new StringBuilder();
        int previousLat = 0;
        int previousLon = 0;
        int pointIndex = 0;

        while (points.hasNext()) {
            Coordinate point = points.next();
            if (point == null) {
                throw new NullPointerException("Coordinate at point index " + pointIndex + " is null");
            }
            double lat = point.latitude();
            double lon = point.longitude();

            //Written as a negated check so NaN also fails it, as every comparison with NaN is false
            if (!(Math.abs(lat) <= MAX_ABS_VALUE)) {
                throw invalidValue("latitude", lat, pointIndex);
            }
            if (!(Math.abs(lon) <= MAX_ABS_VALUE)) {
                throw invalidValue("longitude", lon, pointIndex);
            }
            pointIndex++;

            //Step 2
            //As the polyline uses distances from previous point we do an extra step to change the current one based on the previous one
            int bigDecimalLat = (int) Math.round(lat * POWER);
            int bigDecimalLon = (int) Math.round(lon * POWER);
            int rawLatNumber = bigDecimalLat - previousLat;
            int rawLonNumber = bigDecimalLon - previousLon;
            previousLat = bigDecimalLat;
            previousLon = bigDecimalLon;


            //Step 4 and 5
            int unsignedLatNumber;
            if (rawLatNumber < 0) {
                unsignedLatNumber = ~(rawLatNumber << 1);
            } else {
                unsignedLatNumber = rawLatNumber << 1;
            }
            int unsignedLonNumber;
            if (rawLonNumber < 0) {
                unsignedLonNumber = ~(rawLonNumber << 1);
            } else {
                unsignedLonNumber = rawLonNumber << 1;
            }

            //Combine step 6 through 11 here
            while (unsignedLatNumber > 0x1F) {
                //As there is more than 5 bytes left we add the 6th bit with 0x20 after masking all bits above the 5th
                //We then add 63 to the number for the base64 setup and save the char we get in our StringBuilder
                result.append((char) ((unsignedLatNumber & 0x1F) + 0x20 + 63));
                //We shift down the number by 5 to remove the 5 bits we just used
                unsignedLatNumber = unsignedLatNumber >> 5;
            }

            //There is now 5 bits or fewer left so we skip the 6th bit
            result.append((char) ((unsignedLatNumber & 0x1F) + 63));

            //Combine step 6 through 11 here
            while (unsignedLonNumber > 0x1F) {
                //As there is more than 5 bytes left we add the 6th bit with 0x20 after masking all bits above the 5th
                //We then add 63 to the number for the base64 setup and save the char we get in our StringBuilder
                result.append((char) ((unsignedLonNumber & 0x1F) + 0x20 + 63));
                //We shift down the number by 5 to remove the 5 bits we just used
                unsignedLonNumber = unsignedLonNumber >> 5;
            }

            //There is now 5 bits or fewer left so we skip the 6th bit
            result.append((char) ((unsignedLonNumber & 0x1F) + 63));


        }

        return result.toString();

    }

    /**
     * Decodes a polyline string to a list of Coordinates.
     *
     * @param polyline A polyline string of the coordinates
     * @return List of coordinate objects with latitude and longitude
     * @throws NullPointerException     if {@code polyline} is {@code null}
     * @throws PolylineDecodeException if the polyline is malformed, see {@link PolylineDecodeException}
     */
    public static List<Coordinate> decode(String polyline) {
        return decodeStream(polyline).toList();
    }

    /**
     * Sets up a stream to decode a polyline. Each iteration on the stream can consume multiple characters from the stream
     * to generate the correct coordinate. The stream utilizes the iterator supported by {@link #decodeIterator(String)}
     * The stream does not support parallel execution due to the nature of polyline strings
     * <p>
     * The polyline is decoded lazily, so a malformed polyline only throws {@link PolylineDecodeException}
     * from the terminal operation, once the malformed part is reached. Coordinates before that point have
     * already been passed down the stream by then.
     *
     * @param polyline A polyline string of the coordinates
     * @return A streamable generating coordinate objects with latitude and longitude
     * @throws NullPointerException if {@code polyline} is {@code null}
     */
    public static Stream<Coordinate> decodeStream(String polyline) {
        Objects.requireNonNull(polyline, "polyline");
        Iterable<Coordinate> iterable = () -> decodeIterator(polyline);
        return StreamSupport.stream(iterable.spliterator(), false);
    }

    /**
     * Sets up an iterator to decode a polyline. Each iteration on the iterator can consume multiple characters from the stream
     * to generate the correct coordinate.
     * The iterator does not support parallel execution due to the nature of polyline strings
     * <p>
     * The polyline is decoded lazily: {@link Iterator#next()} throws {@link PolylineDecodeException} when it reaches
     * a malformed part, after earlier coordinates have already been returned. The iterator should not be used
     * after it has thrown.
     *
     * @param polyline A polyline string of the coordinates
     * @return An iterator generating coordinate objects with latitude and longitude
     * @throws NullPointerException if {@code polyline} is {@code null}
     */
    public static Iterator<Coordinate> decodeIterator(String polyline) {
        Objects.requireNonNull(polyline, "polyline");
        return new Iterator<>() {
            int index = 0;
            int latitude = 0;
            int longitude = 0;

            @Override
            public boolean hasNext() {
                return index < polyline.length();
            }

            /**
             * @throws NoSuchElementException   if there are no more coordinates
             * @throws PolylineDecodeException if the next coordinate is malformed
             */
            // Important to note that the next method is now about 300 bytes of bytecode. Java is able to inline it when
            // below 325 bytes. So we are right at the limit. One should be careful with performance if making changes
            @Override
            public Coordinate next() {
                if (index >= polyline.length()) {
                    throw new NoSuchElementException();
                }
                // Running past the end of the string is caught here instead of checking the length for every character.
                // A try block costs nothing on the JVM unless an exception is thrown, so the happy path stays fast.
                try {
                    int coordinate = 0;
                    int chunkCount = 0;
                    int byteValue;
                    do {
                        //Read the next value with the base 64 removed
                        byteValue = polyline.charAt(index++) - 63;
                        //A valid value is 6 bits (0-63), so any other bit set means the character was outside '?' to '~'
                        if ((byteValue & ~0x3F) != 0) {
                            throw invalidCharacter(polyline, index - 1);
                        }
                        //Get the 5 bit value from what we read, the 6th bit is always metadata.
                        //Then shift it by 5 bits times what we have read.
                        //We can then use OR to add it to the data we have from before as it wont have data on the bit shifted place
                        coordinate = coordinate | ((byteValue & 0x1F) << (5 * chunkCount++));
                        //Repeat this while there is 6 or more bits set. The algorithm forces 6th bit set each time there is more
                    } while ((byteValue & 0x20) == 0x20);
                    if (chunkCount > MAX_CHUNKS) {
                        throw valueTooLong(index - chunkCount);
                    }

                    //If the first bit is 1 we know this is a negative according algorithm so we inverse it.
                    if ((coordinate & 1) == 1) {
                        latitude += ~coordinate >> 1;
                    } else {
                        latitude += coordinate >> 1;
                    }

                    //Repeat this for longitude
                    chunkCount = 0;
                    coordinate = 0;

                    // Duplicate code for a reason, the method would need to return both index and the value we found
                    // Looping internally would require an if
                    // So to make the code faster we just duplicate the code here making it easier for the compiler to optimize
                    do {
                        byteValue = polyline.charAt(index++) - 63;
                        if ((byteValue & ~0x3F) != 0) {
                            throw invalidCharacter(polyline, index - 1);
                        }
                        coordinate = coordinate | ((byteValue & 0x1F) << (5 * chunkCount++));
                    } while ((byteValue & 0x20) == 0x20);
                    if (chunkCount > MAX_CHUNKS) {
                        throw valueTooLong(index - chunkCount);
                    }

                    //If the first bit is 1 we know this is a negative according algorithm so we inverse it.
                    if ((coordinate & 1) == 1) {
                        longitude += ~coordinate >> 1;
                    } else {
                        longitude += coordinate >> 1;
                    }
                    return new Coordinate(latitude / POWER, longitude / POWER);
                } catch (StringIndexOutOfBoundsException e) {
                    throw truncated(polyline, e);
                }
            }
        };
    }

    // Exceptions are built in separate methods to keep the loops above small, which helps the JIT optimize them

    private static PolylineDecodeException invalidCharacter(String polyline, int index) {
        char c = polyline.charAt(index);
        return new PolylineDecodeException(
                String.format("Invalid character '%s' (U+%04X), only '?' to '~' are allowed", printable(c), (int) c),
                index, null);
    }

    private static PolylineDecodeException truncated(String polyline, StringIndexOutOfBoundsException cause) {
        return new PolylineDecodeException(
                "Polyline ended in the middle of a coordinate (truncated value or missing longitude)",
                polyline.length(), cause);
    }

    private static PolylineDecodeException valueTooLong(int startIndex) {
        return new PolylineDecodeException(
                "Value is longer than " + MAX_CHUNKS + " characters and does not fit in 32 bits", startIndex, null);
    }

    private static PolylineEncodeException invalidValue(String name, double value, int pointIndex) {
        return new PolylineEncodeException(
                "Cannot encode " + name + " " + value + ", it must be a finite number between -"
                        + MAX_ABS_VALUE + " and " + MAX_ABS_VALUE, pointIndex);
    }

    private static String printable(char c) {
        return switch (c) {
            case '\n' -> "\\n";
            case '\r' -> "\\r";
            case '\t' -> "\\t";
            default -> Character.isISOControl(c) ? "?" : String.valueOf(c);
        };
    }
}
