package org.entur.polyline;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Static class that provides functionality to either encode or decode a polyline. For encoding we support either a collection or an iterator.
 * For decoding we support Stream, Iterator or a list
 */
public class Polyline {

    //All functions in class are static and don't require instantiation so we prevent it with private constructor
    private Polyline() {
    }

    private static final double POWER = 1e+5;

    /**
     * Encodes a collection of coordinates to a polyline string.
     *
     * @param points Collection of coordinates. Each inner set is a set of 2 points, first being latitude and second longitude
     * @return A polyline string of the coordinates
     */
    public static String encode(Collection<Coordinate> points) {
        return encode(points.iterator());
    }

    /**
     * Encodes a list of coordinates to a polyline string. This method accepts a iterator, allowing us to send a stream iterator for lazy evaluation.
     * This lets us lazily wrap objects into Coordinate from any stream type through Stream().iterator()
     *
     * @param points Iterator of coordinates. Each inner set is a set of 2 points, first being latitude and second longitude
     * @return A polyline string of the coordinates
     */
    public static String encode(Iterator<Coordinate> points) {
        StringBuilder result = new StringBuilder();
        int previousLat = 0;
        int previousLon = 0;

        while (points.hasNext()) {
            Coordinate point = points.next();
            double lat = point.latitude();
            double lon = point.longitude();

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
     * @return List of coordinate objets with latitude and longitude
     */
    public static List<Coordinate> decode(String polyline) {
        return decodeStream(polyline).toList();
    }

    /**
     * Sets up a stream to decode a polyline. Each iteration on the stream can consume multiple characters from the stream
     * to generate the correct coordinate. The stream utilizes the iterator supported by {@link #decodeIterator(String)}
     * The stream does not support parallel execution due to the nature of polyline strings
     *
     * @param polyline A polyline string of the coordinates
     * @return A streamable generating coordinate objets with latitude and longitude
     */
    public static Stream<Coordinate> decodeStream(String polyline) {
        Iterable<Coordinate> iterable = () -> decodeIterator(polyline);
        return StreamSupport.stream(iterable.spliterator(), false);
    }

    /**
     * Sets up an iterator to decode a polyline. Each iteration on the iterator can consume multiple characters from the stream
     * to generate the correct coordinate.
     * The iterator does not support parallel execution due to the nature of polyline strings
     *
     * @param polyline A polyline string of the coordinates
     * @return An iterator generating coordinate objets with latitude and longitude
     */
    public static Iterator<Coordinate> decodeIterator(String polyline) {
        return new Iterator<>() {
            int index = 0;
            int latitude = 0;
            int longitude = 0;

            @Override
            public boolean hasNext() {
                return index < polyline.length();
            }

            @Override
            public Coordinate next() {
                int coordinate = 0;
                int chunkCount = 0;
                int byteValue;
                do {
                    //Read the next value with the base 64 removed
                    byteValue = polyline.charAt(index++) - 63;
                    //Get the 5 bit value from what we read, the 6th bit is always metadata.
                    //Then shift it by 5 bits times what we have read.
                    //We can then use OR to add it to the data we have from before as it wont have data on the bit shifted place
                    coordinate = coordinate | ((byteValue & 0x1F) << (5 * chunkCount++));
                    //Repeat this while there is 6 or more bits set. The algorithm forces 6th bit set each time there is more
                } while ((byteValue & 0x20) == 0x20);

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
                    coordinate = coordinate | ((byteValue & 0x1F) << (5 * chunkCount++));
                } while ((byteValue & 0x20) == 0x20);

                //If the first bit is 1 we know this is a negative according algorithm so we inverse it.
                if ((coordinate & 1) == 1) {
                    longitude += ~coordinate >> 1;
                } else {
                    longitude += coordinate >> 1;
                }
                return new Coordinate(latitude / POWER, longitude / POWER);
            }
        };
    }
}
