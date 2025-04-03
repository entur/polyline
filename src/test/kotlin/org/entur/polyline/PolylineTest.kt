package org.entur.polyline

import org.junit.jupiter.api.Assertions
import java.util.stream.Stream
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource

class PolylineTest {
    @ParameterizedTest
    @MethodSource("geoPoints")
    fun testEncoding(points: List<Coordinate>, polyline: String) {
        Assertions.assertEquals(polyline, Polyline.encode(points))
    }

    @ParameterizedTest
    @MethodSource("geoPoints")
    fun testDecoding(points: List<Coordinate>, polyline: String) {
        Assertions.assertEquals(points, Polyline.decode(polyline))
    }

    companion object {
        @JvmStatic
        fun geoPoints(): Stream<Arguments> = Stream.of(
            Arguments.of(listOf(Coordinate(90.0, 90.0)), "_cidP_cidP"),
            Arguments.of(listOf(Coordinate(90.0, 90.0), Coordinate(90.0, 90.0)), "_cidP_cidP??"),
            Arguments.of(
                listOf(Coordinate(38.5, -120.2), Coordinate(40.7, -120.95), Coordinate(43.252, -126.453)),
                "_p~iF~ps|U_ulLnnqC_mqNvxq`@"
            ),
            Arguments.of(listOf(Coordinate(90.0, -179.7), Coordinate(89.9, -179.6)), "_cidP~sxga@~oR_pR"),
            Arguments.of(listOf(Coordinate(123.45678, 123.45678)), "{sopV{sopV"),
            Arguments.of(listOf(Coordinate(23.45678, 23.45678)), "{kdnC{kdnC"),
            Arguments.of(
                listOf(
                    Coordinate(59.91193, 10.75246),
                    Coordinate(59.91195, 10.75234)
                ),
                "qptlJ{as`ACV"
            ),
            Arguments.of(
                listOf(
                    Coordinate(59.91166, 10.75309),
                    Coordinate(59.91167, 10.75315),
                    Coordinate(59.9117, 10.75323),
                    Coordinate(59.91179, 10.75331),
                    Coordinate(59.91181, 10.75333),
                    Coordinate(59.91186, 10.75334),
                    Coordinate(59.9119, 10.75329),
                    Coordinate(59.91193, 10.75313),
                    Coordinate(59.91193, 10.753),
                    Coordinate(59.91193, 10.75246),
                    Coordinate(59.91195, 10.75234),
                    Coordinate(59.91197, 10.75227),
                    Coordinate(59.91197, 10.75227),
                    Coordinate(59.91202, 10.75226),
                    Coordinate(59.91204, 10.75226),
                    Coordinate(59.91209, 10.75227),
                    Coordinate(59.91212, 10.75241),
                    Coordinate(59.91214, 10.75249),
                    Coordinate(59.91215, 10.75255),
                    Coordinate(59.91215, 10.75273),
                    Coordinate(59.91213, 10.75322),
                    Coordinate(59.91212, 10.75337),
                    Coordinate(59.91212, 10.75352),
                    Coordinate(59.91212, 10.75366),
                    Coordinate(59.91211, 10.75379),
                    Coordinate(59.91211, 10.75379),
                    Coordinate(59.91209, 10.75385),
                    Coordinate(59.91209, 10.75394),
                    Coordinate(59.9121, 10.75402),
                    Coordinate(59.91212, 10.75408),
                    Coordinate(59.91214, 10.75413),
                    Coordinate(59.91217, 10.75415),
                    Coordinate(59.9122, 10.75416),
                    Coordinate(59.91223, 10.75416),
                    Coordinate(59.91228, 10.75411),
                    Coordinate(59.91231, 10.75405),
                    Coordinate(59.91232, 10.75399),
                    Coordinate(59.91232, 10.75392),
                    Coordinate(59.91231, 10.75386),
                    Coordinate(59.9123, 10.7538),
                    Coordinate(59.91227, 10.75374),
                    Coordinate(59.91225, 10.75372),
                    Coordinate(59.91222, 10.7537),
                    Coordinate(59.91222, 10.7537),
                    Coordinate(59.91221, 10.75361),
                    Coordinate(59.9122, 10.7535),
                    Coordinate(59.91219, 10.75338),
                    Coordinate(59.9122, 10.75319),
                    Coordinate(59.91223, 10.75259),
                    Coordinate(59.91223, 10.75258),
                    Coordinate(59.91223, 10.75257),
                    Coordinate(59.91224, 10.75241),
                    Coordinate(59.91224, 10.75225),
                    Coordinate(59.91225, 10.75205),
                    Coordinate(59.91227, 10.75161),
                    Coordinate(59.9123, 10.75113),
                    Coordinate(59.9123, 10.75105),
                    Coordinate(59.9123, 10.75097),
                    Coordinate(59.91231, 10.75082),
                    Coordinate(59.91231, 10.7508),
                    Coordinate(59.91231, 10.75078),
                    Coordinate(59.91232, 10.75075),
                    Coordinate(59.91232, 10.75068),
                    Coordinate(59.91233, 10.75043),
                    Coordinate(59.91238, 10.74952),
                    Coordinate(59.91239, 10.7493),
                    Coordinate(59.91242, 10.74875),
                    Coordinate(59.91243, 10.7486),
                    Coordinate(59.91244, 10.74851),
                    Coordinate(59.91248, 10.7484),
                    Coordinate(59.91249, 10.74834),
                    Coordinate(59.91249, 10.74834),
                    Coordinate(59.91248, 10.74832),
                    Coordinate(59.91232, 10.74816),
                    Coordinate(59.91227, 10.7481),
                    Coordinate(59.91173, 10.74755),
                    Coordinate(59.91166, 10.74749),
                    Coordinate(59.91159, 10.74742),
                    Coordinate(59.91068, 10.74658),
                    Coordinate(59.91064, 10.74653),
                    Coordinate(59.91063, 10.74653),
                    Coordinate(59.91061, 10.74651),
                    Coordinate(59.91057, 10.74647),
                    Coordinate(59.91006, 10.74599),
                    Coordinate(59.90999, 10.74593),
                    Coordinate(59.90995, 10.74588),
                    Coordinate(59.90987, 10.7458),
                    Coordinate(59.9098, 10.74572),
                    Coordinate(59.90972, 10.74562),
                    Coordinate(59.90964, 10.74555),
                    Coordinate(59.90924, 10.74516),
                    Coordinate(59.90918, 10.74512),
                    Coordinate(59.90913, 10.74508),
                    Coordinate(59.90899, 10.74495),
                    Coordinate(59.90893, 10.74489),
                    Coordinate(59.90893, 10.74489),
                    Coordinate(59.9089, 10.74502),
                    Coordinate(59.90884, 10.74524)
                ),
                "{ntlJyes`AAKEOQOCCIAGHE^?X?jBCVCL??I@C?IAE[COAK?c@BaB@]?]?[@Y??BK?QAOCKCIECEAE?IHEJAJ?L@J@JDJBBDB??@P@T@VAd@EvB?@?@A^?^Af@CvAE~A?N?NA\\?B?BAD?LAp@ItDAj@ElBA\\APGTAJ??@B^^HJjBlBLJLLtDfDFH@?BBFFdB~ALJFHNNLNNRNLnAlAJFHFZXJJ??DYJk@"
            )
        )
    }
}