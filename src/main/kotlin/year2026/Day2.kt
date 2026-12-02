/**
 * Problem: Day2: Fulminating Farmland
 * https://adventofcode.com/2026/day/2
 *
 * @author <a href='mailto:kaushiknsanji@gmail.com'>Kaushik N Sanji</a>
 */

package year2026

import base.BaseProblemHandler
import extensions.allPairs

class Day2 : BaseProblemHandler() {

    /**
     * Returns the Package name of this problem class
     */
    override fun getCurrentPackageName(): String = this::class.java.packageName

    /**
     * Returns the Class name of this problem class
     */
    override fun getClassName(): String = this::class.java.simpleName

    /**
     * Executes "Part-1" of the problem with the [input] read and [other arguments][otherArgs] if any.
     *
     * @return Result of type [Any]
     */
    override fun doPart1(input: List<String>, otherArgs: Array<out Any?>): Any =
        FarmingRobotDistanceAnalyzer.parse(input)
            .getDistanceTravelled()

    /**
     * Executes "Part-2" of the problem with the [input] read and [other arguments][otherArgs] if any.
     *
     * @return Result of type [Any]
     */
    override fun doPart2(input: List<String>, otherArgs: Array<out Any?>): Any =
        FarmingRobotDistanceAnalyzer.parse(input)
            .getMaxPossibleDistanceOnRearrangement()

    /**
     * Called by the `main` function of the problem class to begin solving problem parts
     * with various problem inputs.
     *
     * Call to [solveSample] for sample inputs and [solveActual] for actual inputs, to start solving problem parts.
     *
     * @throws org.opentest4j.AssertionFailedError when any result of execution is not the same as its expected result
     */
    override fun start() {
        solveSample(1, true, 1, 16)
        solveSample(1, true, 2, 11)
        solveSample(1, true, 3, 30)
        solveSample(1, true, 4, 35)
        solveActual(1, false, 0, 3400)
        solveSample(2, true, 1, 32)
        solveSample(2, true, 2, 33)
        solveSample(2, true, 3, 55)
        solveSample(2, true, 4, 103)
        solveActual(2, false, 0, 5599)
    }

}

fun main() {
    try {
        Day2().start()
    } catch (e: Throwable) {
        e.printStackTrace()
    }
}

private class FarmingRobotDistanceAnalyzer private constructor(
    private val waypointPattern: String = "roygbv",
    private val startWaypoint: Char = 'r',
    private val program: String
) {
    companion object {

        fun parse(input: List<String>): FarmingRobotDistanceAnalyzer = FarmingRobotDistanceAnalyzer(
            program = input.single()
        )

    }

    // Length of Waypoint pattern
    private val waypointPatternLength: Int = waypointPattern.length

    // Map of Waypoints to Distance
    private val waypointsDistanceMap: Map<Pair<Char, Char>, Int> = waypointPattern.map { it }.allPairs()
        .associateWith { (waypoint1, waypoint2) ->
            val waypoint1Index = waypointPattern.indexOf(waypoint1)
            val waypoint2Index = waypointPattern.indexOf(waypoint2)

            if (waypoint2Index == waypoint1Index) {
                waypointPatternLength
            } else if (waypoint1Index > waypoint2Index) {
                waypoint2Index - waypoint1Index + waypointPatternLength
            } else {
                waypoint2Index - waypoint1Index
            }
        }

    /**
     * [Solution for Part-1]
     *
     * Returns Distance travelled by the Robot for the given [program].
     */
    fun getDistanceTravelled() =
        "$startWaypoint$program".zipWithNext { waypoint1, waypoint2 ->
            waypointsDistanceMap[waypoint1 to waypoint2]!!
        }.sum()

    /**
     * Returns the Next Farthest Waypoint along with the Distance as a [Pair]
     * based on the [Current Waypoint][currentWaypoint] and the [remaining program][remainingProgram].
     */
    private fun getNextFarthestWaypointDistancePair(
        currentWaypoint: Char,
        remainingProgram: StringBuilder
    ): Pair<Char, Int> =
        waypointsDistanceMap.asSequence().filter { (waypointPair: Pair<Char, Char>, _) ->
            waypointPair.first == currentWaypoint
        }.sortedByDescending { (_, distance: Int) ->
            distance
        }.first { (waypointPair: Pair<Char, Char>, _) ->
            waypointPair.second in remainingProgram
        }.let { (waypointPair: Pair<Char, Char>, distance: Int) ->
            waypointPair.second to distance
        }

    /**
     * [Solution for Part-2]
     *
     * Returns the Farthest Distance travelled by the Robot for a rearranged [program].
     */
    fun getMaxPossibleDistanceOnRearrangement(): Int {
        var currentWaypoint = startWaypoint
        val remainingProgram = StringBuilder(program)
        var totalDistance = 0

        // Find next farthest possible Waypoint and delete the same from the [remainingProgram], update distance,
        // and repeat till [remainingProgram] becomes empty
        while (remainingProgram.isNotEmpty()) {
            val (nextWaypoint, distance) = getNextFarthestWaypointDistancePair(currentWaypoint, remainingProgram)
            remainingProgram.deleteCharAt(remainingProgram.indexOfFirst { it == nextWaypoint })
            currentWaypoint = nextWaypoint
            totalDistance += distance
        }

        return totalDistance
    }

}