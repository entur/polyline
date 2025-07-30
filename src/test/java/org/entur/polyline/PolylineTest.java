package org.entur.polyline;

import org.junit.jupiter.api.Assertions;

import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.*;

class PolylineTest {
    @ParameterizedTest
    @MethodSource("geoPoints")
    void testEncoding(List<Coordinate> points, String polyline) {
        Assertions.assertEquals(polyline, Polyline.encode(points));
    }

    @ParameterizedTest
    @MethodSource("geoPoints")
    void testDecoding(List<Coordinate> points, String polyline) {
        Assertions.assertEquals(points, Polyline.decode(polyline));
    }


    static Stream<Arguments> geoPoints() {
        return Stream.of(
                Arguments.of(
                        Stream.of(
                                new Coordinate(90.0, 90.0)
                        ).toList(),
                        "_cidP_cidP"),
                Arguments.of(
                        Stream.of(
                                new Coordinate(90.0, 90.0),
                                new Coordinate(90.0, 90.0)
                        ).toList(),
                        "_cidP_cidP??"),
                Arguments.of(
                        Stream.of(
                                new Coordinate(38.5, -120.2),
                                new Coordinate(40.7, -120.95),
                                new Coordinate(43.252, -126.453)
                        ).toList(),
                        "_p~iF~ps|U_ulLnnqC_mqNvxq`@"
                ),
                Arguments.of(
                        Stream.of(
                                new Coordinate(90.0, -179.7),
                                new Coordinate(89.9, -179.6)
                        ).toList(),
                        "_cidP~sxga@~oR_pR"),
                Arguments.of(
                        Stream.of(
                                new Coordinate(123.45678, 123.45678)
                        ).toList(),
                        "{sopV{sopV"),
                Arguments.of(
                        Stream.of(
                                new Coordinate(23.45678, 23.45678)
                        ).toList(),
                        "{kdnC{kdnC"),
                Arguments.of(
                        Stream.of(
                                new Coordinate(59.91193, 10.75246),
                                new Coordinate(59.91195, 10.75234)
                        ).toList(),
                        "qptlJ{as`ACV"
                ),
                Arguments.of(
                        Stream.of(
                                new Coordinate(59.91166, 10.75309),
                                new Coordinate(59.91167, 10.75315),
                                new Coordinate(59.9117, 10.75323),
                                new Coordinate(59.91179, 10.75331),
                                new Coordinate(59.91181, 10.75333),
                                new Coordinate(59.91186, 10.75334),
                                new Coordinate(59.9119, 10.75329),
                                new Coordinate(59.91193, 10.75313),
                                new Coordinate(59.91193, 10.753),
                                new Coordinate(59.91193, 10.75246),
                                new Coordinate(59.91195, 10.75234),
                                new Coordinate(59.91197, 10.75227),
                                new Coordinate(59.91197, 10.75227),
                                new Coordinate(59.91202, 10.75226),
                                new Coordinate(59.91204, 10.75226),
                                new Coordinate(59.91209, 10.75227),
                                new Coordinate(59.91212, 10.75241),
                                new Coordinate(59.91214, 10.75249),
                                new Coordinate(59.91215, 10.75255),
                                new Coordinate(59.91215, 10.75273),
                                new Coordinate(59.91213, 10.75322),
                                new Coordinate(59.91212, 10.75337),
                                new Coordinate(59.91212, 10.75352),
                                new Coordinate(59.91212, 10.75366),
                                new Coordinate(59.91211, 10.75379),
                                new Coordinate(59.91211, 10.75379),
                                new Coordinate(59.91209, 10.75385),
                                new Coordinate(59.91209, 10.75394),
                                new Coordinate(59.9121, 10.75402),
                                new Coordinate(59.91212, 10.75408),
                                new Coordinate(59.91214, 10.75413),
                                new Coordinate(59.91217, 10.75415),
                                new Coordinate(59.9122, 10.75416),
                                new Coordinate(59.91223, 10.75416),
                                new Coordinate(59.91228, 10.75411),
                                new Coordinate(59.91231, 10.75405),
                                new Coordinate(59.91232, 10.75399),
                                new Coordinate(59.91232, 10.75392),
                                new Coordinate(59.91231, 10.75386),
                                new Coordinate(59.9123, 10.7538),
                                new Coordinate(59.91227, 10.75374),
                                new Coordinate(59.91225, 10.75372),
                                new Coordinate(59.91222, 10.7537),
                                new Coordinate(59.91222, 10.7537),
                                new Coordinate(59.91221, 10.75361),
                                new Coordinate(59.9122, 10.7535),
                                new Coordinate(59.91219, 10.75338),
                                new Coordinate(59.9122, 10.75319),
                                new Coordinate(59.91223, 10.75259),
                                new Coordinate(59.91223, 10.75258),
                                new Coordinate(59.91223, 10.75257),
                                new Coordinate(59.91224, 10.75241),
                                new Coordinate(59.91224, 10.75225),
                                new Coordinate(59.91225, 10.75205),
                                new Coordinate(59.91227, 10.75161),
                                new Coordinate(59.9123, 10.75113),
                                new Coordinate(59.9123, 10.75105),
                                new Coordinate(59.9123, 10.75097),
                                new Coordinate(59.91231, 10.75082),
                                new Coordinate(59.91231, 10.7508),
                                new Coordinate(59.91231, 10.75078),
                                new Coordinate(59.91232, 10.75075),
                                new Coordinate(59.91232, 10.75068),
                                new Coordinate(59.91233, 10.75043),
                                new Coordinate(59.91238, 10.74952),
                                new Coordinate(59.91239, 10.7493),
                                new Coordinate(59.91242, 10.74875),
                                new Coordinate(59.91243, 10.7486),
                                new Coordinate(59.91244, 10.74851),
                                new Coordinate(59.91248, 10.7484),
                                new Coordinate(59.91249, 10.74834),
                                new Coordinate(59.91249, 10.74834),
                                new Coordinate(59.91248, 10.74832),
                                new Coordinate(59.91232, 10.74816),
                                new Coordinate(59.91227, 10.7481),
                                new Coordinate(59.91173, 10.74755),
                                new Coordinate(59.91166, 10.74749),
                                new Coordinate(59.91159, 10.74742),
                                new Coordinate(59.91068, 10.74658),
                                new Coordinate(59.91064, 10.74653),
                                new Coordinate(59.91063, 10.74653),
                                new Coordinate(59.91061, 10.74651),
                                new Coordinate(59.91057, 10.74647),
                                new Coordinate(59.91006, 10.74599),
                                new Coordinate(59.90999, 10.74593),
                                new Coordinate(59.90995, 10.74588),
                                new Coordinate(59.90987, 10.7458),
                                new Coordinate(59.9098, 10.74572),
                                new Coordinate(59.90972, 10.74562),
                                new Coordinate(59.90964, 10.74555),
                                new Coordinate(59.90924, 10.74516),
                                new Coordinate(59.90918, 10.74512),
                                new Coordinate(59.90913, 10.74508),
                                new Coordinate(59.90899, 10.74495),
                                new Coordinate(59.90893, 10.74489),
                                new Coordinate(59.90893, 10.74489),
                                new Coordinate(59.9089, 10.74502),
                                new Coordinate(59.90884, 10.74524)
                        ).toList(),
                        "{ntlJyes`AAKEOQOCCIAGHE^?X?jBCVCL??I@C?IAE[COAK?c@BaB@]?]?[@Y??BK?QAOCKCIECEAE?IHEJAJ?L@J@JDJBBDB??@P@T@VAd@EvB?@?@A^?^Af@CvAE~A?N?NA\\?B?BAD?LAp@ItDAj@ElBA\\APGTAJ??@B^^HJjBlBLJLLtDfDFH@?BBFFdB~ALJFHNNLNNRNLnAlAJFHFZXJJ??DYJk@"
                ),
                Arguments.of(
                        Stream.of(
                                new Coordinate(68.41127, 15.99475),
                                new Coordinate(68.42743, 16.00029),
                                new Coordinate(68.44191, 16.00656),
                                new Coordinate(68.46152, 16.03488),
                                new Coordinate(68.47584, 16.08065),
                                new Coordinate(68.49604, 16.09542),
                                new Coordinate(68.53255, 16.11328),
                                new Coordinate(68.55684, 16.08432),
                                new Coordinate(68.53299, 16.1613),
                                new Coordinate(68.56261, 16.23324),
                                new Coordinate(68.56643, 16.34311),
                                new Coordinate(68.56016, 16.43704),
                                new Coordinate(68.56885, 16.51198),
                                new Coordinate(68.58534, 16.50219),
                                new Coordinate(68.61412, 16.5374),
                                new Coordinate(68.6299, 16.56179),
                                new Coordinate(68.62502, 16.59252),
                                new Coordinate(68.60674, 16.56902),
                                new Coordinate(68.58669, 16.57142)
                        ).toList(),
                        "mqp`Le~r`B_dBsa@oyAef@qyB_pDoxAa}Gg}Bi{AecFsnByvC~sD`tCc`NcxDs`M{VumTdf@ajQiu@ksMafBd|@{rDa{EsaBmwCn]a_EfqBzqCh|B_N"
                )
        );
    }
}