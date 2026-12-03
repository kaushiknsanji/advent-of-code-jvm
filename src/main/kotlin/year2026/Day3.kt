/**
 * Problem: Day3: Foggy Forest
 * https://adventofcode.com/2026/day/3
 *
 * @author <a href='mailto:kaushiknsanji@gmail.com'>Kaushik N Sanji</a>
 */

package year2026

import base.BaseProblemHandler
import extensions.distinctPairsAsSequence
import utils.Constants.DOT_CHAR
import utils.Constants.HASH_CHAR
import utils.grid.Grid2DGraph
import utils.grid.IGrid2DGraph
import utils.grid.Point2D

class Day3 : BaseProblemHandler() {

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
        FoggyForestLayoutAnalyzer.parse(input)
            .getCountOfTreeSquares(otherArgs[0] as Boolean)

    /**
     * Executes "Part-2" of the problem with the [input] read and [other arguments][otherArgs] if any.
     *
     * @return Result of type [Any]
     */
    override fun doPart2(input: List<String>, otherArgs: Array<out Any?>): Any =
        FoggyForestLayoutAnalyzer.parse(input)
            .getCountOfTreeSquares(otherArgs[0] as Boolean)

    /**
     * Called by the `main` function of the problem class to begin solving problem parts
     * with various problem inputs.
     *
     * Call to [solveSample] for sample inputs and [solveActual] for actual inputs, to start solving problem parts.
     *
     * @throws org.opentest4j.AssertionFailedError when any result of execution is not the same as its expected result
     */
    override fun start() {
        solveSample(1, true, 1, 1, false)
        solveSample(1, true, 2, 1, false)
        solveSample(1, true, 3, 1, false)
        solveSample(1, true, 4, 1, false)
        solveSample(1, true, 5, 2, false)
        solveSample(1, true, 6, 2, false)
        solveSample(1, true, 7, 2, false)
        solveSample(1, true, 8, 2, false)
        solveSample(1, true, 9, 5, false)
        solveSample(1, true, 10, 30, false)
        solveActual(1, false, 0, 318, false)

        solveSample(2, true, 1, 1, true)
        solveSample(2, true, 2, 1, true)
        solveSample(2, true, 3, 1, true)
        solveSample(2, true, 4, 1, true)
        solveSample(2, true, 5, 6, true)
        solveSample(2, true, 6, 6, true)
        solveSample(2, true, 7, 5, true)
        solveSample(2, true, 8, 196, true)
        solveActual(2, false, 0, 1284, true)
    }

}

fun main() {
    try {
        Day3().start()
    } catch (e: Throwable) {
        e.printStackTrace()
    }
}

private enum class ForestLayoutType(val type: Char) {
    TREE(HASH_CHAR),
    GROUND(DOT_CHAR);

    companion object {
        private val typeMap = entries.associateBy(ForestLayoutType::type)

        fun fromType(type: Char): ForestLayoutType = typeMap[type]!!
    }
}

private class ForestLayoutLocation(x: Int, y: Int) : Point2D<Int>(x, y)

private class ForestLayoutGrid(
    pattern: List<String>
) : Grid2DGraph<ForestLayoutLocation, ForestLayoutType>(pattern) {

    /**
     * Returns location to be used in the grid.
     *
     * @param row [Int] value of location's row
     * @param column [Int] value of location's column
     */
    override fun provideLocation(row: Int, column: Int): ForestLayoutLocation =
        ForestLayoutLocation(row, column)

    /**
     * Returns value to be used in the grid.
     *
     * @param locationChar [Char] found at a location in the input pattern
     */
    override fun provideValue(locationChar: Char): ForestLayoutType =
        ForestLayoutType.fromType(locationChar)

}

private class FoggyForestLayoutAnalyzer private constructor(
    private val forestLayoutGrid: ForestLayoutGrid
) : IGrid2DGraph<ForestLayoutLocation, ForestLayoutType> by forestLayoutGrid {

    companion object {

        fun parse(input: List<String>): FoggyForestLayoutAnalyzer = FoggyForestLayoutAnalyzer(
            forestLayoutGrid = ForestLayoutGrid(input)
        )
    }

    // All Locations having a Tree
    private val allTreeLocations by lazy {
        getAllLocations().filter { location ->
            location.toValue() == ForestLayoutType.TREE
        }
    }

    // All Tree Locations in HashSet for faster lookup
    private val allTreeLocationSet by lazy {
        allTreeLocations.toHashSet()
    }

    /**
     * [Solution for Part 1 & 2]
     *
     * Returns the number of squares of Trees contained in the given [Forest Grid][forestLayoutGrid].
     *
     * @param includeRotated [Boolean] to account additionally for Rotated squares when `true`.
     */
    fun getCountOfTreeSquares(includeRotated: Boolean): Int =
        allTreeLocations.distinctPairsAsSequence().count { (location1, location2) ->
            // Calculate vector for the pair of Tree locations
            val dx = location2.xPos - location1.xPos
            val dy = location2.yPos - location1.yPos

            if (!includeRotated && dx != 0 && dy != 0) {
                // Exclude Rotated squares when not considering them
                false
            } else {
                // For both Axis-aligned and Rotated squares of Trees

                // Rotate vector by 90 degrees
                val rx = -dy
                val ry = dx

                // Deduce remaining two locations using the rotated vector
                val location3 = getLocationOrNull(location2.xPos + rx, location2.yPos + ry)
                val location4 = getLocationOrNull(location1.xPos + rx, location1.yPos + ry)

                // If the above two locations exist and are Tree locations, then they form a square with the pair
                // being evaluated
                location3 in allTreeLocationSet && location4 in allTreeLocationSet
            }
        } / 2   // Dividing by 2 since in a distinct pair, each square is counted twice, for two opposite facing sides

}