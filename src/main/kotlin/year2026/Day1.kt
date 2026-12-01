/**
 * Problem: Day1: Dusty Shed
 * https://adventofcode.com/2026/day/1
 *
 * @author <a href='mailto:kaushiknsanji@hotmail.com'>Kaushik N Sanji</a>
 */

package year2026

import base.BaseProblemHandler
import utils.product

class Day1 : BaseProblemHandler() {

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
        ContainerAnalyzer.parse(input)
            .getProductOfThreeMostCommonID()

    /**
     * Executes "Part-2" of the problem with the [input] read and [other arguments][otherArgs] if any.
     *
     * @return Result of type [Any]
     */
    override fun doPart2(input: List<String>, otherArgs: Array<out Any?>): Any =
        ContainerAnalyzer.parse(input)
            .getProductOfThreeLeastCommonID()

    /**
     * Called by the `main` function of the problem class to begin solving problem parts
     * with various problem inputs.
     *
     * Call to [solveSample] for sample inputs and [solveActual] for actual inputs, to start solving problem parts.
     *
     * @throws org.opentest4j.AssertionFailedError when any result of execution is not the same as its expected result
     */
    override fun start() {
        solveSample(1, false, 0, 186276)
        solveActual(1, false, 0, 329571312)
        solveSample(2, false, 0, 193050)
        solveActual(2, false, 0, 158870400)
    }

}

fun main() {
    try {
        Day1().start()
    } catch (e: Throwable) {
        e.printStackTrace()
    }
}


private class ContainerAnalyzer private constructor(
    private val containerIDs: List<Int>
) {
    companion object {

        fun parse(input: List<String>): ContainerAnalyzer = ContainerAnalyzer(
            containerIDs = input.map(String::toInt)
        )

    }

    // Entries of Container ID to their occurrence count, sorted by their occurrence count
    private val sortedContainerCountMapEntries: List<Map.Entry<Int, Int>> by lazy {
        containerIDs.groupingBy { it }.eachCount()
            .entries
            .sortedBy(Map.Entry<Int, Int>::value)
    }

    /**
     * [Solution for Part-1]
     *
     * Returns product of three most common Container IDs found.
     */
    fun getProductOfThreeMostCommonID(): Int = sortedContainerCountMapEntries
        .takeLast(3)
        .map(Map.Entry<Int, Int>::key)
        .product()

    /**
     * [Solution for Part-2]
     *
     * Returns product of three least common Container IDs found.
     */
    fun getProductOfThreeLeastCommonID(): Int = sortedContainerCountMapEntries
        .take(3)
        .map(Map.Entry<Int, Int>::key)
        .product()

}