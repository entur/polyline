# Polyline

Polyline is a library for encoding and decoding the
[Google Encoded Polyline Algorithm Format](https://developers.google.com/maps/documentation/utilities/polylinealgorithm).

The goals of the library are:

- **No dependencies**: nothing outside the JDK is needed at runtime.
- **Speed**: encoding and decoding work directly on characters and integers with no extra allocations or intermediate objects.
- **Flexible consumption**: decode to a `List`, a `Stream` or an `Iterator`, and encode from a `Collection` or any `Iterator`,
  so large polylines can be processed lazily without building intermediate collections.

## Installation

Requires Java 17 or newer.

Gradle (Kotlin DSL):

```kotlin
implementation("org.entur:polyline:1.0")
```

Maven:

```xml
<dependency>
    <groupId>org.entur</groupId>
    <artifactId>polyline</artifactId>
    <version>1.0</version>
</dependency>
```

## Usage

All functionality is available as static methods on `Polyline`. Coordinates are represented by the
`Coordinate` record, with latitude and longitude in degrees.

### Encoding

```java
List<Coordinate> points = List.of(
        new Coordinate(38.5, -120.2),
        new Coordinate(40.7, -120.95),
        new Coordinate(43.252, -126.453)
);

String polyline = Polyline.encode(points); // "_p~iF~ps|U_ulLnnqC_mqNvxq`@"
```

If your coordinates live in your own types, pass an iterator so they are converted lazily, one at a time,
without building an intermediate list:

```java
String polyline = Polyline.encode(
        stops.stream()
             .map(stop -> new Coordinate(stop.lat(), stop.lon()))
             .iterator()
);
```

### Decoding

```java
// Everything at once
List<Coordinate> points = Polyline.decode("_p~iF~ps|U_ulLnnqC_mqNvxq`@");

// Lazily as a stream
Polyline.decodeStream(polyline)
        .filter(c -> c.latitude() > 40)
        .forEach(System.out::println);

// Lazily as an iterator
Iterator<Coordinate> iterator = Polyline.decodeIterator(polyline);
while (iterator.hasNext()) {
    Coordinate c = iterator.next();
}
```

`decodeStream` and `decodeIterator` only decode as far as you consume, so taking the first few points of a
long polyline does not decode the rest.

## Error handling

Invalid input throws a `PolylineException`, which is an `IllegalArgumentException`. There are two subtypes:

| Exception | Thrown when | Extra information |
|---|---|---|
| `PolylineDecodeException` | The polyline string is malformed: truncated, missing a longitude, or containing characters outside `?` to `~` | `getIndex()`: the character position where decoding failed |
| `PolylineEncodeException` | A coordinate is `NaN`, infinite, or outside ±`Polyline.MAX_ABS_VALUE` | `getPointIndex()`: the position of the coordinate in the input |

```java
try {
    List<Coordinate> points = Polyline.decode(input);
} catch (PolylineException e) {
    // Malformed data, handle or report it
}
```

Things to be aware of:

- **Whitespace is not allowed.** A polyline read from a file or an HTTP body often ends with a newline,
  which causes a `PolylineDecodeException`. Use `input.strip()` if your source may contain whitespace.
- **Lazy decoding fails late.** `decodeStream` and `decodeIterator` return all coordinates before the
  malformed part, then throw. If you need all-or-nothing behaviour, use `decode`.
- **Programming errors are not wrapped.** Passing `null` throws `NullPointerException`, and calling
  `next()` on an exhausted iterator throws `NoSuchElementException`.
- **Exceptions from your own code pass through unchanged.** If the iterator you give to `encode` throws,
  for example from a `map` function, you get that exception, not a `PolylineException`.

## Precision and limits

- **Made for a precision of 5 decimals**, as in Google's specification.
- **Encoding rounds to 5 decimals** (about 1 meter), so `decode(encode(points))` can differ slightly from `points`.
- **Coordinates must be in degrees.** Values beyond ±`Polyline.MAX_ABS_VALUE` (5368) cannot be represented
  and are rejected. This usually means projected coordinates such as UTM were passed by mistake.
  Values outside the geographic range (±90 latitude, ±180 longitude) but within this limit are encoded as they are.
- **No parallel decoding.** Each point is stored relative to the previous one, so decoding is sequential.
  An iterator or stream must not be shared between threads.

## License

Licensed under the [European Union Public Licence v. 1.2](LICENSE.md).
