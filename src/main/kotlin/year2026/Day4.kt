/**
 * Problem: Day4: Perilous Pier
 * https://adventofcode.com/2026/day/4
 *
 * @author <a href='mailto:kaushiknsanji@gmail.com'>Kaushik N Sanji</a>
 */

package year2026

import base.BaseProblemHandler
import utils.Constants.EMPTY
import utils.Constants.QUESTION_MARK_CHAR

class Day4 : BaseProblemHandler() {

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
        BarcodeAnalyzer.parse(input)
            .getTotalOfFewestInstructionsToReprintAllBarcodes()

    /**
     * Executes "Part-2" of the problem with the [input] read and [other arguments][otherArgs] if any.
     *
     * @return Result of type [Any]
     */
    override fun doPart2(input: List<String>, otherArgs: Array<out Any?>): Any =
        BarcodeAnalyzer.parse(input)
            .getFewestInstructionsToReprintSingleGiantBarcode()

    /**
     * Called by the `main` function of the problem class to begin solving problem parts
     * with various problem inputs.
     *
     * Call to [solveSample] for sample inputs and [solveActual] for actual inputs, to start solving problem parts.
     *
     * @throws org.opentest4j.AssertionFailedError when any result of execution is not the same as its expected result
     */
    override fun start() {
        solveSample(1, true, 0, 16)
        solveActual(1, false, 0, 8057)
        solveSample(2, true, 0, 16)
        solveActual(2, false, 0, 1921)
    }

}

fun main() {
    try {
        Day4().start()
    } catch (e: Throwable) {
        e.printStackTrace()
    }
}

private class BarcodeAnalyzer private constructor(
    private val barcodes: List<String>
) {
    companion object {
        // For Unknown Color '?'
        const val UNKNOWN_COLOR = QUESTION_MARK_CHAR

        fun parse(input: List<String>): BarcodeAnalyzer = BarcodeAnalyzer(input)

    }

    /**
     * Returns the length of the shortest sequence of instructions possible.
     *
     * @param barcode [String] of colors representing a barcode
     */
    private fun getShortestInstructionLength(
        barcode: String
    ): Int = (1..barcode.length).first { instructionLength: Int ->
        // Starting with the shortest instruction length

        // Boolean for compatibility of repeating instructions in the Barcode with
        // the current instruction length
        var compatible = true

        // Character array of colors with the current instruction length that repeats in the Barcode
        // as a repeating sequence. Initialized to all '?' color.
        val slotColors = CharArray(instructionLength) { UNKNOWN_COLOR }

        // Verify that every color in the Barcode at 'index' is same as the earlier color pointed to
        // by the index modulo of instruction length for compatibility of repeating instructions
        for (index in barcode.indices) {
            // Read color at index
            val currentColor = barcode[index]
            // Skip '?' color as we only need to verify for known colors
            if (currentColor == UNKNOWN_COLOR) continue

            // Positions with the same remainder belong to that particular slot of repeating instructions
            val slot = index % instructionLength

            // When current index color is not the same as earlier color falling in the slot, then
            // current instruction length is incompatible for repeating sequence in the Barcode
            if (slotColors[slot] != UNKNOWN_COLOR && slotColors[slot] != currentColor) {
                // Update compatibility to false and bail out
                compatible = false
                break
            }

            // When still compatible, update current color to the slot for checking compatibility against the next
            // indices falling in the same slot
            slotColors[slot] = currentColor
        }

        // Return compatibility of repeating instructions
        compatible
    }


    /**
     * [Solution for Part-1]
     *
     * Returns total number of fewest required instructions to reprint all [barcodes].
     */
    fun getTotalOfFewestInstructionsToReprintAllBarcodes(): Int =
        barcodes.sumOf(::getShortestInstructionLength)

    /**
     * [Solution for Part-2]
     *
     * Returns fewest number of required instructions to reprint the single giant barcode obtained from
     * combining all [barcodes] into one.
     */
    fun getFewestInstructionsToReprintSingleGiantBarcode(): Int =
        getShortestInstructionLength(barcodes.joinToString(EMPTY))

}