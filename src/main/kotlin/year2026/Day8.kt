/**
 * Problem: Day8: Word Pass
 * https://adventofcode.com/2026/day/8
 *
 * @author <a href='mailto:kaushiknsanji@gmail.com'>Kaushik N Sanji</a>
 */

package year2026

import base.BaseProblemHandler
import utils.Constants.COLON_STRING
import utils.findAllPositiveInt
import kotlin.math.sqrt

class Day8 : BaseProblemHandler() {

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
        AntiCryptPassAnalyzer.parse(input)
            .getPassword()

    /**
     * Executes "Part-2" of the problem with the [input] read and [other arguments][otherArgs] if any.
     *
     * @return Result of type [Any]
     */
    override fun doPart2(input: List<String>, otherArgs: Array<out Any?>): Any =
        AntiCryptPassAnalyzer.parse(input)
            .getPassword(otherArgs[0] as Long)

    /**
     * Called by the `main` function of the problem class to begin solving problem parts
     * with various problem inputs.
     *
     * Call to [solveSample] for sample inputs and [solveActual] for actual inputs, to start solving problem parts.
     *
     * @throws org.opentest4j.AssertionFailedError when any result of execution is not the same as its expected result
     */
    override fun start() {
        solveSample(1, false, 0, "dceacbed")
        solveActual(1, false, 0, "sdpbwhcbpghcssbw")
        solveSample(2, false, 0, "edebcaac", 100000000000000L)
        solveActual(2, false, 0, "dppcsdpghwbsdpgc", 100000000000000L)
    }

}

fun main() {
    try {
        Day8().start()
    } catch (e: Throwable) {
        e.printStackTrace()
    }
}

private class AntiCryptPassAnalyzer private constructor(
    private val seed: String,
    private val passStart: Int,
    private val passLength: Int
) {

    companion object {
        fun parse(input: List<String>): AntiCryptPassAnalyzer = AntiCryptPassAnalyzer(
            seed = input[0].substringAfter(COLON_STRING).trim(),
            passStart = input[1].findAllPositiveInt().single(),
            passLength = input[2].findAllPositiveInt().single()
        )
    }

    /**
     * [Solution for Part 1 & 2]
     *
     * Returns a [String] containing the password found.
     *
     * @param startOffset [Long] offset to be added to [passStart]. Used in Part-2. Defaulted to 0.
     */
    fun getPassword(startOffset: Long = 0L): String = (passStart + startOffset - 1).let { start ->
        buildString {
            for (i in start..<start + passLength) {
                var j: Long = i

                // Repeat until "j" is resolved to a location within the seed
                while (j >= seed.length) {
                    // Find step "n" that produces the character at index j
                    // Solving for "n" from the equation of: seed.length + n(n+1)/2 <= start
                    val n: Long = (sqrt(0.25 + 2 * (j - seed.length)) - 0.5).toLong()

                    // Find the position 'j' lies in the appended block
                    // of string of length "n"
                    val k: Long = j - (seed.length + (n * (n + 1) ushr 1))

                    // Since each block of length "n" at step "n" is reversed and then appended, the first character
                    // appended (k = 0) in reverse which comes from the end of the block will be at "n + n" index and
                    // the next character (k = 1) will be at "2 * n - 1" and so on.
                    // Subtracting "k" from the upper index "2*n" maps it back to the exact source index within the seed
                    j = 2 * n - k
                }

                // Once resolved to the location within the seed, append the corresponding character
                append(seed[j.toInt()])
            }
        }
    }

}