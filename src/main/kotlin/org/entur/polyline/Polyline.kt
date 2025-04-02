package org.entur.polyline

import kotlin.math.roundToInt

private const val POWER_OF_5 = 1e+5

class Polyline {
    companion object {
        /**
         * Encodes a list of coordinates to a polyline string.
         *
         * @param points List of coordinates. Each inner set is a set of 2 points, first being latitude and second longitude
         *
         * @return A polyline string of the coordinates
         */
        fun encode(points: List<List<Double>>): String {
            val result: StringBuilder = StringBuilder()
            points.forEachIndexed { idx, point ->
                point.forEachIndexed { innerIdx, coordinates ->
                    //Step 2
                    var rawNumber: Int = (coordinates * POWER_OF_5).roundToInt()
                    //As the polyline uses distances from previous point we do an extra step to alter this if we have a previous point
                    rawNumber = if (idx > 0) rawNumber - (points[idx - 1][innerIdx] * POWER_OF_5).toInt() else rawNumber
                    //Step 4 and 5
                    var unsignedNumber: Int = if (rawNumber < 0) ((rawNumber shl 1).inv()) else (rawNumber shl 1)

                    //Combine step 6 through 11 here
                    while (unsignedNumber > 0x1F) {
                        //As there is more than 5 bytes left we add the 6th bit with 0x20 after masking all bits above the 5th
                        //We then add 63 to the number for the base64 setup and save the char we get in our StringBuilder
                        result.append(((unsignedNumber and 0x1F) + 0x20 + 63).toChar())
                        //We shift down the number by 5 to remove the 5 bits we just used
                        unsignedNumber = unsignedNumber shr 5
                    }

                    //There is now 5 bits or fewer left so we skip the 6th bit
                    result.append(((unsignedNumber and 0x1F) + 63).toChar())
                }
            }

            return result.toString()

        }

        /**
         * Encodes a list of coordinates to a polyline string.
         *
         * @param polyline A polyline string of the coordinates
         *
         * @return List of coordinates. Each inner set is a set of 2 points, first being latitude and second longitude
         */
        fun decode(polyline: String): List<List<Double>> {
            val result: MutableList<List<Double>> = mutableListOf()

            //Use Double to make Kotlin not cast from Int to double to fix floating points
            var latitude = 0.0
            var longitude = 0.0

            var index = 0
            while (index < polyline.length) {
                var coordinate = 0
                var chunkCount = 0
                var byteValue: Int


                do {
                    //Read the next value with the base 64 removed
                    byteValue = (polyline[index++].code - 63)
                    //Get the 5 bit value from what we read as only the 5 first bits are actual data.
                    //Then shift it by 5 bits times what we have read.
                    //We can then use OR to add it to the data we have from before as it wont have data on the bit shifted place
                    coordinate = coordinate or ((byteValue and 0x1F) shl (5 * chunkCount++))
                    //Repeat this while there is 6 or more bits set. The algorithm forces 6th bit set each time there is more
                } while (byteValue and 0x20 == 0x20)

                //If the first bit is 1 we know this is a negative according algorithm so we inverse it.
                latitude += (if (coordinate and 1 == 1) coordinate.inv() else coordinate) shr 1


                //Repeat this for longitude
                chunkCount = 0
                coordinate = 0

                // Duplicate code for a reason, the method would need to return both index and the value we found
                // Looping internally would require an if
                // So to make the code faster we just duplicate the code here making it easier for the compiler to optimize
                do {
                    byteValue = (polyline[index++].code - 63)
                    coordinate = coordinate or ((byteValue and 0x1F) shl (5 * chunkCount++))
                } while (byteValue and 0x20 == 0x20)

                longitude += (if (coordinate and 1 == 1) coordinate.inv() else coordinate) shr 1

                result.add(listOf(latitude / POWER_OF_5, longitude / POWER_OF_5))
            }
            return result.toList()
        }
    }
}