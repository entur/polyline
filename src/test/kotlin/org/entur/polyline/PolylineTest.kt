package org.entur.polyline

import org.junit.jupiter.api.Assertions
import java.util.stream.Stream
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource

class PolylineTest {
    @ParameterizedTest
    @MethodSource("geoPoints")
    fun testEncoding(points: List<List<Double>>, polyline: String) {
        Assertions.assertEquals(polyline, Polyline.encode(points))
    }

    @ParameterizedTest
    @MethodSource("geoPoints")
    fun testDecoding(points: List<List<Double>>, polyline: String) {
        Assertions.assertEquals(points, Polyline.decode(polyline))
    }

    companion object {
        @JvmStatic
        fun geoPoints(): Stream<Arguments> = Stream.of(
            Arguments.of(listOf(listOf(90.0, 90.0)), "_cidP_cidP"),
            Arguments.of(listOf(listOf(90.0, 90.0), listOf(90.0, 90.0)), "_cidP_cidP??"),
            Arguments.of(
                listOf(listOf(38.5, -120.2), listOf(40.7, -120.95), listOf(43.252, -126.453)),
                "_p~iF~ps|U_ulLnnqC_mqNvxq`@"
            ),
            Arguments.of(listOf(listOf(123.45678, 123.45678)), "{sopV{sopV"),
            Arguments.of(listOf(listOf(23.45678, 23.45678)), "{kdnC{kdnC"),
            Arguments.of(
                listOf(
                    listOf(59.91193, 10.75246),
                    listOf(59.91195, 10.75234)
                ),
                "qptlJ{as`ACV"
            ),
            Arguments.of(
                listOf(
                    listOf(59.91166, 10.75309),
                    listOf(59.91167, 10.75315),
                    listOf(59.9117, 10.75323),
                    listOf(59.91179, 10.75331),
                    listOf(59.91181, 10.75333),
                    listOf(59.91186, 10.75334),
                    listOf(59.9119, 10.75329),
                    listOf(59.91193, 10.75313),
                    listOf(59.91193, 10.753),
                    listOf(59.91193, 10.75246),
                    listOf(59.91195, 10.75234),
                    listOf(59.91197, 10.75227),
                    listOf(59.91197, 10.75227),
                    listOf(59.91202, 10.75226),
                    listOf(59.91204, 10.75226),
                    listOf(59.91209, 10.75227),
                    listOf(59.91212, 10.75241),
                    listOf(59.91214, 10.75249),
                    listOf(59.91215, 10.75255),
                    listOf(59.91215, 10.75273),
                    listOf(59.91213, 10.75322),
                    listOf(59.91212, 10.75337),
                    listOf(59.91212, 10.75352),
                    listOf(59.91212, 10.75366),
                    listOf(59.91211, 10.75379),
                    listOf(59.91211, 10.75379),
                    listOf(59.91209, 10.75385),
                    listOf(59.91209, 10.75394),
                    listOf(59.9121, 10.75402),
                    listOf(59.91212, 10.75408),
                    listOf(59.91214, 10.75413),
                    listOf(59.91217, 10.75415),
                    listOf(59.9122, 10.75416),
                    listOf(59.91223, 10.75416),
                    listOf(59.91228, 10.75411),
                    listOf(59.91231, 10.75405),
                    listOf(59.91232, 10.75399),
                    listOf(59.91232, 10.75392),
                    listOf(59.91231, 10.75386),
                    listOf(59.9123, 10.7538),
                    listOf(59.91227, 10.75374),
                    listOf(59.91225, 10.75372),
                    listOf(59.91222, 10.7537),
                    listOf(59.91222, 10.7537),
                    listOf(59.91221, 10.75361),
                    listOf(59.9122, 10.7535),
                    listOf(59.91219, 10.75338),
                    listOf(59.9122, 10.75319),
                    listOf(59.91223, 10.75259),
                    listOf(59.91223, 10.75258),
                    listOf(59.91223, 10.75257),
                    listOf(59.91224, 10.75241),
                    listOf(59.91224, 10.75225),
                    listOf(59.91225, 10.75205),
                    listOf(59.91227, 10.75161),
                    listOf(59.9123, 10.75113),
                    listOf(59.9123, 10.75105),
                    listOf(59.9123, 10.75097),
                    listOf(59.91231, 10.75082),
                    listOf(59.91231, 10.7508),
                    listOf(59.91231, 10.75078),
                    listOf(59.91232, 10.75075),
                    listOf(59.91232, 10.75068),
                    listOf(59.91233, 10.75043),
                    listOf(59.91238, 10.74952),
                    listOf(59.91239, 10.7493),
                    listOf(59.91242, 10.74875),
                    listOf(59.91243, 10.7486),
                    listOf(59.91244, 10.74851),
                    listOf(59.91248, 10.7484),
                    listOf(59.91249, 10.74834),
                    listOf(59.91249, 10.74834),
                    listOf(59.91248, 10.74832),
                    listOf(59.91232, 10.74816),
                    listOf(59.91227, 10.7481),
                    listOf(59.91173, 10.74755),
                    listOf(59.91166, 10.74749),
                    listOf(59.91159, 10.74742),
                    listOf(59.91068, 10.74658),
                    listOf(59.91064, 10.74653),
                    listOf(59.91063, 10.74653),
                    listOf(59.91061, 10.74651),
                    listOf(59.91057, 10.74647),
                    listOf(59.91006, 10.74599),
                    listOf(59.90999, 10.74593),
                    listOf(59.90995, 10.74588),
                    listOf(59.90987, 10.7458),
                    listOf(59.9098, 10.74572),
                    listOf(59.90972, 10.74562),
                    listOf(59.90964, 10.74555),
                    listOf(59.90924, 10.74516),
                    listOf(59.90918, 10.74512),
                    listOf(59.90913, 10.74508),
                    listOf(59.90899, 10.74495),
                    listOf(59.90893, 10.74489),
                    listOf(59.90893, 10.74489),
                    listOf(59.9089, 10.74502),
                    listOf(59.90884, 10.74524)
                ),
                "{ntlJyes`AAKEOQOCCIAGHE^?X?jBCVCL??I@C?IAE[COAK?c@BaB@]?]?[@Y??BK?QAOCKCIECEAE?IHEJAJ?L@J@JDJBBDB??@P@T@VAd@EvB?@?@A^?^Af@CvAE~A?N?NA\\?B?BAD?LAp@ItDAj@ElBA\\APGTAJ??@B^^HJjBlBLJLLtDfDFH@?BBFFdB~ALJFHNNLNNRNLnAlAJFHFZXJJ??DYJk@"
            )
        )
    }
}