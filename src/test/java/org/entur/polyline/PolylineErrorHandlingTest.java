package org.entur.polyline;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class PolylineErrorHandlingTest {

    // ---- Decoding ----

    static Stream<Arguments> malformedPolylines() {
        return Stream.of(
                // polyline, index where it should fail, description
                Arguments.of("_", 1, "truncated value"),
                Arguments.of("?", 1, "latitude without longitude"),
                Arguments.of("_p~iF~ps|U_", 11, "valid point followed by truncated value"),
                Arguments.of("_p~iF~ps|U\n", 10, "trailing newline"),
                Arguments.of("_p~iF~ps|U ", 10, "trailing space"),
                Arguments.of("_p~iF ~ps|U", 5, "space in the middle"),
                Arguments.of("ÿÿ", 0, "character above '~'"),
                Arguments.of("\u007f\u007f", 0, "DEL character"),
                Arguments.of("~~~~~~~~????", 0, "value longer than 32 bits")
        );
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("malformedPolylines")
    void decodeThrowsPolylineDecodeException(String polyline, int expectedIndex, String description) {
        PolylineDecodeException e = assertThrows(PolylineDecodeException.class, () -> Polyline.decode(polyline));
        assertEquals(expectedIndex, e.getIndex(), e.getMessage());
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("malformedPolylines")
    void decodeStreamThrowsPolylineDecodeException(String polyline, int expectedIndex, String description) {
        Stream<Coordinate> stream = Polyline.decodeStream(polyline);
        assertThrows(PolylineDecodeException.class, stream::count);
    }

    @Test
    void decodeExceptionIsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Polyline.decode("_"));
        assertThrows(PolylineException.class, () -> Polyline.decode("_"));
    }

    @Test
    void truncationKeepsOriginalExceptionAsCause() {
        PolylineDecodeException e = assertThrows(PolylineDecodeException.class, () -> Polyline.decode("_"));
        assertInstanceOf(StringIndexOutOfBoundsException.class, e.getCause());
    }

    @Test
    void invalidCharacterMessageShowsCharacter() {
        PolylineDecodeException e = assertThrows(PolylineDecodeException.class, () -> Polyline.decode("_p~iF~ps|U\n"));
        assertTrue(e.getMessage().contains("\\n"), e.getMessage());
        assertTrue(e.getMessage().contains("U+000A"), e.getMessage());
    }

    @Test
    void iteratorReturnsValidCoordinatesBeforeFailing() {
        Iterator<Coordinate> iterator = Polyline.decodeIterator("_p~iF~ps|U_");
        assertEquals(new Coordinate(38.5, -120.2), iterator.next());
        assertTrue(iterator.hasNext());
        assertThrows(PolylineDecodeException.class, iterator::next);
    }

    @Test
    void streamPassesValidCoordinatesBeforeFailing() {
        List<Coordinate> seen = new ArrayList<>();
        assertThrows(PolylineDecodeException.class,
                () -> Polyline.decodeStream("_p~iF~ps|U_").forEach(seen::add));
        assertEquals(List.of(new Coordinate(38.5, -120.2)), seen);
    }

    @Test
    void iteratorNextAfterEndThrowsNoSuchElementException() {
        Iterator<Coordinate> iterator = Polyline.decodeIterator("_p~iF~ps|U");
        iterator.next();
        assertFalse(iterator.hasNext());
        assertThrows(NoSuchElementException.class, iterator::next);
        assertThrows(NoSuchElementException.class, () -> Polyline.decodeIterator("").next());
    }

    @Test
    void decodeNullThrowsNullPointerExceptionImmediately() {
        assertThrows(NullPointerException.class, () -> Polyline.decode(null));
        assertThrows(NullPointerException.class, () -> Polyline.decodeStream(null));
        assertThrows(NullPointerException.class, () -> Polyline.decodeIterator(null));
    }

    @Test
    void decodeEmptyGivesEmptyList() {
        assertEquals(List.of(), Polyline.decode(""));
    }

    @Test
    void decodesLargestEncodableValues() {
        List<Coordinate> points = List.of(
                new Coordinate(Polyline.MAX_ABS_VALUE, -Polyline.MAX_ABS_VALUE),
                new Coordinate(-Polyline.MAX_ABS_VALUE, Polyline.MAX_ABS_VALUE));
        assertEquals(points, Polyline.decode(Polyline.encode(points)));
    }

    // ---- Encoding ----

    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY,
            Polyline.MAX_ABS_VALUE + 0.00001, -Polyline.MAX_ABS_VALUE - 0.00001, 6650000})
    void encodeRejectsUnrepresentableLatitude(double value) {
        List<Coordinate> points = List.of(new Coordinate(59.9, 10.7), new Coordinate(value, 10.7));
        PolylineEncodeException e = assertThrows(PolylineEncodeException.class, () -> Polyline.encode(points));
        assertEquals(1, e.getPointIndex());
        assertTrue(e.getMessage().contains("latitude"), e.getMessage());
    }

    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 600000})
    void encodeRejectsUnrepresentableLongitude(double value) {
        List<Coordinate> points = List.of(new Coordinate(59.9, value));
        PolylineEncodeException e = assertThrows(PolylineEncodeException.class, () -> Polyline.encode(points));
        assertEquals(0, e.getPointIndex());
        assertTrue(e.getMessage().contains("longitude"), e.getMessage());
    }

    @Test
    void encodeExceptionIsIllegalArgumentException() {
        List<Coordinate> points = List.of(new Coordinate(Double.NaN, 0));
        assertThrows(IllegalArgumentException.class, () -> Polyline.encode(points));
        assertThrows(PolylineException.class, () -> Polyline.encode(points));
    }

    @Test
    void encodeNullThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Polyline.encode((List<Coordinate>) null));
        assertThrows(NullPointerException.class, () -> Polyline.encode((Iterator<Coordinate>) null));
        List<Coordinate> withNull = Arrays.asList(new Coordinate(1, 1), null);
        NullPointerException e = assertThrows(NullPointerException.class, () -> Polyline.encode(withNull));
        assertTrue(e.getMessage().contains("point index 1"), e.getMessage());
    }

    @Test
    void encodeDoesNotWrapExceptionsFromCallersIterator() {
        Iterator<Coordinate> failing = Stream.of(1, 2)
                .map(i -> {
                    if (i == 2) throw new IllegalStateException("caller bug");
                    return new Coordinate(i, i);
                })
                .iterator();
        assertThrows(IllegalStateException.class, () -> Polyline.encode(failing));
    }
}
